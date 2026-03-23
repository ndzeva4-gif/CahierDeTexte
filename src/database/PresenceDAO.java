package database;

import model.Presence;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PresenceDAO {

    public List<Presence> getBySeance(int seanceId) {
        List<Presence> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT p.*, e.nom, e.prenom, e.matricule FROM presence p " +
                "JOIN etudiant e ON p.etudiant_id=e.idEtudiant WHERE p.seance_id=? ORDER BY e.nom");
            ps.setInt(1, seanceId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Presence p = mapRow(rs);
                p.setNomEtudiant(rs.getString("nom"));
                p.setPrenomEtudiant(rs.getString("prenom"));
                p.setMatricule(rs.getString("matricule"));
                list.add(p);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // Initialiser présences pour une séance (tous PRESENT par défaut)
    public void initialiserPresences(int seanceId, int classeId) {
        try (Connection conn = DatabaseConnection.connect()) {
            // Récupérer tous les étudiants de la classe
            PreparedStatement ps = conn.prepareStatement(
                "SELECT idEtudiant FROM etudiant WHERE classe_id=? AND actif=1");
            ps.setInt(1, classeId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int etudiantId = rs.getInt("idEtudiant");
                // Insérer seulement si pas déjà présent
                PreparedStatement ins = conn.prepareStatement(
                    "INSERT IGNORE INTO presence (seance_id, etudiant_id, statut) VALUES (?,?,'PRESENT')");
                ins.setInt(1, seanceId); ins.setInt(2, etudiantId);
                ins.executeUpdate();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void updateStatut(int seanceId, int etudiantId, String statut, String observation) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE presence SET statut=?, observation=? WHERE seance_id=? AND etudiant_id=?");
            ps.setString(1, statut);
            ps.setString(2, observation);
            ps.setInt(3, seanceId);
            ps.setInt(4, etudiantId);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void validerParEnseignant(int seanceId) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE presence SET valide_par_enseignant=1 WHERE seance_id=?");
            ps.setInt(1, seanceId); ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public boolean isValideParEnseignant(int seanceId) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM presence WHERE seance_id=? AND valide_par_enseignant=1 LIMIT 1");
            ps.setInt(1, seanceId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    private Presence mapRow(ResultSet rs) throws SQLException {
        Presence p = new Presence();
        p.setIdPresence(rs.getInt("idPresence"));
        p.setSeanceId(rs.getInt("seance_id"));
        p.setEtudiantId(rs.getInt("etudiant_id"));
        p.setStatut(rs.getString("statut"));
        p.setObservation(rs.getString("observation"));
        p.setValideParEnseignant(rs.getInt("valide_par_enseignant") == 1);
        p.setDateSaisie(rs.getTimestamp("date_saisie"));
        return p;
    }
}