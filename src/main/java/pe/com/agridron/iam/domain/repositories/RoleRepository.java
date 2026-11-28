package pe.com.agridron.iam.domain.repositories;

import pe.com.agridron.iam.domain.model.entities.Role;
import pe.com.agridron.iam.domain.model.valueobjects.Roles;

import java.util.List;
import java.util.Optional;

/**
 * IAM role repository port.
 */
public interface RoleRepository {
    Optional<Role> findByName(Roles name);

    List<Role> findAll();

    Role save(Role role);

    boolean existsByName(Roles name);
}

