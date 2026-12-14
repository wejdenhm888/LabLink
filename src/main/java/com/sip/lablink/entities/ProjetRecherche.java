package com.sip.lablink.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

@Entity
@Table(name = "projet_recherche")
public class ProjetRecherche {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotBlank(message = "Le libellé est obligatoire")
    @Column(name = "libelle")
    private String libelle;

    @PositiveOrZero(message = "Le financement doit être un montant positif ou nul")
    @Column(name = "financement")
    private Double financement;

    @Positive(message = "La durée doit être un nombre de mois strictement positif")
    @Column(name = "duree")
    private Integer duree;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @ManyToOne
    @JoinColumn(name = "partenaire_id")
    private Partenaire partenaire;

    // fichier joint (convention, rapport...) : nom sur le serveur et nom d'origine
    @Column(name = "document")
    private String document;

    @Column(name = "document_nom")
    private String documentNom;

    public ProjetRecherche() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
    public Double getFinancement() { return financement; }
    public void setFinancement(Double financement) { this.financement = financement; }
    public Integer getDuree() { return duree; }
    public void setDuree(Integer duree) { this.duree = duree; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Partenaire getPartenaire() { return partenaire; }
    public void setPartenaire(Partenaire partenaire) { this.partenaire = partenaire; }
    public String getDocument() { return document; }
    public void setDocument(String document) { this.document = document; }
    public String getDocumentNom() { return documentNom; }
    public void setDocumentNom(String documentNom) { this.documentNom = documentNom; }
}