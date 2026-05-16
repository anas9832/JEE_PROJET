package com.example.doctoratportal.model;
// Enumération des étapes possibles pour une soutenance.
// Chaque valeur décrit l'avancement du workflow de soutenance.

// Enum utilisée pour limiter les valeurs possibles et éviter les textes libres.
public enum DefenseStatus {
    DRAFT("Brouillon"),
    SUBMITTED("Demande soumise"),
    DIRECTOR_JURY_PROPOSED("Jury proposé"),
    ADMIN_CHECKED("Prérequis vérifiés"),
    REPORTS_FAVORABLE("Rapports favorables"),
    AUTHORIZED("Soutenance autorisée"),
    REJECTED("Refusée");

    private final String label;
    DefenseStatus(String label) { this.label = label; }
    // Getter utilisé par Thymeleaf pour afficher le texte lisible du statut ou du rôle.
    // Getters et setters : ils permettent à Spring, JPA et Thymeleaf de lire/modifier les champs privés.
    public String getLabel() { return label; }
}
