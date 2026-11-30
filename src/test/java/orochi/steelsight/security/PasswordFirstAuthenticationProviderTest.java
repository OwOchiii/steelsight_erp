package orochi.steelsight.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PasswordFirstAuthenticationProviderTest {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private final PasswordFirstAuthenticationProvider provider = new PasswordFirstAuthenticationProvider(
            new InMemoryUserDetailsManager(
                    User.withUsername("ACTIVE").password(encoder.encode("right")).roles("WORKER").build(),
                    User.withUsername("GONE").password(encoder.encode("right")).roles("WORKER").disabled(true).build()),
            encoder);

    @Test
    void anActiveAccountWithTheRightPasswordSignsIn() {
        assertThat(provider.authenticate(UsernamePasswordAuthenticationToken.unauthenticated("ACTIVE", "right"))
                .isAuthenticated()).isTrue();
    }

    @Test
    void aDeactivatedAccountIsNamedOnlyAfterTheRightPassword() {
        assertThatThrownBy(() -> provider.authenticate(UsernamePasswordAuthenticationToken.unauthenticated("GONE", "right")))
                .isInstanceOf(DisabledException.class);
        assertThatThrownBy(() -> provider.authenticate(UsernamePasswordAuthenticationToken.unauthenticated("GONE", "wrong")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void anUnknownCodeLooksLikeAWrongPassword() {
        assertThatThrownBy(() -> provider.authenticate(UsernamePasswordAuthenticationToken.unauthenticated("NOBODY", "right")))
                .isInstanceOf(BadCredentialsException.class);
    }
}
