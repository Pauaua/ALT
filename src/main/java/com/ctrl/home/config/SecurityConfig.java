package com.ctrl.home.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final UserDetailsService userDetailsService;

    public SecurityConfig(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authz -> authz
                // Rutas públicas
                .requestMatchers("/", "/login", "/registro", "/css/**", "/js/**",
                        "/fotos/**", "/h2-console/**").permitAll()

                // Solo ADMIN: gestión completa de usuarios
                .requestMatchers("/usuarios/nuevo", "/usuarios/crear",
                        "/usuarios/editar/**", "/usuarios/actualizar/**",
                        "/usuarios/eliminar/**").hasRole("ADMIN")
                .requestMatchers("/usuarios", "/usuarios/**").hasRole("ADMIN")

                // Solo ADMIN: crear, eliminar cargos
                .requestMatchers("/cargos/nuevo", "/cargos/crear",
                        "/cargos/eliminar/**").hasRole("ADMIN")
                // ADMIN y MEMBER: ver y editar cargos
                .requestMatchers("/cargos/**").authenticated()

                // Solo ADMIN: crear, eliminar proyectos
                .requestMatchers("/proyectos/nuevo", "/proyectos/crear",
                        "/proyectos/eliminar/**").hasRole("ADMIN")
                // ADMIN y MEMBER: ver y editar proyectos
                .requestMatchers("/proyectos/**").authenticated()

                // Solo ADMIN: eliminar tareas
                .requestMatchers("/tareas/eliminar/**").hasRole("ADMIN")
                // ADMIN y MEMBER: ver y editar tareas
                .requestMatchers("/tareas/**").authenticated()

                // Perfil propio: cualquier autenticado
                .requestMatchers("/perfil/**").authenticated()

                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/login?logout=true")
                .permitAll()
            )
            .exceptionHandling(exception -> exception
                .accessDeniedPage("/acceso-denegado")
            );

        http.headers(headers -> headers.frameOptions(frame -> frame.disable()));
        return http.build();
    }
}
