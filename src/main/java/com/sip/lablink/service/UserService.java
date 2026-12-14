package com.sip.lablink.service;

import com.sip.lablink.entities.Role;
import com.sip.lablink.entities.User;
import com.sip.lablink.repository.RoleRepository;
import com.sip.lablink.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import com.sip.lablink.exceptions.ResourceNotFoundException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @Autowired
    private FileStorageService fileStorageService;

    private static final String DOSSIER_PHOTOS = "photos";
    private static final List<String> IMAGES = List.of("png", "jpg", "jpeg", "webp");

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé : " + email));
    }

    public User register(String prenom, String nom, String email, String password, String tel) {
        // RG1 : un email ne peut servir qu'une fois
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Cet email est déjà utilisé");
        }

        User user = new User();
        user.setPrenom(prenom);
        user.setNom(nom);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setTel(tel);

        // RG2 : un nouvel inscrit est collaborateur
        Set<Role> roles = new HashSet<>();
        roleRepository.findByLibelle("COLLABORATEUR")
            .ifPresent(roles::add);
        user.setRoles(roles);

        User savedUser = userRepository.save(user);

        // BF3 : on prévient l'admin par email
        emailService.notifyAdminNewUser(savedUser);

        return savedUser;
    }

    public Iterable<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé : " + id));
    }

    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé : " + email));
    }

    public void deleteUser(Long id, String emailConnecte) {
        User user = getById(id);
        verifierPasSoiMeme(user, emailConnecte);
        userRepository.delete(user);
        fileStorageService.delete(DOSSIER_PHOTOS, user.getPhoto());
    }

    public User changeRole(Long userId, String newRole, String emailConnecte) {
        User user = getById(userId);
        verifierPasSoiMeme(user, emailConnecte);

        // on refuse un rôle qui n'existe pas, sinon l'utilisateur n'aurait plus aucun rôle
        Role role = roleRepository.findByLibelle(newRole.toUpperCase())
            .orElseThrow(() -> new IllegalArgumentException(
                "Rôle inconnu : " + newRole + " (valeurs possibles : ADMIN, COLLABORATEUR)"));

        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);
        return userRepository.save(user);
    }

    // chaque utilisateur peut changer sa propre photo
    public User uploadPhoto(String email, MultipartFile file) {
        User user = getByEmail(email);
        String nouvellePhoto = fileStorageService.save(file, DOSSIER_PHOTOS, IMAGES);
        fileStorageService.delete(DOSSIER_PHOTOS, user.getPhoto());
        user.setPhoto(nouvellePhoto);
        return userRepository.save(user);
    }

    // on vérifie l'ancien mot de passe pour qu'un token volé ne suffise pas à changer le mot de passe
    public void changePassword(String email, String ancien, String nouveau) {
        User user = getByEmail(email);
        if (!passwordEncoder.matches(ancien, user.getPassword())) {
            throw new IllegalArgumentException("L'ancien mot de passe est incorrect");
        }
        user.setPassword(passwordEncoder.encode(nouveau));
        userRepository.save(user);
    }

    public Resource getPhoto(Long id) {
        return fileStorageService.load(DOSSIER_PHOTOS, getById(id).getPhoto());
    }

    // un admin qui se retire son rôle ou se supprime pourrait bloquer l'application
    private void verifierPasSoiMeme(User user, String emailConnecte) {
        if (user.getEmail().equals(emailConnecte)) {
            throw new IllegalArgumentException("Vous ne pouvez pas modifier ou supprimer votre propre compte ici");
        }
    }
}