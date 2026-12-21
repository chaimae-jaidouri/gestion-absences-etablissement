package vue;

import controleur.AbsenceControleur;
import controleur.EmployeControleur;
import design.BoutonArrondi;
import design.Theme;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.ButtonModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import modele.Employe;

// Le formulaire "Enregistrer une absence" (une fenetre qui s'ouvre par-dessus la page)
public class DialogAbsence extends JDialog {

    private final EmployeControleur employeControleur;
    private final AbsenceControleur absenceControleur;

    private final JComboBox<Employe> comboEmploye = new JComboBox<>();
    private final JTextField champDebut = new JTextField(10);
    private final JTextField champFin = new JTextField(10);
    private final ButtonGroup groupeMotifs = new ButtonGroup();
    private final JTextField champNote = new JTextField();
    private final JLabel labelDuree = new JLabel("Durée : -");
    private final JLabel message = new JLabel(" ");

    public DialogAbsence(Window parent, EmployeControleur employeControleur,
                         AbsenceControleur absenceControleur) {
        super(parent, "Enregistrer une absence", Dialog.ModalityType.APPLICATION_MODAL);
        this.employeControleur = employeControleur;
        this.absenceControleur = absenceControleur;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());

        JLabel titre = new JLabel("Enregistrer une absence");
        titre.setFont(Theme.TITRE_PAGE);
        titre.setForeground(Theme.VERT_FONCE);

        JPanel contenu = new JPanel(new BorderLayout(0, 16));
        contenu.setBackground(Theme.BLANC);
        contenu.setBorder(BorderFactory.createEmptyBorder(22, 26, 18, 26));
        contenu.add(titre, BorderLayout.NORTH);
        contenu.add(creerChamps(), BorderLayout.CENTER);
        contenu.add(creerBas(), BorderLayout.SOUTH);
        add(contenu, BorderLayout.CENTER);

        // la duree se met a jour pendant qu'on tape les dates
        champDebut.addCaretListener(e -> majDuree());
        champFin.addCaretListener(e -> majDuree());

        chargerEmployes();
        champDebut.setText(LocalDate.now().toString());
        champFin.setText(LocalDate.now().toString());
        majDuree();

        pack();
        setLocationRelativeTo(parent);
    }

    private JPanel creerChamps() {
        JPanel champs = new JPanel(new BorderLayout(0, 14));
        champs.setOpaque(false);
        champs.add(creerLigneEmployeDates(), BorderLayout.NORTH);
        champs.add(creerMotifs(), BorderLayout.CENTER);

        Theme.styliserChamp(champNote);
        champs.add(bloc("Note (facultatif)", champNote), BorderLayout.SOUTH);
        return champs;
    }

    // Employe, date de debut, date de fin
    private JPanel creerLigneEmployeDates() {
        Theme.styliserCombo(comboEmploye);
        comboEmploye.setPreferredSize(new Dimension(330, 38));
        Theme.styliserChamp(champDebut);
        Theme.styliserChamp(champFin);

        JPanel ligne = new JPanel(new GridBagLayout());
        ligne.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 0, 15);
        g.weightx = 2;
        ligne.add(bloc("Employé *", comboEmploye), g);
        g.weightx = 1;
        ligne.add(bloc("Du (AAAA-MM-JJ) *", champDebut), g);
        g.insets = new Insets(0, 0, 0, 0);
        ligne.add(bloc("Au (AAAA-MM-JJ) *", champFin), g);
        return ligne;
    }

    // Un bouton radio par motif (choix unique grace au ButtonGroup)
    private JPanel creerMotifs() {
        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        entete.add(Theme.etiquette("Motif de l'absence *"), BorderLayout.WEST);
        labelDuree.setFont(Theme.GRAS);
        labelDuree.setForeground(Theme.VERT);
        entete.add(labelDuree, BorderLayout.EAST);

        JPanel grille = new JPanel(new GridLayout(0, 4, 10, 4));
        grille.setOpaque(false);
        for (String motif : absenceControleur.listerMotifs()) {
            JRadioButton radio = new JRadioButton(motif);
            radio.setActionCommand(motif);
            Theme.styliserBoutonRadio(radio);
            groupeMotifs.add(radio);
            grille.add(radio);
        }

        JPanel zone = new JPanel(new BorderLayout(0, 6));
        zone.setOpaque(false);
        zone.add(entete, BorderLayout.NORTH);
        zone.add(grille, BorderLayout.CENTER);
        return zone;
    }

    // En bas : le message a gauche, les boutons a droite
    private JPanel creerBas() {
        message.setFont(Theme.GRAS);
        message.setForeground(Theme.ROUGE);

        BoutonArrondi annuler = Theme.boutonSecondaire("Annuler");
        annuler.addActionListener(e -> dispose());
        BoutonArrondi enregistrer = Theme.bouton("Enregistrer");
        enregistrer.addActionListener(e -> enregistrer());
        getRootPane().setDefaultButton(enregistrer);

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        boutons.setOpaque(false);
        boutons.add(annuler);
        boutons.add(enregistrer);

        JPanel bas = new JPanel(new BorderLayout(15, 0));
        bas.setOpaque(false);
        bas.add(message, BorderLayout.CENTER);
        bas.add(boutons, BorderLayout.EAST);
        return bas;
    }

    private void enregistrer() {
        Employe employe = (Employe) comboEmploye.getSelectedItem();
        ButtonModel choix = groupeMotifs.getSelection();
        String motif = (choix == null) ? null : choix.getActionCommand();
        try {
            absenceControleur.enregistrer(employe, motif, champDebut.getText(),
                    champFin.getText(), champNote.getText());
            dispose();
        } catch (RuntimeException ex) {
            message.setText(ex.getMessage());
        }
    }

    private void chargerEmployes() {
        for (Employe e : employeControleur.listerTous()) {
            comboEmploye.addItem(e);
        }
        comboEmploye.setSelectedIndex(-1);
    }

    private void majDuree() {
        try {
            LocalDate debut = LocalDate.parse(champDebut.getText().trim());
            LocalDate fin = LocalDate.parse(champFin.getText().trim());
            long jours = ChronoUnit.DAYS.between(debut, fin) + 1;
            if (jours < 1) {
                labelDuree.setText("Durée : -");
            } else {
                labelDuree.setText("Durée : " + jours + (jours == 1 ? " jour" : " jours"));
            }
        } catch (DateTimeParseException ex) {
            labelDuree.setText("Durée : -");
        }
    }

    // Un petit titre au-dessus d'un composant
    private JPanel bloc(String titre, JComponent composant) {
        JPanel bloc = new JPanel(new BorderLayout(0, 4));
        bloc.setOpaque(false);
        bloc.add(Theme.etiquette(titre), BorderLayout.NORTH);
        bloc.add(composant, BorderLayout.CENTER);
        return bloc;
    }
}