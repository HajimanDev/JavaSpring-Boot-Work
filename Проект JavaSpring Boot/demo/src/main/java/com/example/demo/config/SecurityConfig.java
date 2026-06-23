package com.example.demo.config;

import com.example.demo.service.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserService userService;

    public SecurityConfig(UserService userService) {
        this.userService = userService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/register", "/access-denied").permitAll()
                        .requestMatchers("/auth.css", "/**/*.css", "/**/*.js").permitAll()

                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/manager/**").hasAnyRole("MANAGER", "ADMIN")
                        .requestMatchers("/tracks/add", "/tracks/edit/**", "/tracks/update", "/tracks/delete/**").hasAnyRole("MANAGER", "ADMIN")
                        .requestMatchers("/genres/add", "/genres/edit/**", "/genres/update", "/genres/delete/**").hasAnyRole("MANAGER", "ADMIN")
                        .requestMatchers("/artists/add", "/artists/edit/**", "/artists/update", "/artists/delete/**").hasAnyRole("MANAGER", "ADMIN")
                        .requestMatchers("/lyrics/add", "/lyrics/edit/**", "/lyrics/update", "/lyrics/delete/**").hasAnyRole("MANAGER", "ADMIN")
                        .requestMatchers("/playlists/add", "/playlists/edit/**", "/playlists/update", "/playlists/delete/**").hasAnyRole("MANAGER", "ADMIN")
                        .requestMatchers("/popular-tracks/add", "/popular-tracks/edit/**", "/popular-tracks/update", "/popular-tracks/delete/**").hasAnyRole("MANAGER", "ADMIN")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/access-denied")
                );

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}