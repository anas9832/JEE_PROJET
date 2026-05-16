package com.example.doctoratportal.config;
// Classe de configuration de la sécurité.
// Elle définit les pages accessibles, les rôles autorisés et le système de connexion.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import com.example.doctoratportal.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// Cette classe configure Spring Security pour toute l'application.
@Configuration
// Toutes les règles de connexion et d'autorisation sont regroupées ici.
public class SecurityConfig {
    // Bean déclaré dans le contexte Spring pour être injecté automatiquement.
    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    // Bean déclaré dans le contexte Spring pour être injecté automatiquement.
    @Bean
    public DaoAuthenticationProvider authenticationProvider(CustomUserDetailsService userDetailsService, PasswordEncoder encoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(encoder);
        return provider;
    }

    // Bean déclaré dans le contexte Spring pour être injecté automatiquement.
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/register", "/login", "/h2-console/**").permitAll()
                // Les routes /admin sont réservées au rôle ADMIN.
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // Les routes /director sont réservées au rôle DIRECTOR.
                .requestMatchers("/director/**").hasRole("DIRECTOR")
                // Les routes /candidate sont réservées au rôle CANDIDATE.
                .requestMatchers("/candidate/**").hasRole("CANDIDATE")
                .anyRequest().authenticated())
            .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/dashboard", true).permitAll())
            // Après déconnexion, retour vers la page login avec un message de confirmation.
            .logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll());
        http.csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"));
        http.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        // Construction finale de la configuration de sécurité.
        return http.build();
    }
}
