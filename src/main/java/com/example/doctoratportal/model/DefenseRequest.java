package com.example.doctoratportal.model;
// Entité qui représente une demande de soutenance.
// Elle regroupe le candidat, le directeur, les prérequis, le jury et la planification.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Indique que cette classe sera transformée en table dans la base de données.
@Entity
// Classe modèle qui représente une donnée importante du domaine métier.
public class DefenseRequest {
    // Identifiant unique généré automatiquement par la base de données.
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // Doctorant propriétaire du dossier ou de la demande.
    @ManyToOne(optional = false) private UserAccount candidate;
    // Directeur de thèse associé au dossier.
    @ManyToOne private UserAccount director;
    // Sauvegarde une valeur enum sous forme de texte dans la base.
    // Statut actuel de la soutenance.
    @Enumerated(EnumType.STRING) private DefenseStatus status = DefenseStatus.DRAFT;
    // Nombre d'articles Q1/Q2 déclarés.
    private int journalQ12Articles;
    // Nombre de conférences déclarées.
    private int conferences;
    // Nombre d'heures de formation validées.
    private int trainingHours;
    // Indique si les rapports sont favorables.
    private boolean favorableReports;
    // Date de dépôt de la demande de soutenance.
    private LocalDateTime requestedAt;
    // Date planifiée de soutenance si elle est autorisée.
    private LocalDateTime plannedAt;
    // Salle ou lieu de la soutenance.
    private String defenseRoom;
    // Titre de la thèse concernée par la soutenance.
    @Column(length = 2000) private String thesisTitle;
    // Notes de suivi sur la soutenance.
    @Column(length = 2000) private String notes;
    // Relation un-à-plusieurs : une soutenance peut avoir plusieurs membres de jury.
    @OneToMany(mappedBy = "defenseRequest", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    // Liste des membres de jury liés à cette soutenance.
    private List<JuryMember> juryMembers = new ArrayList<>();

    // Les prérequis sont validés si les 3 seuils minimums sont atteints.
    public boolean prerequisitesMet() { return journalQ12Articles >= 2 && conferences >= 2 && trainingHours >= 200; }
    // Calcule le nombre d'articles manquants sans jamais descendre sous 0.
    // Getters et setters : ils permettent à Spring, JPA et Thymeleaf de lire/modifier les champs privés.
    public int getMissingArticles() { return Math.max(0, 2 - journalQ12Articles); }
    // Calcule le nombre de conférences manquantes.
    public int getMissingConferences() { return Math.max(0, 2 - conferences); }
    // Calcule les heures de formation restantes pour atteindre 200h.
    public int getMissingTrainingHours() { return Math.max(0, 200 - trainingHours); }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public UserAccount getCandidate() { return candidate; }
    public void setCandidate(UserAccount candidate) { this.candidate = candidate; }
    public UserAccount getDirector() { return director; }
    public void setDirector(UserAccount director) { this.director = director; }
    public DefenseStatus getStatus() { return status; }
    public void setStatus(DefenseStatus status) { this.status = status; }
    public int getJournalQ12Articles() { return journalQ12Articles; }
    public void setJournalQ12Articles(int journalQ12Articles) { this.journalQ12Articles = journalQ12Articles; }
    public int getConferences() { return conferences; }
    public void setConferences(int conferences) { this.conferences = conferences; }
    public int getTrainingHours() { return trainingHours; }
    public void setTrainingHours(int trainingHours) { this.trainingHours = trainingHours; }
    public boolean isFavorableReports() { return favorableReports; }
    public void setFavorableReports(boolean favorableReports) { this.favorableReports = favorableReports; }
    public LocalDateTime getRequestedAt() { return requestedAt; }
    public void setRequestedAt(LocalDateTime requestedAt) { this.requestedAt = requestedAt; }
    public LocalDateTime getPlannedAt() { return plannedAt; }
    public void setPlannedAt(LocalDateTime plannedAt) { this.plannedAt = plannedAt; }
    public String getDefenseRoom() { return defenseRoom; }
    public void setDefenseRoom(String defenseRoom) { this.defenseRoom = defenseRoom; }
    public String getThesisTitle() { return thesisTitle; }
    public void setThesisTitle(String thesisTitle) { this.thesisTitle = thesisTitle; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public List<JuryMember> getJuryMembers() { return juryMembers; }
    public void setJuryMembers(List<JuryMember> juryMembers) { this.juryMembers = juryMembers; }
}
