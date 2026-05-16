package com.example.doctoratportal.model;
// Enumération des rôles de l'application.
// Elle sert à contrôler les accès entre doctorant, directeur et administration.

// Enum utilisée pour limiter les valeurs possibles et éviter les textes libres.
public enum Role {
    CANDIDATE("Doctorant"),
    DIRECTOR("Directeur de thèse"),
    ADMIN("Administration");

    private final String label;
    Role(String label) { this.label = label; }
    // Getter utilisé par Thymeleaf pour afficher le texte lisible du statut ou du rôle.
    // Getters et setters : ils permettent à Spring, JPA et Thymeleaf de lire/modifier les champs privés.
    public String getLabel() { return label; }
}
