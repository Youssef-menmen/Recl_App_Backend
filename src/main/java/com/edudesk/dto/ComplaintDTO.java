package com.edudesk.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

/**
 * ─────────────────────────────────────────────
 * DTO = Data Transfer Object
 *
 * Les DTOs sont des objets simples qui servent à :
 *   1. Recevoir les données envoyées par le frontend (Request DTO)
 *   2. Envoyer les données au frontend (Response DTO)
 *
 * Pourquoi ne pas utiliser directement l'entité ?
 *   - Sécurité : éviter d'exposer des champs sensibles
 *   - Flexibilité : le format de l'API peut différer de la base de données
 *   - Validation : on valide les entrées avant de toucher à la base
 * ─────────────────────────────────────────────
 */
public class ComplaintDTO {

    /**
     * DTO de REQUÊTE : données envoyées par le frontend lors de la création.
     * Correspond au formulaire (FormView dans App.js).
     */
    @Data
    public static class CreateRequest {

        @NotBlank(message = "La plateforme est obligatoire")
        private String platform;

        @NotBlank(message = "La catégorie est obligatoire")
        private String category;

        private String priority = "medium";

        @NotBlank(message = "L'objet est obligatoire")
        private String subject;

        @NotBlank(message = "Le prénom est obligatoire")
        private String firstName;

        @NotBlank(message = "Le nom est obligatoire")
        private String lastName;

        @NotBlank(message = "Le numéro étudiant est obligatoire")
        private String studentId;

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Format d'email invalide")
        private String email;

        @NotBlank(message = "La description est obligatoire")
        private String description;
    }

    /**
     * DTO de mise à jour du STATUT uniquement.
     * Utilisé par l'admin depuis le tableau de bord.
     */
    @Data
    public static class UpdateStatusRequest {

        @NotBlank(message = "Le statut est obligatoire")
        private String status;
    }

    /**
     * DTO de RÉPONSE : données renvoyées au frontend.
     * Ce format correspond exactement aux champs utilisés dans App.js.
     */
    @Data
    public static class Response {
        private String id;
        private String platform;
        private String category;
        private String status;
        private String date;         // Format "YYYY-MM-DD" comme dans le frontend
        private String priority;
        private String subject;
        private String firstName;
        private String lastName;
        private String studentId;
        private String email;
        private String description;
    }

    /**
     * DTO pour les statistiques du tableau de bord admin.
     */
    @Data
    public static class StatsResponse {
        private long total;
        private long pending;      // "En attente"
        private long inProgress;   // "En cours"
        private long resolved;     // "Validé"
        private long cancelled;    // "Annulé"
    }
}
