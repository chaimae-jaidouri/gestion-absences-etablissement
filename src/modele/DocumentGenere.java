
package modele;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class DocumentGenere {

    private final int id;
    private final Employe employe;
    private final ModeleDocument modele;
    private final LocalDate dateDocument;
    private final Map<String, String> valeurs;

    public DocumentGenere(
            int id,
            Employe employe,
            ModeleDocument modele,
            LocalDate dateDocument,
            Map<String, String> valeurs) {

        if (employe == null) {
            throw new IllegalArgumentException(
                "Veuillez sélectionner un employé."
            );
        }

        if (modele == null) {
            throw new IllegalArgumentException(
                "Le modèle du document est obligatoire."
            );
        }

        if (dateDocument == null) {
            throw new IllegalArgumentException(
                "La date du document est obligatoire."
            );
        }

        this.id = id;
        this.employe = employe;
        this.modele = modele;
        this.dateDocument = dateDocument;

        if (valeurs == null) {
            this.valeurs = new HashMap<>();
        } else {
            this.valeurs = new HashMap<>(valeurs);
        }
    }

    public int getId() {
        return id;
    }

    public Employe getEmploye() {
        return employe;
    }

    public ModeleDocument getModele() {
        return modele;
    }

    public LocalDate getDateDocument() {
        return dateDocument;
    }

    public Map<String, String> getValeurs() {
        return Collections.unmodifiableMap(
            new HashMap<>(valeurs)
        );
    }

    public String valeur(String cle) {

        if (cle == null) {
            return "";
        }

        String valeur = valeurs.get(cle);

        return valeur == null ? "" : valeur;
    }

    public boolean contientValeur(String cle) {
        return cle != null && valeurs.containsKey(cle);
    }

    @Override
    public String toString() {

        return modele.getTitre()
            + " - "
            + employe.getNom()
            + " "
            + employe.getPrenom();
    }
}
