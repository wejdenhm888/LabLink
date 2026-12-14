package com.sip.lablink.controllers;

import com.sip.lablink.dto.AuthResponse;
import com.sip.lablink.dto.LoginRequest;
import com.sip.lablink.dto.RegisterRequest;
import com.sip.lablink.entities.User;
import com.sip.lablink.service.JwtService;
import com.sip.lablink.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        try {
            User user = userService.register(
                request.getPrenom(),
                request.getNom(),
                request.getEmail(),
                request.getPassword(),
                request.getTel()
            );
            String token = jwtService.generateToken(user);
            String role = user.getRoles().iterator().next().getLibelle();
            return ResponseEntity.ok(new AuthResponse(token, user.getEmail(), role));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            User user = (User) userService.loadUserByUsername(request.getEmail());
            String token = jwtService.generateToken(user);
            String role = user.getRoles().iterator().next().getLibelle();
            return ResponseEntity.ok(new AuthResponse(token, user.getEmail(), role));
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Email ou mot de passe incorrect");
        }
    }
}