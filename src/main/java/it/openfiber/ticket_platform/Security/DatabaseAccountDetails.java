package it.openfiber.ticket_platform.Security;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import it.openfiber.ticket_platform.model.Account;
import it.openfiber.ticket_platform.model.Role;

public class DatabaseAccountDetails implements UserDetails {

    private final String username;
    private final String password;
    private final Set<GrantedAuthority> authorities;

    public DatabaseAccountDetails(Account account) {
        this.username = account.getMail();
        this.password = account.getPassword();
        this.authorities = new HashSet<>();
        for (Role role : account.getRoles()) {
            this.authorities.add(new SimpleGrantedAuthority(role.getName().toUpperCase()));
        }
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

}