package com.sip.lablink.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

@Entity
@Table(name = "partenaire")
public class Partenaire {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    @Column(name = "nom")
    private String nom;

    @Column(name = "tel")
    private String tel;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Email invalide")
    @Column(name = "email")
    private String email;

    @Column(name = "adresse")
    private String adresse;

    // nom du fichier image enregistré sur le serveur
    @Column(name = "logo")
    private String logo;

    // supprimer un partenaire supprime aussi ses projets (RG6)
    // @JsonIgnore pour éviter une boucle infinie dans le JSON (partenaire, projets, partenaire...)
    @JsonIgnore
    @OneToMany(mappedBy = "partenaire", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProjetRecherche> projets;

    public Partenaire() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getTel() { return tel; }
    public void setTel(String tel) { this.tel = tel; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public String getLogo() { return logo; }
    public void setLogo(String logo) { this.logo = logo; }
    public List<ProjetRecherche> getProjets() { return projets; }
    public void setProjets(List<ProjetRecherche> projets) { this.projets = projets; }
}