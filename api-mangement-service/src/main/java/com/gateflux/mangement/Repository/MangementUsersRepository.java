package com.gateflux.mangement.Repository;

import com.gateflux.mangement.entity.Mangement_users;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MangementUsersRepository extends JpaRepository<Mangement_users,Long> {

    Optional<Mangement_users> findByUsername(String username);

    Optional<Mangement_users> findByOrganizationId(Long organizationId);

    boolean existsByUsername(@NotBlank @Size(max = 100) String username);
}
