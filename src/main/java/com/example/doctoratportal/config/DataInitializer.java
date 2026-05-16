package com.example.doctoratportal.config;
// Classe utilisée pour préparer des données de démonstration au lancement.
// Elle évite de démarrer avec une base vide pendant la présentation du projet.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import com.example.doctoratportal.model.*;
import com.example.doctoratportal.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Déclare cette classe comme une classe de configuration Spring.
@Configuration
public class DataInitializer {
    // Ce Bean est exécuté automatiquement au démarrage de l'application.
    @Bean
    // CommandLineRunner permet d'insérer des données juste après le démarrage.
    CommandLineRunner seed(UserAccountRepository users,
                           CampaignRepository campaigns,
                           RegistrationApplicationRepository applications,
                           DefenseRequestRepository defenses,
                           JuryMemberRepository juryMembers,
                           PasswordEncoder encoder) {
        // Tout ce bloc prépare des comptes, campagnes, dossiers et soutenances de démonstration.
        return args -> {
            // Création du compte administrateur utilisé pour gérer toute la plateforme.
            UserAccount admin = createUser(users, encoder, "Admin PED", "admin@doctorat.ma", "admin123", Role.ADMIN);
            // Création du compte directeur principal pour encadrer des dossiers.
            UserAccount director = createUser(users, encoder, "Pr. Encadrant", "directeur@doctorat.ma", "directeur123", Role.DIRECTOR);
            // Deuxième compte directeur pour avoir un autre encadrant dans la démonstration.
            UserAccount rapporteur = createUser(users, encoder, "Pr. Rapporteur", "rapporteur@doctorat.ma", "directeur123", Role.DIRECTOR);
            // Compte doctorant de base avec un dossier presque complet.
            UserAccount doctorant = createUser(users, encoder, "Doctorant Demo", "doctorant@doctorat.ma", "doctorant123", Role.CANDIDATE);
            // Doctorante de démonstration avec une réinscription avancée.
            UserAccount sara = createUser(users, encoder, "Sara El Amrani", "sara@doctorat.ma", "doctorant123", Role.CANDIDATE);
            // Doctorant de démonstration utilisé pour montrer le cas de durée maximale.
            UserAccount omar = createUser(users, encoder, "Omar Bennis", "omar@doctorat.ma", "doctorant123", Role.CANDIDATE);

            // Campagne principale ouverte autour de la date actuelle pour pouvoir déposer des dossiers.
            Campaign current = ensureCampaign(campaigns, "Campagne doctorale 2025-2026", LocalDate.now().minusMonths(1), LocalDate.now().plusMonths(2), true);
            // Campagne de réinscription active pour tester le deuxième type de dossier.
            ensureCampaign(campaigns, "Campagne réinscription annuelle", LocalDate.now().minusWeeks(2), LocalDate.now().plusWeeks(6), true);

            // On vérifie d'abord que le doctorant n'a pas déjà un dossier pour éviter les doublons.
            if (applications.findByCandidateOrderByUpdatedAtDesc(doctorant).isEmpty()) {
                createApplication(applications, current, doctorant, director,
                        RegistrationType.INITIAL,
                        ApplicationStatus.ADMIN_VALIDATED,
                        "Optimisation intelligente du suivi administratif du parcours doctoral",
                        "Master Recherche en Informatique",
                        "Laboratoire IA & Systèmes d'Information",
                        LocalDate.now().minusYears(1),
                        false,
                        "Dossier initial complet avec pièces justificatives.",
                        "Avis favorable : sujet cohérent et encadrement confirmé.",
                        "Dossier conforme aux exigences administratives.");
            }

            // Même principe pour Sara : créer son dossier seulement s'il n'existe pas encore.
            if (applications.findByCandidateOrderByUpdatedAtDesc(sara).isEmpty()) {
                createApplication(applications, current, sara, director,
                        RegistrationType.RENEWAL,
                        ApplicationStatus.DIRECTOR_APPROVED,
                        "Analyse prédictive de la progression doctorale et détection des risques de retard",
                        "Master Data Science",
                        "Laboratoire Big Data & Décision",
                        LocalDate.now().minusYears(3),
                        true,
                        "Réinscription avec dérogation PED déposée.",
                        "Avis favorable sous réserve de finalisation des modules de formation.",
                        "En attente de vérification finale.");
            }

            // Dossier d'Omar utilisé pour afficher une alerte de dépassement de durée.
            if (applications.findByCandidateOrderByUpdatedAtDesc(omar).isEmpty()) {
                createApplication(applications, current, omar, rapporteur,
                        RegistrationType.RENEWAL,
                        ApplicationStatus.DRAFT,
                        "Sécurisation des échanges documentaires dans les plateformes universitaires",
                        "Master Cybersécurité",
                        "Équipe Sécurité des SI",
                        LocalDate.now().minusYears(6),
                        false,
                        "Dossier conservé en brouillon car la durée maximale est atteinte.",
                        "",
                        "Alerte : durée maximale du doctorat atteinte.");
            }

            // Création d'une demande de soutenance autorisée pour le doctorant de démonstration.
            if (defenses.findByCandidateOrderByRequestedAtDesc(doctorant).isEmpty()) {
                DefenseRequest saved = createDefense(defenses, doctorant, director,
                        "Plateforme numérique pour la traçabilité et l'automatisation du cycle doctoral",
                        2, 3, 220, true, DefenseStatus.AUTHORIZED,
                        LocalDateTime.now().plusMonths(1).withHour(10).withMinute(0),
                        "Salle des thèses - Bloc Recherche",
                        "Tous les prérequis sont satisfaits. Rapports favorables reçus.");
                addJury(juryMembers, saved, "Pr. Amina EL FASSI", "Université Hassan II", "Président");
                addJury(juryMembers, saved, "Pr. Youssef BENALI", "Université Mohammed V", "Rapporteur");
                addJury(juryMembers, saved, "Pr. Salma IDRISSI", "ENSIAS", "Examinateur");
            }

            // Soutenance de Sara : jury proposé mais rapports encore non favorables.
            if (defenses.findByCandidateOrderByRequestedAtDesc(sara).isEmpty()) {
                DefenseRequest saved = createDefense(defenses, sara, director,
                        "Modèle intelligent d'aide à la décision pour le suivi des formations doctorales",
                        2, 2, 205, false, DefenseStatus.DIRECTOR_JURY_PROPOSED,
                        null, null,
                        "Prérequis validés, jury proposé, en attente des rapports favorables.");
                addJury(juryMembers, saved, "Pr. Nabil AIT LAHCEN", "Université Cadi Ayyad", "Rapporteur");
                addJury(juryMembers, saved, "Pr. Imane ZAHRAOUI", "FST Mohammedia", "Examinateur");
            }

            // Soutenance d'Omar gardée en brouillon car les prérequis ne sont pas complets.
            if (defenses.findByCandidateOrderByRequestedAtDesc(omar).isEmpty()) {
                createDefense(defenses, omar, rapporteur,
                        "Audit et conformité des documents doctoraux numériques",
                        1, 2, 140, false, DefenseStatus.DRAFT,
                        null, null,
                        "Prérequis incomplets : il manque 1 article Q1/Q2 et 60 heures de formation.");
            }
        };
    }

