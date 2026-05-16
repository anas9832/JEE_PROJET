package com.example.doctoratportal.model;
// Entité principale du dossier d'inscription ou de réinscription.
// Elle stocke les informations du candidat, du directeur, de la campagne et du statut.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.time.LocalDateTime;

// Indique que cette classe sera transformée en table dans la base de données.
@Entity
// Classe modèle qui représente une donnée importante du domaine métier.
public class RegistrationApplication {
    // Identifiant unique généré automatiquement par la base de données.
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // Sauvegarde une valeur enum sous forme de texte dans la base.
    // Type du dossier : inscription initiale ou réinscription.
    @Enumerated(EnumType.STRING) private RegistrationType type = RegistrationType.INITIAL;
    // Sauvegarde une valeur enum sous forme de texte dans la base.
    // Statut actuel du dossier dans le workflow.
    @Enumerated(EnumType.STRING) private ApplicationStatus status = ApplicationStatus.DRAFT;
    // Doctorant propriétaire du dossier ou de la demande.
    @ManyToOne(optional = false) private UserAccount candidate;
    // Directeur de thèse associé au dossier.
    @ManyToOne private UserAccount director;
    // Campagne dans laquelle le dossier est déposé.
    @ManyToOne private Campaign campaign;
    // Sujet de thèse obligatoire.
    @NotBlank private String thesisSubject;
    // Laboratoire, équipe ou collaboration liée au sujet.
    private String collaboration;
    // Diplôme ou formation d'origine du doctorant.
    private String diploma;
    // Date de première inscription utilisée pour calculer l'année doctorale.
    private LocalDate initialEnrollmentDate;
    // Indique si une dérogation PED existe pour dépasser 3 ans.
    private boolean exceptionalDerogation;
    // Note libre ajoutée par le candidat.
    @Column(length = 2000) private String candidateNote;
    // Note ou avis du directeur.
    @Column(length = 2000) private String directorNote;
    // Note administrative, surtout en cas de blocage ou refus.
    @Column(length = 2000) private String adminNote;
    // Date de soumission du dossier.
    private LocalDateTime submittedAt;
    // Date de dernière mise à jour du dossier.
    private LocalDateTime updatedAt = LocalDateTime.now();

    // Calcule l'année de doctorat à partir de la date de première inscription.
    // Getters et setters : ils permettent à Spring, JPA et Thymeleaf de lire/modifier les champs privés.
    public int getDoctoratYear() {
        // Si la date n'est pas renseignée, on retourne 0 pour éviter une erreur.
        if (initialEnrollmentDate == null) return 0;
        // Exemple : première année = année courante - année inscription + 1.
        return LocalDate.now().getYear() - initialEnrollmentDate.getYear() + 1;
    }
    // Bloque une réinscription après 3 ans si aucune dérogation PED n'est donnée.
    public boolean isRenewalBlocked() { return getDoctoratYear() > 3 && !exceptionalDerogation; }
    // Déclenche une alerte lorsque le doctorat arrive à 6 ans ou plus.
    public boolean isMaxDurationAlert() { return getDoctoratYear() >= 6; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public RegistrationType getType() { return type; }
    public void setType(RegistrationType type) { this.type = type; }
    public ApplicationStatus getStatus() { return status; }
    public void setStatus(ApplicationStatus status) { this.status = status; this.updatedAt = LocalDateTime.now(); }
    public UserAccount getCandidate() { return candidate; }
    public void setCandidate(UserAccount candidate) { this.candidate = candidate; }
    public UserAccount getDirector() { return director; }
    public void setDirector(UserAccount director) { this.director = director; }
    public Campaign getCampaign() { return campaign; }
    public void setCampaign(Campaign campaign) { this.campaign = campaign; }
    public String getThesisSubject() { return thesisSubject; }
    public void setThesisSubject(String thesisSubject) { this.thesisSubject = thesisSubject; }
    public String getCollaboration() { return collaboration; }
    public void setCollaboration(String collaboration) { this.collaboration = collaboration; }
    public String getDiploma() { return diploma; }
    public void setDiploma(String diploma) { this.diploma = diploma; }
    public LocalDate getInitialEnrollmentDate() { return initialEnrollmentDate; }
    public void setInitialEnrollmentDate(LocalDate initialEnrollmentDate) { this.initialEnrollmentDate = initialEnrollmentDate; }
    public boolean isExceptionalDerogation() { return exceptionalDerogation; }
    public void setExceptionalDerogation(boolean exceptionalDerogation) { this.exceptionalDerogation = exceptionalDerogation; }
    public String getCandidateNote() { return candidateNote; }
    public void setCandidateNote(String candidateNote) { this.candidateNote = candidateNote; }
    public String getDirectorNote() { return directorNote; }
    public void setDirectorNote(String directorNote) { this.directorNote = directorNote; }
    public String getAdminNote() { return adminNote; }
    public void setAdminNote(String adminNote) { this.adminNote = adminNote; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
