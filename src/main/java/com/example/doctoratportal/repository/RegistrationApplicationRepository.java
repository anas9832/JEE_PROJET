package com.example.doctoratportal.repository;
// Repository de l'entité RegistrationApplication.
// Les méthodes suivent la convention Spring Data pour générer les requêtes automatiquement.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import com.example.doctoratportal.model.ApplicationStatus;
import com.example.doctoratportal.model.RegistrationApplication;
import com.example.doctoratportal.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// Interface Spring Data : les requêtes sont générées automatiquement à partir des noms de méthodes.
// Repository CRUD pour les dossiers d'inscription/réinscription.
public interface RegistrationApplicationRepository extends JpaRepository<RegistrationApplication, Long> {
    // Récupère les dossiers d'un doctorant, les plus récemment modifiés en premier.
    List<RegistrationApplication> findByCandidateOrderByUpdatedAtDesc(UserAccount candidate);
    // Récupère les dossiers affectés à un directeur.
    List<RegistrationApplication> findByDirectorOrderByUpdatedAtDesc(UserAccount director);
    // Récupère les dossiers selon leur statut.
    List<RegistrationApplication> findByStatusOrderByUpdatedAtDesc(ApplicationStatus status);
    // Récupère tous les dossiers pour l'administration.
    List<RegistrationApplication> findAllByOrderByUpdatedAtDesc();
}
