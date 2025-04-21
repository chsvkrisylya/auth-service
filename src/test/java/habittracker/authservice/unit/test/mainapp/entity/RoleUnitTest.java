package habittracker.authservice.unit.test.mainapp.entity;

import habittracker.authservice.mainapp.entity.Role;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RoleUnitTest {

    @Test
    void roleConstructorAndGetterTest() {

        Role role = new Role(1L, "ROLE_USER");

        assertThat(role.getId()).isEqualTo(1L);
        assertThat(role.getName()).isEqualTo("ROLE_USER");
    }

    @Test
    void getAuthorityTest() {

        Role role = new Role(1L, "ROLE_ADMIN");

        assertThat(role.getAuthority()).isEqualTo("ROLE_ADMIN");
    }

    @Test
    void noArgsConstructorTest() {

        Role role = new Role();
        assertThat(role.getId()).isNull();
        assertThat(role.getName()).isNull();
    }

    @Test
    void allArgsConstructorTest() {

        Role role = new Role(2L, "ROLE_GUEST");
        assertThat(role.getId()).isNotNull();
        assertThat(role.getName()).isNotNull();
        assertThat(role.getId()).isEqualTo(2L);
        assertThat(role.getName()).isEqualTo("ROLE_GUEST");
    }
}
