package org.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

/**
 * Security configuration class to configure AWS Cognito as an OAuth 2.0 provider with Spring Security.
 * This configuration handles authentication, authorization, session management, and logout.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Autowired
    private CognitoLogoutHandler cognitoLogoutHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // CSRF Configuration
                .csrf(csrf -> csrf.disable()) // Disable CSRF for simplicity, enable in production

                // Session Management
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                        .maximumSessions(1) // Allow only one session per user
                        .maxSessionsPreventsLogin(false) // Kick out previous session
                )

                // Authorization Rules
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers("/", "/login", "/error", "/webjars/**", "/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers("/dashboard", "/profile", "/protected/**").authenticated()
                        .anyRequest().authenticated()
                )

                // OAuth2 Login Configuration
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/")
                        .defaultSuccessUrl("/dashboard", true)
                        .failureUrl("/?error=true")
                        .userInfoEndpoint(userInfo -> userInfo
                                .oidcUserService(this.oidcUserService())
                        )
                )

                // Logout Configuration
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessHandler(cognitoLogoutHandler)
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID", "SESSION")
                        .clearAuthentication(true)
                );

        return http.build();
    }

    /**
     * Custom OIDC User Service to handle user information from Cognito
     */
    @Bean
    public OidcUserService oidcUserService() {
        return new OidcUserService();
    }

    /**
     * Custom success handler for OAuth2 login
     */
    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return (request, response, authentication) -> {
            // Store user information in session
            request.getSession().setAttribute("user", authentication.getPrincipal());
            response.sendRedirect("/dashboard");
        };
    }
}
