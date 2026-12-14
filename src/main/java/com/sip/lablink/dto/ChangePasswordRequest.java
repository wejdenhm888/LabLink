package com.sip.lablink.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ChangePasswordRequest {

    @NotBlank(message = "L'ancien mot de passe est obligatoire")
    private String ancien;

    @NotBlank(message = "Le nouveau mot de passe est obligatoire")
    @Size(min = 6, message = "Le nouveau mot de passe doit contenir au moins 6 caractères")
    private String nouveau;

    public String getAncien() { return ancien; }
    public void setAncien(String ancien) { this.ancien = ancien; }
    public String getNouveau() { return nouveau; }
    public void setNouveau(String nouveau) { this.nouveau = nouveau; }
}
