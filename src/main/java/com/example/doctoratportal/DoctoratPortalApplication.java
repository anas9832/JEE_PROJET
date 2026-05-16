package com.example.doctoratportal;
// Fichier principal de l'application.
// C'est ici que Spring Boot démarre le projet et charge toute la configuration.

// Imports utilisés par ce fichier pour accéder aux classes Spring, JPA ou du projet.
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Annotation qui indique que c'est une application Spring Boot complète.
@SpringBootApplication
// Classe principale générée pour démarrer le serveur web.
public class DoctoratPortalApplication {
    // Méthode main appelée quand on lance le projet.
    public static void main(String[] args) {
        // Démarre Spring Boot, crée le contexte Spring et lance Tomcat sur le port configuré.
        SpringApplication.run(DoctoratPortalApplication.class, args);
    }
}
