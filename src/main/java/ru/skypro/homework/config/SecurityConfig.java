package ru.skypro.homework.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Конфигурация безопасности приложения.
 * <p>
 * Проект — единое Spring Boot приложение с двумя "входами", у каждого свой
 * {@link SecurityFilterChain}:
 * <ul>
 *     <li><b>REST API</b> ({@code /login}, {@code /register}, {@code /ads/**}, {@code /users/**}, …) —
 *     авторизация по HTTP Basic Auth, без сессий, как того требует OpenAPI-спецификация
 *     (этот вход используют Swagger/Postman/автотесты по критериям);</li>
 *     <li><b>Веб-страницы на Thymeleaf</b> ({@code /app/**}) — обычная форма входа
 *     с сессией, ею пользуется встроенный серверный UI приложения.</li>
 * </ul>
 * Оба входа проверяют один и тот же {@link ru.skypro.homework.service.MyUserDetailsService}
 * и одну и ту же таблицу пользователей.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String[] PUBLIC_API_PATHS = {
            "/login", "/register",
            "/swagger-ui/**", "/swagger-ui.html", "/api-docs/**", "/v3/api-docs/**",
            "/images/**"
    };

    private static final String[] PUBLIC_WEB_PATHS = {
            "/app/login", "/app/register",
            "/css/**", "/js/**", "/webjars/**"
    };

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Filter chain для веб-страниц Thymeleaf ({@code /app/**}): форма логина, сессия.
     * Имеет более высокий приоритет ({@code @Order(1)}), чтобы пути {@code /app/**}
     * не попадали под правила REST-цепочки.
     */
    @Bean
    @Order(1)
    public SecurityFilterChain webFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/app/**", "/", "/css/**", "/js/**", "/webjars/**")
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PUBLIC_WEB_PATHS).permitAll()
                        .requestMatchers("/").permitAll()
                        .requestMatchers("/app/ads").permitAll()
                        .requestMatchers("/app/ads/new").authenticated()
                        .requestMatchers("/app/my-ads").authenticated()
                        .requestMatchers("/app/profile", "/app/profile/**").authenticated()
                        .requestMatchers("/app/ads/*").permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/app/login")
                        .loginProcessingUrl("/app/login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .defaultSuccessUrl("/app/ads", false)
                        .failureUrl("/app/login?error")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/app/logout")
                        .logoutSuccessUrl("/app/login?logout")
                        .permitAll()
                );

        return http.build();
    }

    /**
     * Filter chain для REST API ({@code /login}, {@code /register}, {@code /ads/**},
     * {@code /users/**}, {@code /images/**} и т.д.) — HTTP Basic Auth, без сессий,
     * полностью соответствует OpenAPI-спецификации проекта.
     */
    @Bean
    @Order(2)
    public SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PUBLIC_API_PATHS).permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/ads").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/ads/me").authenticated()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/ads/*").permitAll()
                        .anyRequest().authenticated()
                )
                .httpBasic(basic -> {});

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:3000", "http://localhost:3001"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PATCH", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
