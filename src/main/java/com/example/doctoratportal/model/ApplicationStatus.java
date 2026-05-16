package com.example.doctoratportal.model;
// Enumération qui représente les différents états d'un dossier d'inscription.
// Le label sert à afficher un texte clair dans les pages Thymeleaf.

// Enum utilisée pour limiter les valeurs possibles et éviter les textes libres.
public enum ApplicationStatus {
    DRAFT("Brouillon"),
    SUBMITTED("Soumis"),
    DIRECTOR_APPROVED("Avis favorable directeur"),
    DIRECTOR_REJECTED("Refus directeur"),
    ADMIN_VALIDATED("Validé administration"),
    ADMIN_REJECTED("Refus administration");

    private final String label;
    ApplicationStatus(String label) { this.label = label; }
    // Getter utilisé par Thymeleaf pour afficher le texte lisible du statut ou du rôle.
    // Getters et setters : ils permettent à Spring, JPA et Thymeleaf de lire/modifier les champs privés.
    public String getLabel() { return label; }
}
