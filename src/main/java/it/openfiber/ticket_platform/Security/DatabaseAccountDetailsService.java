package it.openfiber.ticket_platform.Security;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import it.openfiber.ticket_platform.model.Account;
import it.openfiber.ticket_platform.repository.AccountRepository;

@Service
public class DatabaseAccountDetailsService implements UserDetailsService {

    @Autowired
    private AccountRepository accountRepository;

    @Override
    public UserDetails loadUserByUsername(String mail) throws UsernameNotFoundException {
        Optional<Account> accountOpt = accountRepository.findByMail(mail);
        if (accountOpt.isPresent()) {
            return new DatabaseAccountDetails(accountOpt.get());
        } else {
            throw new UsernameNotFoundException("Account non trovato con mail: " + mail);
        }
    }
}
