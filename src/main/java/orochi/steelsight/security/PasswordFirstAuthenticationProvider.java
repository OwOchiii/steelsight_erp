package orochi.steelsight.security;

import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Checks the password before saying an account is deactivated.
 *
 * Spring normally refuses a disabled account before looking at the password. The login page tells a
 * deactivated person why they can't sign in, so with Spring's order anyone could type employee codes,
 * which are easy to guess, and learn which accounts exist and which were deactivated. Here the
 * deactivated answer comes only after the right password; a wrong one gets the same answer as an
 * unknown code.
 */
class PasswordFirstAuthenticationProvider extends DaoAuthenticationProvider {

    PasswordFirstAuthenticationProvider(UserDetailsService users, PasswordEncoder passwordEncoder) {
        super(users);
        setPasswordEncoder(passwordEncoder);
        setPreAuthenticationChecks(user -> {
            if (!user.isAccountNonLocked()) {
                throw new LockedException("User account is locked");
            }
            if (!user.isAccountNonExpired()) {
                throw new AccountExpiredException("User account has expired");
            }
        });
        setPostAuthenticationChecks(user -> {
            if (!user.isEnabled()) {
                throw new DisabledException("User is disabled");
            }
            if (!user.isCredentialsNonExpired()) {
                throw new CredentialsExpiredException("User credentials have expired");
            }
        });
    }
}
