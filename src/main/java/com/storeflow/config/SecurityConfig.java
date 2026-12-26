package com.storeflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
public class SecurityConfig {

    // Nơi lưu và lấy thông tin đăng nhập từ session
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SecurityContextRepository contextRepository)
            throws Exception {

        http
                // Cấu hình nơi lưu phiên đăng nhập
                .securityContext(context -> context
                        .securityContextRepository(contextRepository)
                )

                // Cấu hình quyền truy cập
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/login.html",
                                "/css/**",
                                "/js/**"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/auth/csrf"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/login"
                        ).permitAll()

                        .requestMatchers("/api/system/**")
                        .hasRole("OWNER")

                        .anyRequest().authenticated()
                )

                // Chưa đăng nhập thì trả HTTP 401
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(
                                (request, response, error) ->
                                        response.setStatus(401)
                        )
                )

                // Cấu hình đăng xuất
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessHandler(
                                (request, response, authentication) ->
                                        response.setStatus(204)
                        )
                );

        return http.build();
    }
}