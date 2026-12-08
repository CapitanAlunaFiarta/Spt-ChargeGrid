package ro.unitbv.chargegrid.identity.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.unitbv.chargegrid.identity.entity.Role;
import ro.unitbv.chargegrid.identity.entity.RoleName;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Integer> {
    Optional<Role> findByName(RoleName name);
}
