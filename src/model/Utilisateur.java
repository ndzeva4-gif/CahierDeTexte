package model;

import java.sql.Timestamp;

public class Utilisateur {
    private int id;
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;
    private String role;
    private String telephone;
    private int classeId;
    private boolean actif;
    private Timestamp dateCreation;

    public Utilisateur() {}

    public Utilisateur(int id, String nom, String prenom, String email, String motDePasse, String role) {
        this.id = id; this.nom = nom; this.prenom = prenom;
        this.email = email; this.motDePasse = motDePasse;
        this.role = role; this.actif = true;
    }

    public String getNomComplet() {
        if (prenom != null && !prenom.isEmpty()) return prenom + " " + nom;
        return nom;
    }

    public String getInitiales() {
        String p = (prenom != null && !prenom.isEmpty()) ? prenom : "";
        String n = (nom    != null && !nom.isEmpty())    ? nom    : "";
        if (!p.isEmpty() && !n.isEmpty()) return ("" + p.charAt(0) + n.charAt(0)).toUpperCase();
        if (!n.isEmpty()) return n.substring(0, Math.min(2, n.length())).toUpperCase();
        return "?";
    }

    @Override public String toString() { return getNomComplet(); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public int getClasseId() { return classeId; }
    public void setClasseId(int classeId) { this.classeId = classeId; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
    public Timestamp getDateCreation() { return dateCreation; }
    public void setDateCreation(Timestamp t) { this.dateCreation = t; }
}