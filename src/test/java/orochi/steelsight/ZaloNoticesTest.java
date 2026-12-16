package orochi.steelsight;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import orochi.steelsight.attendance.service.CheckInService;
import orochi.steelsight.attendance.service.CheckOutHours;
import orochi.steelsight.notification.service.ZaloDispatcher;
import orochi.steelsight.notification.zalo.ZaloBot;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Zalo linking and notices (SRS 3.2.7, 3.2.37, BR-13 to BR-17). The bot is a mock, so nothing leaves the
 * machine: replies to the webhook are bot.send calls, and the deliveries are bot.sendNow calls.
 */
@SpringBootTest(properties = "steelsight.storage.dir=target/test-uploads")
@AutoConfigureMockMvc
@Import(TestDatabase.class)
@Transactional
class ZaloNoticesTest extends PageTestSupport {

    private static final ZoneId SITE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final String SECRET = "test-zalo-secret";
    private static final String CHAT = "a1b2c3d4e5";

    @MockitoBean ZaloBot bot;
    @Autowired CheckInService checkIns;
    @Autowired ZaloDispatcher dispatcher;
    @Autowired CheckOutHours checkOutHours;

    Long admin;
    Long worker;
    Long other;
    Long hse;

    @BeforeEach
    void seed() {
        when(bot.enabled()).thenReturn(true);
        when(bot.canSend()).thenReturn(true);
        when(bot.botLink()).thenReturn("https://zalo.me/steelsight-test-bot");
        when(bot.acceptsSecret(SECRET)).thenReturn(true);
        when(bot.sendNow(anyString(), anyString())).thenReturn(Optional.empty());
        admin = userWithRole("ZL-A", "An Admin", "ADMIN");
        worker = userWithRole("ZL-W", "Lan Worker", "WORKER");
        other = userWithRole("ZL-O", "Oanh Other", "WORKER");
        hse = userWithRole("ZL-H", "Hà Hse", "HSE_OFFICER");
    }

    /** BR-13: the Admin makes a 6-digit code valid for 24 hours; a new code makes the old one invalid. */
    @Test
    void br13_theAdminMakesASixDigitCodeAndANewOneReplacesTheOld() throws Exception {
        mvc.perform(post("/team/" + worker + "/zalo-code").with(as(admin)).with(csrf()))
                .andExpect(flash().attribute("success", "A new link code was made. The old code no longer works."));
        String first = code(worker);
        assertThat(first).matches("\\d{6}");
        assertThat(jdbc.queryForObject("SELECT expires_at BETWEEN now() + interval '23 hours 59 minutes' AND now() + interval '24 hours 1 minute' FROM zalo_link_code WHERE user_id = ?",
                Boolean.class, worker)).isTrue();

        mvc.perform(post("/team/" + worker + "/zalo-code").with(as(admin)).with(csrf()));
        String second = code(worker);
        webhook(first, CHAT).andExpect(status().isOk());
        assertThat(chatOf(worker)).isNull();
        if (!second.equals(first)) {
            webhook(second, CHAT);
            assertThat(chatOf(worker)).isEqualTo(CHAT);
        }
    }

    /** MSG21: the right code links the chat, once; spaces typed in the code don't matter. */
    @Test
    void msg21_theRightCodeLinksTheChatOnce() throws Exception {
        String code = newCode(worker);

        webhook(code.substring(0, 3) + " " + code.substring(3), CHAT).andExpect(status().isOk());

        assertThat(chatOf(worker)).isEqualTo(CHAT);
        verify(bot).send(eq(CHAT), contains("Tài khoản Zalo của bạn đã được liên kết với SteelSight (Lan Worker, ZL-W)"));
        assertThat(jdbc.queryForObject("SELECT count(*) FROM zalo_link_code WHERE user_id = ?", Integer.class, worker))
                .as("a code works once").isZero();
    }

    /** MSG22: a wrong or expired code links nothing. */
    @Test
    void msg22_anExpiredOrWrongCodeLinksNothing() throws Exception {
        String code = newCode(worker);
        jdbc.update("UPDATE zalo_link_code SET expires_at = now() - interval '1 minute' WHERE user_id = ?", worker);

        webhook(code, CHAT);
        webhook("000000", CHAT);

        assertThat(chatOf(worker)).isNull();
        verify(bot, org.mockito.Mockito.times(2)).send(eq(CHAT), contains("Mã không hợp lệ"));
    }

