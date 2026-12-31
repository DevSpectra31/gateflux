package com.gateflux.mangement.Repository;

import com.gateflux.mangement.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role,Long> {

    Optional<Role> findByName(String tenantAdmin);
}
