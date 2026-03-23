package database;

import model.Utilisateur;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAO {

    public Utilisateur findByEmail(String email) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM utilisateur WHERE email=?");
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public Utilisateur findById(int id) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM utilisateur WHERE id=?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public List<Utilisateur> getAll() {
        List<Utilisateur> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.connect()) {
            ResultSet rs = conn.prepareStatement(
                "SELECT * FROM utilisateur ORDER BY role, nom").executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public List<Utilisateur> getByRole(String role) {
        List<Utilisateur> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM utilisateur WHERE role=? AND actif=1 ORDER BY nom");
            ps.setString(1, role);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public List<Utilisateur> getEnseignants() { return getByRole("ENSEIGNANT"); }
    public List<Utilisateur> getResponsables() { return getByRole("RESPONSABLE_CLASSE"); }

    /** Trouve le responsable directement par classe_id en SQL — évite le problème du NULL */
    public Utilisateur getResponsableByClasse(int classeId) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM utilisateur WHERE role='RESPONSABLE_CLASSE' AND classe_id=? AND actif=1 LIMIT 1");
            ps.setInt(1, classeId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public boolean emailExiste(String email) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM utilisateur WHERE email=?");
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    public void insert(Utilisateur u) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO utilisateur (nom, prenom, email, motDePasse, role, telephone, classe_id, actif) VALUES (?,?,?,?,?,?,?,?)");
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getMotDePasse());
            ps.setString(5, u.getRole());
            ps.setString(6, u.getTelephone());
            ps.setObject(7, u.getClasseId() == 0 ? null : u.getClasseId());
            ps.setInt(8, u.isActif() ? 1 : 0);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void update(Utilisateur u) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE utilisateur SET nom=?, prenom=?, email=?, role=?, telephone=?, classe_id=?, actif=? WHERE id=?");
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getRole());
            ps.setString(5, u.getTelephone());
            ps.setObject(6, u.getClasseId() == 0 ? null : u.getClasseId());
            ps.setInt(7, u.isActif() ? 1 : 0);
            ps.setInt(8, u.getId());
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void updateMotDePasse(int id, String newPassword) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE utilisateur SET motDePasse=? WHERE id=?");
            ps.setString(1, newPassword);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void toggleActif(int id, boolean actif) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE utilisateur SET actif=? WHERE id=?");
            ps.setInt(1, actif ? 1 : 0);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void delete(int id) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM utilisateur WHERE id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private Utilisateur mapRow(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setId(rs.getInt("id"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setEmail(rs.getString("email"));
        u.setMotDePasse(rs.getString("motDePasse"));
        u.setRole(rs.getString("role"));
        u.setTelephone(rs.getString("telephone"));
        u.setClasseId(rs.getInt("classe_id"));
        u.setActif(rs.getInt("actif") == 1);
        try { u.setDateCreation(rs.getTimestamp("date_creation")); } catch (Exception ignored) {}
        return u;
    }
}