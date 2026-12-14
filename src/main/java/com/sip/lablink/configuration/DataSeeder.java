package com.sip.lablink.configuration;

import com.sip.lablink.entities.Partenaire;
import com.sip.lablink.entities.ProjetRecherche;
import com.sip.lablink.entities.Role;
import com.sip.lablink.entities.User;
import com.sip.lablink.repository.PartenaireRepository;
import com.sip.lablink.repository.ProjetRechercheRepository;
import com.sip.lablink.repository.RoleRepository;
import com.sip.lablink.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

// Remplit la base avec des données de démonstration au démarrage.
// Ne touche à rien si les données existent déjà.
// Pour le désactiver : lablink.seed=false dans application.properties
@Component
@ConditionalOnProperty(name = "lablink.seed", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PartenaireRepository partenaireRepository;
    private final ProjetRechercheRepository projetRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(RoleRepository roleRepository, UserRepository userRepository,
                      PartenaireRepository partenaireRepository, ProjetRechercheRepository projetRepository,
                      PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.partenaireRepository = partenaireRepository;
        this.projetRepository = projetRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Role admin = role("ADMIN");
        Role collaborateur = role("COLLABORATEUR");

        // le premier admin n'a plus besoin d'être créé à la main en SQL
        utilisateur("Admin", "LabLink", "admin@lablink.tn", "admin123", "22333444", admin);
        utilisateur("Sarra", "Ben Ali", "collab@lablink.tn", "collab123", "22111222", collaborateur);
        utilisateur("Youssef", "Trabelsi", "youssef@lablink.tn", "youssef123", "55444333", collaborateur);

        if (partenaireRepository.count() > 0) {
            return;
        }

        Partenaire iset = partenaire("ISET Sfax", "74237425", "contact@isetsf.rnu.tn", "Route de Mahdia km 2.5, Sfax");
        Partenaire enis = partenaire("ENIS", "74274088", "contact@enis.tn", "Route de Soukra km 4, Sfax");
        Partenaire cbs = partenaire("Centre de Biotechnologie de Sfax", "74871816", "direction@cbs.rnrt.tn", "Route Sidi Mansour km 6, Sfax");
        Partenaire technopole = partenaire("Technopole de Sfax", "74863000", "info@technopole-sfax.tn", "Route de Tunis km 10, Sfax");
        Partenaire agrinova = partenaire("AgriNova SARL", "74400120", "contact@agrinova.tn", "Zone industrielle Poudrière, Sfax");
        Partenaire medtech = partenaire("MedTech Solutions", "71890450", "rh@medtech-solutions.tn", "Les Berges du Lac, Tunis");
        Partenaire fondation = partenaire("Fondation Recherche & Innovation", "71770300", "appels@fri.org.tn", "Avenue Habib Bourguiba, Tunis");
        Partenaire solaris = partenaire("Solaris Energie", "73222890", "projets@solaris-energie.tn", "Technopole de Sousse");

        projet(iset, "Plateforme IA pour l'orientation des étudiants", 45000, 12,
            "Recommandation de parcours à partir des résultats et des préférences des étudiants.");
        projet(iset, "Laboratoire d'objets connectés", 18000, 8,
            "Bancs de test IoT pour les travaux pratiques et les projets de fin d'études.");
        projet(enis, "Contrôle de qualité par vision artificielle", 72000, 24,
            "Détection automatique de défauts sur une chaîne de production.");
        projet(enis, "Matériaux composites recyclés", 38000, 18,
            "Valorisation des déchets plastiques en matériaux de construction.");
        projet(cbs, "Enzymes pour l'industrie agroalimentaire", 95000, 36,
            "Production d'enzymes thermostables à partir de souches locales.");
        projet(cbs, "Analyse génomique de l'olivier", 60000, 24,
            "Séquençage de variétés tunisiennes résistantes à la sécheresse.");
        projet(technopole, "Incubateur de start-up deeptech", 120000, 36,
            "Accompagnement de projets issus des laboratoires de recherche.");
        projet(agrinova, "Irrigation intelligente", 52000, 18,
            "Capteurs d'humidité et pilotage automatique des vannes d'irrigation.");
        projet(agrinova, "Traçabilité de l'huile d'olive", 27000, 12,
            "Suivi du producteur au consommateur avec QR codes.");
        projet(medtech, "Télésurveillance des patients chroniques", 88000, 24,
            "Application mobile et tableau de bord pour le suivi à distance.");
        projet(medtech, "Aide au diagnostic en radiologie", 110000, 30,
            "Modèle d'apprentissage profond pour repérer les anomalies pulmonaires.");
        projet(fondation, "Bourses doctorales en énergies renouvelables", 150000, 36,
            "Financement de trois thèses en co-tutelle.");
        projet(solaris, "Stockage d'énergie par batteries de seconde vie", 67000, 20,
            "Réutilisation de batteries de véhicules électriques pour le solaire.");
        projet(solaris, "Prévision de production photovoltaïque", 0, 6,
            "Étude préliminaire sans financement, réalisée par des étudiants.");
    }

    private Role role(String libelle) {
        return roleRepository.findByLibelle(libelle)
            .orElseGet(() -> roleRepository.save(new Role(libelle)));
    }

    private void utilisateur(String prenom, String nom, String email, String motDePasse, String tel, Role role) {
        if (userRepository.existsByEmail(email)) {
            return;
        }
        User user = new User();
        user.setPrenom(prenom);
        user.setNom(nom);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(motDePasse));
        user.setTel(tel);
        user.setRoles(new HashSet<>(Set.of(role)));
        userRepository.save(user);
    }

    private Partenaire partenaire(String nom, String tel, String email, String adresse) {
        Partenaire p = new Partenaire();
        p.setNom(nom);
        p.setTel(tel);
        p.setEmail(email);
        p.setAdresse(adresse);
        return partenaireRepository.save(p);
    }

    private void projet(Partenaire partenaire, String libelle, double financement, int duree, String description) {
        ProjetRecherche projet = new ProjetRecherche();
        projet.setPartenaire(partenaire);
        projet.setLibelle(libelle);
        projet.setFinancement(financement);
        projet.setDuree(duree);
        projet.setDescription(description);
        projetRepository.save(projet);
    }
}
