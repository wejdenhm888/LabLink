package com.sip.lablink.service;

import com.sip.lablink.entities.Partenaire;
import com.sip.lablink.entities.ProjetRecherche;
import com.sip.lablink.exceptions.ResourceNotFoundException;
import com.sip.lablink.repository.ProjetRechercheRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@Service
public class ProjetRechercheService {

    public static final String DOSSIER_DOCUMENTS = "documents";
    private static final List<String> DOCUMENTS = List.of("pdf", "doc", "docx");

    @Autowired
    private ProjetRechercheRepository projetRepository;

    @Autowired
    private PartenaireService partenaireService;

    @Autowired
    private FileStorageService fileStorageService;

    public List<ProjetRecherche> getAllProjets() {
        return (List<ProjetRecherche>) projetRepository.findAll();
    }

    public List<ProjetRecherche> getProjetsByPartenaire(Long partenaireId) {
        return projetRepository.findByPartenaireId(partenaireId);
    }

    public ProjetRecherche getProjetById(Long id) {
        return projetRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Projet non trouvé : " + id));
    }

    public ProjetRecherche saveProjet(Long partenaireId, ProjetRecherche projet) {
        Partenaire partenaire = partenaireService.getPartenaireById(partenaireId);
        projet.setPartenaire(partenaire);
        // le document s'envoie à part, avec uploadDocument
        projet.setDocument(null);
        projet.setDocumentNom(null);
        return projetRepository.save(projet);
    }

    public ProjetRecherche updateProjet(Long id, ProjetRecherche details) {
        ProjetRecherche projet = getProjetById(id);
        projet.setLibelle(details.getLibelle());
        projet.setFinancement(details.getFinancement());
        projet.setDuree(details.getDuree());
        projet.setDescription(details.getDescription());
        return projetRepository.save(projet);
    }

    public void deleteProjet(Long id) {
        ProjetRecherche projet = getProjetById(id);
        projetRepository.delete(projet);
        fileStorageService.delete(DOSSIER_DOCUMENTS, projet.getDocument());
    }

    // RG7 : le collaborateur peut ajouter un document, mais seul l'admin peut remplacer celui qui existe
    public ProjetRecherche uploadDocument(Long id, MultipartFile file, boolean isAdmin) {
        ProjetRecherche projet = getProjetById(id);
        if (projet.getDocument() != null && !isAdmin) {
            throw new AccessDeniedException("Seul l'admin peut remplacer un document");
        }
        String nouveau = fileStorageService.save(file, DOSSIER_DOCUMENTS, DOCUMENTS);
        fileStorageService.delete(DOSSIER_DOCUMENTS, projet.getDocument());
        projet.setDocument(nouveau);
        projet.setDocumentNom(file.getOriginalFilename());
        return projetRepository.save(projet);
    }

    public Resource getDocument(Long id) {
        return fileStorageService.load(DOSSIER_DOCUMENTS, getProjetById(id).getDocument());
    }

    public ProjetRecherche deleteDocument(Long id) {
        ProjetRecherche projet = getProjetById(id);
        fileStorageService.delete(DOSSIER_DOCUMENTS, projet.getDocument());
        projet.setDocument(null);
        projet.setDocumentNom(null);
        return projetRepository.save(projet);
    }
}
