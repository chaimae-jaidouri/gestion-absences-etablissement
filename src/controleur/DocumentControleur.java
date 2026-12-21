
package controleur;

import dao.AbsenceDAO;
import dao.DocumentDAO;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import modele.Absence;
import modele.DocumentGenere;
import modele.Employe;
import modele.ModeleDocument;
import modele.Modeles;

public class DocumentControleur {

    private final DocumentDAO dao;
    private final AbsenceDAO absenceDAO;

    public DocumentControleur(DocumentDAO dao, AbsenceDAO absenceDAO) {
        if (dao == null || absenceDAO == null) {
            throw new IllegalArgumentException(
                "Les DAO des documents et des absences sont obligatoires."
            );
        }

        this.dao = dao;
        this.absenceDAO = absenceDAO;
    }

    /**
     * Recherche les modèles de documents selon leur titre
     * ou leur description.
     */
    public List<ModeleDocument> rechercherModeles(String texte) {
        String recherche = texte == null
                ? ""
                : texte.trim().toLowerCase();

        List<ModeleDocument> resultat = new ArrayList<>();

        for (ModeleDocument modele : Modeles.tous()) {
            String contenu = (
                modele.getTitre() + " " + modele.getDescription()
            ).toLowerCase();

            if (contenu.contains(recherche)) {
                resultat.add(modele);
            }
        }

        return resultat;
    }

    /**
     * Vérifie les informations, crée le document
     * et l'enregistre dans la base de données.
     */
    public DocumentGenere creer(
            ModeleDocument modele,
            Employe employe,
            String dateDocument,
            Map<String, String> saisies) {

        if (modele == null) {
            throw new IllegalArgumentException(
                "Veuillez choisir un type de document."
            );
        }

        if (employe == null) {
            throw new IllegalArgumentException(
                "Veuillez sélectionner un employé."
            );
        }

        if (saisies == null) {
            throw new IllegalArgumentException(
                "Veuillez remplir les informations du document."
            );
        }

        Map<String, String> valeurs = new HashMap<>();

        // Vérification des champs propres au modèle choisi
        for (ModeleDocument.Champ champ : modele.getChamps()) {

            String valeur = saisies.get(champ.getCle());

            valeur = valeur == null ? "" : valeur.trim();

            if (valeur.isEmpty()) {
                throw new IllegalArgumentException(
                    "Veuillez remplir le champ : "
                    + champ.getLibelle()
                );
            }

            // Vérification et normalisation des dates
            if (champ.isDate()) {
                valeur = lireDate(
                    valeur,
                    champ.getLibelle()
                ).toString();
            }

            valeurs.put(champ.getCle(), valeur);
        }

        // Vérification de la période si le modèle contient
        // une date de début et une date de fin.
        if (valeurs.containsKey("debut")
                && valeurs.containsKey("fin")) {

            LocalDate debut = LocalDate.parse(
                valeurs.get("debut")
            );

            LocalDate fin = LocalDate.parse(
                valeurs.get("fin")
            );

            if (fin.isBefore(debut)) {
                throw new IllegalArgumentException(
                    "La date de fin ne peut pas être avant "
                    + "la date de début."
                );
            }
        }

        LocalDate date = lireDate(
            dateDocument,
            "Date du document"
        );

        DocumentGenere document = new DocumentGenere(
            dao.prochainId(),
            employe,
            modele,
            date,
            valeurs
        );

        dao.ajouter(document);

        return document;
    }

    /**
     * Retourne tous les documents déjà enregistrés.
     */
    public List<DocumentGenere> listerHistorique() {
        return dao.listerTous();
    }

    /**
     * Supprime un document de l'historique.
     */
    public void supprimer(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                "Identifiant de document invalide."
            );
        }

        dao.supprimer(id);
    }

    /**
     * Retourne les absences de l'employé pendant les
     * douze mois précédant la date indiquée.
     */
    public List<Absence> historiqueDouzeMois(
            Employe employe,
            LocalDate date) {

        if (employe == null || date == null) {
            throw new IllegalArgumentException(
                "L'employé et la date sont obligatoires."
            );
        }

        LocalDate limite = date.minusMonths(12);

        List<Absence> resultat = new ArrayList<>();

        for (Absence absence : absenceDAO.listerToutes()) {

            if (absence.getEmploye() == null) {
                continue;
            }

            boolean memeEmploye =
                absence.getEmploye().getId() == employe.getId();

            boolean dansLaPeriode =
                !absence.getDateFin().isBefore(limite)
                && !absence.getDateDebut().isAfter(date);

            if (memeEmploye && dansLaPeriode) {
                resultat.add(absence);
            }
        }

        // Classement chronologique : de la plus ancienne
        // à la plus récente.
        resultat.sort(
            (a, b) -> a.getDateDebut().compareTo(b.getDateDebut())
        );

        return resultat;
    }

    /**
     * Convertit une date au format ISO :
     * AAAA-MM-JJ.
     */
    private LocalDate lireDate(
            String texte,
            String nomChamp) {

        if (texte == null || texte.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Veuillez saisir : " + nomChamp
            );
        }

        try {
            return LocalDate.parse(texte.trim());

        } catch (DateTimeParseException exception) {

            throw new IllegalArgumentException(
                "Date invalide pour « " + nomChamp
                + " ». Format attendu : 2026-10-18."
            );
        }
    }
}
