package com.example.doctoratportal.repository;
// Repository de l'entité JuryMember.
// JpaRepository donne déjà les méthodes save, findById, findAll et delete.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import com.example.doctoratportal.model.JuryMember;
import org.springframework.data.jpa.repository.JpaRepository;

// Interface Spring Data : les requêtes sont générées automatiquement à partir des noms de méthodes.
// Repository simple : les méthodes par défaut de JpaRepository suffisent ici.
public interface JuryMemberRepository extends JpaRepository<JuryMember, Long> { }
