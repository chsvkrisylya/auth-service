package habittracker.authservice.unit.test.mainapp.entity;

import habittracker.authservice.mainapp.entity.Role;
import habittracker.authservice.mainapp.entity.User;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserUnitTest {

    @Test
    void userConstructorAndGettersTest() {

        User user = new User();
        user.setId(1L);
        user.setUsername("testUser");
        user.setPassword("password");
        user.setRoles(Set.of(new Role(1L, "ROLE_USER")));

        assertEquals(1L, user.getId());
        assertEquals("testUser", user.getUsername());
        assertEquals("password", user.getPassword());
        assertEquals(1, user.getRoles().size());
        assertTrue(user.getRoles().stream().anyMatch(role -> role.getName().equals("ROLE_USER")));
    }

    @Test
    void getAuthoritiesTest() {

        User user = new User();
        user.setRoles(Set.of(
                new Role(1L, "ROLE_USER"),
                new Role(2L, "ROLE_ADMIN")
        ));

        assertEquals(2, user.getAuthorities().size());
        assertTrue(user.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_USER")));
        assertTrue(user.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void isAccountNonExpiredTest() {

        User user = new User();
        assertTrue(user.isAccountNonExpired());
    }

    @Test
    void isAccountNonLockedTest() {

        User user = new User();
        assertTrue(user.isAccountNonLocked());
    }

    @Test
    void isCredentialsNonExpiredTest() {

        User user = new User();
        assertTrue(user.isCredentialsNonExpired());
    }

    @Test
    void isEnabledTest() {

        User user = new User();
        assertTrue(user.isEnabled());
    }
}