    // Méthode qui retrouve une campagne par nom ou la crée si elle n'existe pas.
    private Campaign ensureCampaign(CampaignRepository campaigns, String name, LocalDate opening, LocalDate closing, boolean active) {
        // Stream utilisé pour chercher dans les campagnes existantes avant de créer une nouvelle ligne.
        return campaigns.findAll().stream().filter(c -> name.equals(c.getName())).findFirst().orElseGet(() -> {
            // Nouvelle entité Campaign remplie puis enregistrée en base.
            Campaign c = new Campaign();
            c.setName(name);
            c.setOpeningDate(opening);
            c.setClosingDate(closing);
            c.setActive(active);
            // Sauvegarde de la campagne et retour de l'objet persisté.
            return campaigns.save(c);
        });
    }

    // Méthode utilitaire pour créer un utilisateur sans dupliquer le même code.
    private UserAccount createUser(UserAccountRepository users, PasswordEncoder encoder, String name, String email, String password, Role role) {
        // Recherche par email pour ne pas créer deux comptes avec la même adresse.
        return users.findByEmail(email).orElseGet(() -> {
            UserAccount u = new UserAccount();
            u.setFullName(name);
            u.setEmail(email);
            // Le mot de passe est encodé avant l'enregistrement pour rester compatible avec Spring Security.
            u.setPassword(encoder.encode(password));
            u.setRole(role);
            // Enregistre le compte seulement s'il n'existait pas déjà.
            return users.save(u);
        });
    }

