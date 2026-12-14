package com.sip.lablink.service;

import com.sip.lablink.dto.ImportResultat;
import com.sip.lablink.entities.Partenaire;
import com.sip.lablink.exceptions.ResourceNotFoundException;
import com.sip.lablink.repository.PartenaireRepository;
import com.sip.lablink.repository.ProjetRechercheRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PartenaireService {

    private static final String DOSSIER_LOGOS = "logos";
    private static final List<String> IMAGES = List.of("png", "jpg", "jpeg", "webp");

    @Autowired
    private PartenaireRepository partenaireRepository;

    @Autowired
    private ProjetRechercheRepository projetRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private Validator validator;

    public List<Partenaire> getAllPartenaires() {
        return (List<Partenaire>) partenaireRepository.findAll();
    }

    public Partenaire getPartenaireById(Long id) {
        return partenaireRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Partenaire non trouvé : " + id));
    }

    public Partenaire savePartenaire(Partenaire partenaire) {
        // le logo s'envoie à part, avec uploadLogo
        partenaire.setLogo(null);
        return partenaireRepository.save(partenaire);
    }

    public Partenaire updatePartenaire(Long id, Partenaire partenaireDetails) {
        Partenaire partenaire = getPartenaireById(id);
        partenaire.setNom(partenaireDetails.getNom());
        partenaire.setTel(partenaireDetails.getTel());
        partenaire.setEmail(partenaireDetails.getEmail());
        partenaire.setAdresse(partenaireDetails.getAdresse());
        return partenaireRepository.save(partenaire);
    }

    public void deletePartenaire(Long id) {
        Partenaire partenaire = getPartenaireById(id);
        // on garde les noms des fichiers avant que la cascade (RG6) ne supprime les projets
        List<String> documents = projetRepository.findByPartenaireId(id).stream()
            .map(p -> p.getDocument())
            .collect(Collectors.toList());

        partenaireRepository.delete(partenaire);

        fileStorageService.delete(DOSSIER_LOGOS, partenaire.getLogo());
        documents.forEach(doc -> fileStorageService.delete(ProjetRechercheService.DOSSIER_DOCUMENTS, doc));
    }

    public Partenaire uploadLogo(Long id, MultipartFile file) {
        Partenaire partenaire = getPartenaireById(id);
        String nouveauLogo = fileStorageService.save(file, DOSSIER_LOGOS, IMAGES);
        // on remplace l'ancien logo
        fileStorageService.delete(DOSSIER_LOGOS, partenaire.getLogo());
        partenaire.setLogo(nouveauLogo);
        return partenaireRepository.save(partenaire);
    }

    public Resource getLogo(Long id) {
        return fileStorageService.load(DOSSIER_LOGOS, getPartenaireById(id).getLogo());
    }

    // Fichier CSV avec une ligne d'en-tête : nom;tel;email;adresse
    // Les lignes correctes sont enregistrées, les autres sont renvoyées avec leur erreur
    public ImportResultat importCsv(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Le fichier est vide");
        }
        String nomFichier = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        if (!nomFichier.endsWith(".csv")) {
            throw new IllegalArgumentException("Le fichier doit être au format .csv");
        }

        int importes = 0;
        List<String> erreurs = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new StringReader(lireTexte(file)))) {

            String entete = reader.readLine();
            if (entete == null) {
                throw new IllegalArgumentException("Le fichier est vide");
            }
            // Excel en français sépare par ";", les autres outils par ","
            char separateur = entete.contains(";") ? ';' : ',';

            String ligne;
            int numero = 1;
            while ((ligne = reader.readLine()) != null) {
                numero++;
                if (ligne.isBlank()) {
                    continue;
                }
                List<String> colonnes = decouper(ligne, separateur);

                Partenaire p = new Partenaire();
                p.setNom(colonne(colonnes, 0));
                p.setTel(colonne(colonnes, 1));
                p.setEmail(colonne(colonnes, 2));
                p.setAdresse(colonne(colonnes, 3));

                // mêmes règles que le formulaire (@NotBlank, @Email)
                Set<ConstraintViolation<Partenaire>> violations = validator.validate(p);
                if (violations.isEmpty()) {
                    partenaireRepository.save(p);
                    importes++;
                } else {
                    String messages = violations.stream()
                        .map(ConstraintViolation::getMessage)
                        .collect(Collectors.joining(", "));
                    erreurs.add("Ligne " + numero + " : " + messages);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de lire le fichier", e);
        }
        return new ImportResultat(importes, erreurs);
    }

    // Excel enregistre souvent ses CSV en Windows-1252 et non en UTF-8 :
    // on essaie UTF-8, et si le fichier n'en est pas, on le relit en Windows-1252 (sinon "Gabès" devient illisible)
    private String lireTexte(MultipartFile file) throws IOException {
        byte[] octets = file.getBytes();
        try {
            return StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(octets))
                .toString();
        } catch (CharacterCodingException e) {
            return new String(octets, Charset.forName("windows-1252"));
        }
    }

    private String colonne(List<String> colonnes, int index) {
        if (index >= colonnes.size()) {
            return null;
        }
        String valeur = colonnes.get(index).trim();
        return valeur.isEmpty() ? null : valeur;
    }

    // découpe une ligne en tenant compte des guillemets : "Route Matar, Sfax" reste une seule colonne
    private List<String> decouper(String ligne, char separateur) {
        List<String> colonnes = new ArrayList<>();
        StringBuilder courante = new StringBuilder();
        boolean entreGuillemets = false;
        for (char c : ligne.toCharArray()) {
            if (c == '"') {
                entreGuillemets = !entreGuillemets;
            } else if (c == separateur && !entreGuillemets) {
                colonnes.add(courante.toString());
                courante.setLength(0);
            } else {
                courante.append(c);
            }
        }
        colonnes.add(courante.toString());
        // le BOM ajouté par Excel au début du fichier ne doit pas faire partie du nom
        if (!colonnes.isEmpty()) {
            colonnes.set(0, colonnes.get(0).replace("﻿", ""));
        }
        return colonnes;
    }
}
