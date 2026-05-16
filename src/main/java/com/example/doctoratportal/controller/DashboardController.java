package com.example.doctoratportal.controller;
// Contrôleur d'orientation après connexion.
// Selon le rôle, l'utilisateur est envoyé vers le bon tableau de bord.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import com.example.doctoratportal.model.Role;
import com.example.doctoratportal.service.CurrentUserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// Contrôleur simple qui ne fait que rediriger vers le bon espace.
@Controller
public class DashboardController {
    // Sert à connaître le rôle de l'utilisateur connecté.
    private final CurrentUserService currentUser;
    // Injection du service utilisateur courant.
    public DashboardController(CurrentUserService currentUser) { this.currentUser = currentUser; }
    // Même méthode pour la racine du site et /dashboard.
    @GetMapping({"/", "/dashboard"})
    // Analyse le rôle pour choisir la destination.
    public String dashboard() {
        // Récupération du rôle depuis le compte connecté.
        Role role = currentUser.get().getRole();
        // Un administrateur est envoyé vers le cockpit admin.
        if (role == Role.ADMIN) return "redirect:/admin";
        // Un directeur est envoyé vers son espace d'encadrement.
        if (role == Role.DIRECTOR) return "redirect:/director";
        // Par défaut, l'utilisateur est considéré comme doctorant.
        return "redirect:/candidate";
    }
}
