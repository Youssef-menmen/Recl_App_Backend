package com.edudesk.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * ─────────────────────────────────────────────
 * ENTITY = représentation d'une table en base de données.
 *
 * Chaque instance de cette classe = une ligne dans la table "complaints".
 * JPA (via Hibernate) se charge de créer la table et de faire les
 * requêtes SQL automatiquement.
 * ─────────────────────────────────────────────
 *
 * Annotations Lombok (évite d'écrire du code répétitif) :
 *   @Data          → génère getters, setters, toString, equals, hashCode
 *   @NoArgsConstructor  → génère un constructeur sans arguments
 *   @AllArgsConstructor → génère un constructeur avec tous les arguments
 */
@Entity
@Table(name = "complaints")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Complaint {

    /**
     * Clé primaire : identifiant unique de la réclamation.
     * Format : REC-2025-001
     * On le génère manuellement côté service (pas d'auto-increment).
     */
    @Id
    @Column(name = "id", length = 20)
    private String id;

    /**
     * Plateforme concernée : "Coursera", "CrossKnowledge" ou "Oracle MyLearn"
     */
    @NotBlank(message = "La plateforme est obligatoire")
    @Column(name = "platform", nullable = false, length = 50)
    private String platform;

    /**
     * Catégorie du problème selon la plateforme choisie
     */
    @NotBlank(message = "La catégorie est obligatoire")
    @Column(name = "category", nullable = false, length = 100)
    private String category;

    /**
     * Statut actuel : "En attente", "En cours", "Validé" ou "Annulé"
     */
    @Column(name = "status", nullable = false, length = 20)
    private String status = "En attente";

    /**
     * Date de soumission de la réclamation (format : YYYY-MM-DD)
     */
    @Column(name = "complaint_date", nullable = false)
    private LocalDate complaintDate;

    /**
     * Priorité : "low", "medium" ou "high"
     */
    @Column(name = "priority", nullable = false, length = 10)
    private String priority = "medium";

    /**
     * Objet résumant le problème en une ligne
     */
    @NotBlank(message = "L'objet est obligatoire")
    @Column(name = "subject", nullable = false, length = 255)
    private String subject;

    /**
     * Informations sur l'étudiant
     */
    @NotBlank(message = "Le prénom est obligatoire")
    @Column(name = "first_name", nullable = false, length = 80)
    private String firstName;

    @NotBlank(message = "Le nom est obligatoire")
    @Column(name = "last_name", nullable = false, length = 80)
    private String lastName;

    @NotBlank(message = "Le numéro étudiant est obligatoire")
    @Column(name = "student_id", nullable = false, length = 30)
    private String studentId;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    @Column(name = "email", nullable = false, length = 120)
    private String email;

    /**
     * Description détaillée du problème
     */
    @NotBlank(message = "La description est obligatoire")
    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;
}
