package design;

import java.awt.Component;
import java.awt.Point;
import javax.swing.JLabel;
import javax.swing.Timer;

// Les animations : un Timer Swing repete une action toutes les X millisecondes
public class Animation {

    // Fait monter un chiffre de 0 jusqu'a la valeur cible
    public static void compter(JLabel label, int cible) {
        final int pas = Math.max(1, cible / 25);
        final int[] valeur = {0};
        label.setText("0");

        Timer timer = new Timer(25, null);
        timer.addActionListener(e -> {
            valeur[0] = Math.min(cible, valeur[0] + pas);
            label.setText(String.valueOf(valeur[0]));
            if (valeur[0] >= cible) {
                timer.stop();
            }
        });
        timer.start();
    }

    // Fait trembler une fenetre (mot de passe faux)
    public static void secouer(Component fenetre) {
        final Point origine = fenetre.getLocation();
        final int[] decalages = {-12, 12, -9, 9, -6, 6, -3, 3, 0};
        final int[] etape = {0};

        Timer timer = new Timer(30, null);
        timer.addActionListener(e -> {
            if (etape[0] >= decalages.length) {
                fenetre.setLocation(origine);
                timer.stop();
            } else {
                fenetre.setLocation(origine.x + decalages[etape[0]], origine.y);
                etape[0]++;
            }
        });
        timer.start();
    }
}
