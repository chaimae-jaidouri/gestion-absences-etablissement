
package modele;

import java.time.LocalDate;

public abstract class Employe extends Personne {

    private final int id;
    private LocalDate dateEmbauche;

    // Informations administratives
    private int numeroOrdre;
    private String ppr;
    private String cin;
    private String cadre;
    private String mission;
    private String telephone;
    private String adresse;

    public Employe(int id, String nom, String prenom, String email,
                   LocalDate dateEmbauche) {

        super(nom, prenom, email);

        this.id = id;
        this.dateEmbauche = dateEmbauche;
    }

    public int getId() {
        return id;
    }

    public LocalDate getDateEmbauche() {
        return dateEmbauche;
    }

    public void setDateEmbauche(LocalDate dateEmbauche) {
        this.dateEmbauche = dateEmbauche;
    }

    public int getNumeroOrdre() {
        return numeroOrdre;
    }

    public void setNumeroOrdre(int numeroOrdre) {
        this.numeroOrdre = numeroOrdre;
    }

    public String getPpr() {
        return ppr;
    }

    public void setPpr(String ppr) {
        this.ppr = ppr;
    }

    public String getCin() {
        return cin;
    }

    public void setCin(String cin) {
        this.cin = cin;
    }

    public String getCadre() {
        return cadre;
    }

    public void setCadre(String cadre) {
        this.cadre = cadre;
    }

    public String getMission() {
        return mission;
    }

    public void setMission(String mission) {
        this.mission = mission;
    }

    public String getMatiere() {
        if (this instanceof Enseignant) {
            return ((Enseignant) this).getMatiere();
        }
        return null;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    @Override
    public boolean equals(Object o) {

        if (this == o) {
            return true;
        }

        if (!(o instanceof Employe)) {
            return false;
        }

        Employe autre = (Employe) o;

        return id == autre.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
