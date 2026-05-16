package com.example.doctoratportal.repository;
// Repository de l'entité DefenseRequest.
// Il sert à récupérer les demandes de soutenance selon le candidat, le directeur ou la date.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import com.example.doctoratportal.model.DefenseRequest;
import com.example.doctoratportal.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// Interface Spring Data : les requêtes sont générées automatiquement à partir des noms de méthodes.
// Repository CRUD pour les demandes de soutenance.
public interface DefenseRequestRepository extends JpaRepository<DefenseRequest, Long> {
    // Récupère les soutenances d'un doctorant, les plus récentes d'abord.
    List<DefenseRequest> findByCandidateOrderByRequestedAtDesc(UserAccount candidate);
    // Récupère les soutenances suivies par un directeur.
    List<DefenseRequest> findByDirectorOrderByRequestedAtDesc(UserAccount director);
    // Récupère toutes les soutenances pour l'administration.
    List<DefenseRequest> findAllByOrderByRequestedAtDesc();
}
