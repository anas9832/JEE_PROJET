package com.example.doctoratportal.model;
// Entité qui représente un membre proposé dans le jury de soutenance.
// Chaque membre est lié à une demande de soutenance précise.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import jakarta.persistence.*;

// Indique que cette classe sera transformée en table dans la base de données.
@Entity
// Classe modèle qui représente une donnée importante du domaine métier.
public class JuryMember {
    // Identifiant unique généré automatiquement par la base de données.
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // Nom complet du membre de jury.
    private String fullName;
    // Université ou établissement du membre.
    private String institution;
    // Rôle du membre dans le jury : président, rapporteur, examinateur, etc.
    private String roleInJury;
    // Soutenance à laquelle ce membre est rattaché.
    @ManyToOne(optional = false) private DefenseRequest defenseRequest;
    // Getters et setters : ils permettent à Spring, JPA et Thymeleaf de lire/modifier les champs privés.
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getInstitution() { return institution; }
    public void setInstitution(String institution) { this.institution = institution; }
    public String getRoleInJury() { return roleInJury; }
    public void setRoleInJury(String roleInJury) { this.roleInJury = roleInJury; }
    public DefenseRequest getDefenseRequest() { return defenseRequest; }
    public void setDefenseRequest(DefenseRequest defenseRequest) { this.defenseRequest = defenseRequest; }
}
