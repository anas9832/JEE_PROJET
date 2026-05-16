package com.example.doctoratportal.controller;
// Contrôleur réservé à l'administration PED.
// Il gère les campagnes, les rôles, les validations d'inscription et les soutenances.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import com.example.doctoratportal.model.*;
import com.example.doctoratportal.repository.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

// Indique que cette classe retourne des vues HTML, pas seulement du JSON.
@Controller
// Toutes les routes de ce contrôleur commencent par /admin.
@RequestMapping("/admin")
public class AdminController {
    // Accès aux campagnes d'inscription et de réinscription.
    private final CampaignRepository campaigns;
    // Accès aux dossiers d'inscription et de réinscription.
    private final RegistrationApplicationRepository applications;
    // Accès aux demandes de soutenance.
    private final DefenseRequestRepository defenses;
    // Accès aux utilisateurs pour gérer les rôles.
    private final UserAccountRepository users;

    // Injection des repositories par constructeur, méthode recommandée avec Spring.
    public AdminController(CampaignRepository campaigns, RegistrationApplicationRepository applications, DefenseRequestRepository defenses, UserAccountRepository users) {
        this.campaigns = campaigns; this.applications = applications; this.defenses = defenses; this.users = users;
    }

    // Affiche le tableau de bord administrateur.
    @GetMapping
    // Charge toutes les informations nécessaires pour la page admin.
    public String dashboard(Model model) {
        // Envoie la liste des campagnes à Thymeleaf.
        model.addAttribute("campaigns", campaigns.findAll());
        // Envoie tous les dossiers, les plus récents en premier.
        model.addAttribute("applications", applications.findAllByOrderByUpdatedAtDesc());
        // Envoie toutes les soutenances, triées par date de demande.
        model.addAttribute("defenses", defenses.findAllByOrderByRequestedAtDesc());
        // Envoie la liste des utilisateurs pour changer les rôles.
        model.addAttribute("users", users.findAll());
        // Envoie les rôles possibles dans le select HTML.
        model.addAttribute("roles", Role.values());
        // Objet vide utilisé par le formulaire de création de campagne.
        model.addAttribute("campaign", new Campaign());
        // Retourne le template src/main/resources/templates/admin/dashboard.html.
        return "admin/dashboard";
    }

    // Route POST utilisée pour enregistrer une campagne.
    @PostMapping("/campaigns")
    // @ModelAttribute remplit l'objet Campaign avec les champs du formulaire.
    public String saveCampaign(@ModelAttribute Campaign campaign) {
        // Sauvegarde ou met à jour la campagne en base.
        campaigns.save(campaign);
        return "redirect:/admin";
    }

    // Route pour modifier le rôle d'un utilisateur existant.
    @PostMapping("/users/{id}/role")
    // Récupère l'id depuis l'URL et le rôle depuis le formulaire.
    public String assignRole(@PathVariable Long id, @RequestParam Role role) {
        // Recherche l'utilisateur, sinon une exception est levée.
        UserAccount user = users.findById(id).orElseThrow();
        // Change le rôle du compte sélectionné.
        user.setRole(role);
        users.save(user);
        return "redirect:/admin";
    }

    // Route pour valider administrativement un dossier.
    @PostMapping("/registration/{id}/validate")
    // La note est optionnelle, donc elle peut être absente du formulaire.
    public String validateRegistration(@PathVariable Long id, @RequestParam(required=false) String note) {
        // Récupère le dossier concerné par l'action.
        RegistrationApplication app = applications.findById(id).orElseThrow();
        // Stocke la remarque de l'administration.
        app.setAdminNote(note);
        // Validation possible seulement après avis favorable du directeur et si la règle de réinscription est respectée.
        if (app.getStatus() == ApplicationStatus.DIRECTOR_APPROVED && !app.isRenewalBlocked()) {
            // Passage du dossier au statut validé par l'administration.
            app.setStatus(ApplicationStatus.ADMIN_VALIDATED);
        // Cas bloquant : plus de 3 ans sans dérogation PED.
        } else if (app.isRenewalBlocked()) {
            app.setAdminNote((note == null || note.isBlank()) ? "Validation impossible : réinscription bloquée sans dérogation PED." : note);
        }
        applications.save(app);
        return "redirect:/admin";
    }

