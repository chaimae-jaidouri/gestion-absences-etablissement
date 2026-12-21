package modele;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Absence {

    private final int id;
    private Employe employe;
    private String motif;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String note;
    private boolean repris = false;

    public Absence(int id, Employe employe, String motif,
                   LocalDate dateDebut, LocalDate dateFin, String note) {
        this.id = id;
        setEmploye(employe);
        setMotif(motif);
        setPeriode(dateDebut, dateFin);
        setNote(note);
    }

    public int getId() {
        return id;
    }

    public Employe getEmploye() {
        return employe;
    }

    public String getMotif() {
        return motif;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public String getNote() {
        return note;
    }

    // Vrai si l'employe a repris le travail apres cette absence
    public boolean isRepris() {
        return repris;
    }

    public void setRepris(boolean repris) {
        this.repris = repris;
    }

    public void setEmploye(Employe employe) {
        if (employe == null) {
            throw new IllegalArgumentException("Choisissez un employe");
        }
        this.employe = employe;
    }

    public void setMotif(String motif) {
        if (motif == null || motif.isBlank()) {
            throw new IllegalArgumentException("Choisissez le motif de l'absence");
        }
        this.motif = motif;
    }

    // Les deux dates vont ensemble : la fin ne peut pas etre avant le debut
    public void setPeriode(LocalDate dateDebut, LocalDate dateFin) {
        if (dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException("Les dates sont obligatoires");
        }
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin est avant la date de debut");
        }
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
    }

    public void setNote(String note) {
        if (note == null || note.isBlank()) {
            this.note = null;
        } else {
            this.note = note.trim();
        }
    }

    // Nombre de jours, premier et dernier jour compris
    public int getNbJours() {
        return (int) ChronoUnit.DAYS.between(dateDebut, dateFin) + 1;
    }

    // Vrai si l'employe est absent ce jour-la
    public boolean estEnCoursLe(LocalDate jour) {
        return !jour.isBefore(dateDebut) && !jour.isAfter(dateFin);
    }

    @Override
    public String toString() {
        return employe.getNom() + " " + employe.getPrenom() + " - " + motif
                + " (" + dateDebut + " -> " + dateFin + ")";
    }
}