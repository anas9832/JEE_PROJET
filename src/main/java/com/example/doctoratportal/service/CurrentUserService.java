package com.example.doctoratportal.service;
// Service utilitaire pour récupérer l'utilisateur connecté.
// Il centralise cette logique pour éviter de la répéter dans chaque contrôleur.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import com.example.doctoratportal.model.UserAccount;
import com.example.doctoratportal.repository.UserAccountRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

// Déclare cette classe comme service Spring injectable.
@Service
public class CurrentUserService {
    // Repository utilisé pour retrouver le compte complet en base.
    private final UserAccountRepository users;
    // Injection du repository par constructeur.
    public CurrentUserService(UserAccountRepository users) { this.users = users; }
    // Méthode appelée par les contrôleurs pour connaître l'utilisateur connecté.
    public UserAccount get() {
        // Récupère l'authentification stockée dans le contexte Spring Security.
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        // Si personne n'est connecté, on arrête le traitement avec une erreur claire.
        if (auth == null || !auth.isAuthenticated()) throw new IllegalStateException("Utilisateur non connecté");
        // L'email sert de username, donc on retrouve le compte grâce à auth.getName().
        return users.findByEmail(auth.getName()).orElseThrow();
    }
}
