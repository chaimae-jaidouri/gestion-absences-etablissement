package vue;

import controleur.AbsenceControleur;
import controleur.EmployeControleur;
import design.Actualisable;
import design.Animation;
import design.PanelCarte;
import design.PanelDegrade;
import design.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class PanelTableauBord extends JPanel implements Actualisable {

    private final EmployeControleur controleur;
    private final AbsenceControleur absenceControleur;
    private final JLabel nbTotal = new JLabel("0");
    private final JLabel nbEnseignants = new JLabel("0");
    private final JLabel nbAdministratifs = new JLabel("0");
    private final JLabel nbAbsents = new JLabel("0");

    public PanelTableauBord(EmployeControleur controleur, AbsenceControleur absenceControleur) {
        this.controleur = controleur;
        this.absenceControleur = absenceControleur;

        setLayout(new BorderLayout(0, 25));
        setBackground(Theme.FOND);
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JPanel cartes = new JPanel(new GridLayout(1, 4, 20, 0));
        cartes.setOpaque(false);
        cartes.add(creerCarte("Total des employés", nbTotal, Theme.VERT));
        cartes.add(creerCarte("Enseignants", nbEnseignants, Theme.OR));
        cartes.add(creerCarte("Autres cadres", nbAdministratifs, Theme.BLEU));
        cartes.add(creerCarte("Absents aujourd'hui", nbAbsents, Theme.ROUGE));

        JPanel zone = new JPanel(new BorderLayout());
        zone.setOpaque(false);
        zone.add(cartes, BorderLayout.NORTH);

        add(creerBandeau(), BorderLayout.NORTH);
        add(zone, BorderLayout.CENTER);

        actualiser();
    }

    // Relit les chiffres et les fait monter avec une animation
    @Override
    public void actualiser() {
        Animation.compter(nbTotal, controleur.listerTous().size());
        Animation.compter(nbEnseignants, controleur.compterEnseignants());
        Animation.compter(nbAdministratifs, controleur.compterAdministratifs());
        Animation.compter(nbAbsents, absenceControleur.compterAbsentsAujourdhui());
    }

    private JPanel creerBandeau() {
        PanelDegrade bandeau = new PanelDegrade(Theme.VERT_FONCE, Theme.VERT, 24);
        bandeau.setLayout(new GridLayout(0, 1, 0, 4));
        bandeau.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        String date = LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH));

        JLabel bienvenue = new JLabel("Bienvenue");
        bienvenue.setFont(Theme.TITRE);
        bienvenue.setForeground(Theme.BLANC);

        JLabel infos = new JLabel("Année scolaire " + Theme.ANNEE_SCOLAIRE + "  -  " + date);
        infos.setFont(Theme.NORMAL);
        infos.setForeground(new Color(215, 235, 225));

        bandeau.add(bienvenue);
        bandeau.add(infos);
        return bandeau;
    }

    private PanelCarte creerCarte(String titre, JLabel valeur, Color couleur) {
        valeur.setFont(Theme.GRAND_CHIFFRE);
        valeur.setForeground(couleur);

        JLabel libelle = new JLabel(titre);
        libelle.setFont(Theme.NORMAL);
        libelle.setForeground(Theme.TEXTE_GRIS);

        JPanel barre = new JPanel();
        barre.setBackground(couleur);
        barre.setPreferredSize(new Dimension(5, 0));

        JPanel textes = new JPanel(new GridLayout(2, 1));
        textes.setOpaque(false);
        textes.add(valeur);
        textes.add(libelle);

        PanelCarte carte = new PanelCarte(18);
        carte.setLayout(new BorderLayout(12, 0));
        carte.setBorder(BorderFactory.createEmptyBorder(20, 18, 20, 14));
        carte.add(barre, BorderLayout.WEST);
        carte.add(textes, BorderLayout.CENTER);
        return carte;
    }
}