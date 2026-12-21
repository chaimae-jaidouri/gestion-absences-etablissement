package design;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

// Un fond en degrade avec deux grands cercles transparents
public class PanelDegrade extends JPanel {

    private final Color haut;
    private final Color bas;
    private final int rayon;

    // rayon = 0 : coins droits. rayon > 0 : coins arrondis
    public PanelDegrade(Color haut, Color bas, int rayon) {
        this.haut = haut;
        this.bas = bas;
        this.rayon = rayon;
        setOpaque(rayon == 0);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        Shape forme;
        if (rayon == 0) {
            forme = new Rectangle2D.Float(0, 0, w, h);
        } else {
            forme = new RoundRectangle2D.Float(0, 0, w, h, rayon, rayon);
        }

        g2.setClip(forme);
        g2.setPaint(new GradientPaint(0, 0, haut, w, h, bas));
        g2.fill(forme);

        g2.setColor(new Color(255, 255, 255, 20));
        g2.fill(new Ellipse2D.Float(w / 2f, h * 0.55f, w, w));
        g2.fill(new Ellipse2D.Float(-w / 3f, -w / 3f, w * 0.7f, w * 0.7f));
        g2.dispose();
    }
}
