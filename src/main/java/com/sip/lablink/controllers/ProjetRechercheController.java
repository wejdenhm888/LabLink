package com.sip.lablink.controllers;

import com.sip.lablink.entities.ProjetRecherche;
import com.sip.lablink.service.ProjetRechercheService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ProjetRechercheController {

    @Autowired
    private ProjetRechercheService projetService;

    @GetMapping("/projets")
    public List<ProjetRecherche> getAllProjets() {
        return projetService.getAllProjets();
    }

    @GetMapping("/projets/{id}")
    public ResponseEntity<ProjetRecherche> getProjetById(@PathVariable Long id) {
        return ResponseEntity.ok(projetService.getProjetById(id));
    }

    @GetMapping("/partenaires/{partenaireId}/projets")
    public List<ProjetRecherche> getProjetsByPartenaire(@PathVariable Long partenaireId) {
        return projetService.getProjetsByPartenaire(partenaireId);
    }

    @PostMapping("/partenaires/{partenaireId}/projets")
    @PreAuthorize("hasAnyRole('ADMIN', 'COLLABORATEUR')")
    public ResponseEntity<ProjetRecherche> createProjet(
            @PathVariable Long partenaireId,
            @Valid @RequestBody ProjetRecherche projet) {
        ProjetRecherche saved = projetService.saveProjet(partenaireId, projet);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/projets/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProjetRecherche> updateProjet(
            @PathVariable Long id,
            @Valid @RequestBody ProjetRecherche details) {
        return ResponseEntity.ok(projetService.updateProjet(id, details));
    }

    @DeleteMapping("/projets/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProjet(@PathVariable Long id) {
        projetService.deleteProjet(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/projets/{id}/document")
    @PreAuthorize("hasAnyRole('ADMIN', 'COLLABORATEUR')")
    public ResponseEntity<ProjetRecherche> uploadDocument(@PathVariable Long id,
                                                          @RequestParam("file") MultipartFile file,
                                                          Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return ResponseEntity.ok(projetService.uploadDocument(id, file, isAdmin));
    }

    // "attachment" : le navigateur télécharge le fichier avec son nom d'origine
    @GetMapping("/projets/{id}/document")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long id) {
        ProjetRecherche projet = projetService.getProjetById(id);
        Resource document = projetService.getDocument(id);
        String nom = projet.getDocumentNom() != null ? projet.getDocumentNom() : "document";
        return ResponseEntity.ok()
            .contentType(MediaTypeFactory.getMediaType(nom).orElse(MediaType.APPLICATION_OCTET_STREAM))
            .header(HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment().filename(nom, StandardCharsets.UTF_8).build().toString())
            .body(document);
    }

    @DeleteMapping("/projets/{id}/document")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProjetRecherche> deleteDocument(@PathVariable Long id) {
        return ResponseEntity.ok(projetService.deleteDocument(id));
    }
}