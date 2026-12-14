package com.sip.lablink.controllers;

import com.sip.lablink.dto.ChangePasswordRequest;
import com.sip.lablink.entities.User;
import jakarta.validation.Valid;
import com.sip.lablink.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Iterable<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    // authentication.getName() = l'email de l'utilisateur connecté (lu dans le token)
    @GetMapping("/me")
    public ResponseEntity<User> getMe(Authentication authentication) {
        return ResponseEntity.ok(userService.getByEmail(authentication.getName()));
    }

    @PostMapping("/me/photo")
    public ResponseEntity<User> uploadMyPhoto(Authentication authentication,
                                              @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(userService.uploadPhoto(authentication.getName(), file));
    }

    @PutMapping("/me/password")
    public ResponseEntity<Void> changeMyPassword(Authentication authentication,
                                                 @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(authentication.getName(), request.getAncien(), request.getNouveau());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/photo")
    public ResponseEntity<Resource> getPhoto(@PathVariable Long id) {
        Resource photo = userService.getPhoto(id);
        MediaType type = MediaTypeFactory.getMediaType(photo).orElse(MediaType.APPLICATION_OCTET_STREAM);
        return ResponseEntity.ok().contentType(type).body(photo);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id, Authentication authentication) {
        userService.deleteUser(id, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> changeRole(
            @PathVariable Long id,
            @RequestParam String role,
            Authentication authentication) {
        return ResponseEntity.ok(userService.changeRole(id, role, authentication.getName()));
    }
}
