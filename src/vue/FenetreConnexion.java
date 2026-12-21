
package vue;

import controleur.AbsenceControleur;
import controleur.AuthControleur;
import controleur.Controleurs;
import controleur.EmployeControleur;
import design.Animation;
import design.BoutonArrondi;
import design.PanelCarte;
import design.Theme;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.Random;
import javax.swing.*;

public class FenetreConnexion extends JFrame {

    private final Controleurs controleurs;
    private final AuthControleur authControleur;

    private final JTextField champEmail = new JTextField(20);
    private final JPasswordField champMotDePasse = new JPasswordField(20);
    private final JLabel messageErreur = new JLabel(" ");
    private final BoutonArrondi boutonConnexion = Theme.bouton("Se connecter");

    private boolean connexionEnCours = false;

    public FenetreConnexion(Controleurs controleurs) {

        if (controleurs == null) {
            throw new IllegalArgumentException("Les contrôleurs ne doivent pas être null.");
        }
        this.controleurs = controleurs;
        this.authControleur = controleurs.getAuth();

        setTitle(Theme.NOM_APPLICATION);
        setSize(980, 620);
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));

        add(new Scene());
        add(creerCoteDroit());
    }

    // ------------------------------------------------------------------
    // Partie droite : le formulaire
    // ------------------------------------------------------------------
    private JPanel creerCoteDroit() {

        JPanel droite = new JPanel(new GridBagLayout());
        droite.setBackground(Theme.FOND);

        PanelCarte carte = new PanelCarte(24);
        carte.setLayout(new GridLayout(0, 1, 0, 5));
        carte.setBorder(BorderFactory.createEmptyBorder(28, 35, 28, 35));

        JLabel titre = new JLabel("Connexion");
        titre.setFont(Theme.TITRE);
        titre.setForeground(Theme.VERT_FONCE);

        JLabel sousTitre = new JLabel("Entrez vos identifiants pour continuer");
        sousTitre.setFont(Theme.PETIT);
        sousTitre.setForeground(Theme.TEXTE_GRIS);

        Theme.styliserChamp(champEmail);
        Theme.styliserChamp(champMotDePasse);

        JCheckBox afficher = new JCheckBox("Afficher le mot de passe");
        afficher.setOpaque(false);
        afficher.setFont(Theme.PETIT);
        afficher.setForeground(Theme.TEXTE_GRIS);
        afficher.setFocusPainted(false);

        final char echoNormal = champMotDePasse.getEchoChar();

        afficher.addActionListener(e ->
                champMotDePasse.setEchoChar(
                        afficher.isSelected() ? (char) 0 : echoNormal));

        messageErreur.setFont(Theme.PETIT);
        messageErreur.setForeground(Theme.ROUGE);

        boutonConnexion.addActionListener(e -> seConnecter());
        getRootPane().setDefaultButton(boutonConnexion);

        carte.add(titre);
        carte.add(sousTitre);
        carte.add(Theme.etiquette("Adresse e-mail"));
        carte.add(champEmail);
        carte.add(Theme.etiquette("Mot de passe"));
        carte.add(champMotDePasse);
        carte.add(afficher);
        carte.add(messageErreur);
        carte.add(boutonConnexion);

        droite.add(carte);

        return droite;
    }

    private void seConnecter() {

        if (connexionEnCours) {
            return;
        }

        try {
            authControleur.connecter(
                    champEmail.getText(),
                    new String(champMotDePasse.getPassword()));

        } catch (IllegalArgumentException ex) {
            messageErreur.setText(ex.getMessage());
            champMotDePasse.setText("");
            Animation.secouer(this);
            return;
        }

        // Identifiants corrects : petite attente animee
        messageErreur.setText(" ");
        connexionEnCours = true;
        boutonConnexion.setText("Connexion en cours...");

        Timer attente = new Timer(900, e -> ouvrirFenetrePrincipale());
        attente.setRepeats(false);
        attente.start();
    }

    private void ouvrirFenetrePrincipale() {

        try {
            FenetrePrincipale principale = new FenetrePrincipale(controleurs);

            principale.setVisible(true);
            dispose();

        } catch (Throwable ex) {

            ex.printStackTrace();

            boutonConnexion.setText("Se connecter");
            connexionEnCours = false;

            JOptionPane.showMessageDialog(
                    this,
                    ex.toString(),
                    "La fenetre principale ne s'ouvre pas",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ------------------------------------------------------------------
    // Partie gauche : la scene animee (decor)
    // ------------------------------------------------------------------
    private static class Scene extends JPanel {

        private final long debut = System.currentTimeMillis();
        private final Timer minuteur = new Timer(33, e -> repaint());

        private final BufferedImage logoEcole =
                chargerRond(Theme.LOGO_ECOLE, 198);

        private final BufferedImage logoMinistere =
                charger(Theme.LOGO_MINISTERE, 46);

        private final double[] bulleX = new double[14];
        private final double[] bulleRayon = new double[14];
        private final double[] bulleVitesse = new double[14];
        private final double[] bulleDepart = new double[14];

        Scene() {

            Random hasard = new Random(7);

            for (int i = 0; i < bulleX.length; i++) {
                bulleX[i] = hasard.nextDouble();
                bulleRayon[i] = 6 + hasard.nextDouble() * 16;
                bulleVitesse[i] = 18 + hasard.nextDouble() * 22;
                bulleDepart[i] = hasard.nextDouble() * 700;
            }
        }

        @Override
        public void addNotify() {
            super.addNotify();
            minuteur.start();
        }

        @Override
        public void removeNotify() {
            minuteur.stop();
            super.removeNotify();
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);

            int w = getWidth();
            int h = getHeight();

            double t = (System.currentTimeMillis() - debut) / 1000.0;

            g2.setPaint(new GradientPaint(
                    0, 0, Theme.VERT_FONCE,
                    w, h, Theme.VERT));

            g2.fillRect(0, 0, w, h);

            dessinerEtoile(g2, w * 0.95, h * 0.10, 130, t * 7, 26);
            dessinerEtoile(g2, w * 0.02, h * 0.92, 170, -t * 5, 22);
            dessinerBulles(g2, w, h, t);
            dessinerEntete(g2, t);
            dessinerLogoCentral(g2, w * 0.5, h * 0.42, t);
            dessinerAutocollants(g2, w * 0.5, h * 0.42, t);
            dessinerTextes(g2, w, h, t);

            g2.dispose();
        }

        private void dessinerEtoile(Graphics2D g2, double cx, double cy,
                                    double demi, double angle, int alpha) {

            g2.setStroke(new BasicStroke(2.2f));

            for (int niveau = 0; niveau < 2; niveau++) {

                double d = demi * (niveau == 0 ? 1.0 : 0.62);

                g2.setColor(new Color(255, 255, 255, alpha));

                for (int k = 0; k < 2; k++) {

                    AffineTransform ancien = g2.getTransform();

                    g2.translate(cx, cy);
                    g2.rotate(Math.toRadians(
                            angle * (niveau == 0 ? 1 : -1) + k * 45));

                    g2.draw(new Rectangle2D.Double(-d, -d, d * 2, d * 2));

                    g2.setTransform(ancien);
                }
            }
        }

        private void dessinerBulles(Graphics2D g2, int w, int h, double t) {

            for (int i = 0; i < bulleX.length; i++) {

                double parcours = h + 60;

                double y = h + 30 -
                        ((t * bulleVitesse[i] + bulleDepart[i]) % parcours);

                double x = bulleX[i] * w +
                        Math.sin(t * 0.9 + i) * 14;

                double r = bulleRayon[i];

                g2.setColor(new Color(255, 255, 255, 24));

                g2.fill(new Ellipse2D.Double(
                        x - r, y - r, r * 2, r * 2));
            }
        }

        private void dessinerEntete(Graphics2D g2, double t) {

            double p = progres(t, 0.2, 0.8);
            int alpha = (int) (255 * p);

            AffineTransform ancien = g2.getTransform();

            g2.translate((1 - p) * -40, 0);

            g2.setColor(new Color(255, 255, 255, alpha));

            g2.fill(new RoundRectangle2D.Double(
                    32, 28, 62, 62, 16, 16));

            if (logoMinistere != null) {

                Composite ancienComposite = g2.getComposite();

                g2.setComposite(AlphaComposite.getInstance(
                        AlphaComposite.SRC_OVER, (float) p));

                g2.drawImage(
                        logoMinistere,
                        32 + (62 - logoMinistere.getWidth()) / 2,
                        28 + (62 - logoMinistere.getHeight()) / 2,
                        null);

                g2.setComposite(ancienComposite);
            }

            g2.setFont(Theme.PETIT.deriveFont(Font.BOLD, 11f));

            g2.setColor(new Color(
                    Theme.OR.getRed(),
                    Theme.OR.getGreen(),
                    Theme.OR.getBlue(),
                    alpha));

            g2.drawString("ROYAUME DU MAROC", 108, 52);

            g2.setFont(Theme.NORMAL.deriveFont(Font.BOLD, 13f));
            g2.setColor(new Color(255, 255, 255, alpha));

            g2.drawString(
                    "Ministère de l'Éducation Nationale", 108, 72);

            g2.setTransform(ancien);
        }

        private void dessinerLogoCentral(Graphics2D g2,
                                         double cx, double cy, double t) {

            double echelle = easeOutBack(progres(t, 0.0, 1.1));

            if (echelle < 0.02) {
                return;
            }

            int rayon = 105;

            AffineTransform ancien = g2.getTransform();

            g2.translate(cx, cy);
            g2.scale(echelle, echelle);

            double pulse = 1 + 0.06 * Math.sin(t * 2.2);

            float rayonHalo = (float) ((rayon + 70) * pulse);

            g2.setPaint(new RadialGradientPaint(
                    new Point2D.Float(0, 0),
                    rayonHalo,
                    new float[]{0f, 1f},
                    new Color[]{
                        new Color(230, 180, 60, 110),
                        new Color(230, 180, 60, 0)
                    }));

            g2.fill(new Ellipse2D.Double(
                    -rayonHalo, -rayonHalo,
                    rayonHalo * 2, rayonHalo * 2));

            float phase = (float) (t * 18);

            g2.setStroke(new BasicStroke(
                    4f, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND,
                    1f, new float[]{0.1f, 13f}, phase));

            g2.setColor(Theme.OR);

            double r1 = rayon + 24;

            g2.draw(new Ellipse2D.Double(
                    -r1, -r1, r1 * 2, r1 * 2));

            double r2 = rayon + 10 + Math.sin(t * 2.2) * 3;

            g2.setStroke(new BasicStroke(1.6f));
            g2.setColor(new Color(255, 255, 255, 130));

            g2.draw(new Ellipse2D.Double(
                    -r2, -r2, r2 * 2, r2 * 2));

            g2.setColor(new Color(0, 0, 0, 40));

            g2.fill(new Ellipse2D.Double(
                    -rayon + 3, -rayon + 8,
                    rayon * 2, rayon * 2));

            g2.setColor(Color.WHITE);

            g2.fill(new Ellipse2D.Double(
                    -rayon, -rayon, rayon * 2, rayon * 2));

            if (logoEcole != null) {

                g2.drawImage(
                        logoEcole,
                        -logoEcole.getWidth() / 2,
                        -logoEcole.getHeight() / 2,
                        null);

            } else {

                g2.setFont(Theme.SOUS_TITRE);
                g2.setColor(Theme.TEXTE_GRIS);

                FontMetrics fm = g2.getFontMetrics();

                g2.drawString(
                        "LOGO",
                        -fm.stringWidth("LOGO") / 2,
                        fm.getAscent() / 2 - 3);
            }

            g2.setTransform(ancien);
        }

        private void dessinerAutocollants(Graphics2D g2,
                                          double cx, double cy, double t) {

            double[][] positions = {
                {-170, -60}, {170, -85},
                {-155, 95}, {160, 90}
            };

            for (int i = 0; i < positions.length; i++) {

                double e = easeOutBack(
                        progres(t, 0.7 + i * 0.18, 0.7));

                if (e < 0.02) {
                    continue;
                }

                double flottement = Math.sin(t * 1.6 + i * 1.7) * 7;
                double inclinaison = Math.sin(t * 1.2 + i) * 8;

                AffineTransform ancien = g2.getTransform();

                g2.translate(
                        cx + positions[i][0],
                        cy + positions[i][1] + flottement);

                g2.rotate(Math.toRadians(inclinaison));
                g2.scale(e, e);

                g2.setColor(new Color(0, 0, 0, 35));

                g2.fill(new Ellipse2D.Double(-29, -26, 60, 60));

                g2.setColor(Color.WHITE);

                g2.fill(new Ellipse2D.Double(-31, -31, 62, 62));

                g2.setStroke(new BasicStroke(3f));
                g2.setColor(Theme.OR);

                g2.draw(new Ellipse2D.Double(-31, -31, 62, 62));

                if (i == 0) {
                    dessinerBonnet(g2);
                } else if (i == 1) {
                    dessinerLivre(g2);
                } else if (i == 2) {
                    dessinerEtoileOr(g2);
                } else {
                    dessinerCrayon(g2);
                }

                g2.setTransform(ancien);
            }
        }

        private void dessinerBonnet(Graphics2D g2) {

            Path2D base = new Path2D.Double();

            base.moveTo(-12, -1);
            base.lineTo(-12, 9);
            base.quadTo(0, 17, 12, 9);
            base.lineTo(12, -1);
            base.closePath();

            g2.setColor(Theme.VERT);
            g2.fill(base);

            Path2D plateau = new Path2D.Double();

            plateau.moveTo(0, -15);
            plateau.lineTo(21, -5);
            plateau.lineTo(0, 5);
            plateau.lineTo(-21, -5);
            plateau.closePath();

            g2.setColor(Theme.VERT_FONCE);
            g2.fill(plateau);

            g2.setStroke(new BasicStroke(2f));
            g2.setColor(Theme.OR);

            g2.draw(new Line2D.Double(17, -4, 17, 8));
            g2.fill(new Ellipse2D.Double(14.5, 7, 5, 5));
        }

        private void dessinerLivre(Graphics2D g2) {

            Path2D gauche = new Path2D.Double();

            gauche.moveTo(-20, -11);
            gauche.lineTo(-1, -6);
            gauche.lineTo(-1, 13);
            gauche.lineTo(-20, 8);
            gauche.closePath();

            Path2D droite = new Path2D.Double();

            droite.moveTo(20, -11);
            droite.lineTo(1, -6);
            droite.lineTo(1, 13);
            droite.lineTo(20, 8);
            droite.closePath();

            g2.setColor(Theme.BLEU);
            g2.fill(gauche);

            g2.setColor(new Color(96, 150, 210));
            g2.fill(droite);

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.5f));

            for (int k = 0; k < 3; k++) {

                g2.draw(new Line2D.Double(
                        -16, -5 + k * 5, -5, -2 + k * 5));

                g2.draw(new Line2D.Double(
                        16, -5 + k * 5, 5, -2 + k * 5));
            }
        }

        private void dessinerEtoileOr(Graphics2D g2) {

            Path2D etoile = new Path2D.Double();

            for (int k = 0; k < 10; k++) {

                double r = (k % 2 == 0) ? 20 : 8.5;
                double a = Math.toRadians(-90 + k * 36);

                double x = Math.cos(a) * r;
                double y = Math.sin(a) * r + 1;

                if (k == 0) {
                    etoile.moveTo(x, y);
                } else {
                    etoile.lineTo(x, y);
                }
            }

            etoile.closePath();

            g2.setColor(Theme.OR);
            g2.fill(etoile);
        }

        private void dessinerCrayon(Graphics2D g2) {

            AffineTransform ancien = g2.getTransform();

            g2.rotate(Math.toRadians(40));

            g2.setColor(Theme.OR);

            g2.fill(new RoundRectangle2D.Double(
                    -5, -17, 10, 27, 3, 3));

            Path2D pointe = new Path2D.Double();

            pointe.moveTo(-5, 10);
            pointe.lineTo(5, 10);
            pointe.lineTo(0, 20);
            pointe.closePath();

            g2.setColor(new Color(240, 205, 165));
            g2.fill(pointe);

            g2.setColor(Theme.ROUGE);

            g2.fill(new RoundRectangle2D.Double(
                    -5, -22, 10, 7, 3, 3));

            g2.setTransform(ancien);
        }

        private void dessinerTextes(Graphics2D g2, int w, int h, double t) {

            double cx = w / 2.0;

            int y = (int) (h * 0.42) + 105 + 78;

            String titre = "Bienvenue";

            int lettres = (int) Math.max(
                    0, Math.min(titre.length(), (t - 1.0) * 9));

            g2.setFont(Theme.TITRE.deriveFont(36f));
            g2.setColor(Color.WHITE);

            int largeur = g2.getFontMetrics().stringWidth(titre);

            g2.drawString(
                    titre.substring(0, lettres),
                    (int) (cx - largeur / 2.0), y);

            Color clair = new Color(215, 235, 225);

            texteFondu(g2, Theme.NOM_ECOLE,
                    Theme.SOUS_TITRE.deriveFont(19f),
                    Theme.OR, cx, y + 38, progres(t, 2.0, 0.8));

            texteFondu(g2,
                    "Application de gestion de l'établissement",
                    Theme.NORMAL, clair, cx, y + 68,
                    progres(t, 2.4, 0.8));

            texteFondu(g2,
                    "Année scolaire " + Theme.ANNEE_SCOLAIRE,
                    Theme.PETIT, clair, cx, h - 26,
                    progres(t, 2.8, 0.8));
        }

        private void texteFondu(Graphics2D g2, String texte,
                                Font police, Color couleur,
                                double cx, int y, double p) {

            if (p <= 0) {
                return;
            }

            g2.setFont(police);

            g2.setColor(new Color(
                    couleur.getRed(),
                    couleur.getGreen(),
                    couleur.getBlue(),
                    (int) (255 * p)));

            int largeur = g2.getFontMetrics().stringWidth(texte);

            g2.drawString(
                    texte,
                    (int) (cx - largeur / 2.0),
                    y + (int) ((1 - p) * 12));
        }

        private static double progres(double t,
                                      double debut, double duree) {

            return Math.max(
                    0, Math.min(1, (t - debut) / duree));
        }

        private static double easeOutBack(double x) {

            double c1 = 1.70158;
            double c3 = c1 + 1;

            return 1 + c3 * Math.pow(x - 1, 3)
                    + c1 * Math.pow(x - 1, 2);
        }

        private static BufferedImage charger(String chemin, int max) {

            BufferedImage source = Theme.chargerImage(chemin);
            if (source == null) return null;
            ImageIcon icone = new ImageIcon(source);

            double ratio = Math.min(
                    (double) max / icone.getIconWidth(),
                    (double) max / icone.getIconHeight());

            int w = Math.max(1, (int) (icone.getIconWidth() * ratio));
            int h = Math.max(1, (int) (icone.getIconHeight() * ratio));

            BufferedImage image = new BufferedImage(
                    w, h, BufferedImage.TYPE_INT_ARGB);

            Graphics2D g = image.createGraphics();

            g.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);

            g.drawImage(reduire(icone, w, h), 0, 0, null);
            g.dispose();

            return image;
        }

        private static BufferedImage chargerRond(
                String chemin, int diametre) {

            BufferedImage source = Theme.chargerImage(chemin);
            if (source == null) return null;
            ImageIcon icone = new ImageIcon(source);

            double ratio = Math.max(
                    (double) diametre / icone.getIconWidth(),
                    (double) diametre / icone.getIconHeight());

            int w = (int) Math.ceil(icone.getIconWidth() * ratio);
            int h = (int) Math.ceil(icone.getIconHeight() * ratio);

            BufferedImage rond = new BufferedImage(
                    diametre, diametre, BufferedImage.TYPE_INT_ARGB);

            Graphics2D g = rond.createGraphics();

            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g.fill(new Ellipse2D.Double(
                    0, 0, diametre, diametre));

            g.setComposite(AlphaComposite.SrcIn);

            g.drawImage(
                    reduire(icone, w, h),
                    (diametre - w) / 2,
                    (diametre - h) / 2,
                    null);

            g.dispose();

            return rond;
        }

        private static Image reduire(ImageIcon icone, int w, int h) {

            Image reduite = icone.getImage().getScaledInstance(
                    w, h, Image.SCALE_SMOOTH);

            return new ImageIcon(reduite).getImage();
        }
    }
}
