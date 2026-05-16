package com.example.doctoratportal.controller;
// Contrôleur de l'espace doctorant.
// Il permet au candidat de déposer un dossier d'inscription et une demande de soutenance.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import com.example.doctoratportal.model.*;
import com.example.doctoratportal.repository.*;
import com.example.doctoratportal.service.CurrentUserService;
import com.example.doctoratportal.service.StorageService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;

// Contrôleur MVC pour retourner les vues de l'espace doctorant.
@Controller
// Toutes les routes commencent par /candidate.
@RequestMapping("/candidate")
public class CandidateController {
    // Service qui récupère le doctorant actuellement connecté.
    private final CurrentUserService currentUser;
    // Repository des dossiers d'inscription.
    private final RegistrationApplicationRepository applications;
    // Repository des demandes de soutenance.
    private final DefenseRequestRepository defenses;
    // Utilisé pour récupérer la liste des directeurs.
    private final UserAccountRepository users;
    // Utilisé pour afficher les campagnes ouvertes.
    private final CampaignRepository campaigns;
    // Utilisé pour afficher les documents déjà déposés.
    private final DocumentFileRepository documents;
    // Service qui sauvegarde physiquement les fichiers uploadés.
    private final StorageService storage;

    // Injection par constructeur de toutes les dépendances du contrôleur.
    public CandidateController(CurrentUserService currentUser, RegistrationApplicationRepository applications, DefenseRequestRepository defenses, UserAccountRepository users, CampaignRepository campaigns, DocumentFileRepository documents, StorageService storage) {
        this.currentUser = currentUser; this.applications = applications; this.defenses = defenses; this.users = users; this.campaigns = campaigns; this.documents = documents; this.storage = storage;
    }

    // Page principale du doctorant.
    @GetMapping
    // Prépare le tableau de bord avec les dossiers du doctorant connecté.
    public String home(Model model) {
        // Récupère le compte connecté depuis Spring Security.
        UserAccount me = currentUser.get();
        // Envoie les informations du doctorant à la vue.
        model.addAttribute("user", me);
        // Charge uniquement les dossiers du candidat connecté.
        model.addAttribute("applications", applications.findByCandidateOrderByUpdatedAtDesc(me));
        // Charge uniquement ses propres demandes de soutenance.
        model.addAttribute("defenses", defenses.findByCandidateOrderByRequestedAtDesc(me));
        return "candidate/dashboard";
    }

    // Affiche le formulaire de création d'un dossier d'inscription.
    @GetMapping("/registration/new")
    // Prépare les listes nécessaires pour les select du formulaire.
    public String registrationForm(Model model) {
        // Objet vide qui recevra les valeurs saisies.
        model.addAttribute("application", new RegistrationApplication());
        // Liste des directeurs disponibles pour choisir l'encadrant.
        model.addAttribute("directors", users.findByRole(Role.DIRECTOR));
        // Affiche seulement les campagnes actives, triées par fermeture récente.
        model.addAttribute("campaigns", campaigns.findByActiveTrueOrderByClosingDateDesc());
        // Types possibles : inscription ou réinscription.
        model.addAttribute("types", RegistrationType.values());
        return "candidate/registration-form";
    }

    // Traite le formulaire d'inscription et les fichiers déposés.
    @PostMapping("/registration")
    // L'objet app est rempli avec les champs du formulaire HTML.
    public String submitRegistration(@ModelAttribute RegistrationApplication app,
                                     @RequestParam Long directorId,
                                     @RequestParam(required=false) Long campaignId,
                                     @RequestParam(required=false) MultipartFile diplomaFile,
                                     @RequestParam(required=false) MultipartFile cvFile,
                                     @RequestParam(required=false) MultipartFile motivationFile) throws Exception {
        // Récupère le compte connecté depuis Spring Security.
        UserAccount me = currentUser.get();
        // Le dossier est obligatoirement rattaché au compte connecté.
        app.setCandidate(me);
        // Affecte le directeur choisi dans le formulaire.
        app.setDirector(users.findById(directorId).orElseThrow());
        // Si une campagne est choisie, elle est liée au dossier.
        if (campaignId != null) app.setCampaign(campaigns.findById(campaignId).orElse(null));
        // Si la campagne est fermée, on garde le dossier en brouillon.
        if (app.getCampaign() != null && !app.getCampaign().isOpen()) {
            // Le statut brouillon évite une soumission non autorisée.
            app.setStatus(ApplicationStatus.DRAFT);
            app.setAdminNote("Campagne fermée: le dossier est conservé en brouillon.");
        // Cas d'une réinscription bloquée après 3 ans sans dérogation PED.
        } else if (app.getType() == RegistrationType.RENEWAL && app.isRenewalBlocked()) {
            // Le statut brouillon évite une soumission non autorisée.
            app.setStatus(ApplicationStatus.DRAFT);
            app.setAdminNote("Réinscription bloquée: plus de 3 ans sans dérogation PED.");
        // Si toutes les règles sont respectées, le dossier peut être soumis.
        } else {
            // Statut soumis : le directeur pourra ensuite donner son avis.
            app.setStatus(ApplicationStatus.SUBMITTED);
            // Date réelle de soumission du dossier.
            app.setSubmittedAt(LocalDateTime.now());
        }
        // Sauvegarde du dossier pour obtenir son identifiant avant de lier les fichiers.
        RegistrationApplication saved = applications.save(app);
        // Sauvegarde du diplôme lié au dossier d'inscription.
        storage.store(diplomaFile, "Diplôme", me, saved, null);
        // Sauvegarde du CV lié au dossier d'inscription.
        storage.store(cvFile, "CV", me, saved, null);
        // Sauvegarde de la lettre de motivation.
        storage.store(motivationFile, "Lettre de motivation", me, saved, null);
        return "redirect:/candidate";
    }

