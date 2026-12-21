package modele;

import java.time.LocalDate;

public class Administratif extends Employe {

    private String poste;

    public Administratif(int id, String nom, String prenom, String email,
                         LocalDate dateEmbauche, String poste) {
        super(id, nom, prenom, email, dateEmbauche);
        setPoste(poste);
    }

    public String getPoste() {
        return poste;
    }

    public void setPoste(String poste) {
        if (poste == null || poste.isBlank()) {
            throw new IllegalArgumentException("Le poste est obligatoire");
        }
        this.poste = poste;
    }

    @Override
    public String getRole() {
        return "Administratif";
    }

    @Override
    public String toString() {
        return super.toString() + " - " + poste;
    }
}