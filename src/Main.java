
import controleur.AbsenceControleur;
import controleur.AuthControleur;
import controleur.Controleurs;
import controleur.DocumentControleur;
import controleur.EmployeControleur;

import dao.AbsenceDAO;
import dao.AbsenceDAOJdbc;
import dao.DocumentDAO;
import dao.DocumentDAOJdbc;
import dao.EmployeDAO;
import dao.EmployeDAOJdbc;

import javax.swing.SwingUtilities;

import vue.FenetreConnexion;

public class Main {

    public static void main(String[] args) {

        // Connexion à la base de données
        EmployeDAO employeDAO = new EmployeDAOJdbc();

        // Accès aux données des absences
        AbsenceDAO absenceDAO = new AbsenceDAOJdbc(employeDAO);

        // Accès aux documents générés
        DocumentDAO documentDAO =
                new DocumentDAOJdbc(employeDAO);

        // Création des contrôleurs
        AuthControleur authControleur =
                new AuthControleur();

        EmployeControleur employeControleur =
                new EmployeControleur(employeDAO);

        AbsenceControleur absenceControleur =
                new AbsenceControleur(absenceDAO);

        DocumentControleur documentControleur =
                new DocumentControleur(documentDAO, absenceDAO);

        // Regroupement des contrôleurs
        Controleurs controleurs = new Controleurs(
                authControleur,
                employeControleur,
                absenceControleur,
                documentControleur
        );

        // Démarrage de l'application
        SwingUtilities.invokeLater(() -> {
            new FenetreConnexion(controleurs).setVisible(true);
        });
    }
}
