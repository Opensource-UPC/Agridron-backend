package pe.com.agridron.iam.domain.model.aggregates;

import org.junit.jupiter.api.Test;
import pe.com.agridron.iam.domain.model.entities.Role;
import pe.com.agridron.iam.domain.model.valueobjects.Roles;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class UserTest {

    @Test
    void createsUserWithUsernameEmailPasswordAndRoles() {
        var operatorRole = new Role(2L, Roles.ROLE_OPERATOR);

        var user = new User("carlos.rojas", "carlos.rojas@agridron.pe", "hashed-password", List.of(operatorRole));

        assertThat(user.getUsername()).isEqualTo("carlos.rojas");
        assertThat(user.getEmail()).isEqualTo("carlos.rojas@agridron.pe");
        assertThat(user.getPassword()).isEqualTo("hashed-password");
        assertThat(user.getRoles()).containsExactly(operatorRole);
    }

    @Test
    void assignsFarmerRoleWhenRoleListIsEmpty() {
        var user = new User("juan.perez", "juan.perez@agridron.pe", "hashed-password", List.of());

        assertThat(user.getRoles()).containsExactly(new Role(Roles.ROLE_FARMER));
    }

    @Test
    void reconstitutesUserFromPersistedState() {
        var farmerRole = new Role(1L, Roles.ROLE_FARMER);

        var user = User.reconstitute(5L, "juan.perez", "juan.perez@agridron.pe", "hashed-password", Set.of(farmerRole));

        assertThat(user.getId()).isEqualTo(5L);
        assertThat(user.getEmail()).isEqualTo("juan.perez@agridron.pe");
        assertThat(user.getRoles()).containsExactly(farmerRole);
    }
}
