package it.openfiber.ticket_platform.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import it.openfiber.ticket_platform.model.Account;

public interface AccountRepository extends JpaRepository<Account, Integer>{

    @Query(value="select account.* from account join account_roles on account.id = account_roles.account_id join roles on account_roles.roles_id = roles.id where roles.name = 'OPERATOR' and account.availability = 1", nativeQuery=true)
    List<Account> findAllOperatorsActive();

    @Query(value="select account.* from account join account_roles on account.id = account_roles.account_id join roles on account_roles.roles_id = roles.id where roles.name = 'OPERATOR'", nativeQuery=true)
    List<Account> findAllOperators();

    Optional<Account> findByMail(String mail);
}
