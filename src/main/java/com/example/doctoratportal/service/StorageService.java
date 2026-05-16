package com.example.doctoratportal.service;
// Service de gestion des fichiers déposés.
// Il contrôle le format, sauvegarde le fichier et garde ses informations en base.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import com.example.doctoratportal.model.*;
import com.example.doctoratportal.repository.DocumentFileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import java.util.Set;
import java.util.UUID;

// Service Spring qui peut être injecté dans les contrôleurs.
@Service
public class StorageService {
    // Liste blanche des formats autorisés pour éviter les fichiers dangereux.
    private static final Set<String> ALLOWED = Set.of("application/pdf", "image/jpeg", "image/png", "image/jpg");
    // Chemin du dossier où les fichiers seront stockés physiquement.
    private final Path uploadRoot;
    // Repository pour sauvegarder les informations du fichier en base.
    private final DocumentFileRepository files;

    // Le dossier d'upload vient de application.properties, avec uploads comme valeur par défaut.
    public StorageService(@Value("${app.upload-dir:uploads}") String uploadDir, DocumentFileRepository files) throws IOException {
        // Convertit le chemin en chemin absolu propre.
        this.uploadRoot = Path.of(uploadDir).toAbsolutePath().normalize();
        this.files = files;
        // Crée le dossier uploads s'il n'existe pas encore.
        Files.createDirectories(uploadRoot);
    }

    // Méthode qui sauvegarde un fichier et crée son enregistrement DocumentFile.
    public DocumentFile store(MultipartFile file, String type, UserAccount owner, RegistrationApplication app, DefenseRequest defense) throws IOException {
        // Si aucun fichier n'a été envoyé, on ne fait rien.
        if (file == null || file.isEmpty()) return null;
        // Récupère le type MIME du fichier et le met en minuscules pour comparer facilement.
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
        // Refuse les extensions/formats non autorisés.
        if (!ALLOWED.contains(contentType)) throw new IllegalArgumentException("Format refusé. Utilisez PDF, JPG ou PNG.");
        // Nettoie le nom original pour éviter les chemins suspects.
        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "document" : file.getOriginalFilename());
        // Ajoute un UUID pour éviter les collisions entre fichiers avec le même nom.
        String stored = UUID.randomUUID() + "-" + original.replaceAll("[^a-zA-Z0-9._-]", "_");
        // Copie le contenu du fichier dans le dossier uploads.
        Files.copy(file.getInputStream(), uploadRoot.resolve(stored));
        // Création des métadonnées qui seront enregistrées en base.
        DocumentFile doc = new DocumentFile();
        // Type métier du document : CV, diplôme, manuscrit, etc.
        doc.setDocumentType(type);
        // Utilisateur propriétaire du fichier.
        doc.setOwner(owner);
        // Lien optionnel vers un dossier d'inscription.
        doc.setRegistrationApplication(app);
        // Lien optionnel vers une demande de soutenance.
        doc.setDefenseRequest(defense);
        doc.setOriginalFilename(original);
        doc.setStoredFilename(stored);
        doc.setContentType(contentType);
        doc.setSizeBytes(file.getSize());
        // Enregistre les métadonnées et retourne le document sauvegardé.
        return files.save(doc);
    }

    // Méthode qui recharge un fichier stocké pour le téléchargement.
    public Resource load(DocumentFile doc) throws IOException {
        // Reconstruit le chemin complet à partir du nom stocké.
        Path file = uploadRoot.resolve(doc.getStoredFilename()).normalize();
        // Transforme le fichier en Resource lisible par Spring MVC.
        Resource resource = new UrlResource(file.toUri());
        // Vérifie que le fichier existe réellement et peut être lu.
        if (!resource.exists() || !resource.isReadable()) {
            // Erreur claire si le fichier n'est plus présent sur le disque.
            throw new IOException("Document introuvable");
        }
        // Retourne la ressource au contrôleur de téléchargement.
        return resource;
    }
}
