package database;

import model.Seance;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SeanceDAO {

    public List<Seance> getAllSeances() {
        return query("SELECT * FROM seance ORDER BY date_seance DESC", null);
    }

    public List<Seance> getSeancesByEnseignant(int enseignantId) {
        return query(
            "SELECT s.* FROM seance s JOIN cours c ON s.cours_id=c.idCours WHERE c.enseignant_id=? ORDER BY s.date_seance DESC",
            ps -> ps.setInt(1, enseignantId));
    }

    public List<Seance> getSeancesByCours(int coursId) {
        return query("SELECT * FROM seance WHERE cours_id=? ORDER BY date_seance DESC",
            ps -> ps.setInt(1, coursId));
    }

    public List<Seance> getSeancesByClasse(int classeId) {
        return query(
            "SELECT s.* FROM seance s JOIN cours c ON s.cours_id=c.idCours WHERE c.classe_id=? ORDER BY s.date_seance DESC",
            ps -> ps.setInt(1, classeId));
    }

    public List<Seance> getSeancesEnAttenteByClasse(int classeId) {
        return query(
            "SELECT s.* FROM seance s JOIN cours c ON s.cours_id=c.idCours WHERE c.classe_id=? AND s.statutValidation='EN_ATTENTE' ORDER BY s.date_seance DESC",
            ps -> ps.setInt(1, classeId));
    }

    public Seance getById(int idSeance) {
        List<Seance> list = query("SELECT * FROM seance WHERE idSeance=?",
            ps -> ps.setInt(1, idSeance));
        return list.isEmpty() ? null : list.get(0);
    }

    public void insert(Seance s) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO seance (cours_id, salle, date_seance, heure_debut, duree_minutes, chapitre, contenu, objectifs, observations, travaux_donnes, statutValidation) VALUES (?,?,?,?,?,?,?,?,?,?,'EN_ATTENTE')");
            ps.setInt(1, s.getCoursId());
            ps.setString(2, s.getSalle());
            ps.setDate(3, s.getDateSeance());
            ps.setTime(4, s.getHeureDebut());
            ps.setInt(5, s.getDureeMinutes());
            ps.setString(6, s.getChapitre());
            ps.setString(7, s.getContenu());
            ps.setString(8, s.getObjectifs());
            ps.setString(9, s.getObservations());
            ps.setString(10, s.getTravauxDonnes());
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void update(Seance s) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE seance SET cours_id=?, salle=?, date_seance=?, heure_debut=?, duree_minutes=?, chapitre=?, contenu=?, objectifs=?, observations=?, travaux_donnes=? WHERE idSeance=? AND statutValidation='EN_ATTENTE'");
            ps.setInt(1, s.getCoursId());
            ps.setString(2, s.getSalle());
            ps.setDate(3, s.getDateSeance());
            ps.setTime(4, s.getHeureDebut());
            ps.setInt(5, s.getDureeMinutes());
            ps.setString(6, s.getChapitre());
            ps.setString(7, s.getContenu());
            ps.setString(8, s.getObjectifs());
            ps.setString(9, s.getObservations());
            ps.setString(10, s.getTravauxDonnes());
            ps.setInt(11, s.getIdSeance());
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void valider(int idSeance) { updateStatut(idSeance, "VALIDE"); }
    public void rejeter(int idSeance) { updateStatut(idSeance, "REJETE"); }

    private void updateStatut(int idSeance, String statut) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE seance SET statutValidation=? WHERE idSeance=?");
            ps.setString(1, statut); ps.setInt(2, idSeance);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void delete(int idSeance) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM seance WHERE idSeance=?");
            ps.setInt(1, idSeance); ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // Heures réalisées (validées) pour un cours
    public double getHeuresRealisees(int coursId) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT COALESCE(SUM(duree_minutes),0)/60.0 FROM seance WHERE cours_id=? AND statutValidation='VALIDE'");
            ps.setInt(1, coursId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    @FunctionalInterface
    interface ParamSetter { void set(PreparedStatement ps) throws SQLException; }

    private List<Seance> query(String sql, ParamSetter setter) {
        List<Seance> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            if (setter != null) setter.set(ps);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    private Seance mapRow(ResultSet rs) throws SQLException {
        Seance s = new Seance();
        s.setIdSeance(rs.getInt("idSeance"));
        s.setCoursId(rs.getInt("cours_id"));
        s.setSalle(rs.getString("salle"));
        s.setDateSeance(rs.getDate("date_seance"));
        s.setHeureDebut(rs.getTime("heure_debut"));
        s.setDureeMinutes(rs.getInt("duree_minutes"));
        s.setChapitre(rs.getString("chapitre"));
        s.setContenu(rs.getString("contenu"));
        s.setObjectifs(rs.getString("objectifs"));
        s.setObservations(rs.getString("observations"));
        s.setTravauxDonnes(rs.getString("travaux_donnes"));
        s.setStatutValidation(rs.getString("statutValidation"));
        try { s.setDateCreation(rs.getTimestamp("date_creation")); } catch (Exception ignored) {}
        try { s.setDateModification(rs.getTimestamp("date_modification")); } catch (Exception ignored) {}
        return s;
    }
}