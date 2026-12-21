package controleur;

import dao.EmployeDAO;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import modele.Administratif;
import modele.Employe;
import modele.Enseignant;

public class EmployeControleur {

    private final EmployeDAO dao;

    public EmployeControleur(EmployeDAO dao) {
        this.dao = dao;
    }

    public void ajouterEnseignant(String nom, String prenom, String email,
                                  String date, String matiere) {
        LocalDate d = lireDate(date);
        Enseignant e = new Enseignant(dao.prochainId(), nom, prenom, email, d, matiere);
        dao.ajouter(e);
    }

    public void ajouterAdministratif(String nom, String prenom, String email,
                                     String date, String poste) {
        LocalDate d = lireDate(date);
        Administratif a = new Administratif(dao.prochainId(), nom, prenom, email, d, poste);
        dao.ajouter(a);
    }

    public void supprimer(int id) {
        dao.supprimer(id);
    }

    public List<Employe> listerTous() {
        return dao.listerTous();
    }

    public List<Employe> rechercher(String texte) {
        List<Employe> resultat = new ArrayList<>();
        String t = texte.trim().toLowerCase();
        for (Employe e : dao.listerTous()) {
            String nomComplet = (e.getNom() + " " + e.getPrenom()).toLowerCase();
            if (nomComplet.contains(t)) {
                resultat.add(e);
            }
        }
        return resultat;
    }

    public int compterEnseignants() {
        int n = 0;
        for (Employe e : dao.listerTous()) {
            if (e instanceof Enseignant) {
                n++;
            }
        }
        return n;
    }

    public int compterAdministratifs() {
        int n = 0;
        for (Employe e : dao.listerTous()) {
            if (e instanceof Administratif) {
                n++;
            }
        }
        return n;
    }

    // Transforme le texte du formulaire en date
    private LocalDate lireDate(String texte) {
        try {
            return LocalDate.parse(texte.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Date invalide, format attendu : 2026-12-04");
        }
    }
}
