package com.happykanbangroup.happykanban.userdata.dataaccess.api.repo;

import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Represents a repository for the management of {@link Account} entities in a database.
 */
public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findAccountByEmail(String email);

    Optional<Account> findAccountById(Long id);
}
