package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Un seul endroit qui connait la base de donnees : adresse, utilisateur, mot de passe
public class Connexion {

    private static final String URL =
            "jdbc:mysql://localhost:3306/ecole?useUnicode=true&characterEncoding=UTF-8";
    private static final String UTILISATEUR = "root";
    private static final String MOT_DE_PASSE = "";

    public static Connection ouvrir() throws SQLException {
        return DriverManager.getConnection(URL, UTILISATEUR, MOT_DE_PASSE);
    }
}
