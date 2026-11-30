package orochi.steelsight.notification.service;

import org.junit.jupiter.api.Test;
import org.springframework.context.support.ResourceBundleMessageSource;
import orochi.steelsight.notification.model.NotificationKind;
import orochi.steelsight.web.SiteTime;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** BR-55: the HSE alert on Zalo names the zone, the missing item, the time and, if any, the suggested person. */
class ViolationAlertTextTest {

    private static final Locale VI = Locale.forLanguageTag("vi");
    private final NoticeText text = new NoticeText(messages(), new SiteTime("Asia/Ho_Chi_Minh"));

    private static ResourceBundleMessageSource messages() {
        ResourceBundleMessageSource source = new ResourceBundleMessageSource();
        source.setBasename("messages");
        source.setDefaultEncoding("UTF-8");
        source.setFallbackToSystemLocale(false);
        return source;
    }

    private static Map<String, Object> alert(String suggested, String code) {
        Map<String, Object> params = new HashMap<>();
        params.put("type", "NO_HARD_HAT");
        params.put("zone", "Khu B2");
        params.put("detectedAt", "2026-11-30T02:15:00Z");
        params.put("suggested", suggested);
        params.put("suggestedCode", code);
        return params;
    }

    @Test
    void zaloPutsEachItemOnItsOwnLineWithTheSuggestedPerson() {
        assertThat(text.renderForZalo(NotificationKind.VIOLATION_ALERT, alert("Trần Văn Bảy", "W007"), VI))
                .isEqualTo("""
                        Vi phạm an toàn
                        Khu vực: Khu B2
                        Thiếu: Mũ bảo hộ
                        Thời gian: 30/11/2026 09:15
                        Người được gợi ý: Trần Văn Bảy (W007)""");
    }

    @Test
    void withNobodySuggestedThereIsNoSuggestionLine() {
        String zalo = text.renderForZalo(NotificationKind.VIOLATION_ALERT, alert(null, null), VI);
        assertThat(zalo).endsWith("Thời gian: 30/11/2026 09:15").doesNotContain("gợi ý");
        assertThat(text.render(NotificationKind.VIOLATION_ALERT, alert(null, null), VI))
                .isEqualTo("Phát hiện thiếu Mũ bảo hộ tại Khu B2, 30/11/2026 09:15.");
    }

    @Test
    void nobodyOnDutyIsItsOwnLineOnZaloAndTheLinkComesLast() {
        Map<String, Object> params = alert(null, null);
        params.put("nobodyOnDuty", true);
        String body = text.renderForZalo(NotificationKind.VIOLATION_ALERT, params, VI);
        assertThat(body).endsWith("\nKhông có cán bộ HSE nào trực.");
        assertThat(ZaloDispatcher.fit(body, "https://erp.example/violations/42"))
                .isEqualTo(body + "\nhttps://erp.example/violations/42");
    }

    @Test
    void thePageKeepsTheOneLineSentence() {
        assertThat(text.render(NotificationKind.VIOLATION_ALERT, alert("Trần Văn Bảy", "W007"), VI))
                .isEqualTo("Phát hiện thiếu Mũ bảo hộ tại Khu B2, 30/11/2026 09:15. Gợi ý: Trần Văn Bảy (W007).");
    }
}
