package com.yoedu.backend.config;

import com.yoedu.backend.common.error.RestAccessDeniedHandler;
import com.yoedu.backend.common.error.RestAuthenticationEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            RestAuthenticationEntryPoint authenticationEntryPoint,
            RestAccessDeniedHandler accessDeniedHandler
    ) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )
                .authorizeHttpRequests(authorize ->
                        authorize
                                .requestMatchers(
                                        "/api/health",
                                        "/api/auth/login"
                                ).permitAll()
                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/users"
                                ).hasRole("ADMIN")
                                .requestMatchers(
                                        "/api/attendance",
                                        "/api/attendance/**"
                                ).hasAnyRole("ADMIN", "ACADEMIC_STAFF")
                                .requestMatchers(
                                        "/api/tuition-payments",
                                        "/api/tuition-payments/**",
                                        "/api/reports",
                                        "/api/reports/**"
                                ).hasAnyRole("ADMIN", "CASHIER")
                                .requestMatchers(
                                        "/api/parents",
                                        "/api/parents/**",
                                        "/api/teachers",
                                        "/api/teachers/**",
                                        "/api/students",
                                        "/api/students/**",
                                        "/api/courses",
                                        "/api/courses/**",
                                        "/api/rooms",
                                        "/api/rooms/**",
                                        "/api/schedule-slots",
                                        "/api/schedule-slots/**",
                                        "/api/course-classes",
                                        "/api/course-classes/**",
                                        "/api/enrollments",
                                        "/api/enrollments/**"
                                ).hasAnyRole(
                                        "ADMIN",
                                        "ACADEMIC_STAFF"
                                )
                                .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 ->
                        oauth2
                                .jwt(jwt ->
                                        jwt.jwtAuthenticationConverter(
                                                jwtAuthenticationConverter()
                                        )
                                )
                                .authenticationEntryPoint(
                                        authenticationEntryPoint
                                )
                                .accessDeniedHandler(accessDeniedHandler)
                )
                .exceptionHandling(exceptions ->
                        exceptions
                                .authenticationEntryPoint(
                                        authenticationEntryPoint
                                )
                                .accessDeniedHandler(accessDeniedHandler)
                );

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("role");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter authenticationConverter =
                new JwtAuthenticationConverter();

        authenticationConverter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return authenticationConverter;
    }
}
