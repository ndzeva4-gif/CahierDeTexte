package service;

/**
 * EduTrack Pro — Configuration email
 * Modifier EMAIL et PASSWORD avec vos identifiants Gmail
 */
public class EmailConfig {

    // Votre adresse Gmail
    public static final String SMTP_EMAIL    = "votre.email@gmail.com";

    // Mot de passe d application Gmail (pas votre vrai mot de passe)
    // Generer sur : https://myaccount.google.com/apppasswords
    public static final String SMTP_PASSWORD = "xxxx xxxx xxxx xxxx";

    // Activer ou desactiver les emails
    public static final boolean EMAILS_ACTIVES = true;

    // Nom affiche comme expediteur
    public static final String NOM_EXPEDITEUR = "EduTrack Pro - SupdeCo Dakar";
}