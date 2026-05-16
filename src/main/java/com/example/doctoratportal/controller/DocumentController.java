package com.example.doctoratportal.controller;
// Contrôleur de téléchargement des documents.
// Il vérifie les droits avant de laisser consulter un fichier déposé.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import com.example.doctoratportal.model.DocumentFile;
import com.example.doctoratportal.model.Role;
import com.example.doctoratportal.model.UserAccount;
import com.example.doctoratportal.repository.DocumentFileRepository;
import com.example.doctoratportal.service.CurrentUserService;
import com.example.doctoratportal.service.StorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Contrôleur MVC utilisé ici pour retourner une réponse fichier.
@Controller
public class DocumentController {
    // Repository pour retrouver les informations du document demandé.
    private final DocumentFileRepository documents;
    // Service pour connaître l'utilisateur qui demande le téléchargement.
    private final CurrentUserService currentUser;
    // Service qui charge le fichier réel depuis le dossier uploads.
    private final StorageService storage;

    // Injection des dépendances nécessaires au téléchargement.
    public DocumentController(DocumentFileRepository documents, CurrentUserService currentUser, StorageService storage) {
        this.documents = documents;
        this.currentUser = currentUser;
        this.storage = storage;
    }

    // URL sécurisée pour télécharger un document par son identifiant.
    @GetMapping("/documents/{id}/download")
    // ResponseEntity permet de contrôler le type de contenu et les headers HTTP.
    public ResponseEntity<Resource> download(@PathVariable Long id) throws Exception {
        // Récupère les métadonnées du document demandé.
        DocumentFile doc = documents.findById(id).orElseThrow();
        // Récupère l'utilisateur connecté pour vérifier ses droits.
        UserAccount me = currentUser.get();
        // Vrai si le document appartient directement à l'utilisateur connecté.
        boolean owner = doc.getOwner() != null && doc.getOwner().getId().equals(me.getId());
        // L'administrateur peut consulter tous les documents.
        boolean admin = me.getRole() == Role.ADMIN;
        // Vrai si le directeur est responsable du dossier d'inscription lié au document.
        boolean directorForRegistration = doc.getRegistrationApplication() != null && doc.getRegistrationApplication().getDirector() != null && doc.getRegistrationApplication().getDirector().getId().equals(me.getId());
        // Vrai si le directeur est responsable de la soutenance liée au document.
        boolean directorForDefense = doc.getDefenseRequest() != null && doc.getDefenseRequest().getDirector() != null && doc.getDefenseRequest().getDirector().getId().equals(me.getId());
        // Si aucune condition d'accès n'est vérifiée, le téléchargement est bloqué.
        if (!owner && !admin && !directorForRegistration && !directorForDefense) {
            // Retourne une réponse HTTP 403 sans fichier.
            return ResponseEntity.status(403).build();
        }
        // Charge le fichier depuis le stockage local.
        Resource resource = storage.load(doc);
        // Réponse HTTP 200 avec le fichier dans le corps de la réponse.
        return ResponseEntity.ok()
                // Définit le type MIME pour que le navigateur comprenne le format.
                .contentType(MediaType.parseMediaType(doc.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + doc.getOriginalFilename().replace("\"", "") + "\"")
                // Envoie le contenu du fichier au navigateur.
                .body(resource);
    }
}
