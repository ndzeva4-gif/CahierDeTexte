package database;

import model.Etudiant;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EtudiantDAO {

    public List<Etudiant> getByClasse(int classeId) {
        List<Etudiant> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM etudiant WHERE classe_id=? AND actif=1 ORDER BY nom, prenom");
            ps.setInt(1, classeId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public void insert(Etudiant e) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO etudiant (nom, prenom, matricule, email, classe_id, actif) VALUES (?,?,?,?,?,1)");
            ps.setString(1, e.getNom());
            ps.setString(2, e.getPrenom());
            ps.setString(3, e.getMatricule());
            ps.setString(4, e.getEmail());
            ps.setObject(5, e.getClasseId() == 0 ? null : e.getClasseId());
            ps.executeUpdate();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    public void delete(int id) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM etudiant WHERE idEtudiant=?");
            ps.setInt(1, id); ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private Etudiant mapRow(ResultSet rs) throws SQLException {
        Etudiant e = new Etudiant();
        e.setIdEtudiant(rs.getInt("idEtudiant"));
        e.setNom(rs.getString("nom"));
        e.setPrenom(rs.getString("prenom"));
        e.setMatricule(rs.getString("matricule"));
        e.setEmail(rs.getString("email"));
        e.setClasseId(rs.getInt("classe_id"));
        e.setActif(rs.getInt("actif") == 1);
        return e;
    }
}