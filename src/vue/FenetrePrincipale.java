package vue;

import controleur.Controleurs;
import controleur.EmployeControleur;
import controleur.AbsenceControleur;
import controleur.DocumentControleur;
import design.BoutonArrondi;
import design.Actualisable;
import design.PanelCarte;
import design.PanelDegrade;
import design.Theme;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Fenêtre principale de l'application de gestion administrative. */
public class FenetrePrincipale extends JFrame {

    private final Controleurs controleurs;
    private final EmployeControleur employeControleur;
    private final AbsenceControleur absenceControleur;
    private final DocumentControleur documentControleur;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contenu = new JPanel(cardLayout);
    private final JPanel menu = new JPanel(new GridLayout(0, 1, 0, 6));
    private final List<BoutonArrondi> boutons = new ArrayList<>();
    private final JLabel titrePage = new JLabel();

    public FenetrePrincipale(Controleurs controleurs) {
        if (controleurs == null) {
            throw new IllegalArgumentException("Les contrôleurs ne doivent pas être nuls.");
        }
        this.controleurs = controleurs;
        this.employeControleur = controleurs.getEmployes();
        this.absenceControleur = controleurs.getAbsences();
        this.documentControleur = controleurs.getDocuments();

        setTitle(Theme.NOM_APPLICATION);
        setSize(1150, 700);
        setMinimumSize(new Dimension(950, 620));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        contenu.setBackground(Theme.FOND);

        JPanel droite = new JPanel(new BorderLayout());
        droite.add(creerBarreHaute(), BorderLayout.NORTH);
        droite.add(contenu, BorderLayout.CENTER);

        add(creerBarreLaterale(), BorderLayout.WEST);
        add(droite, BorderLayout.CENTER);

        PanelTableauBord tableauBord =
                new PanelTableauBord(employeControleur, absenceControleur);
        ajouterPage("Tableau de bord", tableauBord);
        ajouterPage("Absences",
                new PanelAbsences(employeControleur, absenceControleur));
        ajouterPage("Documents administratifs",
                new PanelDocuments(employeControleur, documentControleur, absenceControleur));

        afficherPage("Tableau de bord", tableauBord, boutons.get(0));
    }

    // Colonne verte de gauche : logo de l'école, menu et déconnexion.
    private JPanel creerBarreLaterale() {
        PanelDegrade barre = new PanelDegrade(Theme.VERT_FONCE, Theme.VERT, 0);
        barre.setLayout(new BorderLayout());
        barre.setPreferredSize(new Dimension(250, 0));
        barre.setBorder(BorderFactory.createEmptyBorder(25, 18, 20, 18));

        menu.setOpaque(false);
        JPanel milieu = new JPanel(new BorderLayout());
        milieu.setOpaque(false);
        milieu.add(menu, BorderLayout.NORTH);

        BoutonArrondi deconnexion = Theme.boutonMenu("Déconnexion");
        deconnexion.addActionListener(e -> deconnecter());

        barre.add(creerEntete(), BorderLayout.NORTH);
        barre.add(milieu, BorderLayout.CENTER);
        barre.add(deconnexion, BorderLayout.SOUTH);
        return barre;
    }

    private JPanel creerEntete() {
        PanelCarte carteLogo = new PanelCarte(22);
        carteLogo.setLayout(new BorderLayout());
        carteLogo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        carteLogo.add(Theme.logo(Theme.LOGO_ECOLE, 70), BorderLayout.CENTER);

        JPanel ligneLogo = new JPanel(new FlowLayout(FlowLayout.CENTER));
        ligneLogo.setOpaque(false);
        ligneLogo.add(carteLogo);

        JLabel application = new JLabel(Theme.NOM_APPLICATION, SwingConstants.CENTER);
        application.setFont(Theme.SOUS_TITRE);
        application.setForeground(Theme.BLANC);

        JLabel ecole = new JLabel(Theme.NOM_ECOLE, SwingConstants.CENTER);
        ecole.setFont(Theme.GRAS);
        ecole.setForeground(Theme.OR);

        JPanel noms = new JPanel(new GridLayout(2, 1, 0, 4));
        noms.setOpaque(false);
        noms.add(application);
        noms.add(ecole);

        JPanel entete = new JPanel(new BorderLayout(0, 12));
        entete.setOpaque(false);
        entete.setBorder(BorderFactory.createEmptyBorder(0, 0, 28, 0));
        entete.add(ligneLogo, BorderLayout.NORTH);
        entete.add(noms, BorderLayout.CENTER);
        return entete;
    }

    // Bandeau blanc du haut : titre de la page et logo du ministère.
    private JPanel creerBarreHaute() {
        titrePage.setFont(Theme.TITRE_PAGE);
        titrePage.setForeground(Theme.VERT_FONCE);

        JPanel barre = new JPanel(new BorderLayout());
        barre.setBackground(Theme.BLANC);
        barre.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDURE),
                BorderFactory.createEmptyBorder(10, 25, 10, 25)));
        barre.add(titrePage, BorderLayout.WEST);
        barre.add(Theme.logo(Theme.LOGO_MINISTERE, 50), BorderLayout.EAST);
        return barre;
    }

    private void ajouterPage(String titre, JPanel panel) {
        contenu.add(panel, titre);
        BoutonArrondi bouton = Theme.boutonMenu(titre);
        bouton.addActionListener(e -> afficherPage(titre, panel, bouton));
        menu.add(bouton);
        boutons.add(bouton);
    }

    private void afficherPage(String titre, JPanel panel, BoutonArrondi bouton) {
        cardLayout.show(contenu, titre);
        titrePage.setText(titre);
        for (BoutonArrondi b : boutons) {
            b.setActif(b == bouton);
        }
        if (panel instanceof Actualisable) {
            ((Actualisable) panel).actualiser();
        }
    }

    private void deconnecter() {
        dispose();
        new FenetreConnexion(controleurs).setVisible(true);
    }
}
