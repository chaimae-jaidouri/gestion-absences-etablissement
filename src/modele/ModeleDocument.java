package modele;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// La description d'un modele de document : son titre, son icone, les champs a remplir
// et le texte (avec des {trous} remplaces par les vraies informations)
public class ModeleDocument {

    // Les trois mises en page possibles
    public static final String DEMANDE = "DEMANDE";   // demande de conge avec tableau des 12 mois
    public static final String LETTRE = "LETTRE";     // lettre administrative avec objet
    public static final String RECU = "RECU";         // recu / attestation

    // Un champ que l'utilisateur doit remplir
    public static class Champ {
        private final String cle;
        private final String libelle;
        private final boolean date;

        public Champ(String cle, String libelle, boolean date) {
            this.cle = cle;
            this.libelle = libelle;
            this.date = date;
        }

        public String getCle() {
            return cle;
        }

        public String getLibelle() {
            return libelle;
        }

        public boolean isDate() {
            return date;
        }
    }

    private final String code;
    private final String titre;
    private final String description;
    private final String icone;
    private final String mode;
    private final List<Champ> champs = new ArrayList<>();
    private final List<String> corps = new ArrayList<>();
    private String etiquetteDe = "من السيد(ة) :";
    private String salutation = "سلام تام بوجود مولانا الإمام";
    private String objet;
    private String reference;
    private boolean historique;

    public ModeleDocument(String code, String titre, String description, String icone, String mode) {
        this.code = code;
        this.titre = titre;
        this.description = description;
        this.icone = icone;
        this.mode = mode;
    }

    // Surcharge pour compatibilite avec .champ("cle", "libelle")
    public ModeleDocument champ(String cle, String libelle) {
        return champ(cle, libelle, false);
    }

    // Methode d'origine a 3 arguments
    public ModeleDocument champ(String cle, String libelle, boolean date) {
        champs.add(new Champ(cle, libelle, date));
        return this;
    }

    // Ajoutee pour compatibilite avec .champDate("cle", "libelle")
    public ModeleDocument champDate(String cle, String libelle) {
        return champ(cle, libelle, true);
    }

    public ModeleDocument ligne(String texte) {
        corps.add(texte);
        return this;
    }

    public ModeleDocument de(String etiquette) {
        this.etiquetteDe = etiquette;
        return this;
    }

    public ModeleDocument salutation(String salutation) {
        this.salutation = salutation;
        return this;
    }

    // Surcharge pour compatibilite avec .objet("...")
    public ModeleDocument objet(String objet) {
        this.objet = objet;
        return this;
    }

    // Methode d'origine a 2 arguments
    public ModeleDocument objet(String objet, String reference) {
        this.objet = objet;
        this.reference = reference;
        return this;
    }

    public ModeleDocument avecHistorique() {
        this.historique = true;
        return this;
    }

    public String getCode() {
        return code;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public String getIcone() {
        return icone;
    }

    public String getMode() {
        return mode;
    }

    public List<Champ> getChamps() {
        return champs;
    }

    public List<String> getCorps() {
        return corps;
    }

    public String getEtiquetteDe() {
        return etiquetteDe;
    }

    public String getSalutation() {
        return salutation;
    }

    public String getObjet() {
        return objet;
    }

    public String getReference() {
        return reference;
    }

    public boolean isHistorique() {
        return historique;
    }

    public String genererTexte(Map<String, String> valeurs) {
        Map<String, String> safe = valeurs != null ? valeurs : new LinkedHashMap<>();
        StringBuilder sb = new StringBuilder();

        if (objet != null && !objet.isBlank()) {
            sb.append("الموضوع: ").append(remplacerPlaceholders(objet, safe)).append("\n");
        }
        if (reference != null && !reference.isBlank()) {
            sb.append("المرجع: ").append(remplacerPlaceholders(reference, safe)).append("\n");
        }
        if (sb.length() > 0) {
            sb.append("\n");
        }

        for (String ligne : corps) {
            sb.append(remplacerPlaceholders(ligne, safe)).append("\n");
        }

        if (salutation != null && !salutation.isBlank()) {
            sb.append("\n").append(remplacerPlaceholders(salutation, safe));
        }

        return sb.toString().trim();
    }

    private String remplacerPlaceholders(String texte, Map<String, String> valeurs) {
        String resultat = texte;
        for (Map.Entry<String, String> entry : valeurs.entrySet()) {
            String val = entry.getValue() != null ? entry.getValue() : "";
            resultat = resultat.replace("{" + entry.getKey() + "}", val);
        }
        return resultat;
    }

    @Override
    public String toString() {
        return titre;
    }
}