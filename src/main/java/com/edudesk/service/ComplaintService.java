package com.edudesk.service;

import com.edudesk.dto.ComplaintDTO;
import com.edudesk.entity.Complaint;
import com.edudesk.repository.ComplaintRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

/**
 * ─────────────────────────────────────────────
 * SERVICE = couche métier (business logic).
 *
 * Le service contient TOUTE la logique de l'application :
 *   - Validation des règles métier
 *   - Génération des IDs
 *   - Transformation Entity ↔ DTO
 *   - Appels au Repository pour accéder à la base
 *
 * Le Controller appelle le Service.
 * Le Service appelle le Repository.
 * Le Repository parle à la base de données.
 * ─────────────────────────────────────────────
 *
 * @Service    → Spring gère cette classe (la crée et l'injecte où besoin)
 * @Slf4j      → Lombok génère un logger (log.info, log.debug, log.error)
 * @RequiredArgsConstructor → Lombok génère un constructeur avec les champs final
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ComplaintService {

    // Spring injecte automatiquement le repository (injection de dépendances)
    private final ComplaintRepository complaintRepository;

    // ─────────────────────────────────────────────
    // CRÉER une réclamation
    // ─────────────────────────────────────────────

    @Transactional
    public ComplaintDTO.Response createComplaint(ComplaintDTO.CreateRequest request) {
        log.info("Création d'une réclamation pour l'email : {}", request.getEmail());

        // 1. Générer un ID unique : REC-2025-001
        String newId = generateNextId();

        // 2. Construire l'entité à partir du DTO
        Complaint complaint = new Complaint();
        complaint.setId(newId);
        complaint.setPlatform(request.getPlatform());
        complaint.setCategory(request.getCategory());
        complaint.setStatus("En attente");
        complaint.setComplaintDate(LocalDate.now());
        complaint.setPriority(request.getPriority() != null ? request.getPriority() : "medium");
        complaint.setSubject(request.getSubject());
        complaint.setFirstName(request.getFirstName());
        complaint.setLastName(request.getLastName());
        complaint.setStudentId(request.getStudentId());
        complaint.setEmail(request.getEmail());
        complaint.setDescription(request.getDescription());

        // 3. Sauvegarder en base de données
        Complaint saved = complaintRepository.save(complaint);
        log.info("Réclamation créée avec l'ID : {}", saved.getId());

        // 4. Retourner le DTO de réponse
        return toResponse(saved);
    }

    // ─────────────────────────────────────────────
    // LIRE toutes les réclamations
    // ─────────────────────────────────────────────

    public List<ComplaintDTO.Response> getAllComplaints() {
        log.debug("Récupération de toutes les réclamations");
        return complaintRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────
    // LIRE une réclamation par ID
    // ─────────────────────────────────────────────

    public ComplaintDTO.Response getComplaintById(String id) {
        log.debug("Recherche de la réclamation : {}", id);
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Réclamation introuvable : " + id));
        return toResponse(complaint);
    }

    // ─────────────────────────────────────────────
    // LIRE les réclamations d'un étudiant (par email)
    // ─────────────────────────────────────────────

    public List<ComplaintDTO.Response> getComplaintsByEmail(String email) {
        log.debug("Récupération des réclamations pour l'email : {}", email);
        return complaintRepository.findByEmail(email)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────
    // FILTRER les réclamations (admin dashboard)
    // ─────────────────────────────────────────────

    public List<ComplaintDTO.Response> filterComplaints(String platform, String status, String keyword) {
        List<Complaint> results;

        // Si un mot-clé est fourni, on fait une recherche textuelle
        if (keyword != null && !keyword.isBlank()) {
            results = complaintRepository.searchByKeyword(keyword);
        }
        // Sinon, on filtre par plateforme et/ou statut
        else if (platform != null && !platform.isBlank() && status != null && !status.isBlank()) {
            results = complaintRepository.findByPlatformAndStatus(platform, status);
        } else if (platform != null && !platform.isBlank()) {
            results = complaintRepository.findByPlatform(platform);
        } else if (status != null && !status.isBlank()) {
            results = complaintRepository.findByStatus(status);
        } else {
            results = complaintRepository.findAll();
        }

        return results.stream().map(this::toResponse).collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────
    // METTRE À JOUR le statut (admin uniquement)
    // ─────────────────────────────────────────────

    @Transactional
    public ComplaintDTO.Response updateStatus(String id, ComplaintDTO.UpdateStatusRequest request) {
        log.info("Mise à jour du statut de {} → {}", id, request.getStatus());

        // Vérifier que le statut est valide
        List<String> validStatuses = List.of("En attente", "En cours", "Validé", "Annulé");
        if (!validStatuses.contains(request.getStatus())) {
            throw new IllegalArgumentException("Statut invalide : " + request.getStatus());
        }

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Réclamation introuvable : " + id));

        complaint.setStatus(request.getStatus());
        Complaint updated = complaintRepository.save(complaint);
        return toResponse(updated);
    }

    // ─────────────────────────────────────────────
    // SUPPRIMER une réclamation
    // ─────────────────────────────────────────────

    @Transactional
    public void deleteComplaint(String id) {
        log.info("Suppression de la réclamation : {}", id);
        if (!complaintRepository.existsById(id)) {
            throw new NoSuchElementException("Réclamation introuvable : " + id);
        }
        complaintRepository.deleteById(id);
    }

    // ─────────────────────────────────────────────
    // STATISTIQUES pour le dashboard admin
    // ─────────────────────────────────────────────

    public ComplaintDTO.StatsResponse getStats() {
        ComplaintDTO.StatsResponse stats = new ComplaintDTO.StatsResponse();
        stats.setTotal(complaintRepository.count());
        stats.setPending(complaintRepository.countByStatus("En attente"));
        stats.setInProgress(complaintRepository.countByStatus("En cours"));
        stats.setResolved(complaintRepository.countByStatus("Validé"));
        stats.setCancelled(complaintRepository.countByStatus("Annulé"));
        return stats;
    }

    // ─────────────────────────────────────────────
    // MÉTHODES PRIVÉES (utilitaires internes)
    // ─────────────────────────────────────────────

    /**
     * Génère le prochain ID au format REC-YYYY-NNN.
     * Exemple : REC-2025-005
     */
    private String generateNextId() {
        int currentYear = Year.now().getValue();
        Integer maxSeq = complaintRepository.findMaxSequence();
        int nextSeq = (maxSeq == null ? 0 : maxSeq) + 1;
        return String.format("REC-%d-%03d", currentYear, nextSeq);
    }

    /**
     * Convertit une entité Complaint en DTO de réponse.
     * C'est ce que le frontend reçoit.
     */
    private ComplaintDTO.Response toResponse(Complaint c) {
        ComplaintDTO.Response dto = new ComplaintDTO.Response();
        dto.setId(c.getId());
        dto.setPlatform(c.getPlatform());
        dto.setCategory(c.getCategory());
        dto.setStatus(c.getStatus());
        dto.setDate(c.getComplaintDate() != null ? c.getComplaintDate().toString() : "");
        dto.setPriority(c.getPriority());
        dto.setSubject(c.getSubject());
        dto.setFirstName(c.getFirstName());
        dto.setLastName(c.getLastName());
        dto.setStudentId(c.getStudentId());
        dto.setEmail(c.getEmail());
        dto.setDescription(c.getDescription());
        return dto;
    }
}
