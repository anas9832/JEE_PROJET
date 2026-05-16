package com.example.doctoratportal.repository;
// Repository de l'entité Campaign.
// Il fournit les opérations de base en base de données et une recherche personnalisée.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import com.example.doctoratportal.model.Campaign;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// Interface Spring Data : les requêtes sont générées automatiquement à partir des noms de méthodes.
// JpaRepository donne les opérations CRUD pour Campaign avec un id de type Long.
public interface CampaignRepository extends JpaRepository<Campaign, Long> {
    // Récupère les campagnes actives, de la fermeture la plus récente à la plus ancienne.
    List<Campaign> findByActiveTrueOrderByClosingDateDesc();
}
