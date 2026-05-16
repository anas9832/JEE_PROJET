package com.example.doctoratportal.model;
// Enumération qui distingue une première inscription d'une réinscription.
// Le label est utilisé pour afficher un texte plus lisible dans l'interface.

// Enum utilisée pour limiter les valeurs possibles et éviter les textes libres.
public enum RegistrationType {
    INITIAL("Inscription"), RENEWAL("Réinscription");
    private final String label;
    RegistrationType(String label) { this.label = label; }
    // Getter utilisé par Thymeleaf pour afficher le texte lisible du statut ou du rôle.
    // Getters et setters : ils permettent à Spring, JPA et Thymeleaf de lire/modifier les champs privés.
    public String getLabel() { return label; }
}
