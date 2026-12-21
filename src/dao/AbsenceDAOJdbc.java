package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import modele.Absence;
import modele.Employe;

public class AbsenceDAOJdbc implements AbsenceDAO {

    // Pour reconstruire les objets Employe d'une absence
    private final EmployeDAO employeDAO;

    public AbsenceDAOJdbc(EmployeDAO employeDAO) {
        this.employeDAO = employeDAO;
    }

    @Override
    public int prochainId() {
        String sql = "SELECT COALESCE(MAX(id), 0) + 1 FROM absence";
        try (Connection c = Connexion.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw erreur(e);
        }
    }

    @Override
    public void ajouter(Absence absence) {
        // Le motif est retrouve par son libelle dans la table motif_absence
        String sql = "INSERT INTO absence (id, employe_id, motif_id, date_debut, date_fin, note) "
                + "VALUES (?, ?, (SELECT id FROM motif_absence WHERE libelle = ?), ?, ?, ?)";
        try (Connection c = Connexion.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, absence.getId());
            ps.setInt(2, absence.getEmploye().getId());
            ps.setString(3, absence.getMotif());
            ps.setDate(4, java.sql.Date.valueOf(absence.getDateDebut()));
            ps.setDate(5, java.sql.Date.valueOf(absence.getDateFin()));
            ps.setString(6, absence.getNote());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw erreur(e);
        }
    }

    @Override
    public void supprimer(int id) {
        String sql = "DELETE FROM absence WHERE id = ?";
        try (Connection c = Connexion.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException("Absence introuvable");
            }
        } catch (SQLException e) {
            throw erreur(e);
        }
    }

    @Override
    public void marquerReprise(int id, boolean repris) {
        String sql = "UPDATE absence SET repris = ? WHERE id = ?";
        try (Connection c = Connexion.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBoolean(1, repris);
            ps.setInt(2, id);
            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException("Absence introuvable");
            }
        } catch (SQLException e) {
            throw erreur(e);
        }
    }

    @Override
    public List<Absence> listerToutes() {
        // On charge les employes une seule fois, dans une Map id -> Employe
        Map<Integer, Employe> employes = new HashMap<>();
        for (Employe e : employeDAO.listerTous()) {
            employes.put(e.getId(), e);
        }

        String sql = "SELECT a.id, a.employe_id, m.libelle, a.date_debut, a.date_fin, a.note, a.repris "
                + "FROM absence a JOIN motif_absence m ON m.id = a.motif_id "
                + "ORDER BY a.date_debut DESC, a.id DESC";
        List<Absence> liste = new ArrayList<>();
        try (Connection c = Connexion.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Employe employe = employes.get(rs.getInt("employe_id"));
                Absence absence = new Absence(rs.getInt("id"), employe, rs.getString("libelle"),
                        rs.getDate("date_debut").toLocalDate(),
                        rs.getDate("date_fin").toLocalDate(),
                        rs.getString("note"));
                absence.setRepris(rs.getBoolean("repris"));
                liste.add(absence);
            }
        } catch (SQLException e) {
            throw erreur(e);
        }
        return liste;
    }

    @Override
    public List<String> listerMotifs() {
        List<String> motifs = new ArrayList<>();
        String sql = "SELECT libelle FROM motif_absence ORDER BY id";
        try (Connection c = Connexion.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                motifs.add(rs.getString("libelle"));
            }
        } catch (SQLException e) {
            throw erreur(e);
        }
        return motifs;
    }

    private RuntimeException erreur(SQLException e) {
        return new RuntimeException("Erreur de base de donnees. Verifiez que WampServer "
                + "est demarre (icone verte). Detail : " + e.getMessage(), e);
    }
}