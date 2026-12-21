package design;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JRadioButton;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

// Tout le design est ici : couleurs, polices, textes, logos
public class Theme {

    // ----- Couleurs -----
    public static final Color VERT_FONCE = new Color(0, 77, 51);
    public static final Color VERT = new Color(0, 133, 84);
    public static final Color OR = new Color(230, 180, 60);
    public static final Color ROUGE = new Color(193, 39, 45);
    public static final Color BLEU = new Color(37, 99, 170);
    public static final Color FOND = new Color(243, 246, 245);
    public static final Color BLANC = Color.WHITE;
    public static final Color TEXTE = new Color(33, 37, 41);
    public static final Color TEXTE_GRIS = new Color(108, 117, 125);
    public static final Color BORDURE = new Color(222, 226, 230);

    // ----- Polices -----
    public static final Font TITRE = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font TITRE_PAGE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font SOUS_TITRE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font GRAS = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font PETIT = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font GRAND_CHIFFRE = new Font("Segoe UI", Font.BOLD, 40);

    // ----- Textes -----
    public static final String NOM_APPLICATION = "Gestion de l'école";
    public static final String NOM_ECOLE = "ثانوية السلام التأهيلية";
    public static final String ANNEE_SCOLAIRE = "2026-2027";

    // ----- Images (change l'extension ici si tes logos sont en .jpg) -----
    public static final String LOGO_MINISTERE = "logo_ministere.png";
    public static final String LOGO_ECOLE = "logo_ecole.png";

    // Charge un logo et le redimensionne sans le deformer
    /** Charge un logo depuis le classpath ou depuis les dossiers usuels du projet. */
    public static BufferedImage chargerImage(String nomFichier) {
        if (nomFichier == null || nomFichier.isBlank()) return null;
        String nom = nomFichier.replace("\\", "/");
        String fichier = nom.substring(nom.lastIndexOf('/') + 1);
        String[] ressources = {"/images/" + fichier, "/ressources/" + fichier,
            "/" + fichier};
        for (String ressource : ressources) {
            try (java.io.InputStream in = Theme.class.getResourceAsStream(ressource)) {
                if (in != null) return ImageIO.read(in);
            } catch (IOException ignored) { }
        }
        String[] chemins = {nom, "src/images/" + fichier, "src/ressources/" + fichier,
            "images/" + fichier, "ressources/" + fichier,
            "src\\images\\" + fichier, "src\\ressources\\" + fichier};
        for (String chemin : chemins) {
            try {
                File f = new File(chemin);
                if (f.isFile()) return ImageIO.read(f);
            } catch (IOException ignored) { }
        }
        System.err.println("Logo introuvable : " + fichier);
        return null;
    }

    public static JLabel logo(String chemin, int taille) {
        BufferedImage imageSource = chargerImage(chemin);
        if (imageSource == null) {
            JLabel vide = new JLabel("LOGO", SwingConstants.CENTER);
            vide.setPreferredSize(new Dimension(taille, taille));
            vide.setFont(PETIT);
            vide.setForeground(TEXTE_GRIS);
            return vide;
        }
        double ratio = Math.min((double) taille / imageSource.getWidth(),
                (double) taille / imageSource.getHeight());
        Image image = imageSource.getScaledInstance(
                Math.max(1, (int)(imageSource.getWidth() * ratio)),
                Math.max(1, (int)(imageSource.getHeight() * ratio)), Image.SCALE_SMOOTH);
        return new JLabel(new ImageIcon(image));
    }

    // Bouton principal (vert)
    public static BoutonArrondi bouton(String texte) {
        BoutonArrondi b = new BoutonArrondi(texte, VERT, VERT_FONCE);
        b.setFont(GRAS);
        return b;
    }

    // Bouton du menu a gauche (transparent, s'eclaircit au survol)
    public static BoutonArrondi boutonMenu(String texte) {
        BoutonArrondi b = new BoutonArrondi(texte, new Color(255, 255, 255, 0),
                new Color(255, 255, 255, 45));
        b.setFont(GRAS);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        return b;
    }

    // Bouton gris (Annuler, Effacer...)
    public static BoutonArrondi boutonSecondaire(String texte) {
        BoutonArrondi b = new BoutonArrondi(texte, new Color(108, 117, 125), new Color(73, 80, 87));
        b.setFont(GRAS);
        return b;
    }

    // Bouton rouge (Supprimer...)
    public static BoutonArrondi boutonDanger(String texte) {
        BoutonArrondi b = new BoutonArrondi(texte, ROUGE, new Color(150, 28, 34));
        b.setFont(GRAS);
        return b;
    }

    // Donne le style a un tableau
    public static void styliserTable(JTable table) {
        table.setFont(NORMAL);
        table.setForeground(TEXTE);
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDURE);
        table.setSelectionBackground(new Color(214, 238, 226));
        table.setSelectionForeground(TEXTE);
        table.setFillsViewportHeight(true);

        JTableHeader entete = table.getTableHeader();
        entete.setFont(GRAS);
        entete.setBackground(VERT_FONCE);
        entete.setForeground(BLANC);
        entete.setPreferredSize(new Dimension(100, 34));
        entete.setReorderingAllowed(false);
    }

    // Colore une colonne de statut : vert si la case contient le texte "texteVert", rouge sinon
    public static void colorerColonneStatut(JTable table, int colonne, String texteVert) {
        table.getColumnModel().getColumn(colonne).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valeur,
                    boolean selectionne, boolean focus, int ligne, int col) {
                JLabel etiquette = (JLabel) super.getTableCellRendererComponent(
                        t, valeur, selectionne, focus, ligne, col);
                etiquette.setFont(GRAS);
                etiquette.setForeground(texteVert.equals(valeur) ? VERT : ROUGE);
                return etiquette;
            }
        });
    }

    public static void styliserBoutonRadio(JRadioButton radio) {
        radio.setFont(NORMAL);
        radio.setForeground(TEXTE);
        radio.setOpaque(false);
        radio.setFocusPainted(false);
    }

    public static void styliserCombo(JComboBox<?> combo) {
        combo.setFont(NORMAL);
        combo.setBackground(BLANC);
    }

    // Petit texte au-dessus d'un champ
    public static JLabel etiquette(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(GRAS);
        l.setForeground(TEXTE);
        return l;
    }

    // Donne le style a un champ de saisie
    public static void styliserChamp(JTextField champ) {
        champ.setFont(NORMAL);
        champ.setForeground(TEXTE);
        champ.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
    }
}