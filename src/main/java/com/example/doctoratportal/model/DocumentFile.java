package com.example.doctoratportal.model;
// Entité qui garde les métadonnées d'un fichier uploadé.
// Le vrai fichier est stocké sur le disque, et cette classe garde ses informations utiles.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import jakarta.persistence.*;
import java.time.LocalDateTime;

// Indique que cette classe sera transformée en table dans la base de données.
@Entity
// Classe modèle qui représente une donnée importante du domaine métier.
public class DocumentFile {
    // Identifiant unique généré automatiquement par la base de données.
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // Utilisateur qui a envoyé le document.
    @ManyToOne(optional = false) private UserAccount owner;
    // Lien vers le dossier d'inscription si le document appartient à un dossier.
    @ManyToOne private RegistrationApplication registrationApplication;
    // Lien vers la soutenance si le document appartient à une demande de soutenance.
    @ManyToOne private DefenseRequest defenseRequest;
    // Type du document affiché à l'utilisateur.
    private String documentType;
    // Nom original du fichier envoyé par l'utilisateur.
    private String originalFilename;
    // Nom réel stocké sur le serveur, avec UUID pour éviter les doublons.
    private String storedFilename;
    // Type MIME du fichier, par exemple application/pdf.
    private String contentType;
    // Taille du fichier en octets.
    private long sizeBytes;
    // Date d'upload du document.
    private LocalDateTime uploadedAt = LocalDateTime.now();
    // Getters et setters : ils permettent à Spring, JPA et Thymeleaf de lire/modifier les champs privés.
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public UserAccount getOwner() { return owner; }
    public void setOwner(UserAccount owner) { this.owner = owner; }
    public RegistrationApplication getRegistrationApplication() { return registrationApplication; }
    public void setRegistrationApplication(RegistrationApplication registrationApplication) { this.registrationApplication = registrationApplication; }
    public DefenseRequest getDefenseRequest() { return defenseRequest; }
    public void setDefenseRequest(DefenseRequest defenseRequest) { this.defenseRequest = defenseRequest; }
    public String getDocumentType() { return documentType; }
    public void setDocumentType(String documentType) { this.documentType = documentType; }
    public String getOriginalFilename() { return originalFilename; }
    public void setOriginalFilename(String originalFilename) { this.originalFilename = originalFilename; }
    public String getStoredFilename() { return storedFilename; }
    public void setStoredFilename(String storedFilename) { this.storedFilename = storedFilename; }
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    public long getSizeBytes() { return sizeBytes; }
    public void setSizeBytes(long sizeBytes) { this.sizeBytes = sizeBytes; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }
}