    // Affiche les détails d'un dossier d'inscription.
    @GetMapping("/registration/{id}")
    public String viewRegistration(@PathVariable Long id, Model model) {
        // Récupère le dossier demandé par son id.
        RegistrationApplication app = applications.findById(id).orElseThrow();
        // Sécurité : le doctorant ne peut voir que ses propres dossiers.
        assertOwner(app.getCandidate());
        model.addAttribute("application", app);
        // Charge les pièces jointes du dossier affiché.
        model.addAttribute("documents", documents.findByRegistrationApplication(app));
        return "candidate/registration-view";
    }

    // Affiche le formulaire de demande de soutenance.
    @GetMapping("/defense/new")
    public String defenseForm(Model model) {
        // Objet vide pour récupérer les données de soutenance.
        model.addAttribute("defense", new DefenseRequest());
        // Liste des directeurs disponibles pour choisir l'encadrant.
        model.addAttribute("directors", users.findByRole(Role.DIRECTOR));
        return "candidate/defense-form";
    }

    // Traite l'envoi de la demande de soutenance.
    @PostMapping("/defense")
    // Les champs de la soutenance sont remplis depuis le formulaire.
    public String submitDefense(@ModelAttribute DefenseRequest defense,
                                @RequestParam Long directorId,
                                @RequestParam(required=false) MultipartFile manuscript,
                                @RequestParam(required=false) MultipartFile antiplagiarism,
                                @RequestParam(required=false) MultipartFile publicationsReport,
                                @RequestParam(required=false) MultipartFile trainingCertificates) throws Exception {
        // Récupère le compte connecté depuis Spring Security.
        UserAccount me = currentUser.get();
        // La demande appartient toujours au doctorant connecté.
        defense.setCandidate(me);
        // Affecte le directeur qui va suivre la demande de soutenance.
        defense.setDirector(users.findById(directorId).orElseThrow());
        // Date de dépôt de la demande.
        defense.setRequestedAt(LocalDateTime.now());
        // Si les prérequis sont complets, la demande est soumise, sinon elle reste brouillon.
        defense.setStatus(defense.prerequisitesMet() ? DefenseStatus.SUBMITTED : DefenseStatus.DRAFT);
        // Note automatique pour expliquer pourquoi la demande ne passe pas.
        if (!defense.prerequisitesMet()) defense.setNotes("Prérequis incomplets: 2 articles Q1/Q2, 2 conférences et 200h de formation sont obligatoires.");
        // Sauvegarde de la soutenance avant l'enregistrement des documents liés.
        DefenseRequest saved = defenses.save(defense);
        // Enregistre le manuscrit ou rapport de thèse.
        storage.store(manuscript, "Manuscrit / rapport de thèse", me, null, saved);
        // Enregistre le rapport anti-plagiat.
        storage.store(antiplagiarism, "Rapport anti-plagiat", me, null, saved);
        // Enregistre le rapport des publications et communications.
        storage.store(publicationsReport, "Rapport publications et communications", me, null, saved);
        // Enregistre les attestations de formation.
        storage.store(trainingCertificates, "Attestations de formation", me, null, saved);
        return "redirect:/candidate";
    }

    // Affiche le détail d'une demande de soutenance.
    @GetMapping("/defense/{id}")
    public String viewDefense(@PathVariable Long id, Model model) {
        // Récupère la soutenance demandée par son id.
        DefenseRequest defense = defenses.findById(id).orElseThrow();
        // Empêche un doctorant de consulter la soutenance d'un autre.
        assertOwner(defense.getCandidate());
        model.addAttribute("defense", defense);
        // Charge les documents liés à cette soutenance.
        model.addAttribute("documents", documents.findByDefenseRequest(defense));
        return "candidate/defense-view";
    }

    // Méthode de sécurité réutilisée pour vérifier la propriété du dossier.
    private void assertOwner(UserAccount candidate) {
        // Récupère le compte connecté depuis Spring Security.
        UserAccount me = currentUser.get();
        // Comparaison des identifiants pour s'assurer que le dossier appartient au compte connecté.
        if (candidate == null || candidate.getId() == null || !candidate.getId().equals(me.getId())) {
            // Renvoie une erreur 403 si l'utilisateur n'a pas le droit d'accès.
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès refusé au dossier demandé.");
        }
    }
}
