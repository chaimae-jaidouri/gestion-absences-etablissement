
package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import modele.Administratif;
import modele.Employe;
import modele.Enseignant;

public class EmployeDAOJdbc implements EmployeDAO {

    private static final String LIRE =
        "SELECT id, nom, prenom, email, date_embauche, type, " +
        "matiere, poste, numero_ordre, ppr, cin, cadre, telephone, adresse " +
        "FROM employe";

    @Override
    public int prochainId() {

        String sql = "SELECT COALESCE(MAX(id), 0) + 1 FROM employe";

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
    public void ajouter(Employe employe) {

        String sql =
            "INSERT INTO employe " +
            "(id, nom, prenom, email, date_embauche, type, matiere, poste, " +
            "numero_ordre, ppr, cin, cadre, telephone, adresse) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection c = Connexion.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            remplir(ps, employe);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw erreur(e);
        }
    }

    @Override
    public void modifier(Employe employe) {

        String sql =
            "UPDATE employe SET " +
            "nom = ?, prenom = ?, email = ?, date_embauche = ?, " +
            "type = ?, matiere = ?, poste = ?, numero_ordre = ?, " +
            "ppr = ?, cin = ?, cadre = ?, telephone = ?, adresse = ? " +
            "WHERE id = ?";

        try (Connection c = Connexion.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            remplirModification(ps, employe);

            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException(
                    "Employé introuvable."
                );
            }

        } catch (SQLException e) {
            throw erreur(e);
        }
    }

    @Override
    public void supprimer(int id) {

        String sql = "DELETE FROM employe WHERE id = ?";

        try (Connection c = Connexion.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException(
                    "Employé introuvable."
                );
            }

        } catch (SQLException e) {
            throw erreur(e);
        }
    }

    @Override
    public Employe trouverParId(int id) {

        try (Connection c = Connexion.ouvrir();
             PreparedStatement ps =
                 c.prepareStatement(LIRE + " WHERE id = ?")) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return lire(rs);
                }

                return null;
            }

        } catch (SQLException e) {
            throw erreur(e);
        }
    }

    @Override
    public List<Employe> listerTous() {

        List<Employe> liste = new ArrayList<>();

        try (Connection c = Connexion.ouvrir();
             PreparedStatement ps =
                 c.prepareStatement(LIRE + " ORDER BY id");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(lire(rs));
            }

        } catch (SQLException e) {
            throw erreur(e);
        }

        return liste;
    }

    private Employe lire(ResultSet rs) throws SQLException {

        int id = rs.getInt("id");

        String nom = rs.getString("nom");
        String prenom = rs.getString("prenom");
        String email = rs.getString("email");

        Date dateSql = rs.getDate("date_embauche");

        LocalDate dateEmbauche =
            dateSql == null ? null : dateSql.toLocalDate();

        String type = rs.getString("type");

        Employe employe;

        if ("ENSEIGNANT".equalsIgnoreCase(type)) {

            String matiere = rs.getString("matiere");

            // Certains dossiers peuvent ne pas avoir de matière renseignée.
            if (matiere == null || matiere.isBlank()) {
                matiere = "Non renseignée";
            }

            employe = new Enseignant(
                id,
                nom,
                prenom,
                email,
                dateEmbauche,
                matiere
            );

        } else {

            String poste = rs.getString("poste");

            if (poste == null || poste.isBlank()) {
                poste = "Non renseigné";
            }

            employe = new Administratif(
                id,
                nom,
                prenom,
                email,
                dateEmbauche,
                poste
            );
        }

        employe.setNumeroOrdre(rs.getInt("numero_ordre"));

        if (rs.wasNull()) {
            employe.setNumeroOrdre(0);
        }

        employe.setPpr(rs.getString("ppr"));
        employe.setCin(rs.getString("cin"));
        employe.setCadre(rs.getString("cadre"));
        employe.setTelephone(rs.getString("telephone"));
        employe.setAdresse(rs.getString("adresse"));

        return employe;
    }

    private void remplir(PreparedStatement ps, Employe e)
            throws SQLException {

        ps.setInt(1, e.getId());
        ps.setString(2, e.getNom());
        ps.setString(3, e.getPrenom());
        setStringOuNull(ps, 4, e.getEmail());
        setDateOuNull(ps, 5, e.getDateEmbauche());

        remplirType(ps, e, 6, 7, 8);

        setNumeroOrdre(ps, 9, e.getNumeroOrdre());
        setStringOuNull(ps, 10, e.getPpr());
        setStringOuNull(ps, 11, e.getCin());
        setStringOuNull(ps, 12, e.getCadre());
        setStringOuNull(ps, 13, e.getTelephone());
        setStringOuNull(ps, 14, e.getAdresse());
    }

    private void remplirModification(
            PreparedStatement ps, Employe e) throws SQLException {

        ps.setString(1, e.getNom());
        ps.setString(2, e.getPrenom());
        setStringOuNull(ps, 3, e.getEmail());
        setDateOuNull(ps, 4, e.getDateEmbauche());

        remplirType(ps, e, 5, 6, 7);

        setNumeroOrdre(ps, 8, e.getNumeroOrdre());
        setStringOuNull(ps, 9, e.getPpr());
        setStringOuNull(ps, 10, e.getCin());
        setStringOuNull(ps, 11, e.getCadre());
        setStringOuNull(ps, 12, e.getTelephone());
        setStringOuNull(ps, 13, e.getAdresse());

        ps.setInt(14, e.getId());
    }

    private void remplirType(
            PreparedStatement ps,
            Employe e,
            int positionType,
            int positionMatiere,
            int positionPoste) throws SQLException {

        if (e instanceof Enseignant) {

            ps.setString(positionType, "ENSEIGNANT");

            setStringOuNull(
                ps,
                positionMatiere,
                ((Enseignant) e).getMatiere()
            );

            ps.setNull(positionPoste, Types.VARCHAR);

        } else if (e instanceof Administratif) {

            ps.setString(positionType, "ADMINISTRATIF");

            ps.setNull(positionMatiere, Types.VARCHAR);

            setStringOuNull(
                ps,
                positionPoste,
                ((Administratif) e).getPoste()
            );

        } else {
            throw new IllegalArgumentException(
                "Type d'employé non reconnu."
            );
        }
    }

    private void setStringOuNull(
            PreparedStatement ps, int position, String valeur)
            throws SQLException {

        if (valeur == null || valeur.isBlank()) {
            ps.setNull(position, Types.VARCHAR);
        } else {
            ps.setString(position, valeur.trim());
        }
    }

    private void setDateOuNull(
            PreparedStatement ps, int position, LocalDate date)
            throws SQLException {

        if (date == null) {
            ps.setNull(position, Types.DATE);
        } else {
            ps.setDate(position, Date.valueOf(date));
        }
    }

    private void setNumeroOrdre(
            PreparedStatement ps, int position, int numero)
            throws SQLException {

        if (numero <= 0) {
            ps.setNull(position, Types.INTEGER);
        } else {
            ps.setInt(position, numero);
        }
    }

    private RuntimeException erreur(SQLException e) {

        return new RuntimeException(
            "Impossible d'accéder à la base de données. " +
            "Vérifiez WampServer et la structure de la base ecole. " +
            "Détail : " + e.getMessage(),
            e
        );
    }
}
