package vue;

import design.Theme;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import javax.imageio.ImageIO;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import modele.Absence;
import modele.DocumentGenere;
import modele.Employe;
import modele.Etablissement;
import modele.ModeleDocument;

// Une feuille A4 (794 x 1123 pixels) dessinee a partir du modele et des informations de l'employe
public class FeuilleDocument extends JPanel {

    public static final int LARGEUR = 794;
    public static final int HAUTEUR = 1123;

    private static final int MARGE = 45;
    private static final int DROITE = LARGEUR - MARGE;
    private static final int GAUCHE = MARGE;
    private static final String POINTS = "..............................";
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Font normal = new Font("Arial", Font.PLAIN, 14);
    private final Font gras = new Font("Arial", Font.BOLD, 14);
    private final Font petit = new Font("Arial", Font.PLAIN, 12);
    private final Font petitGras = new Font("Arial", Font.BOLD, 12);
    private final Font titre = new Font("Arial", Font.BOLD, 26);

    private final DocumentGenere document;
    private final List<Absence> historique;
    private final Map<String, String> variables;
    // Un seul logo sur la feuille : le logo du ministère, agrandi.
    private final BufferedImage logoMinistere = chargerLogo(Theme.LOGO_MINISTERE, 120);

    public FeuilleDocument(DocumentGenere document, List<Absence> historique) {
        this.document = document;
        this.historique = historique;
        this.variables = construireVariables();
        setPreferredSize(new Dimension(LARGEUR, HAUTEUR));
        setSize(LARGEUR, HAUTEUR);
        setBackground(Color.WHITE);
    }

    // ------------------------------------------------------------------
    // Les informations qui remplissent les {trous} du modele
    // ------------------------------------------------------------------
    private Map<String, String> construireVariables() {
        Employe e = document.getEmploye();
        ModeleDocument modele = document.getModele();
        Map<String, String> v = new HashMap<>();

        v.put("nom", e.getNom() + " " + e.getPrenom());
        v.put("ppr", plein(e.getPpr()));
        v.put("cin", plein(e.getCin()));
        v.put("cadre", plein(e.getCadre()));
        v.put("mission", plein(e.getMission()));
        v.put("matiere", plein(e.getMatiere()));
        v.put("adresse", plein(e.getAdresse()));
        v.put("telephone", plein(e.getTelephone()));
        v.put("directeur", Etablissement.DIRECTEUR);
        v.put("ecole", Etablissement.ECOLE);
        v.put("date", document.getDateDocument().format(FORMAT));

        for (ModeleDocument.Champ champ : modele.getChamps()) {
            String valeur = document.valeur(champ.getCle());
            if (champ.isDate() && !valeur.isEmpty()) {
                valeur = LocalDate.parse(valeur).format(FORMAT);
            }
            v.put(champ.getCle(), plein(valeur));
        }

        // La duree : celle tapee par l'utilisateur, sinon calculee entre "debut" et "fin"
        if (!document.valeur("duree").isEmpty()) {
            v.put("duree", document.valeur("duree"));
        } else if (!document.valeur("debut").isEmpty() && !document.valeur("fin").isEmpty()) {
            long jours = ChronoUnit.DAYS.between(LocalDate.parse(document.valeur("debut")),
                    LocalDate.parse(document.valeur("fin"))) + 1;
            v.put("duree", libelleJours((int) jours));
        } else {
            v.put("duree", POINTS);
        }
        return v;
    }

    // Une information absente est remplacee par des points (a completer au stylo)
    private String plein(String texte) {
        return (texte == null || texte.isBlank()) ? POINTS : texte;
    }

    private String substituer(String modele) {
        String texte = modele;
        for (Map.Entry<String, String> entree : variables.entrySet()) {
            texte = texte.replace("{" + entree.getKey() + "}", entree.getValue());
        }
        return texte.replaceAll("\\{[A-Za-z]+\\}", POINTS);
    }

