package com.edudesk.repository;

import com.edudesk.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ─────────────────────────────────────────────
 * REPOSITORY = couche d'accès aux données.
 *
 * En héritant de JpaRepository<Complaint, String>, Spring génère
 * automatiquement les requêtes SQL de base :
 *   - findAll()          → SELECT * FROM complaints
 *   - findById(id)       → SELECT * FROM complaints WHERE id = ?
 *   - save(complaint)    → INSERT ou UPDATE
 *   - deleteById(id)     → DELETE FROM complaints WHERE id = ?
 *   - count()            → SELECT COUNT(*) FROM complaints
 *
 * On peut aussi écrire des méthodes personnalisées, Spring les traduit
 * en SQL selon leur nom (convention de nommage).
 * ─────────────────────────────────────────────
 *
 * JpaRepository<Complaint, String> :
 *   - Complaint = type de l'entité
 *   - String    = type de la clé primaire (notre id "REC-2024-001")
 */
@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, String> {

    /**
     * Récupère toutes les réclamations d'un étudiant par son email.
     * Spring traduit automatiquement cette méthode en :
     * SELECT * FROM complaints WHERE email = ?
     */
    List<Complaint> findByEmail(String email);

    /**
     * Filtre par statut.
     * SELECT * FROM complaints WHERE status = ?
     */
    List<Complaint> findByStatus(String status);

    /**
     * Filtre par plateforme.
     * SELECT * FROM complaints WHERE platform = ?
     */
    List<Complaint> findByPlatform(String platform);

    /**
     * Filtre par plateforme ET statut.
     */
    List<Complaint> findByPlatformAndStatus(String platform, String status);

    /**
     * Compte les réclamations par statut (pour les statistiques du dashboard).
     */
    long countByStatus(String status);

    /**
     * Recherche par mot-clé dans l'objet, l'ID ou le nom de l'étudiant.
     * Ici on utilise une requête JPQL (Java Persistence Query Language),
     * similaire au SQL mais orientée objet.
     */
    @Query("SELECT c FROM Complaint c WHERE " +
           "LOWER(c.subject) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.id) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(CONCAT(c.firstName, ' ', c.lastName)) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Complaint> searchByKeyword(@Param("keyword") String keyword);

    /**
     * Compte le nombre total de réclamations (utilisé pour générer les IDs).
     */
    @Query("SELECT COALESCE(MAX(CAST(SUBSTRING(c.id, 10) AS int)), 0) FROM Complaint c WHERE c.id LIKE 'REC-____-%'")
    Integer findMaxSequence();
}
