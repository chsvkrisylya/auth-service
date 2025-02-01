package habittracker.authservice.unit.test.mainapp.entity;

import habittracker.authservice.mainapp.entity.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class RoleUnitTest {

    @Test
    void roleConstructorAndGetterTest() {

        Role role = new Role(1L, "ROLE_USER");

        assertEquals(1L, role.getId());
        assertEquals("ROLE_USER", role.getName());
    }

    @Test
    void getAuthorityTest() {

        Role role = new Role(1L, "ROLE_ADMIN");

        assertEquals("ROLE_ADMIN", role.getAuthority());
    }

    @Test
    void noArgsConstructorTest() {

        Role role = new Role();
        assertNull(role.getId());
        assertNull(role.getName());
    }

    @Test
    void allArgsConstructorTest() {

        Role role = new Role(2L, "ROLE_GUEST");
        assertNotNull(role.getId());
        assertNotNull(role.getName());
        assertEquals(2L, role.getId());
        assertEquals("ROLE_GUEST", role.getName());
    }
}
