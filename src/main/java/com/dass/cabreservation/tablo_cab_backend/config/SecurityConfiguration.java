package com.dass.cabreservation.tablo_cab_backend.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@EnableMethodSecurity
public class SecurityConfiguration {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .authorizeHttpRequests(auth -> auth
                // --- PUBLIC ENDPOINTS (Passengers booking rides) ---
                .requestMatchers("/actuator/health", "/api/auth/**", "/api/public/**", "/api/drivers/**", "/api/public/companies/**", "/api/admin/destinations/**", "/ws/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/services/company/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/rides").permitAll() // Customers must be able to book rides
                .requestMatchers(HttpMethod.GET, "/api/rides/*").permitAll()  // Customers must be able to track their ride status
                .requestMatchers(HttpMethod.GET, "/api/rides/company/all").permitAll()
                .requestMatchers(HttpMethod.PATCH, "/api/rides/*/driver").permitAll()
                .requestMatchers(HttpMethod.PATCH, "/api/rides/*/status").permitAll()

                // --- COMPANY ADMIN & DRIVER ENDPOINTS ---
                .requestMatchers("/api/rides/company/**").hasAnyRole("COMPANY_ADMIN", "DRIVER", "SUPER_ADMIN")
                
                // --- SUPER ADMIN ONLY ---
                .requestMatchers("/api/admin/**").hasRole("SUPER_ADMIN")

                .requestMatchers("/api/users/me").authenticated()

                // --- DEFAULT DENY ---
                .anyRequest().authenticated()
            )
            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authenticationProvider(authenticationProvider)
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.setAllowedOrigins(Arrays.asList(
            "http://localhost:5173", // Local Customer Frontend
            "http://localhost:5174",  // Local Admin/Dispatcher Frontend
            "https://tablo-cabs-admin.netlify.app",    // ✅ Add your live admin Netlify URL
            "https://tablo-cabs-booking.netlify.app"  // ✅ Add your live customer Netlify URL
        ));
        config.addAllowedHeader("*");
        config.addAllowedMethod("*");
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}