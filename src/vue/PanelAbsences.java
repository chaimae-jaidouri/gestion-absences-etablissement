package vue;

import controleur.AbsenceControleur;
import controleur.EmployeControleur;
import design.BoutonArrondi;
import design.Actualisable;
import design.PanelCarte;
import design.Theme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import modele.Absence;

public class PanelAbsences extends JPanel implements Actualisable {

    private static final String REPRIS = "استأنف عمله";
    private static final String NON_REPRIS = "لم يستأنف";

    private final EmployeControleur employeControleur;
    private final AbsenceControleur absenceControleur;

    // Le tableau interdit la modification directe des cellules
    private final DefaultTableModel modeleTable = new DefaultTableModel(
            new String[]{"Employé", "Motif", "Du", "Au", "Jours", "استئناف العمل"}, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable table = new JTable(modeleTable);

    // Les absences affichees, dans le meme ordre que les lignes du tableau
    private List<Absence> absences = new ArrayList<>();

    public PanelAbsences(EmployeControleur employeControleur, AbsenceControleur absenceControleur) {
        this.employeControleur = employeControleur;
        this.absenceControleur = absenceControleur;

        setLayout(new BorderLayout());
        setBackground(Theme.FOND);
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        Theme.styliserTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] largeurs = {170, 230, 95, 95, 60, 156};
        for (int i = 0; i < largeurs.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(largeurs[i]);
        }

        Theme.colorerColonneStatut(table, 5, REPRIS);

        JScrollPane defilement = new JScrollPane(table);
        defilement.setBorder(BorderFactory.createLineBorder(Theme.BORDURE));

        PanelCarte carte = new PanelCarte(20);
        carte.setLayout(new BorderLayout(0, 14));
        carte.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        carte.add(creerEntete(), BorderLayout.NORTH);
        carte.add(defilement, BorderLayout.CENTER);
        add(carte, BorderLayout.CENTER);

        actualiser();
    }

    private JPanel creerEntete() {
        JLabel titre = new JLabel("Liste des absences");
        titre.setFont(Theme.SOUS_TITRE);
        titre.setForeground(Theme.VERT_FONCE);

        BoutonArrondi annulerReprise = Theme.boutonSecondaire("إلغاء الاستئناف");
        annulerReprise.addActionListener(e -> changerReprise(false));
        BoutonArrondi reprise = Theme.bouton("استأنف عمله");
        reprise.addActionListener(e -> changerReprise(true));
        BoutonArrondi supprimer = Theme.boutonDanger("Supprimer");
        supprimer.addActionListener(e -> supprimerSelection());
        BoutonArrondi ajouter = Theme.bouton("+ Enregistrer une absence");
        ajouter.addActionListener(e -> ouvrirFormulaire());

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        boutons.setOpaque(false);
        boutons.add(annulerReprise);
        boutons.add(reprise);
        boutons.add(supprimer);
        boutons.add(ajouter);

        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        entete.add(titre, BorderLayout.WEST);
        entete.add(boutons, BorderLayout.EAST);
        return entete;
    }

    // Relit les absences dans la base et remplit le tableau
    @Override
    public void actualiser() {
        absences = absenceControleur.listerToutes();
        modeleTable.setRowCount(0);
        for (Absence a : absences) {
            modeleTable.addRow(new Object[]{
                a.getEmploye().getNom() + " " + a.getEmploye().getPrenom(),
                a.getMotif(),
                a.getDateDebut(),
                a.getDateFin(),
                a.getNbJours(),
                a.isRepris() ? REPRIS : NON_REPRIS
            });
        }
    }

    private void ouvrirFormulaire() {
        try {
            Window fenetre = SwingUtilities.getWindowAncestor(this);
            DialogAbsence dialogue = new DialogAbsence(fenetre, employeControleur, absenceControleur);
            dialogue.setVisible(true);   // attend ici que le formulaire soit ferme
            actualiser();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Marque la ligne choisie comme "a repris le travail" (true) ou annule (false)
    private void changerReprise(boolean repris) {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord une absence dans le tableau.");
            return;
        }
        try {
            absenceControleur.marquerReprise(absences.get(ligne).getId(), repris);
            actualiser();
            table.setRowSelectionInterval(ligne, ligne);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimerSelection() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord une absence dans le tableau.");
            return;
        }
        int reponse = JOptionPane.showConfirmDialog(this, "Supprimer cette absence ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (reponse == JOptionPane.YES_OPTION) {
            try {
                absenceControleur.supprimer(absences.get(ligne).getId());
                actualiser();
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}