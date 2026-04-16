package com.edudesk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée de l'application Spring Boot.
 *
 * @SpringBootApplication est une annotation "tout-en-un" qui active :
 *   - @Configuration      : cette classe peut définir des beans Spring
 *   - @EnableAutoConfiguration : Spring Boot configure automatiquement les composants
 *   - @ComponentScan      : Spring scanne les sous-packages pour trouver les composants
 */
@SpringBootApplication
public class EdudeskApplication {

    public static void main(String[] args) {
        SpringApplication.run(EdudeskApplication.class, args);
        System.out.println("✅ EduDesk Backend démarré !");
        System.out.println("📡 API disponible sur : http://localhost:8080/api");
        System.out.println("🗄️  Console H2        : http://localhost:8080/h2-console");
    }
}
