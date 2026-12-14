
package cl.mpazpro.admin.security;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(AbstractHttpConfigurer::disable)

            .httpBasic(AbstractHttpConfigurer::disable)

            .formLogin(AbstractHttpConfigurer::disable)

            .sessionManagement(sesion ->
                    sesion.sessionCreationPolicy(
                            SessionCreationPolicy.STATELESS
                    )
            )

            .exceptionHandling(excepciones -> excepciones
                    .authenticationEntryPoint(
                            (request, response, error) ->
                                    response.setStatus(
                                            HttpServletResponse.SC_UNAUTHORIZED
                                    )
                    )
            )

            .authorizeHttpRequests(reglas -> reglas

                    
                    .requestMatchers(
                            "/api/v1/auth/demo-login",
                            "/api/v1/auth/registro",
                            "/api/v1/auth/recuperacion",
                            "/api/v1/auth/recuperacion/pregunta"
                    ).permitAll()

                    
                    .requestMatchers(
                            "/actuator/health",
                            "/api/v1/health",
                            "/error"
                    ).permitAll()

                    
                    .requestMatchers(
                            "/api/v1/auth/me",
                            "/api/v1/auth/perfil"
                    ).authenticated()

                    
                    .requestMatchers(
                            "/api/v1/admin/**",
                            "/api/v1/usuarios/**"
                    ).hasRole("ADMIN")

                    .requestMatchers(
                            "/api/v1/utp/**"
                    ).hasRole("UTP")

                   
                    .requestMatchers(
                            "/api/v1/docente/**"
                    ).hasRole("DOCENTE")

                    
                    .requestMatchers(
                            "/api/v1/estudiante/**"
                    ).hasRole("ESTUDIANTE")

                    
                    .anyRequest().denyAll()
            )

            .addFilterBefore(
                    jwtAuthenticationFilter,
                    UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
