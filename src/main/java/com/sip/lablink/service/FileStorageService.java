package com.sip.lablink.service;

import com.sip.lablink.exceptions.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

// Enregistre les fichiers envoyés dans un dossier du serveur (logos, photos, documents)
@Service
public class FileStorageService {

    private final Path racine;

    public FileStorageService(@Value("${lablink.upload.dir:uploads}") String dossier) {
        this.racine = Paths.get(dossier).toAbsolutePath().normalize();
        try {
            Files.createDirectories(racine);
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de créer le dossier d'upload", e);
        }
    }

    // renvoie le nom sous lequel le fichier a été enregistré
    public String save(MultipartFile file, String sousDossier, List<String> extensionsAutorisees) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Le fichier est vide");
        }
        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        if (extension == null || !extensionsAutorisees.contains(extension.toLowerCase())) {
            throw new IllegalArgumentException(
                "Type de fichier non autorisé (acceptés : " + String.join(", ", extensionsAutorisees) + ")");
        }

        // nom unique pour que deux fichiers "logo.png" ne s'écrasent pas
        String nom = UUID.randomUUID() + "." + extension.toLowerCase();
        try {
            Path dossier = racine.resolve(sousDossier);
            Files.createDirectories(dossier);
            Files.copy(file.getInputStream(), dossier.resolve(nom), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Erreur lors de l'enregistrement du fichier", e);
        }
        return nom;
    }

    public Resource load(String sousDossier, String nom) {
        if (nom == null) {
            throw new ResourceNotFoundException("Aucun fichier");
        }
        Path chemin = racine.resolve(sousDossier).resolve(nom).normalize();
        // on refuse les noms du type "../../" qui sortiraient du dossier d'upload
        if (!chemin.startsWith(racine) || !Files.exists(chemin)) {
            throw new ResourceNotFoundException("Fichier introuvable");
        }
        return new FileSystemResource(chemin);
    }

    public void delete(String sousDossier, String nom) {
        if (nom == null) {
            return;
        }
        try {
            Files.deleteIfExists(racine.resolve(sousDossier).resolve(nom).normalize());
        } catch (IOException e) {
            // un ancien fichier qu'on n'arrive pas à supprimer ne doit pas bloquer l'action
        }
    }
}
