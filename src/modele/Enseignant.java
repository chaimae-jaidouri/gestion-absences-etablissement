package modele;

import java.time.LocalDate;

public class Enseignant extends Employe {

    private String matiere;

    public Enseignant(int id, String nom, String prenom, String email,
                      LocalDate dateEmbauche, String matiere) {
        super(id, nom, prenom, email, dateEmbauche);
        setMatiere(matiere);
    }

    public String getMatiere() {
        return matiere;
    }

    public void setMatiere(String matiere) {
        if (matiere == null || matiere.isBlank()) {
            throw new IllegalArgumentException("La matiere est obligatoire");
        }
        this.matiere = matiere;
    }

    @Override
    public String getRole() {
        return "Enseignant";
    }

    @Override
    public String toString() {
        return super.toString() + " - " + matiere;
    }
}