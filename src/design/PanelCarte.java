package design;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

// Un panneau blanc aux coins arrondis avec une petite ombre
public class PanelCarte extends JPanel {

    private final int rayon;

    public PanelCarte(int rayon) {
        this.rayon = rayon;
        setOpaque(false);
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(0, 0, 0, 22));
        g2.fillRoundRect(2, 3, getWidth() - 4, getHeight() - 4, rayon, rayon);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth() - 3, getHeight() - 4, rayon, rayon);
        g2.dispose();
    }
}
