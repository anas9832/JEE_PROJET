package com.example.doctoratportal.model;
// Entité qui représente un utilisateur de la plateforme.
// Elle contient les informations de connexion et le rôle utilisé par Spring Security.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

// Indique que cette classe sera transformée en table dans la base de données.
@Entity
// Personnalise le nom de la table en base de données.
@Table(name = "users")
// Classe modèle qui représente une donnée importante du domaine métier.
public class UserAccount {
    // Identifiant unique généré automatiquement par la base de données.
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // Nom complet obligatoire de l'utilisateur.
    @NotBlank private String fullName;
    // Email unique utilisé aussi comme identifiant de connexion.
    @Email @Column(unique = true, nullable = false) private String email;
    // Mot de passe encodé stocké en base.
    @Column(nullable = false) private String password;
    // Sauvegarde une valeur enum sous forme de texte dans la base.
    // Rôle sauvegardé sous forme de texte pour contrôler les accès.
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Role role = Role.CANDIDATE;
    // Indique si le compte peut se connecter ou non.
    private boolean enabled = true;
    // Date de création du compte.
    private LocalDateTime createdAt = LocalDateTime.now();

    // Getters et setters : ils permettent à Spring, JPA et Thymeleaf de lire/modifier les champs privés.
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
