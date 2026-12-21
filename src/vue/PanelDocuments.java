package vue;

import controleur.AbsenceControleur;
import controleur.DocumentControleur;
import controleur.EmployeControleur;
import design.Actualisable;
import design.PanelCarte;
import design.Theme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import modele.Absence;
import modele.DocumentGenere;
import modele.Employe;
import modele.ModeleDocument;

/** Page de création, d'aperçu et d'historique des documents administratifs. */
public class PanelDocuments extends JPanel implements Actualisable {

    private final EmployeControleur employeControleur;
    private final DocumentControleur documentControleur;
    private final AbsenceControleur absenceControleur;

    private final JComboBox<ModeleDocument> choixModele = new JComboBox<>();
    private final JComboBox<Employe> choixEmploye = new JComboBox<>();
    private final JTextField champDateDocument = new JTextField(12);
    private final JPanel zoneChamps = new JPanel(new GridBagLayout());
    private final Map<String, JTextField> champs = new LinkedHashMap<>();

    private final DefaultTableModel modeleHistorique = new DefaultTableModel(
            new Object[]{"N°", "Document", "Employé", "Date"}, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable tableauHistorique = new JTable(modeleHistorique);
    private List<DocumentGenere> historique = new ArrayList<>();

    public PanelDocuments(EmployeControleur employeControleur,
                          DocumentControleur documentControleur,
                          AbsenceControleur absenceControleur) {
        this.employeControleur = employeControleur;
        this.documentControleur = documentControleur;
        this.absenceControleur = absenceControleur;

        setLayout(new BorderLayout());
        setBackground(Theme.FOND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Nouveau document", creerOngletCreation());
        onglets.addTab("Historique", creerOngletHistorique());
        add(onglets, BorderLayout.CENTER);

        chargerEmployes();
        chargerModeles();
        actualiser();
    }

    private JPanel creerOngletCreation() {
        JPanel page = new JPanel(new BorderLayout(12, 12));
        page.setOpaque(false);

        PanelCarte carte = new PanelCarte(18);
        carte.setLayout(new BorderLayout(10, 12));
        carte.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel selection = new JPanel(new GridBagLayout());
        selection.setOpaque(false);
        GridBagConstraints c = contraintes();
        c.gridx = 0; c.gridy = 0; c.weightx = 0;
        selection.add(new JLabel("Type de document :"), c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        selection.add(choixModele, c);
        c.gridx = 0; c.gridy = 1; c.weightx = 0; c.fill = GridBagConstraints.NONE;
        selection.add(new JLabel("Employé :"), c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        selection.add(choixEmploye, c);
        c.gridx = 0; c.gridy = 2; c.weightx = 0; c.fill = GridBagConstraints.NONE;
        selection.add(new JLabel("Date du document (AAAA-MM-JJ) :"), c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        champDateDocument.setText(LocalDate.now().toString());
        selection.add(champDateDocument, c);

        choixModele.addActionListener(e -> reconstruireChamps());

        JScrollPane defilementChamps = new JScrollPane(zoneChamps);
        defilementChamps.setBorder(BorderFactory.createTitledBorder("Informations propres au document"));
        defilementChamps.getViewport().setBackground(Theme.BLANC);
        zoneChamps.setBackground(Theme.BLANC);
        zoneChamps.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton telechargerDirect = new JButton("Télécharger (PNG)");
        telechargerDirect.addActionListener(e -> telechargerDocumentActuel());
        JButton generer = new JButton("Enregistrer et afficher la feuille A4");
        generer.addActionListener(e -> genererDocument());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        actions.add(telechargerDirect);
        actions.add(generer);

        carte.add(selection, BorderLayout.NORTH);
        carte.add(defilementChamps, BorderLayout.CENTER);
        carte.add(actions, BorderLayout.SOUTH);
        page.add(carte, BorderLayout.CENTER);
        return page;
    }

    private JPanel creerOngletHistorique() {
        JPanel page = new JPanel(new BorderLayout(10, 10));
        page.setOpaque(false);
        PanelCarte carte = new PanelCarte(18);
        carte.setLayout(new BorderLayout(10, 12));
        carte.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        tableauHistorique.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableauHistorique.setRowHeight(27);
        JScrollPane defilement = new JScrollPane(tableauHistorique);
        defilement.setBorder(BorderFactory.createLineBorder(Theme.BORDURE));

        JButton actualiser = new JButton("Actualiser");
        actualiser.addActionListener(e -> actualiserHistorique());
        JButton afficher = new JButton("Afficher");
        afficher.addActionListener(e -> afficherDocumentSelectionne());
        JButton telecharger = new JButton("Télécharger (PNG)");
        telecharger.addActionListener(e -> telechargerDocumentSelectionne());
        JButton supprimer = new JButton("Supprimer");
        supprimer.addActionListener(e -> supprimerDocumentSelectionne());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        actions.add(actualiser);
        actions.add(afficher);
        actions.add(telecharger);
        actions.add(supprimer);

        carte.add(defilement, BorderLayout.CENTER);
        carte.add(actions, BorderLayout.SOUTH);
        page.add(carte, BorderLayout.CENTER);
        return page;
    }

    private GridBagConstraints contraintes() {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        return c;
    }

    private void chargerEmployes() {
        DefaultComboBoxModel<Employe> modele = new DefaultComboBoxModel<>();
        for (Employe employe : employeControleur.listerTous()) {
            modele.addElement(employe);
        }
        choixEmploye.setModel(modele);
        choixEmploye.setRenderer((ListCellRenderer<? super Employe>) (liste, valeur, index, selection, focus) -> {
            JLabel etiquette = new JLabel();
            etiquette.setOpaque(true);
            if (valeur != null) {
                etiquette.setText(valeur.getNom() + " " + valeur.getPrenom()
                        + (valeur.getPpr() == null || valeur.getPpr().isBlank() ? "" : " — " + valeur.getPpr()));
            }
            if (selection) {
                etiquette.setBackground(liste.getSelectionBackground());
                etiquette.setForeground(liste.getSelectionForeground());
            } else {
                etiquette.setBackground(liste.getBackground());
                etiquette.setForeground(liste.getForeground());
            }
            return etiquette;
        });
    }

    private void chargerModeles() {
        choixModele.removeAllItems();
        for (ModeleDocument modele : documentControleur.rechercherModeles("")) {
            choixModele.addItem(modele);
        }
        reconstruireChamps();
    }

    private void reconstruireChamps() {
        zoneChamps.removeAll();
        champs.clear();
        ModeleDocument modele = (ModeleDocument) choixModele.getSelectedItem();
        if (modele == null) {
            zoneChamps.revalidate();
            zoneChamps.repaint();
            return;
        }

        GridBagConstraints c = contraintes();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 0;
        int ligne = 0;
        for (ModeleDocument.Champ champ : modele.getChamps()) {
            c.gridx = 0; c.gridy = ligne; c.weightx = 0;
            zoneChamps.add(new JLabel(champ.getLibelle() + (champ.isDate() ? " (AAAA-MM-JJ) :" : " :")), c);
            JTextField saisie = new JTextField(24);
            if (champ.isDate()) {
                saisie.setToolTipText("Format attendu : 2026-12-21");
            }
            c.gridx = 1; c.weightx = 1;
            zoneChamps.add(saisie, c);
            champs.put(champ.getCle(), saisie);
            ligne++;
        }
        if (ligne == 0) {
            c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
            zoneChamps.add(new JLabel("Ce modèle ne nécessite pas de champ supplémentaire."), c);
        }
        zoneChamps.revalidate();
        zoneChamps.repaint();
    }

    private DocumentGenere enregistrerDepuisFormulaire() {
        ModeleDocument modele = (ModeleDocument) choixModele.getSelectedItem();
        Employe employe = (Employe) choixEmploye.getSelectedItem();
        if (modele == null) {
            message("Choisissez un modèle de document.");
            return null;
        }
        if (employe == null) {
            message("Aucun employé n'est disponible dans la base de données.");
            return null;
        }

        Map<String, String> valeurs = new LinkedHashMap<>();
        for (Map.Entry<String, JTextField> entree : champs.entrySet()) {
            valeurs.put(entree.getKey(), entree.getValue().getText());
        }

        try {
            DocumentGenere document = documentControleur.creer(
                    modele, employe, champDateDocument.getText(), valeurs);
            actualiserHistorique();
            return document;
        } catch (IllegalArgumentException ex) {
            message(ex.getMessage());
            return null;
        } catch (RuntimeException ex) {
            message("Impossible d'enregistrer le document : " + ex.getMessage());
            return null;
        }
    }

    private void genererDocument() {
        DocumentGenere document = enregistrerDepuisFormulaire();
        if (document != null) {
            afficherDocument(document);
        }
    }

    private void telechargerDocumentActuel() {
        DocumentGenere document = enregistrerDepuisFormulaire();
        if (document == null) {
            return;
        }
        FeuilleDocument feuille = construireFeuille(document);
        String nomFichier = document.getModele().getCode() + "_" + document.getEmploye().getNom();
        ImpressionDocument.exporterPng(this, feuille, nomFichier);
    }

    private void telechargerDocumentSelectionne() {
        int ligne = tableauHistorique.getSelectedRow();
        if (ligne < 0) {
            message("Sélectionnez un document dans l'historique.");
            return;
        }
        DocumentGenere document = historique.get(tableauHistorique.convertRowIndexToModel(ligne));
        FeuilleDocument feuille = construireFeuille(document);
        String nomFichier = document.getModele().getCode() + "_" + document.getEmploye().getNom();
        ImpressionDocument.exporterPng(this, feuille, nomFichier);
    }

    private FeuilleDocument construireFeuille(DocumentGenere document) {
        List<Absence> absences = new ArrayList<>();
        if (document.getModele().isHistorique()) {
            absences = documentControleur.historiqueDouzeMois(
                    document.getEmploye(), document.getDateDocument());
        }
        return new FeuilleDocument(document, absences);
    }

    private void afficherDocumentSelectionne() {
        int ligne = tableauHistorique.getSelectedRow();
        if (ligne < 0) {
            message("Sélectionnez un document dans l'historique.");
            return;
        }
        afficherDocument(historique.get(tableauHistorique.convertRowIndexToModel(ligne)));
    }

    private void afficherDocument(DocumentGenere document) {
        FeuilleDocument feuille = construireFeuille(document);
        JScrollPane defilement = new JScrollPane(feuille);
        defilement.setPreferredSize(new Dimension(850, 620));

        JDialog dialogue = new JDialog(
                javax.swing.SwingUtilities.getWindowAncestor(this),
                "Aperçu — " + document.getModele().getTitre(),
                java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        dialogue.setLayout(new BorderLayout());

        String nomFichier = document.getModele().getCode() + "_" + document.getEmploye().getNom();
        JButton telecharger = new JButton("Télécharger (PNG)");
        telecharger.addActionListener(e -> ImpressionDocument.exporterPng(dialogue, feuille, nomFichier));
        JButton imprimer = new JButton("Imprimer");
        imprimer.addActionListener(e -> ImpressionDocument.imprimer(dialogue, feuille));
        JButton fermer = new JButton("Fermer");
        fermer.addActionListener(e -> dialogue.dispose());

        JPanel barreHaut = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        barreHaut.add(telecharger);
        barreHaut.add(imprimer);
        barreHaut.add(fermer);

        dialogue.add(barreHaut, BorderLayout.NORTH);
        dialogue.add(defilement, BorderLayout.CENTER);
        dialogue.pack();
        dialogue.setSize(Math.min(dialogue.getWidth(), 920), Math.min(dialogue.getHeight(), 780));
        dialogue.setLocationRelativeTo(this);
        dialogue.setVisible(true);
    }

    private void supprimerDocumentSelectionne() {
        int ligne = tableauHistorique.getSelectedRow();
        if (ligne < 0) {
            message("Sélectionnez un document dans l'historique.");
            return;
        }
        DocumentGenere document = historique.get(tableauHistorique.convertRowIndexToModel(ligne));
        int choix = JOptionPane.showConfirmDialog(this,
                "Supprimer ce document de l'historique ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (choix == JOptionPane.YES_OPTION) {
            try {
                documentControleur.supprimer(document.getId());
                actualiserHistorique();
            } catch (RuntimeException ex) {
                message("Suppression impossible : " + ex.getMessage());
            }
        }
    }

    private void actualiserHistorique() {
        historique = documentControleur.listerHistorique();
        modeleHistorique.setRowCount(0);
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        for (DocumentGenere document : historique) {
            modeleHistorique.addRow(new Object[]{
                document.getId(),
                document.getModele().getTitre(),
                document.getEmploye().getNom() + " " + document.getEmploye().getPrenom(),
                document.getDateDocument().format(format)
            });
        }
    }

    private void message(String texte) {
        JOptionPane.showMessageDialog(this, texte, "Documents administratifs",
                JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void actualiser() {
        chargerEmployes();
        actualiserHistorique();
    }
}