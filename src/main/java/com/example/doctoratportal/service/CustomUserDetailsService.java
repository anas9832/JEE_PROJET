package com.example.doctoratportal.service;
// Service utilisé par Spring Security pendant la connexion.
// Il transforme un compte de la base en utilisateur compréhensible par Spring Security.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import com.example.doctoratportal.model.UserAccount;
import com.example.doctoratportal.repository.UserAccountRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// Service détecté automatiquement par Spring.
@Service
// UserDetailsService est l'interface utilisée par Spring Security pour charger un utilisateur.
public class CustomUserDetailsService implements UserDetailsService {
    // Repository qui permet de chercher un compte par email.
    private final UserAccountRepository users;
    // Injection du repository par constructeur.
    public CustomUserDetailsService(UserAccountRepository users) { this.users = users; }
    // Redéfinition de la méthode obligatoire de UserDetailsService.
    @Override
    // Spring Security appelle cette méthode au moment de la connexion.
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Si l'email n'existe pas, Spring Security reçoit une erreur de connexion.
        UserAccount account = users.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException(email));
        // Construction de l'objet UserDetails utilisé par Spring Security.
        return User.withUsername(account.getEmail())
                // Mot de passe déjà encodé, récupéré depuis la base.
                .password(account.getPassword())
                // Si enabled vaut false, le compte est considéré comme désactivé.
                .disabled(!account.isEnabled())
                // Ajoute le rôle sans le préfixe ROLE_, Spring l'ajoute automatiquement.
                .roles(account.getRole().name())
                // Finalise l'objet UserDetails.
                .build();
    }
}
