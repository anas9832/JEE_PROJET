package com.example.doctoratportal.controller;
// Contrôleur responsable de l'authentification.
// Il affiche les pages de connexion et d'inscription et crée les comptes doctorants.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import com.example.doctoratportal.model.Role;
import com.example.doctoratportal.model.UserAccount;
import com.example.doctoratportal.repository.UserAccountRepository;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

// Contrôleur MVC qui renvoie des pages HTML.
@Controller
public class AuthController {
    // Repository utilisé pour vérifier et sauvegarder les comptes.
    private final UserAccountRepository users;
    // Encodeur utilisé pour ne jamais stocker le mot de passe en clair.
    private final PasswordEncoder encoder;
    // Injection par constructeur des dépendances nécessaires.
    public AuthController(UserAccountRepository users, PasswordEncoder encoder) { this.users = users; this.encoder = encoder; }

    // Affiche la page de connexion.
    @GetMapping("/login")
    // Retourne le template auth/login.html.
    public String login() { return "auth/login"; }

    // Affiche le formulaire de création de compte.
    @GetMapping("/register")
    // Prépare un objet utilisateur vide pour le formulaire Thymeleaf.
    public String registerForm(Model model) {
        // L'objet user sera rempli automatiquement par les champs du formulaire.
        model.addAttribute("user", new UserAccount());
        return "auth/register";
    }

    // Traite l'envoi du formulaire d'inscription.
    @PostMapping("/register")
    // @Valid lance les validations comme @NotBlank et @Email.
    public String register(@Valid @ModelAttribute("user") UserAccount user, BindingResult result, Model model) {
        // Empêche la création de deux comptes avec le même email.
        if (users.existsByEmail(user.getEmail())) result.rejectValue("email", "exists", "Cet email existe déjà");
        // En cas d'erreur, on revient sur le formulaire avec les messages.
        if (result.hasErrors()) return "auth/register";
        // Chiffrement du mot de passe avant l'enregistrement.
        user.setPassword(encoder.encode(user.getPassword()));
        // Un nouveau compte reçoit automatiquement le rôle doctorant.
        user.setRole(Role.CANDIDATE);
        // Sauvegarde du nouveau compte en base.
        users.save(user);
        // Message affiché sur la page login après inscription réussie.
        model.addAttribute("success", "Compte créé. Connectez-vous.");
        return "auth/login";
    }
}
