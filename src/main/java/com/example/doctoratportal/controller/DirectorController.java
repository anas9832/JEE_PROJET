package com.example.doctoratportal.controller;
// Contrôleur de l'espace directeur de thèse.
// Il permet de traiter les dossiers affectés et de proposer le jury de soutenance.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import com.example.doctoratportal.model.*;
import com.example.doctoratportal.repository.*;
import com.example.doctoratportal.service.CurrentUserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

// Contrôleur MVC pour l'espace directeur.
@Controller
// Toutes les routes de ce contrôleur commencent par /director.
@RequestMapping("/director")
public class DirectorController {
    // Permet de savoir quel directeur est connecté.
    private final CurrentUserService currentUser;
    // Accès aux dossiers d'inscription affectés au directeur.
    private final RegistrationApplicationRepository applications;
    // Accès aux soutenances suivies par le directeur.
    private final DefenseRequestRepository defenses;
    // Accès aux membres du jury à ajouter.
    private final JuryMemberRepository juryMembers;

    // Injection des dépendances par constructeur.
    public DirectorController(CurrentUserService currentUser, RegistrationApplicationRepository applications, DefenseRequestRepository defenses, JuryMemberRepository juryMembers) {
        this.currentUser = currentUser; this.applications = applications; this.defenses = defenses; this.juryMembers = juryMembers;
    }

    // Affiche le tableau de bord directeur.
    @GetMapping
    // Charge les dossiers et soutenances liés au directeur connecté.
    public String home(Model model) {
        // Récupère le directeur connecté.
        UserAccount me = currentUser.get();
        // Affiche uniquement les dossiers affectés à ce directeur.
        model.addAttribute("applications", applications.findByDirectorOrderByUpdatedAtDesc(me));
        // Affiche uniquement les demandes de soutenance qu'il encadre.
        model.addAttribute("defenses", defenses.findByDirectorOrderByRequestedAtDesc(me));
        return "director/dashboard";
    }

    // Route pour donner un avis favorable sur un dossier.
    @PostMapping("/registration/{id}/approve")
    // L'id vient de l'URL et la note vient du formulaire.
    public String approveRegistration(@PathVariable Long id, @RequestParam(required=false) String note) {
        RegistrationApplication app = applications.findById(id).orElseThrow();
        // Vérifie que le dossier appartient bien au directeur connecté.
        assertAssignedDirector(app.getDirector());
        // Sauvegarde l'avis ou la remarque du directeur.
        app.setDirectorNote(note);
        // Le directeur ne valide que les dossiers déjà soumis par le candidat.
        if (app.getStatus() == ApplicationStatus.SUBMITTED) {
            // Statut qui permet ensuite la validation administrative.
            app.setStatus(ApplicationStatus.DIRECTOR_APPROVED);
        }
        applications.save(app);
        return "redirect:/director";
    }

    // Route pour refuser un dossier côté directeur.
    @PostMapping("/registration/{id}/reject")
    public String rejectRegistration(@PathVariable Long id, @RequestParam(required=false) String note) {
        RegistrationApplication app = applications.findById(id).orElseThrow();
        // Vérifie que le dossier appartient bien au directeur connecté.
        assertAssignedDirector(app.getDirector());
        // Sauvegarde l'avis ou la remarque du directeur.
        app.setDirectorNote(note);
        // Le directeur ne valide que les dossiers déjà soumis par le candidat.
        if (app.getStatus() == ApplicationStatus.SUBMITTED) {
            // Statut refusé par le directeur.
            app.setStatus(ApplicationStatus.DIRECTOR_REJECTED);
        }
        applications.save(app);
        return "redirect:/director";
    }

    // Affiche le formulaire de composition du jury.
    @GetMapping("/defense/{id}/jury")
    // Prépare la soutenance et un objet vide JuryMember pour le formulaire.
    public String juryForm(@PathVariable Long id, Model model) {
        // Récupère la demande de soutenance concernée.
        DefenseRequest defense = defenses.findById(id).orElseThrow();
        assertAssignedDirector(defense.getDirector());
        // Envoie les informations de la soutenance à la vue.
        model.addAttribute("defense", defense);
        // Objet vide qui sera rempli par le formulaire d'ajout de membre.
        model.addAttribute("juryMember", new JuryMember());
        return "director/jury-form";
    }

    // Route qui ajoute un nouveau membre de jury.
    @PostMapping("/defense/{id}/jury")
    // Le membre est rempli depuis les champs du formulaire.
    public String addJury(@PathVariable Long id, @ModelAttribute JuryMember member) {
        // Récupère la demande de soutenance concernée.
        DefenseRequest defense = defenses.findById(id).orElseThrow();
        assertAssignedDirector(defense.getDirector());
        // Rattache le membre à la soutenance actuelle.
        member.setDefenseRequest(defense);
        // Enregistre le membre de jury en base de données.
        juryMembers.save(member);
        // Met à jour l'étape du workflow après proposition du jury.
        defense.setStatus(DefenseStatus.DIRECTOR_JURY_PROPOSED);
        defenses.save(defense);
        return "redirect:/director/defense/" + id + "/jury";
    }

    // Méthode de sécurité pour empêcher l'accès aux dossiers d'un autre directeur.
    private void assertAssignedDirector(UserAccount director) {
        // Récupère le directeur connecté.
        UserAccount me = currentUser.get();
        // Compare l'id du directeur du dossier avec l'id de l'utilisateur connecté.
        if (director == null || director.getId() == null || !director.getId().equals(me.getId())) {
            // Erreur 403 si le directeur essaie d'accéder à un dossier non affecté.
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ce dossier n'est pas affecté à ce directeur.");
        }
    }
}
