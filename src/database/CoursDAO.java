package database;

import model.Cours;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CoursDAO {

    public List<Cours> getAll() {
        return query("SELECT * FROM cours ORDER BY nomCours", null);
    }

    public List<Cours> getCoursByEnseignant(int enseignantId) {
        return query("SELECT * FROM cours WHERE enseignant_id=? ORDER BY nomCours",
            ps -> ps.setInt(1, enseignantId));
    }

    public List<Cours> getCoursByClasse(int classeId) {
        return query("SELECT * FROM cours WHERE classe_id=? ORDER BY nomCours",
            ps -> ps.setInt(1, classeId));
    }

    public Cours getById(int idCours) {
        List<Cours> list = query("SELECT * FROM cours WHERE idCours=?",
            ps -> ps.setInt(1, idCours));
        return list.isEmpty() ? null : list.get(0);
    }

    public void insert(Cours c) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO cours (nomCours, description, volume_horaire, enseignant_id, classe_id, annee_id) VALUES (?,?,?,?,?,?)");
            ps.setString(1, c.getNomCours());
            ps.setString(2, c.getDescription());
            ps.setInt(3, c.getVolumeHoraire());
            ps.setObject(4, c.getEnseignantId() == 0 ? null : c.getEnseignantId());
            ps.setObject(5, c.getClasseId() == 0 ? null : c.getClasseId());
            ps.setObject(6, c.getAnneeId() == 0 ? null : c.getAnneeId());
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void update(Cours c) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE cours SET nomCours=?, description=?, volume_horaire=?, enseignant_id=?, classe_id=? WHERE idCours=?");
            ps.setString(1, c.getNomCours());
            ps.setString(2, c.getDescription());
            ps.setInt(3, c.getVolumeHoraire());
            ps.setObject(4, c.getEnseignantId() == 0 ? null : c.getEnseignantId());
            ps.setObject(5, c.getClasseId() == 0 ? null : c.getClasseId());
            ps.setInt(6, c.getIdCours());
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // Assigner un enseignant à un cours — envoie notif automatiquement
    public void assignerEnseignant(int coursId, int enseignantId) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE cours SET enseignant_id=? WHERE idCours=?");
            ps.setInt(1, enseignantId); ps.setInt(2, coursId);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void delete(int idCours) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM cours WHERE idCours=?");
            ps.setInt(1, idCours); ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FunctionalInterface
    interface ParamSetter { void set(PreparedStatement ps) throws SQLException; }

    private List<Cours> query(String sql, ParamSetter setter) {
        List<Cours> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            if (setter != null) setter.set(ps);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    private Cours mapRow(ResultSet rs) throws SQLException {
        Cours c = new Cours();
        c.setIdCours(rs.getInt("idCours"));
        c.setNomCours(rs.getString("nomCours"));
        c.setDescription(rs.getString("description"));
        c.setVolumeHoraire(rs.getInt("volume_horaire"));
        c.setEnseignantId(rs.getInt("enseignant_id"));
        c.setClasseId(rs.getInt("classe_id"));
        c.setAnneeId(rs.getInt("annee_id"));
        return c;
    }
}