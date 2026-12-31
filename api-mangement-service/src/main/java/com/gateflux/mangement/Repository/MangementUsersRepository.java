package com.gateflux.mangement.Repository;

import com.gateflux.mangement.entity.Mangement_users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MangementUsersRepository extends JpaRepository<Mangement_users,Long> {

    Optional<Mangement_users> findByUsername(String username);
}
