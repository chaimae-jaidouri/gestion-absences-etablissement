package vue;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Gestion indépendante de l'impression et de l'export des feuilles administratives au format A4. */
public final class ImpressionDocument {

    private ImpressionDocument() {
    }

    /** Ouvre le dialogue de choix de l'imprimante puis imprime la feuille sur une page A4. */
    public static void imprimer(Component parent, FeuilleDocument feuille) {
        if (feuille == null) {
            JOptionPane.showMessageDialog(parent,
                    "Aucune feuille à imprimer.", "Impression", JOptionPane.WARNING_MESSAGE);
            return;
        }

        PrinterJob travail = PrinterJob.getPrinterJob();
        travail.setJobName("Document administratif");

        PageFormat format = travail.defaultPage();
        Paper papier = new Paper();
        double largeur = 595.276;  // A4 en points (72 points par pouce)
        double hauteur = 841.890;
        papier.setSize(largeur, hauteur);
        double marge = 28.0;
        papier.setImageableArea(marge, marge, largeur - 2 * marge, hauteur - 2 * marge);
        format.setPaper(papier);
        format.setOrientation(PageFormat.PORTRAIT);

        travail.setPrintable(new Printable() {
            @Override
            public int print(Graphics graphics, PageFormat pageFormat, int pageIndex)
                    throws PrinterException {
                if (pageIndex > 0) return NO_SUCH_PAGE;

                Graphics2D g2 = (Graphics2D) graphics.create();
                try {
                    double zoneLargeur = pageFormat.getImageableWidth();
                    double zoneHauteur = pageFormat.getImageableHeight();
                    double echelle = Math.min(
                            zoneLargeur / feuille.getWidth(),
                            zoneHauteur / feuille.getHeight());

                    double largeurFeuille = feuille.getWidth() * echelle;
                    double hauteurFeuille = feuille.getHeight() * echelle;
                    double x = pageFormat.getImageableX()
                            + (zoneLargeur - largeurFeuille) / 2.0;
                    double y = pageFormat.getImageableY()
                            + (zoneHauteur - hauteurFeuille) / 2.0;

                    g2.translate(x, y);
                    g2.scale(echelle, echelle);
                    feuille.setSize(FeuilleDocument.LARGEUR, FeuilleDocument.HAUTEUR);
                    feuille.printAll(g2);
                } finally {
                    g2.dispose();
                }
                return PAGE_EXISTS;
            }
        }, format);

        if (!travail.printDialog()) return;

        try {
            travail.print();
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(parent,
                    "L'impression a échoué : " + ex.getMessage(),
                    "Erreur d'impression", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Enregistre la feuille A4 en image PNG (fidèle au rendu arabe et au logo). */
    public static void exporterPng(Component parent, FeuilleDocument feuille, String nomParDefaut) {
        if (feuille == null) {
            JOptionPane.showMessageDialog(parent,
                    "Aucune feuille à exporter.", "Export", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Télécharger la feuille en PNG");
        String base = (nomParDefaut == null || nomParDefaut.isBlank()) ? "document" : nomParDefaut;
        chooser.setSelectedFile(new File(base + ".png"));
        chooser.setFileFilter(new FileNameExtensionFilter("Images PNG (*.png)", "png"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File fichier = chooser.getSelectedFile();
        if (!fichier.getName().toLowerCase().endsWith(".png")) {
            fichier = new File(fichier.getParentFile(), fichier.getName() + ".png");
        }

        BufferedImage image = new BufferedImage(
                FeuilleDocument.LARGEUR,
                FeuilleDocument.HAUTEUR,
                BufferedImage.TYPE_INT_ARGB
        );
        Graphics2D g2 = image.createGraphics();
        try {
            feuille.setSize(FeuilleDocument.LARGEUR, FeuilleDocument.HAUTEUR);
            feuille.printAll(g2);
        } finally {
            g2.dispose();
        }

        try {
            ImageIO.write(image, "png", fichier);
            JOptionPane.showMessageDialog(parent,
                    "Document téléchargé :\n" + fichier.getAbsolutePath(),
                    "Téléchargement réussi", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent,
                    "Le téléchargement a échoué : " + ex.getMessage(),
                    "Erreur d'export", JOptionPane.ERROR_MESSAGE);
        }
    }
}