    /** BR-14, MSG23: a chat linked to another active account is refused. */
    @Test
    void br14_aChatLinkedToAnotherActiveAccountIsRefused() throws Exception {
        link(other, CHAT);
        String code = newCode(worker);

        webhook(code, CHAT);

        assertThat(chatOf(worker)).isNull();
        assertThat(chatOf(other)).isEqualTo(CHAT);
        verify(bot).send(eq(CHAT), contains("Tài khoản Zalo này đã liên kết với nhân viên khác"));
    }

    /** SRS 3.2.7: after 5 wrong codes in an hour, the bot stops answering that chat. */
    @Test
    void fiveWrongCodesSilenceTheChat() throws Exception {
        for (int i = 0; i < 5; i++) {
            webhook("11111" + i, "guesser");
        }
        String code = newCode(worker);
        webhook(code, "guesser");

        assertThat(chatOf(worker)).isNull();
        verify(bot, org.mockito.Mockito.times(5)).send(eq("guesser"), anyString());
    }

    @Test
    void aWrongSecretAGroupOrAStickerLinksNothing() throws Exception {
        String code = newCode(worker);
        mvc.perform(post("/zalo/webhook").header("X-Bot-Api-Secret-Token", "wrong")
                        .contentType(MediaType.APPLICATION_JSON).content(event(code, CHAT)))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/zalo/webhook").header("X-Bot-Api-Secret-Token", SECRET).contentType(MediaType.APPLICATION_JSON)
                        .content(event(code, CHAT).replace("PRIVATE", "GROUP")))
                .andExpect(status().isOk());
        mvc.perform(post("/zalo/webhook").header("X-Bot-Api-Secret-Token", SECRET).contentType(MediaType.APPLICATION_JSON)
                        .content(event(code, CHAT).replace("message.text.received", "message.sticker.received")))
                .andExpect(status().isOk());

