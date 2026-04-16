package com.edudesk.controller;

import com.edudesk.dto.ComplaintDTO;
import com.edudesk.service.ComplaintService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * ─────────────────────────────────────────────
 * CONTROLLER = couche de présentation (API REST).
 *
 * Le controller reçoit les requêtes HTTP du frontend,
 * les délègue au service, et renvoie les réponses HTTP.
 *
 * Il NE contient PAS de logique métier — il appelle juste le service.
 *
 * Toutes les routes commencent par /api/complaints
 * ─────────────────────────────────────────────
 *
 * Annotations importantes :
 *   @RestController  → combine @Controller + @ResponseBody
 *                      (les méthodes retournent du JSON automatiquement)
 *   @RequestMapping  → préfixe de toutes les routes de ce controller
 *   @CrossOrigin     → autorise les requêtes depuis React (localhost:3000)
 */
@RestController
@RequestMapping("/api/complaints")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
@Slf4j
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;

    // ─────────────────────────────────────────────
    // GET /api/complaints
    // Récupère toutes les réclamations (admin dashboard)
    // Peut être filtré avec des paramètres optionnels :
    //   ?platform=Coursera
    //   ?status=En%20attente
    //   ?keyword=certificat
    // ─────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<ComplaintDTO.Response>> getAllComplaints(
            @RequestParam(required = false) String platform,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword
    ) {
        log.debug("GET /api/complaints | platform={}, status={}, keyword={}", platform, status, keyword);

        // Si au moins un filtre est fourni, on filtre
        boolean hasFilter = (platform != null && !platform.isBlank())
                         || (status   != null && !status.isBlank())
                         || (keyword  != null && !keyword.isBlank());

        List<ComplaintDTO.Response> result = hasFilter
                ? complaintService.filterComplaints(platform, status, keyword)
                : complaintService.getAllComplaints();

        return ResponseEntity.ok(result);
    }

    // ─────────────────────────────────────────────
    // GET /api/complaints/stats
    // Statistiques pour le dashboard admin
    // ─────────────────────────────────────────────
    @GetMapping("/stats")
    public ResponseEntity<ComplaintDTO.StatsResponse> getStats() {
        log.debug("GET /api/complaints/stats");
        return ResponseEntity.ok(complaintService.getStats());
    }

    // ─────────────────────────────────────────────
    // GET /api/complaints/by-email?email=xxx@yyy.com
    // Réclamations d'un étudiant (vue "Mes réclamations")
    // ─────────────────────────────────────────────
    @GetMapping("/by-email")
    public ResponseEntity<List<ComplaintDTO.Response>> getByEmail(
            @RequestParam String email
    ) {
        log.debug("GET /api/complaints/by-email?email={}", email);
        return ResponseEntity.ok(complaintService.getComplaintsByEmail(email));
    }

    // ─────────────────────────────────────────────
    // GET /api/complaints/{id}
    // Récupère une réclamation par son ID
    // ─────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<ComplaintDTO.Response> getById(@PathVariable String id) {
        log.debug("GET /api/complaints/{}", id);
        return ResponseEntity.ok(complaintService.getComplaintById(id));
    }

    // ─────────────────────────────────────────────
    // POST /api/complaints
    // Crée une nouvelle réclamation (formulaire étudiant)
    // Corps de la requête : JSON avec tous les champs du formulaire
    // ─────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<ComplaintDTO.Response> createComplaint(
            @Valid @RequestBody ComplaintDTO.CreateRequest request
    ) {
        log.info("POST /api/complaints | platform={}, email={}", request.getPlatform(), request.getEmail());
        ComplaintDTO.Response created = complaintService.createComplaint(request);
        // 201 Created avec la réclamation créée dans le corps
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // ─────────────────────────────────────────────
    // PATCH /api/complaints/{id}/status
    // Met à jour uniquement le statut (admin dashboard)
    // Corps : { "status": "En cours" }
    // ─────────────────────────────────────────────
    @PatchMapping("/{id}/status")
    public ResponseEntity<ComplaintDTO.Response> updateStatus(
            @PathVariable String id,
            @Valid @RequestBody ComplaintDTO.UpdateStatusRequest request
    ) {
        log.info("PATCH /api/complaints/{}/status → {}", id, request.getStatus());
        return ResponseEntity.ok(complaintService.updateStatus(id, request));
    }

    // ─────────────────────────────────────────────
    // DELETE /api/complaints/{id}
    // Supprime une réclamation
    // ─────────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComplaint(@PathVariable String id) {
        log.info("DELETE /api/complaints/{}", id);
        complaintService.deleteComplaint(id);
        // 204 No Content = suppression réussie, pas de corps dans la réponse
        return ResponseEntity.noContent().build();
    }

    // ─────────────────────────────────────────────
    // Gestion des erreurs locales à ce controller
    // ─────────────────────────────────────────────

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<String> handleNotFound(NoSuchElementException ex) {
        log.warn("Ressource introuvable : {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(IllegalArgumentException ex) {
        log.warn("Requête invalide : {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
}
