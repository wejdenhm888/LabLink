package com.sip.lablink.dto;

import java.util.List;

// Réponse de l'import CSV : combien de partenaires ajoutés, et les lignes refusées
public class ImportResultat {
    private int importes;
    private List<String> erreurs;

    public ImportResultat(int importes, List<String> erreurs) {
        this.importes = importes;
        this.erreurs = erreurs;
    }

    public int getImportes() { return importes; }
    public List<String> getErreurs() { return erreurs; }
}
