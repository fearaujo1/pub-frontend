package com.grupo_5.pub.Infra.Security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final SecurityFilter securityFilter;
    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(SecurityFilter securityFilter, CustomUserDetailsService userDetailsService) {
        this.securityFilter = securityFilter;
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> {})
            .csrf(AbstractHttpConfigurer::disable)

            // 🔥 LIBERA H2 (iframe)
            .headers(headers -> headers.frameOptions(frame -> frame.disable()))

            .authorizeHttpRequests(auth -> auth
                // 🔥 H2
                .requestMatchers("/h2-console/**").permitAll()

                // 🔥 AUTH
                .requestMatchers("/auth/login").permitAll()
                .requestMatchers("/auth/cadastro").permitAll()

                // 🔒 PROTEGIDO
                .requestMatchers("/ingredientes/**").authenticated()
                .requestMatchers("/clientes/**").authenticated()
                .requestMatchers("/comandas/**").authenticated()
                .requestMatchers("/eventos/**").authenticated()
                .requestMatchers("/bebidas/**").authenticated()
                .requestMatchers("/mesas/**").authenticated()
                .requestMatchers("/api/promocoes/**").authenticated()

                .anyRequest().authenticated()
            )

            // 🔥 AQUI ESTÁ A CORREÇÃO PRINCIPAL
            .authenticationProvider(authenticationProvider())

            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // 🔥 PROVIDER QUE USA SEU USERDETAILSSERVICE + BCRYPT
    @SuppressWarnings("deprecation")
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}