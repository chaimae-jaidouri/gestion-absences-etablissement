package design;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;

public class BoutonArrondi extends JButton {

    private final Color couleurNormale;
    private final Color couleurSurvol;
    private boolean survol = false;
    private boolean actif = false;

    public BoutonArrondi(String texte, Color normale, Color survol) {
        super(texte);
        this.couleurNormale = normale;
        this.couleurSurvol = survol;

        setForeground(Color.WHITE);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(11, 20, 11, 20));
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                BoutonArrondi.this.survol = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                BoutonArrondi.this.survol = false;
                repaint();
            }
        });
    }

    // Le bouton du menu qui correspond a la page affichee reste allume
    public void setActif(boolean actif) {
        this.actif = actif;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor((survol || actif) ? couleurSurvol : couleurNormale);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
        g2.dispose();
        super.paintComponent(g);
    }
}
