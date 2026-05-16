package com.example.doctoratportal.model;
// Entité qui représente une campagne d'inscription ou de réinscription.
// Elle contient les dates d'ouverture, de fermeture et l'état actif.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

// Indique que cette classe sera transformée en table dans la base de données.
@Entity
// Classe modèle qui représente une donnée importante du domaine métier.
public class Campaign {
    // Identifiant unique généré automatiquement par la base de données.
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // Nom obligatoire de la campagne.
    @NotBlank private String name;
    // Date à partir de laquelle la campagne est ouverte.
    private LocalDate openingDate;
    // Date après laquelle la campagne est fermée.
    private LocalDate closingDate;
    // Permet d'activer ou désactiver la campagne sans la supprimer.
    private boolean active = true;

    // Vérifie si la campagne est ouverte aujourd'hui.
    // Getters et setters : ils permettent à Spring, JPA et Thymeleaf de lire/modifier les champs privés.
    public boolean isOpen() {
        // Date actuelle utilisée pour comparer avec l'ouverture et la fermeture.
        LocalDate now = LocalDate.now();
        // La campagne est ouverte si elle est active et que la date actuelle est dans l'intervalle.
        return active && (openingDate == null || !now.isBefore(openingDate)) && (closingDate == null || !now.isAfter(closingDate));
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDate getOpeningDate() { return openingDate; }
    public void setOpeningDate(LocalDate openingDate) { this.openingDate = openingDate; }
    public LocalDate getClosingDate() { return closingDate; }
    public void setClosingDate(LocalDate closingDate) { this.closingDate = closingDate; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
