package com.example.biometricaccess.security;

import com.example.biometricaccess.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final UsuarioRepository usuarioRepository;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationSuccessHandler successHandler() {
        return (request, response, authentication) -> {
            String username = authentication.getName();
            boolean debeCambiarPassword = usuarioRepository.findByUsername(username)
                    .map(usuario -> Boolean.TRUE.equals(usuario.getDebeCambiarPassword()))
                    .orElse(false);

            if (debeCambiarPassword) {
                response.sendRedirect("/primer-acceso");
                return;
            }
            response.sendRedirect("/dashboard");
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .userDetailsService(userDetailsService)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/index", "/login", "/recuperar-password", "/quienes", "/servicios", "/contacto", "/css/**", "/js/**", "/img/**", "/error", "/403", "/404", "/500").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMINISTRADOR")
                        .requestMatchers("/coordinador/**").hasAnyRole("COORDINADOR", "ADMINISTRADOR")
                        .requestMatchers("/guardia/**").hasAnyRole("GUARDA_SEGURIDAD", "COORDINADOR", "ADMINISTRADOR")
                        .requestMatchers("/usuarios", "/usuarios/**").hasAnyRole("COORDINADOR", "ADMINISTRADOR")
                        .requestMatchers("/reportes", "/reportes/**").hasAnyRole("COORDINADOR", "ADMINISTRADOR")
                        .requestMatchers("/correos", "/correos/**").hasAnyRole("COORDINADOR", "ADMINISTRADOR")
                        .requestMatchers("/personal", "/personal/**", "/equipos", "/equipos/**", "/vehiculos", "/vehiculos/**", "/ingresos", "/ingresos/**")
                        .hasAnyRole("GUARDA_SEGURIDAD", "COORDINADOR", "ADMINISTRADOR")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .successHandler(successHandler())
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/403")
                );

        return http.build();
    }
}

