
package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import modele.DocumentGenere;
import modele.Employe;
import modele.ModeleDocument;
import modele.Modeles;

public class DocumentDAOJdbc implements DocumentDAO {

    private final EmployeDAO employeDAO;

    public DocumentDAOJdbc(EmployeDAO employeDAO) {
        this.employeDAO = employeDAO;
    }

    @Override
    public int prochainId() {
        String sql = "SELECT COALESCE(MAX(id), 0) + 1 FROM document_genere";

        try (Connection c = Connexion.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

            return 1;

        } catch (SQLException e) {
            throw erreur(e);
        }
    }

    @Override
    public void ajouter(DocumentGenere document) {

        String sql = "INSERT INTO document_genere "
                + "(id, employe_id, modele, date_document, donnees) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection c = Connexion.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, document.getId());
            ps.setInt(2, document.getEmploye().getId());
            ps.setString(3, document.getModele().getCode());
            ps.setDate(4, Date.valueOf(document.getDateDocument()));
            ps.setString(5, enTexte(document.getValeurs()));

            ps.executeUpdate();

        } catch (SQLException e) {
            throw erreur(e);
        }
    }

    @Override
    public void supprimer(int id) {

        String sql = "DELETE FROM document_genere WHERE id = ?";

        try (Connection c = Connexion.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException(
                        "Le document demandé est introuvable."
                );
            }

        } catch (SQLException e) {
            throw erreur(e);
        }
    }

    @Override
    public List<DocumentGenere> listerTous() {

        Map<Integer, Employe> employes = new HashMap<>();

        for (Employe employe : employeDAO.listerTous()) {
            employes.put(employe.getId(), employe);
        }

        String sql = "SELECT id, employe_id, modele, date_document, donnees "
                + "FROM document_genere "
                + "ORDER BY date_document DESC, id DESC";

        List<DocumentGenere> documents = new ArrayList<>();

        try (Connection c = Connexion.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int id = rs.getInt("id");
                int employeId = rs.getInt("employe_id");

                Employe employe = employes.get(employeId);

                ModeleDocument modele =
                        Modeles.parCode(rs.getString("modele"));

                if (employe == null || modele == null) {
                    continue;
                }

                Date dateSQL = rs.getDate("date_document");

                if (dateSQL == null) {
                    continue;
                }

                documents.add(
                        new DocumentGenere(
                                id,
                                employe,
                                modele,
                                dateSQL.toLocalDate(),
                                enMap(rs.getString("donnees"))
                        )
                );
            }

        } catch (SQLException e) {
            throw erreur(e);
        }

        return documents;
    }

    private String enTexte(Map<String, String> valeurs) {

        StringBuilder texte = new StringBuilder();

        for (Map.Entry<String, String> entree : valeurs.entrySet()) {

            String cle = entree.getKey();
            String valeur = entree.getValue();

            if (cle == null) {
                continue;
            }

            if (valeur == null) {
                valeur = "";
            }

            valeur = valeur
                    .replace("\n", " ")
                    .replace("\r", " ")
                    .replace("\t", " ");

            texte.append(cle)
                    .append('\t')
                    .append(valeur)
                    .append('\n');
        }

        return texte.toString();
    }

    private Map<String, String> enMap(String texte) {

        Map<String, String> valeurs = new HashMap<>();

        if (texte == null || texte.isEmpty()) {
            return valeurs;
        }

        String[] lignes = texte.split("\n");

        for (String ligne : lignes) {

            int position = ligne.indexOf('\t');

            if (position > 0) {

                String cle = ligne.substring(0, position);
                String valeur = ligne.substring(position + 1);

                valeurs.put(cle, valeur);
            }
        }

        return valeurs;
    }

    private RuntimeException erreur(SQLException e) {

        return new RuntimeException(
                "Erreur de base de données. "
                + "Vérifiez que WampServer est démarré "
                + "et que la connexion MySQL fonctionne. "
                + "Détail : " + e.getMessage(),
                e
        );
    }
}
