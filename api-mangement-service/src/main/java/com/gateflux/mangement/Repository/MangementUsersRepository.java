package com.gateflux.mangement.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MangementUsersRepository extends JpaRepository<MangementUsersRepository,Long> {

    Optional<MangementUsersRepository> findByUsername(String username);
}