    // Route pour refuser administrativement un dossier.
    @PostMapping("/registration/{id}/reject")
    public String rejectRegistration(@PathVariable Long id, @RequestParam(required=false) String note) {
        // Récupère le dossier concerné par l'action.
        RegistrationApplication app = applications.findById(id).orElseThrow();
        // Stocke la remarque de l'administration.
        app.setAdminNote(note);
        // Le dossier prend le statut refusé par l'administration.
        app.setStatus(ApplicationStatus.ADMIN_REJECTED);
        applications.save(app);
        return "redirect:/admin";
    }

    // Route pour contrôler automatiquement les prérequis de soutenance.
    @PostMapping("/defense/{id}/check")
    // Vérifie articles, conférences et heures de formation.
    public String checkDefense(@PathVariable Long id) {
        // Récupère la demande de soutenance ciblée.
        DefenseRequest defense = defenses.findById(id).orElseThrow();
        // Si les trois conditions sont atteintes, la demande passe à l'étape suivante.
        if (defense.prerequisitesMet()) {
            // Statut utilisé pour dire que les prérequis ont été vérifiés.
            defense.setStatus(DefenseStatus.ADMIN_CHECKED);
            defense.setNotes("Prérequis vérifiés par l'administration : 2 articles Q1/Q2, 2 conférences et 200h validés.");
        // Sinon, la demande est refusée et les éléments manquants sont indiqués.
        } else {
            // Statut refusé car le dossier de soutenance n'est pas conforme.
            defense.setStatus(DefenseStatus.REJECTED);
            defense.setNotes("Prérequis incomplets : " + defense.getMissingArticles() + " article(s), " + defense.getMissingConferences() + " conférence(s), " + defense.getMissingTrainingHours() + " heure(s) manquante(s).");
        }
        defenses.save(defense);
        return "redirect:/admin";
    }

    // Route pour marquer les rapports comme favorables.
    @PostMapping("/defense/{id}/reports")
    public String favorableReports(@PathVariable Long id) {
        // Récupère la demande de soutenance ciblée.
        DefenseRequest defense = defenses.findById(id).orElseThrow();
        // Les rapports ne sont acceptés que si les prérequis sont OK et le jury assez complet.
        if (defense.prerequisitesMet() && defense.getJuryMembers().size() >= 3) {
            // Booléen utilisé ensuite pour autoriser la soutenance.
            defense.setFavorableReports(true);
            defense.setStatus(DefenseStatus.REPORTS_FAVORABLE);
            defense.setNotes("Rapports favorables reçus et jury suffisamment constitué.");
        // Le système garde une note si le jury contient moins de 3 membres.
        } else if (defense.getJuryMembers().size() < 3) {
            defense.setNotes("Impossible de marquer les rapports : au moins 3 membres de jury sont recommandés.");
        }
        defenses.save(defense);
        return "redirect:/admin";
    }

    // Route finale pour autoriser et planifier la soutenance.
    @PostMapping("/defense/{id}/authorize")
    // Récupère la date/heure et la salle depuis le formulaire admin.
    public String authorizeDefense(@PathVariable Long id, @RequestParam String plannedAt, @RequestParam String room) {
        // Récupère la demande de soutenance ciblée.
        DefenseRequest defense = defenses.findById(id).orElseThrow();
        // Autorisation seulement si les prérequis et les rapports favorables sont validés.
        if (defense.prerequisitesMet() && defense.isFavorableReports()) {
            // Conversion du champ datetime-local HTML vers LocalDateTime Java.
            defense.setPlannedAt(LocalDateTime.parse(plannedAt));
            // Enregistre la salle ou le lieu de soutenance.
            defense.setDefenseRoom(room);
            // Dernier statut : la soutenance est officiellement autorisée.
            defense.setStatus(DefenseStatus.AUTHORIZED);
        }
        defenses.save(defense);
        return "redirect:/admin";
    }
}
