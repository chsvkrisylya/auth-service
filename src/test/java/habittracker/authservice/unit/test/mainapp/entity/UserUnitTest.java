package habittracker.authservice.unit.test.mainapp.entity;

import habittracker.authservice.mainapp.entity.Role;
import habittracker.authservice.mainapp.entity.User;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class UserUnitTest {

    @Test
    void userConstructorAndGettersTest() {

        User user = new User();
        user.setId(1L);
        user.setUsername("testUser");
        user.setPassword("password");
        user.setRoles(Set.of(new Role(1L, "ROLE_USER")));

        assertThat(user.getId()).isEqualTo(1L);
        assertThat(user.getUsername()).isEqualTo("testUser");
        assertThat(user.getPassword()).isEqualTo("password");

        assertThat(user.getRoles())
                .hasSize(1)
                .hasSameElementsAs(Set.of(new Role(1L, "ROLE_USER")));
    }

    @Test
    void getAuthoritiesTest() {

        User user = new User();
        user.setRoles(Set.of(
                new Role(1L, "ROLE_USER"),
                new Role(2L, "ROLE_ADMIN")
        ));

        assertThat(user.getAuthorities())
                .hasSize(2)
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_USER"))
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
    }

    @Test
    void isAccountNonExpiredTest() {

        User user = new User();
        assertThat(user.isAccountNonExpired()).isTrue();
    }

    @Test
    void isAccountNonLockedTest() {

        User user = new User();
        assertThat(user.isAccountNonLocked()).isTrue();
    }

    @Test
    void isCredentialsNonExpiredTest() {

        User user = new User();
        assertThat(user.isCredentialsNonExpired()).isTrue();
    }

    @Test
    void isEnabledTest() {

        User user = new User();
        assertThat(user.isEnabled()).isTrue();
    }
}
