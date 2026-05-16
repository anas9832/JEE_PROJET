package com.example.doctoratportal.repository;
// Repository de l'entité DocumentFile.
// Il permet de retrouver les documents liés à un dossier ou à une soutenance.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import com.example.doctoratportal.model.DocumentFile;
import com.example.doctoratportal.model.RegistrationApplication;
import com.example.doctoratportal.model.DefenseRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// Interface Spring Data : les requêtes sont générées automatiquement à partir des noms de méthodes.
// Repository CRUD pour les documents uploadés.
public interface DocumentFileRepository extends JpaRepository<DocumentFile, Long> {
    // Documents liés à un dossier d'inscription précis.
    List<DocumentFile> findByRegistrationApplication(RegistrationApplication application);
    // Documents liés à une demande de soutenance précise.
    List<DocumentFile> findByDefenseRequest(DefenseRequest request);
}
