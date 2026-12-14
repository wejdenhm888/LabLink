package com.sip.lablink.controllers;

import com.sip.lablink.dto.ImportResultat;
import com.sip.lablink.entities.Partenaire;
import com.sip.lablink.service.PartenaireService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api/partenaires")
public class PartenaireController {

    @Autowired
    private PartenaireService partenaireService;

    @GetMapping
    public List<Partenaire> getAllPartenaires() {
        return partenaireService.getAllPartenaires();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Partenaire> getPartenaireById(@PathVariable Long id) {
        Partenaire partenaire = partenaireService.getPartenaireById(id);
        return ResponseEntity.ok(partenaire);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COLLABORATEUR')")
    public ResponseEntity<Partenaire> createPartenaire(@Valid @RequestBody Partenaire partenaire) {
        Partenaire saved = partenaireService.savePartenaire(partenaire);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Partenaire> updatePartenaire(
            @PathVariable Long id,
            @Valid @RequestBody Partenaire partenaireDetails) {
        Partenaire updated = partenaireService.updatePartenaire(id, partenaireDetails);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletePartenaire(@PathVariable Long id) {
        partenaireService.deletePartenaire(id);
        return ResponseEntity.ok().build();
    }

    // importer = ajouter des partenaires, donc permis au collaborateur (RG7)
    @PostMapping("/import")
    @PreAuthorize("hasAnyRole('ADMIN', 'COLLABORATEUR')")
    public ResponseEntity<ImportResultat> importCsv(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(partenaireService.importCsv(file));
    }

    // changer le logo = modifier le partenaire, donc admin seulement (RG7)
    @PostMapping("/{id}/logo")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Partenaire> uploadLogo(@PathVariable Long id,
                                                 @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(partenaireService.uploadLogo(id, file));
    }

    @GetMapping("/{id}/logo")
    public ResponseEntity<Resource> getLogo(@PathVariable Long id) {
        Resource logo = partenaireService.getLogo(id);
        MediaType type = MediaTypeFactory.getMediaType(logo).orElse(MediaType.APPLICATION_OCTET_STREAM);
        return ResponseEntity.ok().contentType(type).body(logo);
    }
}