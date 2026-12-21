package controleur;

import dao.AbsenceDAO;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import modele.Absence;
import modele.Employe;

public class AbsenceControleur {

    private final AbsenceDAO dao;

    public AbsenceControleur(AbsenceDAO dao) {
        this.dao = dao;
    }

    // Les parametres arrivent du formulaire : l'employe choisi, le motif, les dates en texte
    public void enregistrer(Employe employe, String motif, String debut, String fin, String note) {
        LocalDate dateDebut = lireDate(debut);
        LocalDate dateFin = lireDate(fin);
        Absence absence = new Absence(dao.prochainId(), employe, motif, dateDebut, dateFin, note);
        dao.ajouter(absence);
    }

    public void supprimer(int id) {
        dao.supprimer(id);
    }

    // true : l'employe a repris le travail ; false : annule la reprise
    public void marquerReprise(int id, boolean repris) {
        dao.marquerReprise(id, repris);
    }

    public List<Absence> listerToutes() {
        return dao.listerToutes();
    }

    public List<String> listerMotifs() {
        return dao.listerMotifs();
    }

    // Nombre d'employes absents aujourd'hui (un employe compte une seule fois,
    // et un employe qui a deja repris le travail n'est plus compte)
    public int compterAbsentsAujourdhui() {
        Set<Integer> absents = new HashSet<>();
        LocalDate aujourdhui = LocalDate.now();
        for (Absence a : dao.listerToutes()) {
            if (a.estEnCoursLe(aujourdhui) && !a.isRepris()) {
                absents.add(a.getEmploye().getId());
            }
        }
        return absents.size();
    }

    private LocalDate lireDate(String texte) {
        try {
            return LocalDate.parse(texte.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Date invalide, format attendu : 2026-10-18");
        }
    }
}