package com.example.doctoratportal.repository;
// Repository de l'entité UserAccount.
// Il est utilisé surtout pour l'authentification et la gestion des rôles.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import com.example.doctoratportal.model.Role;
import com.example.doctoratportal.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

// Interface Spring Data : les requêtes sont générées automatiquement à partir des noms de méthodes.
// Repository CRUD pour les comptes utilisateurs.
public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    // Recherche d'un utilisateur par email, utilisée pour la connexion.
    Optional<UserAccount> findByEmail(String email);
    // Vérifie si un email est déjà utilisé à l'inscription.
    boolean existsByEmail(String email);
    // Récupère les utilisateurs ayant un rôle donné, par exemple les directeurs.
    List<UserAccount> findByRole(Role role);
}