    // Le mot "jours" en arabe change selon le nombre
    private String libelleJours(int n) {
        if (n == 1) {
            return "يوم واحد";
        }
        if (n == 2) {
            return "يومان";
        }
        if (n <= 10) {
            return n + " أيام";
        }
        return n + " يوما";
    }

    // ------------------------------------------------------------------
    // Le dessin
    // ------------------------------------------------------------------
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, LARGEUR, HAUTEUR);
        g2.setColor(Color.BLACK);

        dessinerEntete(g2);
        String mode = document.getModele().getMode();
        if (ModeleDocument.DEMANDE.equals(mode)) {
            dessinerDemande(g2);
        } else if (ModeleDocument.LETTRE.equals(mode)) {
            dessinerLettre(g2);
        } else {
            dessinerRecu(g2);
        }
        g2.dispose();
    }

    // En-tête : texte institutionnel à droite et logo du ministère à gauche.
    private void dessinerEntete(Graphics2D g2) {
        g2.setFont(new Font("Arial", Font.BOLD, 13));
        droite(g2, Etablissement.ROYAUME, DROITE, 52);
        g2.setFont(new Font("Arial", Font.PLAIN, 13));
        droite(g2, Etablissement.MINISTERE, DROITE, 74);
        droite(g2, Etablissement.DIRECTION, DROITE, 96);
        droite(g2, Etablissement.ECOLE, DROITE, 118);

        // Logo du ministère uniquement : placé à gauche et agrandi.
        if (logoMinistere != null) {
            int xLogo = GAUCHE;
            int yLogo = 10 + (120 - logoMinistere.getHeight()) / 2;
            g2.drawImage(logoMinistere, xLogo, yLogo, null);
        }
        g2.setColor(new Color(140, 140, 140));
        g2.setStroke(new BasicStroke(1f));
        g2.drawLine(GAUCHE, 134, DROITE, 134);
        g2.setColor(Color.BLACK);
    }

    // ----- Mise en page 1 : demande de conge avec tableau des 12 mois -----
    private void dessinerDemande(Graphics2D g2) {
        ModeleDocument modele = document.getModele();
        dessinerDateEtNumero(g2, 162);

        List<String> employe = new ArrayList<>();
        employe.add(modele.getEtiquetteDe() + " " + variables.get("nom"));
        employe.add("رقم التأجير : " + variables.get("ppr"));
        employe.add("رقم بطاقة التعريف الوطنية : " + variables.get("cin"));
        employe.add("الإطار : " + variables.get("cadre"));
        employe.add("المهمة : " + variables.get("mission"));
        if (document.getEmploye().getMatiere() != null) {
            employe.add("المادة : " + variables.get("matiere"));
        }
        int y = dessinerBlocs(g2, employe, 190);

        y = dessinerTitre(g2, modele.getTitre(), y + 14);
        y = dessinerCorps(g2, y + 22, 28);

        // la signature de l'employe, a gauche
        g2.setFont(gras);
        centre(g2, "توقيع الموظف(ة)", 150, y + 8);
        y += 62;

        if (modele.isHistorique()) {
            g2.setFont(gras);
            centre(g2, "بيان الرخص المتمتع بها خلال 12 شهرا السابقة", LARGEUR / 2.0, y + 14);
            y = dessinerTableau(g2, y + 26);
        }

        // le bas de la feuille
        y += 26;
        g2.setFont(normal);
        y = ligneEnPointilles(g2, "المرفقات :", y);
        y = ligneEnPointilles(g2, "رأي رئيس المؤسسة :", y + 6);
        g2.setFont(gras);
        centre(g2, "توقيع الرئيس المباشر", 150, y + 18);
        g2.setFont(normal);
        centre(g2, Etablissement.VILLE + " في : " + variables.get("date"), 150, y + 40);
    }

    // ----- Mise en page 2 : lettre administrative avec objet et reference -----
    private void dessinerLettre(Graphics2D g2) {
        ModeleDocument modele = document.getModele();
        dessinerDateEtNumero(g2, 162);

        List<String> employe = new ArrayList<>();
        employe.add(modele.getEtiquetteDe() + " " + variables.get("nom"));
        employe.add("رقم التأجير : " + variables.get("ppr"));
        employe.add("المهمة الحالية : " + variables.get("mission"));
        if (document.getEmploye().getMatiere() != null) {
            employe.add("المادة : " + variables.get("matiere"));
        }
        int y = dessinerBlocs(g2, employe, 190);

        g2.setFont(normal);
        y = ligneEnPointilles(g2, "رقم الإرسال :", y + 14);
        y = ligneEnPointilles(g2, "وتاريخه :", y + 6);

        g2.setFont(gras);
        y = paragraphe(g2, "الموضوع : " + modele.getObjet(), DROITE, y + 22, DROITE - GAUCHE, 24);
        g2.setFont(normal);
        if (modele.getReference() != null) {
            y = paragraphe(g2, "المرجع : " + modele.getReference(), DROITE, y + 4, DROITE - GAUCHE, 24);
        }

        g2.setFont(gras);
        centre(g2, modele.getSalutation(), LARGEUR / 2.0, y + 40);
        y = dessinerCorps(g2, y + 76, 32);

        g2.setFont(gras);
        droite(g2, "توقيع الموظفة", DROITE - 30, y + 40);
        centre(g2, "المدير", 170, y + 40);
    }

    // ----- Mise en page 3 : recu / attestation -----
    private void dessinerRecu(Graphics2D g2) {
        ModeleDocument modele = document.getModele();
        g2.setFont(normal);
        g2.drawString(Etablissement.VILLE + " في : " + variables.get("date"), GAUCHE, 166);

        int y = dessinerTitre(g2, modele.getTitre(), 200);
        y = dessinerCorps(g2, y + 40, 40);

        g2.setFont(gras);
        centre(g2, "توقيع المدير(ة) والخاتم", 170, y + 30);
        g2.setColor(new Color(150, 150, 150));
        g2.draw(new java.awt.geom.RoundRectangle2D.Double(GAUCHE + 20, y + 42, 250, 110, 12, 12));
        g2.setColor(Color.BLACK);
    }

    // ------------------------------------------------------------------
    // Les elements de dessin
    // ------------------------------------------------------------------
    private void dessinerDateEtNumero(Graphics2D g2, int y) {
        g2.setFont(normal);
        g2.drawString(Etablissement.VILLE + " في : " + variables.get("date"), GAUCHE, y);
        int numero = document.getEmploye().getNumeroOrdre();
        if (numero == 0) {
            numero = document.getEmploye().getId();
        }
        droite(g2, "الرقم الترتيبي : " + numero, DROITE, y);
    }

    // Deux blocs cote a cote : l'employe (a droite) et le destinataire (a gauche)
    private int dessinerBlocs(Graphics2D g2, List<String> employe, int y) {
        int hauteurLigne = 22;
        g2.setFont(gras);
        int yDroite = y;
        for (int i = 0; i < employe.size(); i++) {
            g2.setFont(i == 0 ? gras : normal);
            droite(g2, employe.get(i), DROITE, yDroite);
            yDroite += hauteurLigne;
        }

        String[] destinataire = {
            "إلى السيد :",
            "المدير الإقليمي لوزارة التربية الوطنية",
            "والتعليم الأولي والرياضة",
            "مصلحة تدبير الموارد البشرية",
            "مكتب الرخص والتغيبات",
            Etablissement.DIRECTION,
            "تحت إشراف السيد :",
            "مدير " + Etablissement.ECOLE,
            Etablissement.VILLE
        };
        int yGauche = y;
        for (int i = 0; i < destinataire.length; i++) {
            g2.setFont((i == 0 || i == 6) ? petitGras : petit);
            centre(g2, destinataire[i], 215, yGauche);
            yGauche += 20;
        }
        return Math.max(yDroite, yGauche);
    }

    // Le titre dans un cadre, au milieu de la page
    private int dessinerTitre(Graphics2D g2, String texte, int y) {
        g2.setFont(titre);
        int largeur = (int) largeurTexte(g2, texte) + 70;
        int x = (LARGEUR - largeur) / 2;
        g2.setStroke(new BasicStroke(1.6f));
        g2.drawRect(x, y, largeur, 46);
        centre(g2, texte, LARGEUR / 2.0, y + 33);
        g2.setStroke(new BasicStroke(1f));
        return y + 46;
    }

    // Les paragraphes du modele, avec les trous remplis
    private int dessinerCorps(Graphics2D g2, int y, int interligne) {
        g2.setFont(normal);
        boolean avantSalutation = ModeleDocument.DEMANDE.equals(document.getModele().getMode());
        if (avantSalutation) {
            g2.setFont(gras);
            centre(g2, document.getModele().getSalutation(), LARGEUR / 2.0, y);
            y += interligne + 6;
            g2.setFont(normal);
        }
        for (String ligne : document.getModele().getCorps()) {
            y = paragraphe(g2, substituer(ligne), DROITE, y, DROITE - GAUCHE, interligne);
        }
        return y;
    }

    // Le tableau des absences des 12 derniers mois (colonnes de droite a gauche)
    private int dessinerTableau(Graphics2D g2, int y) {
        int[] largeurs = {250, 90, 110, 110, 144};
        String[] entetes = {"نوع الرخصة", "المدة", "من", "إلى", "ملاحظات"};
        int hauteur = 26;

        List<Absence> lignes = historique;
        int ignorees = 0;
        if (lignes.size() > 6) {
            ignorees = lignes.size() - 6;
            lignes = lignes.subList(ignorees, lignes.size());
        }
        int nombre = Math.max(5, lignes.size());

        g2.setStroke(new BasicStroke(1f));
        for (int ligne = 0; ligne <= nombre; ligne++) {
            int x = DROITE;
            int yLigne = y + ligne * hauteur;
            for (int col = 0; col < largeurs.length; col++) {
                if (ligne == 0) {
                    g2.setColor(new Color(228, 232, 230));
                    g2.fillRect(x - largeurs[col], yLigne, largeurs[col], hauteur);
                }
                g2.setColor(Color.BLACK);
                g2.drawRect(x - largeurs[col], yLigne, largeurs[col], hauteur);

                String texte = "";
                if (ligne == 0) {
                    texte = entetes[col];
                } else if (ligne - 1 < lignes.size()) {
                    texte = cellule(lignes.get(ligne - 1), col);
                }
                g2.setFont(ligne == 0 ? petitGras : petit);
                if (col == 0 && ligne > 0) {
                    droite(g2, texte, x - 6, yLigne + 18);
                } else {
                    centre(g2, texte, x - largeurs[col] / 2.0, yLigne + 18);
                }
                x -= largeurs[col];
            }
        }
        int fin = y + (nombre + 1) * hauteur;
        if (ignorees > 0) {
            g2.setFont(petit);
            droite(g2, "(+ " + ignorees + " autres absences plus anciennes)", DROITE, fin + 14);
            fin += 16;
        }
        return fin;
    }

    private String cellule(Absence a, int colonne) {
        if (colonne == 0) {
            return a.getMotif();
        }
        if (colonne == 1) {
            return libelleJours(a.getNbJours());
        }
        if (colonne == 2) {
            return a.getDateDebut().format(FORMAT);
        }
        if (colonne == 3) {
            return a.getDateFin().format(FORMAT);
        }
        return a.getNote() == null ? "" : a.getNote();
    }

    // Un titre suivi d'une ligne en pointilles a remplir au stylo
    private int ligneEnPointilles(Graphics2D g2, String etiquette, int y) {
        droite(g2, etiquette, DROITE, y);
        int finEtiquette = DROITE - (int) largeurTexte(g2, etiquette) - 8;
        g2.setColor(new Color(90, 90, 90));
        g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10f, new float[]{2f, 4f}, 0f));
        g2.drawLine(GAUCHE, y + 2, finEtiquette, y + 2);
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(Color.BLACK);
        return y + 26;
    }

    // ------------------------------------------------------------------
    // Les petits outils de dessin de texte (l'arabe s'ecrit de droite a gauche)
    // ------------------------------------------------------------------
    private double largeurTexte(Graphics2D g2, String texte) {
        return g2.getFont().getStringBounds(texte, g2.getFontRenderContext()).getWidth();
    }

    private void droite(Graphics2D g2, String texte, int xDroite, int y) {
        g2.drawString(texte, (float) (xDroite - largeurTexte(g2, texte)), y);
    }

    private void centre(Graphics2D g2, String texte, double xCentre, int y) {
        g2.drawString(texte, (float) (xCentre - largeurTexte(g2, texte) / 2), y);
    }

    // Ecrit un long texte sur plusieurs lignes, aligne a droite
    private int paragraphe(Graphics2D g2, String texte, int xDroite, int y,
                           int largeurMax, int interligne) {
        List<String> lignes = new ArrayList<>();
        String courante = "";
        for (String mot : texte.split(" ")) {
            String essai = courante.isEmpty() ? mot : courante + " " + mot;
            if (largeurTexte(g2, essai) > largeurMax && !courante.isEmpty()) {
                lignes.add(courante);
                courante = mot;
            } else {
                courante = essai;
            }
        }
        lignes.add(courante);

        for (String ligne : lignes) {
            droite(g2, ligne, xDroite, y);
            y += interligne;
        }
        return y;
    }

    // Charge le logo du ministère depuis le chemin Theme ou les dossiers habituels.
    // Le redimensionnement conserve toujours les proportions de l'image.
    private static BufferedImage chargerLogo(String chemin, int max) {
        BufferedImage source = null;
        String nom = chemin == null ? "" : new File(chemin).getName();
        String[] chemins = {
            chemin,
            chemin == null ? null : "src/" + chemin,
            nom.isEmpty() ? null : "ressources/" + nom,
            nom.isEmpty() ? null : "images/" + nom,
            nom.isEmpty() ? null : "src/ressources/" + nom,
            nom.isEmpty() ? null : "src/images/" + nom
        };

        for (String candidat : chemins) {
            if (candidat == null || candidat.isBlank()) continue;
            try {
                File fichier = new File(candidat);
                if (fichier.isFile()) {
                    source = ImageIO.read(fichier);
                    if (source != null) break;
                }
            } catch (Exception ignored) {
                // On essaie le chemin suivant.
            }
        }

        if (source == null && chemin != null) {
            String[] ressources = {chemin.startsWith("/") ? chemin : "/" + chemin,
                "/ressources/" + nom, "/images/" + nom};
            for (String ressource : ressources) {
                try (InputStream flux = FeuilleDocument.class.getResourceAsStream(ressource)) {
                    if (flux != null) {
                        source = ImageIO.read(flux);
                        if (source != null) break;
                    }
                } catch (Exception ignored) {
                    // Le logo reste facultatif si aucun fichier n'est trouvé.
                }
            }
        }

        if (source == null) return null;
        double ratio = Math.min((double) max / source.getWidth(), (double) max / source.getHeight());
        int w = Math.max(1, (int) Math.round(source.getWidth() * ratio));
        int h = Math.max(1, (int) Math.round(source.getHeight() * ratio));
        BufferedImage resultat = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = resultat.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(source, 0, 0, w, h, null);
        g.dispose();
        return resultat;
    }

}
