package es.urjc.tfg.optitour.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import es.urjc.tfg.optitour.security.jwt.JwtRequestFilter;

@Configuration
@EnableWebSecurity // This annotation activates Spring Security
public class SecurityConfiguration {

    private final RepositoryUserDetailsService userDetailsService;

    private final JwtRequestFilter jwtRequestFilter;

    public SecurityConfiguration(RepositoryUserDetailsService userDetailsService, JwtRequestFilter jwtRequestFilter) {
        this.userDetailsService = userDetailsService;
        this.jwtRequestFilter = jwtRequestFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean // This bean configures encoder and the userDetailsService, that helps spring
          // security to find database users
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean // This method configures URL that user can access
    public SecurityFilterChain fileterChain(HttpSecurity http) throws Exception {
        http.authenticationProvider(authenticationProvider());

        http.cors(org.springframework.security.config.Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider())
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.POST, "/api/v1/user/").anonymous()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login").anonymous()

                        // PRIVATE ENDPOINTS
                        // User endpoints
                        .requestMatchers(HttpMethod.GET, "/api/v1/user/").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/user/date").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/user/banned").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/user/admin").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/user/password").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/user/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/user/*").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/user/*/ban").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/user/").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/user/**").authenticated()
                        // Point of interest endpoints
                        .requestMatchers(HttpMethod.GET, "/api/v1/point-of-interest/").hasAnyRole("ADMIN", "USER")
                        .requestMatchers(HttpMethod.GET, "/api/v1/point-of-interest/date").hasAnyRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/point-of-interest/").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/point-of-interest/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/point-of-interest/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/point-of-interest/**").hasRole("ADMIN")
                        // Tour endpoints
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/tour/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/tour/**").hasRole("ADMIN")
                        // Tour creation will be admin-only by the moment.
                        // It will allow users to create tours when prvate tours are implemented in
                        // Phase 4
                        .requestMatchers(HttpMethod.POST, "/api/v1/tour/").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/tour/*/image").hasRole("ADMIN")

                        // PUBLIC ENDPOINTS
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/logout").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/refresh").permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/user/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/**").permitAll());

        http.addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);
        http.httpBasic(httpBasic -> httpBasic.disable());
        http.sessionManagement(management -> management.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        return http.build();
    }
}
