package jjm_elearning.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    // ==========================================
    // CIFRADO DE CONTRASEÑAS
    // ==========================================

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    // ==========================================
    // CONFIGURACION GENERAL DE SEGURIDAD
    // ==========================================

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http

            // ==================================
            // PERMISOS DE ACCESO
            // ==================================

            .authorizeHttpRequests(auth -> auth

                // ==============================
                // RUTAS PUBLICAS
                // ==============================

                .requestMatchers(
                    "/",
                    "/index",
                    "/index.html",
                    "/css/**",
                    "/js/**",
                    "/img/**",
                    "/favicon.ico",
                    "/api/cursos",
                    "/api/cursos/**",
                    "/login",
                    "/registro",
                    "/error"
                ).permitAll()

                // ==============================
                // PERMISOS DEL ADMINISTRADOR
                // ==============================

                // Administracion de usuarios,
                // instructores, asignaciones y
                // supervision academica.

                .requestMatchers(
                    "/admin/**"
                ).hasRole("ADMIN")

                // ==============================
                // GESTION DE CONTENIDO EDUCATIVO
                // ==============================

                // Solo los instructores pueden
                // gestionar el contenido de sus
                // cursos asignados.

                .requestMatchers(
                    "/instructor/contenido/**"
                ).hasRole("INSTRUCTOR")

                // ==============================
                // PANEL DEL INSTRUCTOR
                // ==============================

                .requestMatchers(
                    "/instructor/**"
                ).hasRole("INSTRUCTOR")

                // ==============================
                // MATERIAL EDUCATIVO PRIVADO
                // ==============================

                // Videos y documentos PDF
                // correspondientes a cursos
                // adquiridos por el estudiante.

                .requestMatchers(
                    "/estudiante/material/**"
                ).hasRole("ESTUDIANTE")

                // ==============================
                // PERMISOS DEL ESTUDIANTE
                // ==============================

                .requestMatchers(
                    "/estudiante/**",
                    "/mi-aprendizaje"
                ).hasRole("ESTUDIANTE")

                // ==============================
                // COMPRA DE CURSOS
                // ==============================

                .requestMatchers(
                    "/compras/**"
                ).hasRole("ESTUDIANTE")

                // ==============================
                // REDIRECCION SEGUN EL ROL
                // ==============================

                .requestMatchers(
                    "/panel"
                ).authenticated()

                // ==============================
                // BLOQUEAR RUTAS NO AUTORIZADAS
                // ==============================

                .anyRequest().denyAll()
            )

            // ==================================
            // CONFIGURACION DE INICIO DE SESION
            // ==================================

            .formLogin(form -> form

                .loginPage("/login")

                .loginProcessingUrl("/login")

                .usernameParameter("correo")

                .passwordParameter("password")

                .defaultSuccessUrl("/panel", true)

                .failureUrl("/login?error")

                .permitAll()
            )

            // ==================================
            // CONFIGURACION DE CIERRE DE SESION
            // ==================================

            .logout(logout -> logout

                .logoutUrl("/logout")

                .logoutSuccessUrl("/login?logout")

                .invalidateHttpSession(true)

                .clearAuthentication(true)

                .deleteCookies("JSESSIONID")

                .permitAll()
            )

            // ==================================
            // DESHABILITAR AUTENTICACION HTTP BASIC
            // ==================================

            .httpBasic(
                AbstractHttpConfigurer::disable
            );

        // La proteccion CSRF permanece habilitada
        // mediante la configuracion predeterminada
        // de Spring Security.

        return http.build();
    }
}