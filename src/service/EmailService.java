package service;

import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;

/**
 * EduTrack Pro — Service d'envoi d'emails
 * Utilise Gmail SMTP avec JavaMail
 *
 * CONFIGURATION : modifier EMAIL_FROM et EMAIL_PASSWORD
 * Pour Gmail : activer "Mots de passe d application" dans votre compte Google
 */
public class EmailService {

    private static final String EMAIL_FROM     = "ndzeva4@gmail.com ";
    private static final String EMAIL_PASSWORD = " ixbm tqmx xcpj jdst";
    private static final String APP_NAME       = "EduTrack Pro";
    private static final boolean ENABLED       = true;

    private static Session getSession() {
        Properties props = new Properties();
        props.put("mail.smtp.auth",            "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host",            "smtp.gmail.com");
        props.put("mail.smtp.port",            "587");
        props.put("mail.smtp.ssl.trust",       "smtp.gmail.com");
        return Session.getInstance(props, new Authenticator() {
            @Override protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL_FROM, EMAIL_PASSWORD);
            }
        });
    }

    private static void send(String toEmail, String toName, String subject, String htmlBody) {
        if (!ENABLED || toEmail == null || toEmail.isEmpty()) return;
        new Thread(() -> {
            try {
                Session session = getSession();
                Message message = new MimeMessage(session);
                message.setFrom(new InternetAddress(EMAIL_FROM, APP_NAME));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
                message.setSubject(subject);
                MimeBodyPart htmlPart = new MimeBodyPart();
                htmlPart.setContent(wrapHtml(htmlBody, toName), "text/html; charset=UTF-8");
                Multipart multipart = new MimeMultipart("alternative");
                multipart.addBodyPart(htmlPart);
                message.setContent(multipart);
                Transport.send(message);
                System.out.println("[EmailService] Email envoye a " + toEmail);
            } catch (Exception e) {
                System.err.println("[EmailService] Erreur : " + e.getMessage());
            }
        }).start();
    }

    private static String wrapHtml(String content, String recipientName) {
        return "<html><head><meta charset='UTF-8'><style>"
            + "body{font-family:'Segoe UI',Arial,sans-serif;background:#0a0c14;margin:0;padding:0}"
            + ".container{max-width:580px;margin:30px auto;background:#141825;border-radius:16px;border:1px solid rgba(255,255,255,0.07)}"
            + ".header{background:linear-gradient(135deg,#1c2236,#0a0c14);padding:24px 32px;border-bottom:1px solid rgba(255,255,255,0.07)}"
            + ".logo{color:#f0f2fa;font-size:20px;font-weight:bold}"
            + ".logo span{color:#f59e0b}"
            + ".body{padding:24px 32px}"
            + ".greeting{color:#f0f2fa;font-size:16px;margin-bottom:16px}"
            + ".card{background:#1c2236;border-radius:10px;padding:16px;border:1px solid rgba(255,255,255,0.07);margin:12px 0}"
            + ".row{display:flex;gap:10px;margin-bottom:8px}"
            + ".lbl{color:#8892b0;font-size:13px;min-width:140px}"
            + ".val{color:#f0f2fa;font-size:13px;font-weight:500}"
            + ".badge{display:inline-block;padding:3px 10px;border-radius:6px;font-size:12px;font-weight:bold}"
            + ".ok{background:rgba(16,185,129,0.15);color:#10b981}"
            + ".ko{background:rgba(239,68,68,0.15);color:#ef4444}"
            + ".att{background:rgba(245,158,11,0.15);color:#f59e0b}"
            + ".inf{background:rgba(59,130,246,0.15);color:#3b82f6}"
            + "p{color:#8892b0;font-size:14px;line-height:1.6;margin:0 0 10px}"
            + ".footer{padding:16px 32px;border-top:1px solid rgba(255,255,255,0.07);text-align:center;color:#3d4a6b;font-size:12px}"
            + "</style></head><body>"
            + "<div class='container'>"
            + "<div class='header'><div class='logo'>Edu<span>Track</span> Pro</div></div>"
            + "<div class='body'>"
            + "<div class='greeting'>Bonjour, " + recipientName + "</div>"
            + content
            + "</div>"
            + "<div class='footer'>EduTrack Pro — SupdeCo Dakar<br>Email automatique, merci de ne pas repondre.</div>"
            + "</div></body></html>";
    }

    private static String row(String label, String value) {
        return "<div class='row'><div class='lbl'>" + label + "</div><div class='val'>" + value + "</div></div>";
    }

    private static String badge(String text, String cssClass) {
        return "<span class='badge " + cssClass + "'>" + text + "</span>";
    }

    // ══ Séance validée → email enseignant ══
    public static void envoyerValidationSeance(String emailEns, String nomEns,
            String nomCours, String nomClasse, String date, String heure, String salle) {
        String subject = "Seance validee - " + nomCours;
        String body = "<div class='card'>"
            + row("Statut", badge("VALIDEE", "ok"))
            + row("Cours", nomCours)
            + row("Classe", nomClasse)
            + row("Date", date)
            + row("Heure", heure)
            + row("Salle", salle)
            + "</div>"
            + "<p>Votre seance a ete validee. Les heures ont ete decomptees de votre volume horaire.</p>";
        send(emailEns, nomEns, subject, body);
    }

    // ══ Séance rejetée → email enseignant ══
    public static void envoyerRejetSeance(String emailEns, String nomEns,
            String nomCours, String nomClasse, String date, String motif) {
        String subject = "Seance rejetee - " + nomCours;
        String body = "<div class='card'>"
            + row("Statut", badge("REJETEE", "ko"))
            + row("Cours", nomCours)
            + row("Classe", nomClasse)
            + row("Date", date)
            + "</div>"
            + "<div class='card'><div class='lbl' style='margin-bottom:8px'>Motif du rejet</div>"
            + "<div style='color:#f0f2fa;font-size:14px'>" + motif + "</div></div>"
            + "<p>Veuillez corriger et soumettre a nouveau.</p>";
        send(emailEns, nomEns, subject, body);
    }

    // ══ Nouvelle séance → email responsable ══
    public static void envoyerNouvelleSeance(String emailResp, String nomResp,
            String nomEns, String nomCours, String nomClasse,
            String date, String heure, String salle) {
        String subject = "Nouvelle seance a valider - " + nomCours;
        String body = "<p>Une nouvelle seance a ete soumise et attend votre validation.</p>"
            + "<div class='card'>"
            + row("Statut", badge("EN ATTENTE", "att"))
            + row("Enseignant", nomEns)
            + row("Cours", nomCours)
            + row("Classe", nomClasse)
            + row("Date", date)
            + row("Heure", heure)
            + row("Salle", salle)
            + "</div>"
            + "<p>Connectez-vous a EduTrack Pro pour valider ou rejeter cette seance.</p>";
        send(emailResp, nomResp, subject, body);
    }

    // ══ Cours assigné → email enseignant ══
    public static void envoyerAssignationCours(String emailEns, String nomEns,
            String nomCours, String nomClasse, String nomChef, int volumeHoraire) {
        String subject = "Nouveau cours assigne - " + nomCours;
        String body = "<p>Le chef de departement vous a assigne un nouveau cours.</p>"
            + "<div class='card'>"
            + row("Cours", nomCours)
            + row("Classe", nomClasse)
            + row("Volume horaire", volumeHoraire + " heures")
            + row("Assigne par", nomChef)
            + "</div>"
            + "<p>Vous pouvez commencer a saisir vos seances dans EduTrack Pro.</p>";
        send(emailEns, nomEns, subject, body);
    }

    // ══ Séance validée → email chef ══
    public static void envoyerChefSeanceValidee(String emailChef, String nomChef,
            String nomEns, String nomCours, String nomClasse, String nomResp,
            String date, String salle, int duree) {
        String subject = "Seance validee - " + nomCours + " (" + nomClasse + ")";
        String body = "<p>Une seance vient d etre validee dans votre departement.</p>"
            + "<div class='card'>"
            + row("Enseignant", nomEns)
            + row("Cours", nomCours)
            + row("Classe", nomClasse)
            + row("Valide par", nomResp)
            + row("Date", date)
            + row("Salle", salle)
            + row("Duree", duree + " minutes")
            + "</div>";
        send(emailChef, nomChef, subject, body);
    }

    // ══ Présences saisies → email enseignant ══
    public static void envoyerPresencesSaisies(String emailEns, String nomEns,
            String nomClasse, String date, int nbPresents, int nbAbsents, int nbTotal) {
        String subject = "Feuille de presence a valider - " + nomClasse;
        String body = "<p>Le responsable de " + nomClasse
            + " a saisi les presences pour la seance du " + date + ".</p>"
            + "<div class='card'>"
            + row("Presents", badge(nbPresents + " / " + nbTotal, "ok"))
            + row("Absents",  badge(nbAbsents  + " / " + nbTotal, "ko"))
            + "</div>"
            + "<p>Connectez-vous a EduTrack Pro pour valider la feuille de presence.</p>";
        send(emailEns, nomEns, subject, body);
    }

    // ══ Test de connexion ══
    public static void testerConnexion(String emailTest) {
        String body = "<div class='card'>"
            + "<div style='color:#10b981;font-size:16px;font-weight:bold;margin-bottom:8px'>Connexion SMTP reussie</div>"
            + "<p style='margin:0'>La configuration email d EduTrack Pro fonctionne correctement.</p>"
            + "</div>";
        send(emailTest, "Administrateur", "Test EduTrack Pro - Email OK", body);
        System.out.println("[EmailService] Email de test envoye a " + emailTest);
    }
}