        assertThat(chatOf(worker)).isNull();
    }

    @Test
    void theEventMayComeWrappedInResult() throws Exception {
        String code = newCode(worker);
        mvc.perform(post("/zalo/webhook").header("X-Bot-Api-Secret-Token", SECRET).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ok\": true, \"result\": " + event(code, CHAT) + "}"))
                .andExpect(status().isOk());

        assertThat(chatOf(worker)).isEqualTo(CHAT);
    }

    /** BR-15: every notice is saved in the web app first; someone without Zalo gets it there only. */
    @Test
    void br15_aNoticeIsSavedInTheWebAppEvenWithoutZalo() {
        OffsetDateTime in = LocalDateTime.of(2026, 11, 20, 7, 55).atZone(SITE).toOffsetDateTime();
        checkIns.recordManual(admin, new CheckInService.ManualCheckIn(worker, null, null, in, null, "Gate camera was down"));

        assertThat(jdbc.queryForObject("SELECT kind FROM notification WHERE user_id = ?", String.class, worker)).isEqualTo("VISIT_RECORDED");
        assertThat(jdbc.queryForObject("""
                SELECT d.status FROM notification_delivery d JOIN notification n ON n.id = d.notification_id
                WHERE n.user_id = ?""", String.class, worker)).isEqualTo("SKIPPED");
        dispatcher.sendDue();
        verify(bot, never()).sendNow(anyString(), anyString());
    }

    /** SRS 3.2.37, BR-72: the Zalo copy is sent in Vietnamese with the link to the page. */
    @Test
    void aLinkedPersonGetsTheNoticeOnZaloInVietnamese() {
        link(worker, CHAT);
        OffsetDateTime in = LocalDateTime.of(2026, 11, 20, 7, 55).atZone(SITE).toOffsetDateTime();
        checkIns.recordManual(admin, new CheckInService.ManualCheckIn(worker, null, null, in, null, "Gate camera was down"));

        assertThat(dispatcher.sendDue()).isEqualTo(1);

        verify(bot).sendNow(eq(CHAT), contains("An Admin đã ghi chấm công cho bạn: vào 20/11/2026 07:55"));
        assertThat(delivery(worker)).isEqualTo("SENT");
    }

    /** BR-16: a failed message is tried again 1, 5 and 15 minutes later, then FAILED with the error. */
    @Test
    void br16_aFailedMessageIsRetriedThreeTimesThenFailed() {
        link(worker, CHAT);
        when(bot.sendNow(anyString(), anyString())).thenReturn(Optional.of("Zalo is down"));
        checkIns.recordManual(admin, new CheckInService.ManualCheckIn(worker, null, null, OffsetDateTime.now(), null, "Gate camera was down"));

        dispatcher.sendDue();
        assertThat(delivery(worker)).isEqualTo("PENDING");
        assertThat(retryInMinutes(worker)).isEqualTo(1);
        for (int expected : new int[]{5, 15}) {
            makeDue(worker);
            dispatcher.sendDue();
            assertThat(retryInMinutes(worker)).isEqualTo(expected);
        }
        makeDue(worker);
        dispatcher.sendDue();

        assertThat(delivery(worker)).isEqualTo("FAILED");
        assertThat(jdbc.queryForObject("""
                SELECT d.last_error FROM notification_delivery d JOIN notification n ON n.id = d.notification_id
                WHERE n.user_id = ?""", String.class, worker)).isEqualTo("Zalo is down");
    }

    /** BR-17: at most 2,000 characters; a longer text is cut at 1,900 and ends with the link. */
    @Test
    void br17_aLongTextIsCutAndEndsWithTheLink() throws Exception {
        var fit = ZaloDispatcher.class.getDeclaredMethod("fit", String.class, String.class);
        fit.setAccessible(true);
        String text = (String) fit.invoke(null, "x".repeat(2500), "https://app/tickets/1");

        assertThat(text.length()).isLessThanOrEqualTo(2000);
        assertThat(text).startsWith("x".repeat(1900)).endsWith("https://app/tickets/1");
        assertThat((String) fit.invoke(null, "short", "https://app/a")).isEqualTo("short\nhttps://app/a");
    }

    /** BR-07: deleting an account removes its Zalo link. */
    @Test
    void br07_deletingAnAccountRemovesItsZaloLink() throws Exception {
        link(worker, CHAT);
        mvc.perform(post("/team/" + worker + "/delete").param("confirm", "true").with(as(admin)).with(csrf()))
                .andExpect(flash().attribute("success", "The account was deleted."));

        assertThat(chatOf(worker)).isNull();
    }

    private String newCode(Long user) throws Exception {
        mvc.perform(post("/team/" + user + "/zalo-code").with(as(admin)).with(csrf()));
        return code(user);
    }

    private ResultActions webhook(String text, String chatId) throws Exception {
        return mvc.perform(post("/zalo/webhook").header("X-Bot-Api-Secret-Token", SECRET)
                .contentType(MediaType.APPLICATION_JSON).content(event(text, chatId)));
    }

    private static String event(String text, String chatId) {
        return """
                {"event_name": "message.text.received", "message": {"message_id": "m1", "date": 1750316131602,
                 "from": {"id": "%2$s", "display_name": "Lan", "is_bot": false},
                 "chat": {"id": "%2$s", "chat_type": "PRIVATE"}, "text": "%1$s"}}""".formatted(text, chatId);
    }

    private String code(Long user) {
        return textColumn("SELECT code FROM zalo_link_code WHERE user_id = ?", user);
    }

    private String chatOf(Long user) {
        return jdbc.queryForObject("SELECT zalo_chat_id FROM app_user WHERE id = ?", String.class, user);
    }

    private void link(Long user, String chat) {
        jdbc.update("UPDATE app_user SET zalo_chat_id = ? WHERE id = ?", chat, user);
    }

    private String delivery(Long user) {
        return jdbc.queryForObject("""
                SELECT d.status FROM notification_delivery d JOIN notification n ON n.id = d.notification_id
                WHERE n.user_id = ? ORDER BY n.id DESC LIMIT 1""", String.class, user);
    }

    private long retryInMinutes(Long user) {
        return Math.round(jdbc.queryForObject("""
                SELECT extract(epoch FROM d.next_attempt_at - now()) / 60 FROM notification_delivery d
                JOIN notification n ON n.id = d.notification_id WHERE n.user_id = ? ORDER BY n.id DESC LIMIT 1""", Double.class, user));
    }


    /** CR-10, workflow 1.2.2: the account page shows the code and a QR code that opens the bot. */
    @Test
    void cr10_theAccountPageShowsTheCodeWithAQrCodeOfTheBot() throws Exception {
        mvc.perform(post("/team/" + worker + "/zalo-code").with(as(admin)).with(csrf()));

        mvc.perform(get("/team/" + worker + "/edit").with(as(admin)))
                .andExpect(content().string(containsString(code(worker))))
                .andExpect(content().string(containsString("<svg xmlns=\"http://www.w3.org/2000/svg\"")))
                .andExpect(content().string(containsString("Scan with Zalo to open the SteelSight bot")));
    }

    /** CR-10: the worker's own code on the Dashboard comes with the same QR code; none without a bot link. */
    @Test
    void cr10_theWorkersCodeComesWithTheQrCode() throws Exception {
        mvc.perform(get("/").with(as(worker)).flashAttr("zaloCode", "123456"))
                .andExpect(content().string(containsString("123456")))
                .andExpect(content().string(containsString("class=\"qr\"")));

        when(bot.botLink()).thenReturn("");
        mvc.perform(get("/").with(as(worker)).flashAttr("zaloCode", "123456"))
                .andExpect(content().string(not(containsString("class=\"qr\""))));
    }


    /** SRS 1.2.4: a gate check-in by the detection app tells the employee the time and the shift. */
    @Test
    void aGateCheckInTellsTheEmployeeTheTimeAndTheShift() throws Exception {
        mvc.perform(post("/team/" + worker + "/zalo-code").with(as(admin)).with(csrf()));
        webhook(code(worker), CHAT);                                         // linked, so it goes to Zalo too
        Long zone = zone("Gate notices");
        Long shift = shift(worker, zone, "date_trunc('minute', now()) - interval '1 hour'", "date_trunc('minute', now()) + interval '7 hours'");
        Long visit = asDetection("""
                INSERT INTO check_in (user_id, check_in_at, method, face_similarity, event_id)
                VALUES (?, date_trunc('minute', now()) - interval '65 minutes', 'FACE', 62.5, gen_random_uuid()) RETURNING id""", worker);

        assertThat(jdbc.queryForObject("SELECT shift_id FROM check_in WHERE id = ?", Long.class, visit)).isEqualTo(shift);
        String label = shiftLabel(shift);
        assertThat(jdbc.queryForObject("SELECT params ->> 'shift' FROM notification WHERE user_id = ? AND kind = 'CHECK_IN'", String.class, worker))
                .isEqualTo(label);
        mvc.perform(get("/notifications").with(as(worker)))
                .andExpect(content().string(containsString(", starting shift " + label + ".")));
        assertThat(jdbc.queryForObject("""
                SELECT d.status FROM notification_delivery d JOIN notification n ON n.id = d.notification_id
                WHERE n.user_id = ? AND n.kind = 'CHECK_IN'""", String.class, worker)).isEqualTo("PENDING");   // queued for Zalo
    }

    /** SRS 1.2.4: a gate check-out tells the paid hours of the shift so far, worked out before the Zalo send. */
    @Test
    void aGateCheckOutTellsThePaidHoursOfTheShift() throws Exception {
        Long zone = zone("Gate notices");
        Long shift = shift(worker, zone, "date_trunc('minute', now()) - interval '3 hours'", "date_trunc('minute', now()) + interval '5 hours'");
        Long visit = asDetection("""
                INSERT INTO check_in (user_id, check_in_at, method, face_similarity, event_id)
                VALUES (?, date_trunc('minute', now()) - interval '3 hours 5 minutes', 'FACE', 62.5, gen_random_uuid()) RETURNING id""", worker);
        asDetection("UPDATE check_in SET check_out_at = date_trunc('minute', now()) - interval '1 hour' WHERE id = ? RETURNING id", visit);

        assertThat(jdbc.queryForObject("SELECT count(*) FROM notification WHERE user_id = ? AND kind = 'CHECK_OUT'", Integer.class, worker)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT params ->> 'shift' FROM notification WHERE user_id = ? AND kind = 'CHECK_OUT'", String.class, worker))
                .isEqualTo(shiftLabel(shift));
        assertThat(checkOutHours.fill()).isEqualTo(1);
        // In 5 minutes before the start, out 2 hours after it: paid from the shift start (BR-31), 2.00 hours.
        assertThat(jdbc.queryForObject("SELECT params ->> 'hours' FROM notification WHERE user_id = ? AND kind = 'CHECK_OUT'", String.class, worker))
                .isEqualTo("2.00");
        mvc.perform(get("/notifications").with(as(worker)))
                .andExpect(content().string(containsString(", finishing shift " + shiftLabel(shift) + ", hours worked 2.00.")));
        assertThat(checkOutHours.fill()).isZero();      // filled once
    }

    /** A check-out saved after fill() ran isn't sent without its hours: the Zalo copy waits for the next fill. */
    @Test
    void aCheckOutGoesToZaloOnlyOnceItsHoursAreFilled() throws Exception {
        link(worker, CHAT);
        Long zone = zone("Hold back");
        shift(worker, zone, "date_trunc('minute', now()) - interval '3 hours'", "date_trunc('minute', now()) + interval '5 hours'");
        Long visit = asDetection("""
                INSERT INTO check_in (user_id, check_in_at, method, face_similarity, event_id)
                VALUES (?, date_trunc('minute', now()) - interval '3 hours 5 minutes', 'FACE', 62.5, gen_random_uuid()) RETURNING id""", worker);
        asDetection("UPDATE check_in SET check_out_at = date_trunc('minute', now()) - interval '1 hour' WHERE id = ? RETURNING id", visit);
        makeDue(worker);

        dispatcher.sendDue();
        verify(bot, never()).sendNow(eq(CHAT), contains("Chấm công ra"));
        assertThat(delivery(worker)).isEqualTo("PENDING");

        checkOutHours.fill();
        dispatcher.sendDue();
        verify(bot).sendNow(eq(CHAT), contains("2.00"));
        assertThat(delivery(worker)).isEqualTo("SENT");
    }

    /** The shift is named by its weekday, date and time, as the shift notices name it ("T3 24/11 08:00–17:00"). */
    @Test
    void theShiftIsNamedByItsDayAndTimes() {
        Long shift = shift(worker, zone("Label"), "timestamptz '2026-11-24 08:00+07'", "timestamptz '2026-11-24 17:00+07'");
        assertThat(shiftLabel(shift)).isEqualTo("T3 24/11 08:00–17:00");
    }

    /** A gate visit with no shift says so, in Vietnamese on Zalo, instead of naming a shift. */
    @Test
    void aVisitWithNoShiftSaysSo() throws Exception {
        link(worker, CHAT);
        Long visit = asDetection("""
                INSERT INTO check_in (user_id, check_in_at, method, face_similarity, event_id)
                VALUES (?, date_trunc('minute', now()) - interval '2 hours', 'FACE', 62.5, gen_random_uuid()) RETURNING id""", worker);
        asDetection("UPDATE check_in SET check_out_at = date_trunc('minute', now()) - interval '1 hour' WHERE id = ? RETURNING id", visit);
        checkOutHours.fill();
        makeDue(worker);

        mvc.perform(get("/notifications").with(as(worker)))
                .andExpect(content().string(containsString("(no shift).")))
                .andExpect(content().string(not(containsString("starting shift"))));
        dispatcher.sendDue();
        verify(bot, org.mockito.Mockito.times(2)).sendNow(eq(CHAT), contains("(không có ca)."));
        verify(bot).sendNow(eq(CHAT), contains("Quét mặt vào công trường lúc"));
        verify(bot).sendNow(eq(CHAT), contains("Quét mặt ra công trường lúc"));
    }

    /**
     * A gate check-out finishes the shift: it is COMPLETED at once, not when it ends. Coming back during the
     * shift still goes with it; the system closing a stale visit completes nothing.
     */
    @Test
    void aCheckOutCompletesTheShift() {
        Long zone = zone("Completing");
        Long shift = shift(worker, zone, "date_trunc('minute', now()) - interval '3 hours'", "date_trunc('minute', now()) + interval '5 hours'");
        long versionBefore = jdbc.queryForObject("SELECT version FROM shift WHERE id = ?", Long.class, shift);
        Long visit = asDetection("""
                INSERT INTO check_in (user_id, check_in_at, method, face_similarity, event_id)
                VALUES (?, date_trunc('minute', now()) - interval '3 hours', 'FACE', 62.5, gen_random_uuid()) RETURNING id""", worker);
        assertThat(shiftStatus(shift)).isEqualTo("SCHEDULED");

        asDetection("UPDATE check_in SET check_out_at = date_trunc('minute', now()) - interval '1 hour' WHERE id = ? RETURNING id", visit);

        assertThat(shiftStatus(shift)).isEqualTo("COMPLETED");
        assertThat(jdbc.queryForObject("SELECT version FROM shift WHERE id = ?", Long.class, shift)).isEqualTo(versionBefore + 1);
        Long back = asDetection("""
                INSERT INTO check_in (user_id, check_in_at, method, face_similarity, event_id)
                VALUES (?, date_trunc('minute', now()) - interval '30 minutes', 'FACE', 62.5, gen_random_uuid()) RETURNING id""", worker);
        assertThat(jdbc.queryForObject("SELECT shift_id FROM check_in WHERE id = ?", Long.class, back)).isEqualTo(shift);

        Long other = userWithRole("ZL-W3", "Lan Worker", "WORKER");
        Long open = shift(other, zone, "date_trunc('minute', now()) - interval '2 hours'", "date_trunc('minute', now()) + interval '2 hours'");
        Long stale = jdbc.queryForObject("""
                INSERT INTO check_in (user_id, check_in_at, face_similarity) VALUES (?, now() - interval '2 hours', 90) RETURNING id""",
                Long.class, other);
        jdbc.update("UPDATE check_in SET check_out_at = now(), auto_closed = true WHERE id = ?", stale);
        assertThat(shiftStatus(open)).isEqualTo("SCHEDULED");
    }

    /** A visit HSE types in with its check-out completes its shift too; a cancelled shift stays cancelled. */
    @Test
    void aRecordedCheckOutCompletesTheShiftButNotACancelledOne() {
        Long zone = zone("Recorded");
        Long shift = shift(worker, zone, "date_trunc('minute', now()) - interval '4 hours'", "date_trunc('minute', now()) + interval '4 hours'");
        jdbc.update("""
                INSERT INTO check_in (user_id, shift_id, check_in_at, check_out_at, face_similarity)
                VALUES (?, ?, now() - interval '4 hours', now() - interval '1 hour', 90)""", worker, shift);
        assertThat(shiftStatus(shift)).isEqualTo("COMPLETED");

        Long other = userWithRole("ZL-W4", "Mai Worker", "WORKER");
        Long cancelled = shift(other, zone, "date_trunc('minute', now()) - interval '4 hours'", "date_trunc('minute', now()) + interval '4 hours'");
        jdbc.update("UPDATE shift SET status = 'CANCELLED' WHERE id = ?", cancelled);
        jdbc.update("""
                INSERT INTO check_in (user_id, shift_id, check_in_at, check_out_at, face_similarity)
                VALUES (?, ?, now() - interval '4 hours', now() - interval '1 hour', 90)""", other, cancelled);
        assertThat(shiftStatus(cancelled)).isEqualTo("CANCELLED");
    }

    private String shiftStatus(Long shift) {
        return jdbc.queryForObject("SELECT status FROM shift WHERE id = ?", String.class, shift);
    }

    private String shiftLabel(Long shift) {
        return jdbc.queryForObject("SELECT shift_label(?)", String.class, shift);
    }

    /** A notice whose shift is gone still gets an outcome: no hours ("-"), so it doesn't wait for ever. */
    @Test
    void aCheckOutWhoseHoursCantBeWorkedOutIsSentWithout() {
        Long notice = jdbc.queryForObject("""
                INSERT INTO notification (user_id, kind, params) VALUES (?, 'CHECK_OUT', '{"time": "11:30", "shiftId": 999999999}'::jsonb)
                RETURNING id""", Long.class, worker);

        assertThat(checkOutHours.fill()).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT params ? 'hours' FROM notification WHERE id = " + notice, Boolean.class)).isTrue();
        assertThat(jdbc.queryForObject("SELECT params ->> 'hours' FROM notification WHERE id = " + notice, String.class)).isNull();
    }

    /** Only the gate speaks: the web app's own writes, corrections and automatic closes send no check-in or check-out notice. */
    @Test
    void appWritesAndAutomaticClosesSendNoGateNotice() {
        Long byWebApp = jdbc.queryForObject("""
                INSERT INTO check_in (user_id, check_in_at, method, face_similarity, event_id)
                VALUES (?, now() - interval '3 hours', 'FACE', 60, gen_random_uuid()) RETURNING id""", Long.class, worker);
        jdbc.update("UPDATE check_in SET check_out_at = now() - interval '1 hour' WHERE id = ?", byWebApp);
        Long stale = asDetection("""
                INSERT INTO check_in (user_id, check_in_at, method, face_similarity, event_id)
                VALUES (?, now() - interval '2 days', 'FACE', 60, gen_random_uuid()) RETURNING id""", other);
        asDetection("UPDATE check_in SET check_out_at = now() - interval '1 day', auto_closed = true WHERE id = ? RETURNING id", stale);

        assertThat(jdbc.queryForObject("SELECT count(*) FROM notification WHERE user_id = ? AND kind IN ('CHECK_IN', 'CHECK_OUT')",
                Integer.class, worker)).isZero();
        assertThat(jdbc.queryForList("SELECT kind FROM notification WHERE user_id = ? AND kind IN ('CHECK_IN', 'CHECK_OUT')",
                String.class, other)).containsExactly("CHECK_IN");
    }

    // ---- Bot commands (team addition, not in the SRS): /help, /lich, /chamcong, answered one line per shift ----

    private static final String WEEK = "date_trunc('week', now() AT TIME ZONE 'Asia/Ho_Chi_Minh')";
    private static final String LAST_MONTH = "(date_trunc('month', now() AT TIME ZONE 'Asia/Ho_Chi_Minh') - interval '1 month')";

    /** A site-local time as a timestamptz, e.g. at(WEEK, "2 days 7 hours") is Wednesday 07:00 of this week. */
    private static String at(String base, String offset) {
        return "((" + base + " + interval '" + offset + "') AT TIME ZONE 'Asia/Ho_Chi_Minh')";
    }

    private String day(String base, String offset) {
        return jdbc.queryForObject("SELECT to_char(" + base + " + interval '" + offset + "', 'DD/MM')", String.class);
    }

    /** Sends a text from the linked chat and returns the bot's reply. */
    private String reply(String text) throws Exception {
        org.mockito.Mockito.clearInvocations(bot);
        webhook(text, CHAT).andExpect(status().isOk());
        var sent = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(bot).send(eq(CHAT), sent.capture());
        return sent.getValue();
    }

    @Test
    void aLinkedPersonGetsTheListOfCommandsForHelpOrAnythingElse() throws Exception {
        link(worker, CHAT);

        assertThat(reply("/help")).contains("/lich tuantoi", "/chamcong thangtruoc", "/stop");
        assertThat(reply("xin chào")).contains("/lich", "/chamcong");
    }

    @Test
    void aChatThatIsNotLinkedGetsNoDataOnlyHowToLink() throws Exception {
        Long zone = zone("Unlinked zone");
        shift(worker, zone, at(WEEK, "2 days 7 hours"), at(WEEK, "2 days 17 hours"));

        assertThat(reply("/lich")).contains("Gửi mã 6 chữ số").doesNotContain("Unlinked zone");
    }

    @Test
    void lichShowsThisWeekOneLinePerShiftAndTuantoiTheNext() throws Exception {
        link(worker, CHAT);
        Long zone = zone("Khu A");
        shift(worker, zone, at(WEEK, "2 days 7 hours"), at(WEEK, "2 days 17 hours"));
        shift(worker, zone, at(WEEK, "9 days 13 hours"), at(WEEK, "9 days 17 hours"));
        shift(other, zone, at(WEEK, "3 days 7 hours"), at(WEEK, "3 days 17 hours"));   // someone else's

        String thisWeek = reply("/lich");
        assertThat(thisWeek).startsWith("Lịch làm việc tuần " + day(WEEK, "0 days") + "–" + day(WEEK, "6 days") + ":")
                .contains("\nT4 " + day(WEEK, "2 days") + " 07:00–17:00 · Khu A")
                .doesNotContain(day(WEEK, "9 days"), "T5 ");
        assertThat(thisWeek.lines()).hasSize(2);

        String nextWeek = reply("/Lịch tuần tới");     // marks, capitals and spaces don't matter
        assertThat(nextWeek).contains("T4 " + day(WEEK, "9 days") + " 13:00–17:00 · Khu A")
                .doesNotContain(day(WEEK, "2 days") + " 07:00");
    }

    @Test
    void lichSaysSoWhenThereIsNoShift() throws Exception {
        link(worker, CHAT);

        assertThat(reply("/lich")).startsWith("Bạn không có ca nào tuần");
    }

    @Test
    void chamcongShowsEachShiftWithItsTimesAndStatusThenTheTotals() throws Exception {
        link(worker, CHAT);
        Long zone = zone("Chấm công");
        Long worked = shift(worker, zone, at(LAST_MONTH, "2 days 7 hours"), at(LAST_MONTH, "2 days 11 hours"));
        shift(worker, zone, at(LAST_MONTH, "3 days 7 hours"), at(LAST_MONTH, "3 days 11 hours"));      // no visit: absent
        jdbc.update("INSERT INTO check_in (user_id, shift_id, check_in_at, check_out_at, method, face_similarity, event_id) "
                + "VALUES (?, ?, " + at(LAST_MONTH, "2 days 6 hours 58 minutes") + ", " + at(LAST_MONTH, "2 days 11 hours 5 minutes")
                + ", 'FACE', 70, gen_random_uuid())", worker, worked);

        String month = jdbc.queryForObject("SELECT to_char(" + LAST_MONTH + ", 'MM/YYYY')", String.class);
        String answer = reply("/chamcong thangtruoc");

        assertThat(answer).startsWith("Chấm công tháng " + month + ":")
                .contains(day(LAST_MONTH, "2 days") + " 07:00–11:00 · vào 06:58 · ra 11:05 · Đúng giờ")
                .contains(day(LAST_MONTH, "3 days") + " 07:00–11:00 · Vắng")
                .contains("Tổng: đi làm 1/2 ca, 4 giờ công, trễ 0 lần, về sớm không phép 0 lần, vắng 1 ca")
                .contains("Điểm an toàn: 100/100")
                .contains("Số liệu tạm tính");
        assertThat(reply("/chamcong")).doesNotContain(day(LAST_MONTH, "2 days") + " 07:00");
    }

    /** A long month is split into several messages at line ends, totals in the first, nothing cut off. */
    @Test
    void aLongMonthComesInSeveralMessagesWithTheTotalsFirst() throws Exception {
        link(worker, CHAT);
        Long zone = zone("Long month");
        jdbc.update("""
                INSERT INTO shift (user_id, zone_id, start_at, end_at, created_by)
                SELECT ?, ?, (d + h) AT TIME ZONE 'Asia/Ho_Chi_Minh', (d + h + interval '1 hour') AT TIME ZONE 'Asia/Ho_Chi_Minh', ?
                FROM generate_series(%1$s, %1$s + interval '27 days', interval '1 day') d,
                     unnest(ARRAY[interval '7 hours', interval '9 hours', interval '11 hours']) h""".formatted(LAST_MONTH),
                worker, zone, worker);    // 84 absent shifts, about 2,500 characters

        org.mockito.Mockito.clearInvocations(bot);
        webhook("/chamcong thangtruoc", CHAT).andExpect(status().isOk());
        var sent = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(bot, org.mockito.Mockito.atLeast(2)).send(eq(CHAT), sent.capture());

        List<String> parts = sent.getAllValues();
        assertThat(parts).allSatisfy(part -> assertThat(part.length()).isLessThanOrEqualTo(ZaloBot.MAX_TEXT));
        assertThat(parts.get(0)).contains("Tổng: đi làm 0/84 ca");
        assertThat(String.join("\n", parts).lines().filter(line -> line.endsWith("· Vắng"))).hasSize(84);
    }

    @Test
    void chamcongLeavesOutShiftsThatHaveNotStarted() throws Exception {
        link(worker, CHAT);
        Long zone = zone("Later");
        shift(worker, zone, "date_trunc('minute', now()) + interval '2 days'", "date_trunc('minute', now()) + interval '2 days 4 hours'");

        assertThat(reply("/chamcong")).doesNotContain("Sắp tới");
    }

    /** Runs one statement as the detection app's database role, inside the test's transaction. */
    private Long asDetection(String sql, Object... args) {
        jdbc.execute("SET LOCAL ROLE steelsight_detection");
        try {
            return jdbc.queryForObject(sql, Long.class, args);
        } finally {
            jdbc.execute("RESET ROLE");
        }
    }

    private void makeDue(Long user) {
        jdbc.update("""
                UPDATE notification_delivery d SET next_attempt_at = now() - interval '1 second'
                FROM notification n WHERE n.id = d.notification_id AND n.user_id = ? AND d.status = 'PENDING'""", user);
    }
}
