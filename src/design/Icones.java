package design;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;

// Les "stickers" : une petite image dessinee pour chaque modele de document
public class Icones {

    // nom : calendrier, poussette, bebe, alliance, biberon, horloge, medical
    public static ImageIcon icone(String nom, int taille) {
        BufferedImage image = new BufferedImage(taille, taille, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.scale(taille / 100.0, taille / 100.0);   // on dessine toujours dans un carre de 100 x 100

        Color fond;
        if (nom.equals("calendrier")) {
            fond = new Color(222, 236, 250);
        } else if (nom.equals("poussette")) {
            fond = new Color(252, 228, 236);
        } else if (nom.equals("bebe")) {
            fond = new Color(255, 240, 205);
        } else if (nom.equals("alliance")) {
            fond = new Color(255, 232, 214);
        } else if (nom.equals("biberon")) {
            fond = new Color(224, 244, 240);
        } else if (nom.equals("horloge")) {
            fond = new Color(236, 230, 250);
        } else {
            fond = new Color(252, 226, 226);
        }
        g.setColor(fond);
        g.fill(new RoundRectangle2D.Double(0, 0, 100, 100, 30, 30));

        if (nom.equals("calendrier")) {
            calendrier(g);
        } else if (nom.equals("poussette")) {
            poussette(g);
        } else if (nom.equals("bebe")) {
            bebe(g);
        } else if (nom.equals("alliance")) {
            alliance(g);
        } else if (nom.equals("biberon")) {
            biberon(g);
        } else if (nom.equals("horloge")) {
            horloge(g);
        } else {
            medical(g);
        }
        g.dispose();
        return new ImageIcon(image);
    }

    private static void calendrier(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.fill(new RoundRectangle2D.Double(24, 28, 52, 48, 8, 8));
        g.setColor(Theme.BLEU);
        g.fill(new RoundRectangle2D.Double(24, 28, 52, 14, 8, 8));
        g.fillRect(24, 36, 52, 6);
        g.setColor(Color.WHITE);
        g.fill(new RoundRectangle2D.Double(35, 22, 5, 12, 3, 3));
        g.fill(new RoundRectangle2D.Double(60, 22, 5, 12, 3, 3));
        g.setColor(new Color(150, 180, 215));
        for (int ligne = 0; ligne < 2; ligne++) {
            for (int colonne = 0; colonne < 3; colonne++) {
                g.fill(new RoundRectangle2D.Double(32 + colonne * 14, 49 + ligne * 12, 9, 7, 2, 2));
            }
        }
    }

    private static void poussette(Graphics2D g) {
        g.setColor(new Color(232, 90, 130));
        g.fill(new Arc2D.Double(26, 30, 44, 44, 90, 180, Arc2D.PIE));   // la capote
        g.setColor(new Color(244, 150, 180));
        g.fill(new RoundRectangle2D.Double(46, 52, 30, 14, 8, 8));       // le panier
        g.setColor(new Color(90, 90, 100));
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(70, 40, 82, 32));                       // la poignee
        g.draw(new Line2D.Double(46, 70, 46, 76));
        g.fill(new Ellipse2D.Double(32, 70, 14, 14));                    // les roues
        g.fill(new Ellipse2D.Double(64, 70, 14, 14));
    }

    private static void bebe(Graphics2D g) {
        g.setColor(new Color(255, 214, 170));
        g.fill(new Ellipse2D.Double(26, 30, 48, 48));                    // le visage
        g.setColor(new Color(110, 160, 220));
        g.fill(new Arc2D.Double(26, 24, 48, 40, 0, 180, Arc2D.CHORD));   // le bonnet
        g.setColor(new Color(60, 60, 70));
        g.fill(new Ellipse2D.Double(38, 54, 6, 6));                      // les yeux
        g.fill(new Ellipse2D.Double(56, 54, 6, 6));
        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(41, 56, 18, 14, 200, 140, Arc2D.OPEN));  // le sourire
        g.setColor(new Color(255, 160, 160));
        g.fill(new Ellipse2D.Double(32, 62, 8, 6));                      // les joues
        g.fill(new Ellipse2D.Double(60, 62, 8, 6));
    }

    private static void alliance(Graphics2D g) {
        g.setColor(new Color(232, 180, 60));
        g.setStroke(new BasicStroke(7f));
        g.draw(new Ellipse2D.Double(32, 44, 36, 36));                    // l'anneau
        Path2D diamant = new Path2D.Double();
        diamant.moveTo(50, 20);
        diamant.lineTo(60, 30);
        diamant.lineTo(50, 44);
        diamant.lineTo(40, 30);
        diamant.closePath();
        g.setColor(new Color(90, 190, 230));
        g.fill(diamant);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(new Line2D.Double(40, 30, 60, 30));
    }

    private static void biberon(Graphics2D g) {
        g.setColor(new Color(250, 250, 255));
        g.fill(new RoundRectangle2D.Double(36, 42, 28, 40, 10, 10));      // le corps
        g.setColor(new Color(150, 205, 230));
        g.fill(new RoundRectangle2D.Double(36, 58, 28, 24, 10, 10));      // le lait
        g.fillRect(36, 58, 28, 8);
        g.setColor(new Color(120, 130, 140));
        g.fill(new RoundRectangle2D.Double(33, 38, 34, 9, 4, 4));        // le bouchon
        g.setColor(new Color(244, 160, 180));
        Path2D tetine = new Path2D.Double();
        tetine.moveTo(43, 38);
        tetine.quadTo(50, 14, 57, 38);
        tetine.closePath();
        g.fill(tetine);
        g.setColor(new Color(120, 130, 140));
        g.setStroke(new BasicStroke(2f));
        g.draw(new Line2D.Double(46, 52, 54, 52));
        g.draw(new Line2D.Double(46, 62, 54, 62));
        g.draw(new Line2D.Double(46, 72, 54, 72));
    }

    private static void horloge(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(24, 24, 52, 52));
        g.setColor(new Color(120, 90, 200));
        g.setStroke(new BasicStroke(6f));
        g.draw(new Ellipse2D.Double(24, 24, 52, 52));
        g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(50, 50, 50, 33));                       // les aiguilles
        g.draw(new Line2D.Double(50, 50, 62, 56));
    }

    private static void medical(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.fill(new RoundRectangle2D.Double(30, 20, 40, 60, 8, 8));       // la feuille
        g.setColor(new Color(225, 70, 70));
        g.fill(new RoundRectangle2D.Double(45, 33, 10, 30, 3, 3));       // la croix
        g.fill(new RoundRectangle2D.Double(35, 43, 30, 10, 3, 3));
        g.setColor(new Color(200, 205, 215));
        g.fillRect(37, 70, 26, 3);
    }
}
