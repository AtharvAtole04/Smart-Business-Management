package com.erp.config;

import com.erp.dao.jdbc.AccountDAO;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import jakarta.servlet.DispatcherType;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataAccessException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    SecurityFilterChain security(HttpSecurity http, AccountDAO accounts, PasswordEncoder encoder) throws Exception {
        var provider = new DaoAuthenticationProvider(accounts);
        provider.setPasswordEncoder(encoder);
        http.authenticationProvider(provider)
            .authorizeHttpRequests(routes -> routes
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                .requestMatchers(GET, "/login").permitAll()
                .requestMatchers(GET, "/users", "/users/add", "/users/edit", "/users/reset", "/users/history").hasRole("OWNER")
                .requestMatchers(POST, "/users/save", "/users/status", "/users/reset").hasRole("OWNER")
                .requestMatchers(GET, "/", "/index.jsp", "/products", "/categories",
                        "/products/view", "/products/search", "/products/category", "/products/low-stock")
                    .hasAnyRole("OWNER", "ACCOUNTANT", "EMPLOYEE")
                .requestMatchers(GET, "/products/add", "/products/edit", "/categories/add", "/categories/edit")
                    .hasRole("OWNER")
                .requestMatchers(POST, "/products/save", "/products/deactivate", "/products/restore",
                        "/categories/save", "/categories/deactivate", "/categories/restore")
                    .hasRole("OWNER")
                .anyRequest().denyAll())
            .requestCache(cache -> cache.disable())
            .sessionManagement(session -> session.sessionFixation(fixation -> fixation.changeSessionId()))
            .formLogin(form -> form.loginPage("/login").usernameParameter("email")
                .successHandler((req, res, auth) -> {
                    audit(accounts, "LOGIN", auth.getName(), req.getRemoteAddr());
                    res.sendRedirect(req.getContextPath() + "/products");
                })
                .failureHandler((req, res, failure) -> {
                    audit(accounts, "LOGIN_FAILED", req.getParameter("email"), req.getRemoteAddr());
                    res.sendRedirect(req.getContextPath() + "/login?error");
                }))
            .logout(logout -> logout.logoutUrl("/logout")
                .logoutSuccessHandler((req, res, auth) -> {
                    if (auth != null) audit(accounts, "LOGOUT", auth.getName(), req.getRemoteAddr());
                    res.sendRedirect(req.getContextPath() + "/login?logout");
                }))
            .exceptionHandling(errors -> errors.accessDeniedPage("/WEB-INF/views/auth/denied.jsp"));

        // Revoke sessions on the next request after an account is disabled or its role changes.
        http.addFilterBefore((request, response, chain) -> {
            var req = (jakarta.servlet.http.HttpServletRequest) request;
            var res = (jakarta.servlet.http.HttpServletResponse) response;
            if (req.getUserPrincipal() instanceof UsernamePasswordAuthenticationToken auth) {
                if (!(auth.getPrincipal() instanceof AccountDAO.Account account) || !accounts.stillActive(account)) {
                    new SecurityContextLogoutHandler().logout(req, res, auth);
                    res.sendRedirect(req.getContextPath() + "/login");
                    return;
                }
            }
            chain.doFilter(request, response);
        }, AuthorizationFilter.class);
        return http.build();
    }

    private void audit(AccountDAO accounts, String action, String email, String address) {
        try {
            accounts.record(action, email, address);
            if ("LOGIN".equals(action)) accounts.markLogin(email);
        } catch (DataAccessException ex) {
            LoggerFactory.getLogger(SecurityConfig.class).warn("Could not record {}", action, ex);
        }
    }
}
