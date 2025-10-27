package it.openfiber.ticket_platform.Security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfiguration {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/img/**", "/webjars/**").permitAll()
                .requestMatchers("/api/**").permitAll()
                .requestMatchers("/", "/ticket").authenticated()
                .requestMatchers(HttpMethod.GET, "/ticket/create/**").hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.POST, "/ticket/create/**").hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.POST, "/ticket/delete/**").hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.GET, "/ticket/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/ticket/addNote/**").hasAnyAuthority("ADMIN", "OPERATOR")
                .requestMatchers(HttpMethod.POST, "/ticket/updateState/**").hasAnyAuthority("ADMIN", "OPERATOR")
                .requestMatchers(HttpMethod.POST, "/account/updateAvailability/**").hasAuthority("OPERATOR")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .defaultSuccessUrl("/ticket", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll());

        return http.build();
    }

    @Bean
    DatabaseAccountDetailsService userDetailsService() {
        return new DatabaseAccountDetailsService();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        // accetta {noop}password (come nel tuo DB) e anche bcrypt {bcrypt}...
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider auth = new DaoAuthenticationProvider();
        auth.setUserDetailsService(userDetailsService());
        auth.setPasswordEncoder(passwordEncoder());
        return auth;
    }
}
