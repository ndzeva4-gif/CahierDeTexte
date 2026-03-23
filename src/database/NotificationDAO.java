package database;

import model.*;
import service.EmailService;
import java.sql.*;
import java.util.*;

public class NotificationDAO {

    private final UtilisateurDAO userDAO  = new UtilisateurDAO();
    private final CoursDAO       coursDAO = new CoursDAO();
    private final ClasseDAO      classeDAO= new ClasseDAO();
    private final SeanceDAO      seanceDAO= new SeanceDAO();

    // ── Récupérer les notifications d'un utilisateur ──
    public List<Notification> getByDestinataire(int destinataireId) {
        List<Notification> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM notification WHERE destinataire_id=? ORDER BY date_envoi DESC");
            ps.setInt(1, destinataireId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public int countNonLues(int destinataireId) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM notification WHERE destinataire_id=? AND etat='NON_LUE'");
            ps.setInt(1, destinataireId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    public void marquerLue(int idNotification) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE notification SET etat='LUE' WHERE idNotification=?");
            ps.setInt(1, idNotification);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void marquerToutesLues(int destinataireId) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE notification SET etat='LUE' WHERE destinataire_id=?");
            ps.setInt(1, destinataireId);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void envoyer(int destinataireId, int expediteurId, String message,
                         String typeNotif, int seanceId) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO notification (message, type_notif, destinataire_id, expediteur_id, "
                + "seance_id_notif, etat, date_envoi) VALUES (?,?,?,?,?,?,NOW())");
            ps.setString(1, message);
            ps.setString(2, typeNotif);
            ps.setInt(3, destinataireId);
            ps.setInt(4, expediteurId);
            if (seanceId > 0) ps.setInt(5, seanceId);
            else ps.setNull(5, Types.INTEGER);
            ps.setString(6, "NON_LUE");
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ══ Nouvelle séance soumise → notif + email responsable ══
    public void notifierNouvelleSeance(int responsableId, int enseignantId,
                                       int seanceId, String nomCours, String salle) {
        Utilisateur ens = userDAO.findById(enseignantId);
        String nomEns = ens != null ? ens.getNomComplet() : "Un enseignant";
        String msg = "Nouvelle seance soumise par " + nomEns + " - " + nomCours;
        envoyer(responsableId, enseignantId, msg, "GENERAL", seanceId);

        Utilisateur resp = userDAO.findById(responsableId);
        if (resp != null && resp.getEmail() != null && !resp.getEmail().isEmpty()) {
            Seance s    = seanceId > 0 ? seanceDAO.getById(seanceId) : null;
            Cours  c    = s != null ? coursDAO.getById(s.getCoursId()) : null;
            Classe cl   = c != null ? classeDAO.getById(c.getClasseId()) : null;
            String date = s != null && s.getDateSeance()  != null ? s.getDateSeance().toString() : "N/A";
            String heure= s != null && s.getHeureDebut()  != null ? s.getHeureDebut().toString().substring(0,5) : "N/A";
            EmailService.envoyerNouvelleSeance(
                resp.getEmail(), resp.getNomComplet(),
                nomEns, nomCours,
                cl != null ? cl.getNomClasse() : "N/A",
                date, heure,
                salle != null && !salle.isEmpty() ? salle : "N/A");
        }
    }

    // ══ Séance validée → notif + email enseignant ══
    public void notifierValidation(int enseignantId, int responsableId,
                                   int seanceId, String nomCours) {
        Utilisateur resp = userDAO.findById(responsableId);
        String nomResp = resp != null ? resp.getNomComplet() : "Le responsable";
        String msg = "Seance validee par " + nomResp + " - " + nomCours;
        envoyer(enseignantId, responsableId, msg, "VALIDATION", seanceId);

        Utilisateur ens = userDAO.findById(enseignantId);
        if (ens != null && ens.getEmail() != null && !ens.getEmail().isEmpty()) {
            Seance s  = seanceDAO.getById(seanceId);
            Cours  c  = s != null ? coursDAO.getById(s.getCoursId()) : null;
            Classe cl = c != null ? classeDAO.getById(c.getClasseId()) : null;
            EmailService.envoyerValidationSeance(
                ens.getEmail(), ens.getNomComplet(),
                nomCours,
                cl  != null ? cl.getNomClasse() : "N/A",
                s   != null && s.getDateSeance()  != null ? s.getDateSeance().toString() : "N/A",
                s   != null && s.getHeureDebut()  != null ? s.getHeureDebut().toString().substring(0,5) : "N/A",
                s   != null && s.getSalle()       != null ? s.getSalle() : "N/A");
        }
    }

    // ══ Séance rejetée → notif + email enseignant ══
    public void notifierRejet(int enseignantId, int responsableId,
                              int seanceId, String nomCours) {
        Utilisateur resp = userDAO.findById(responsableId);
        String nomResp = resp != null ? resp.getNomComplet() : "Le responsable";
        String msg = "Seance rejetee par " + nomResp + " - " + nomCours;
        envoyer(enseignantId, responsableId, msg, "REJET", seanceId);

        Utilisateur ens = userDAO.findById(enseignantId);
        if (ens != null && ens.getEmail() != null && !ens.getEmail().isEmpty()) {
            Seance s  = seanceDAO.getById(seanceId);
            Cours  c  = s != null ? coursDAO.getById(s.getCoursId()) : null;
            Classe cl = c != null ? classeDAO.getById(c.getClasseId()) : null;
            String motif = getDernierCommentaireRejet(seanceId);
            EmailService.envoyerRejetSeance(
                ens.getEmail(), ens.getNomComplet(),
                nomCours,
                cl  != null ? cl.getNomClasse() : "N/A",
                s   != null && s.getDateSeance() != null ? s.getDateSeance().toString() : "N/A",
                motif != null && !motif.isEmpty() ? motif : "Aucun motif precise.");
        }
    }

    private String getDernierCommentaireRejet(int seanceId) {
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT contenu FROM commentaire WHERE seance_id=? AND type_comment='REJET' "
                + "ORDER BY date_creation DESC LIMIT 1");
            ps.setInt(1, seanceId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("contenu");
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    // ══ Cours assigné → notif + email enseignant ══
    public void notifierAssignation(int enseignantId, int chefId,
                                    int coursId, String nomCours, String nomClasse) {
        Utilisateur chef = userDAO.findById(chefId);
        String nomChef = chef != null ? chef.getNomComplet() : "Le chef";
        String msg = "Cours assigne par " + nomChef + " : " + nomCours + " (" + nomClasse + ")";
        envoyer(enseignantId, chefId, msg, "ASSIGNATION", 0);

        Utilisateur ens = userDAO.findById(enseignantId);
        if (ens != null && ens.getEmail() != null && !ens.getEmail().isEmpty()) {
            Cours c = coursDAO.getById(coursId);
            int volH = c != null ? c.getVolumeHoraire() : 0;
            EmailService.envoyerAssignationCours(
                ens.getEmail(), ens.getNomComplet(),
                nomCours, nomClasse, nomChef, volH);
        }
    }

    // ══ Séance validée → notif + email chef ══
    public void notifierChefSeanceValidee(int chefId, int responsableId, int seanceId,
                                          String nomCours, String nomEnseignant,
                                          String salle, String date, int duree) {
        Utilisateur resp = userDAO.findById(responsableId);
        String nomResp = resp != null ? resp.getNomComplet() : "Le responsable";
        String msg = "Seance validee par " + nomResp + " - " + nomCours + " | " + nomEnseignant + " | " + date;
        envoyer(chefId, responsableId, msg, "VALIDATION", seanceId);

        Utilisateur chef = userDAO.findById(chefId);
        if (chef != null && chef.getEmail() != null && !chef.getEmail().isEmpty()) {
            Seance s  = seanceDAO.getById(seanceId);
            Cours  c  = s != null ? coursDAO.getById(s.getCoursId()) : null;
            Classe cl = c != null ? classeDAO.getById(c.getClasseId()) : null;
            EmailService.envoyerChefSeanceValidee(
                chef.getEmail(), chef.getNomComplet(),
                nomEnseignant, nomCours,
                cl != null ? cl.getNomClasse() : "N/A",
                nomResp, date,
                salle != null ? salle : "N/A", duree);
        }
    }

    // ══ Présences saisies → notif + email enseignant ══
    public void notifierPresence(int enseignantId, int responsableId,
                                 int seanceId, String nomClasse) {
        Utilisateur resp = userDAO.findById(responsableId);
        String nomResp = resp != null ? resp.getNomComplet() : "Le responsable";
        String msg = "Feuille de presence saisie par " + nomResp + " - " + nomClasse;
        envoyer(enseignantId, responsableId, msg, "PRESENCE", seanceId);

        Utilisateur ens = userDAO.findById(enseignantId);
        if (ens != null && ens.getEmail() != null && !ens.getEmail().isEmpty()) {
            Seance s = seanceDAO.getById(seanceId);
            String date = s != null && s.getDateSeance() != null ? s.getDateSeance().toString() : "N/A";
            int[] stats = getStatsPresence(seanceId);
            EmailService.envoyerPresencesSaisies(
                ens.getEmail(), ens.getNomComplet(),
                nomClasse, date, stats[0], stats[1], stats[2]);
        }
    }

    private int[] getStatsPresence(int seanceId) {
        int presents = 0, absents = 0, total = 0;
        try (Connection conn = DatabaseConnection.connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT statut, COUNT(*) as nb FROM presence WHERE seance_id=? GROUP BY statut");
            ps.setInt(1, seanceId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int nb = rs.getInt("nb");
                total += nb;
                if ("PRESENT".equals(rs.getString("statut"))) presents += nb;
                else absents += nb;
            }
        } catch (Exception e) { e.printStackTrace(); }
        return new int[]{presents, absents, total};
    }

    private Notification mapRow(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setIdNotification(rs.getInt("idNotification"));
        n.setMessage(rs.getString("message"));
        n.setTypeNotif(rs.getString("type_notif"));
        n.setDestinataire_id(...)  →  n.setDestinataireId(...)
        n.setExpediteurId(rs.getInt("expediteur_id"));
        n.setSeanceIdNotif(rs.getInt("seance_id_notif"));
        n.setEtat(rs.getString("etat"));
        n.setDateEnvoi(rs.getTimestamp("date_envoi"));
        return n;
    }
}