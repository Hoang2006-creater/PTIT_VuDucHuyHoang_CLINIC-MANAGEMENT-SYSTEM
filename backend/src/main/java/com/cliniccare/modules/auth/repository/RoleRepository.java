package com.cliniccare.modules.auth.repository;

import com.cliniccare.modules.auth.entity.Role;
import com.cliniccare.modules.auth.enums.RoleName;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);
}
