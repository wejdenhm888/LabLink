package com.sip.lablink.service;

import com.sip.lablink.entities.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    // adresse de l'admin (sinon on utilise le compte Gmail configuré)
    @Value("${lablink.admin.email:${spring.mail.username}}")
    private String adminEmail;

    public void notifyAdminNewUser(User newUser) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(adminEmail);
        message.setSubject("Nouveau collaborateur inscrit - LabLink");
        message.setText(
            "Un nouveau collaborateur vient de s'inscrire :\n\n" +
            "Nom : " + newUser.getPrenom() + " " + newUser.getNom() + "\n" +
            "Email : " + newUser.getEmail() + "\n" +
            "Téléphone : " + newUser.getTel() + "\n\n" +
            "Connectez-vous à LabLink pour gérer ses accès."
        );

        try {
            mailSender.send(message);
        } catch (Exception e) {
            // si l'email ne part pas, l'inscription continue quand même
            System.err.println("Impossible d'envoyer l'email : " + e.getMessage());
        }
    }
}