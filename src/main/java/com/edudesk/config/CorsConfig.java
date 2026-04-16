package com.edudesk.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

/**
 * ─────────────────────────────────────────────
 * CONFIGURATION CORS (Cross-Origin Resource Sharing)
 *
 * Par défaut, un navigateur bloque les requêtes entre différents domaines.
 * Ex : React tourne sur localhost:3000, Spring sur localhost:8080
 *      → le navigateur bloquerait les appels API !
 *
 * Cette configuration autorise React à communiquer avec Spring Boot.
 * ─────────────────────────────────────────────
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();

        // Origines autorisées (adresses de votre frontend React)
        config.setAllowedOrigins(List.of(
            "http://localhost:3000",  // Create React App
            "http://localhost:5173",  // Vite
            "http://127.0.0.1:3000",
            "http://127.0.0.1:5173"
        ));

        // Méthodes HTTP autorisées
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        // En-têtes autorisés dans les requêtes
        config.setAllowedHeaders(List.of("*"));

        // Autoriser l'envoi de cookies (si nécessaire plus tard)
        config.setAllowCredentials(true);

        // Durée de mise en cache de la réponse CORS (en secondes)
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // Appliquer cette configuration à toutes les routes /api/**
        source.registerCorsConfiguration("/api/**", config);
        // Et aussi à la console H2
        source.registerCorsConfiguration("/h2-console/**", config);

        return new CorsFilter(source);
    }
}
