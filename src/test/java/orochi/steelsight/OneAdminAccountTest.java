package orochi.steelsight;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;
import orochi.steelsight.exception.BusinessRuleException;
import orochi.steelsight.identity.model.Role;
import orochi.steelsight.identity.service.UserService;
import orochi.steelsight.identity.service.UserService.NewUser;
import orochi.steelsight.ticketing.service.TicketService.NewTicket;
import orochi.steelsight.ticketing.service.TicketService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** V31: one Admin account runs the system; no other account can become an Admin, and the Admin opens no tickets. */
@SpringBootTest(properties = "steelsight.storage.dir=target/test-uploads")
@AutoConfigureMockMvc
@Import(TestDatabase.class)
@Transactional
class OneAdminAccountTest extends PageTestSupport {

    private static final String MESSAGE = "There is only one Admin account; another account can't be made an Admin";

    @Autowired UserService userService;
    @Autowired TicketService tickets;

    Long admin;
    Long worker;

    @BeforeEach
    void seed() {
        admin = userWithRole("OA-A", "Only Admin", "ADMIN");
        worker = userWithRole("OA-W", "Office Worker", "WORKER");
    }

    @Test
    void theRoleListHasNoAdmin() {
        assertThat(userService.listRoles(admin)).extracting(Role::getRoleName).doesNotContain("ADMIN")
                .contains("WORKER", "HSE_OFFICER", "MANAGER");
    }

    @Test
    void aNewAccountCantBeAnAdmin() {
        assertThatThrownBy(() -> userService.create(admin, new NewUser("OA-NEW", "New Person", null, null, "start-pass-1", "ADMIN", null)))
                .isInstanceOf(BusinessRuleException.class).hasMessage(MESSAGE);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM app_user WHERE employee_code = 'OA-NEW'", Integer.class)).isZero();
    }

    @Test
    void aRetiredAdminCantBeActivatedUntilItHasAnotherRole() {
        Long retired = userWithRole("OA-OLD", "Retired Admin", "ADMIN");
        jdbc.update("UPDATE app_user SET is_active = false WHERE id = ?", retired);

        assertThatThrownBy(() -> userService.setActive(admin, retired, true))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("An Admin account can't be activated again; give it another role first");

        userService.changeRole(admin, retired, "WORKER");
        assertThat(userService.setActive(admin, retired, true).isActive()).isTrue();
        assertThat(userService.setActive(admin, retired, false).isActive()).isFalse();
    }

    @Test
    void anAccountCantBeMadeAnAdmin() {
        assertThatThrownBy(() -> userService.changeRole(admin, worker, "ADMIN"))
                .isInstanceOf(BusinessRuleException.class).hasMessage(MESSAGE);
        assertThat(textColumn("SELECT r.role_name FROM app_user u JOIN role r ON r.id = u.role_id WHERE u.id = ?", worker))
                .isEqualTo("WORKER");
    }

    @Test
    void theAdminOpensNoTickets() throws Exception {
        Long other = jdbc.queryForObject("SELECT id FROM ticket_category WHERE code = 'OTHER'", Long.class);
        assertThatThrownBy(() -> tickets.create(admin, NewTicket.other(other, "New chair", "My chair is broken")))
                .isInstanceOf(org.springframework.security.access.AccessDeniedException.class);

        mvc.perform(get("/tickets/new").with(as(admin))).andExpect(status().isForbidden());
        mvc.perform(get("/").with(as(admin))).andExpect(content().string(not(containsString("href=\"/tickets/new\""))));
        mvc.perform(get("/").with(as(worker))).andExpect(content().string(containsString("href=\"/tickets/new\"")));
    }
}
