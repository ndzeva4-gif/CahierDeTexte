package database;

import model.Commentaire;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CommentaireDAO {

    public List<Commentaire> getBySeance(int seanceId) {
        List<Commentaire> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM commentaire WHERE seance_id=? ORDER BY date_creation DESC");
            ps.setInt(1, seanceId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public void insert(int seanceId, int auteurId, String contenu, String typeComment) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO commentaire (seance_id, auteur_id, contenu, type_comment) VALUES (?,?,?,?)");
            ps.setInt(1, seanceId);
            ps.setInt(2, auteurId);
            ps.setString(3, contenu);
            ps.setString(4, typeComment);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private Commentaire mapRow(ResultSet rs) throws SQLException {
        Commentaire c = new Commentaire();
        c.setIdCommentaire(rs.getInt("idCommentaire"));
        c.setSeanceId(rs.getInt("seance_id"));
        c.setAuteurId(rs.getInt("auteur_id"));
        c.setContenu(rs.getString("contenu"));
        c.setTypeComment(rs.getString("type_comment"));
        c.setDateCreation(rs.getTimestamp("date_creation"));
        return c;
    }
}