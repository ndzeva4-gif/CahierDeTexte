package database;

import model.Classe;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClasseDAO {

    public List<Classe> getAll() {
        List<Classe> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.connect()) {
            ResultSet rs = conn.prepareStatement(
                "SELECT * FROM classe ORDER BY filiere, niveau").executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public Classe getById(int id) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM classe WHERE idClasse=?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public List<Classe> getByEnseignant(int enseignantId) {
        List<Classe> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT DISTINCT cl.* FROM classe cl JOIN cours c ON c.classe_id=cl.idClasse WHERE c.enseignant_id=? ORDER BY cl.nomClasse");
            ps.setInt(1, enseignantId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public void insert(Classe cl) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO classe (nomClasse, niveau, filiere, effectif, annee_id) VALUES (?,?,?,?,?)");
            ps.setString(1, cl.getNomClasse());
            ps.setString(2, cl.getNiveau());
            ps.setString(3, cl.getFiliere());
            ps.setInt(4, cl.getEffectif());
            ps.setObject(5, cl.getAnneeId() == 0 ? null : cl.getAnneeId());
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void update(Classe cl) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE classe SET nomClasse=?, niveau=?, filiere=?, effectif=? WHERE idClasse=?");
            ps.setString(1, cl.getNomClasse());
            ps.setString(2, cl.getNiveau());
            ps.setString(3, cl.getFiliere());
            ps.setInt(4, cl.getEffectif());
            ps.setInt(5, cl.getIdClasse());
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void delete(int id) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM classe WHERE idClasse=?");
            ps.setInt(1, id); ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private Classe mapRow(ResultSet rs) throws SQLException {
        Classe c = new Classe();
        c.setIdClasse(rs.getInt("idClasse"));
        c.setNomClasse(rs.getString("nomClasse"));
        c.setNiveau(rs.getString("niveau"));
        c.setFiliere(rs.getString("filiere"));
        c.setEffectif(rs.getInt("effectif"));
        c.setAnneeId(rs.getInt("annee_id"));
        return c;
    }
}