    // Méthode qui prépare rapidement un dossier d'inscription complet.
    private void createApplication(RegistrationApplicationRepository applications, Campaign campaign, UserAccount candidate, UserAccount director,
                                   RegistrationType type, ApplicationStatus status, String subject, String diploma, String collaboration,
                                   LocalDate enrollmentDate, boolean derogation, String candidateNote, String directorNote, String adminNote) {
        // Création de l'entité dossier avant de renseigner ses champs.
        RegistrationApplication app = new RegistrationApplication();
        app.setType(type);
        app.setCandidate(candidate);
        app.setDirector(director);
        app.setCampaign(campaign);
        app.setThesisSubject(subject);
        app.setDiploma(diploma);
        app.setCollaboration(collaboration);
        app.setInitialEnrollmentDate(enrollmentDate);
        app.setExceptionalDerogation(derogation);
        app.setCandidateNote(candidateNote);
        app.setDirectorNote(directorNote);
        app.setAdminNote(adminNote);
        // Date simulée pour montrer que le dossier a déjà été soumis depuis quelques jours.
        app.setSubmittedAt(LocalDateTime.now().minusDays(8));
        app.setStatus(status);
        // Sauvegarde finale du dossier en base de données.
        applications.save(app);
    }

    // Méthode qui crée une demande de soutenance avec ses prérequis.
    private DefenseRequest createDefense(DefenseRequestRepository defenses, UserAccount candidate, UserAccount director, String title,
                                         int articles, int conferences, int hours, boolean reports, DefenseStatus status,
                                         LocalDateTime plannedAt, String room, String notes) {
        // Nouvelle entité de soutenance remplie avec les informations de démonstration.
        DefenseRequest defense = new DefenseRequest();
        defense.setCandidate(candidate);
        defense.setDirector(director);
        defense.setThesisTitle(title);
        defense.setJournalQ12Articles(articles);
        defense.setConferences(conferences);
        defense.setTrainingHours(hours);
        defense.setRequestedAt(LocalDateTime.now().minusDays(4));
        defense.setFavorableReports(reports);
        defense.setPlannedAt(plannedAt);
        defense.setDefenseRoom(room);
        defense.setNotes(notes);
        defense.setStatus(status);
        // Retourne la soutenance sauvegardée pour pouvoir lui ajouter un jury après.
        return defenses.save(defense);
    }

    // Méthode simple pour rattacher un membre de jury à une soutenance.
    private void addJury(JuryMemberRepository juryMembers, DefenseRequest defense, String name, String institution, String role) {
        // Création d'un membre de jury avant son rattachement à la demande.
        JuryMember member = new JuryMember();
        member.setDefenseRequest(defense);
        member.setFullName(name);
        member.setInstitution(institution);
        member.setRoleInJury(role);
        // Enregistrement du membre dans la table JuryMember.
        juryMembers.save(member);
    }
}
