package model;

import java.sql.Timestamp;

public class Presence {
    private int idPresence;
    private int seanceId;
    private int etudiantId;
    private String statut;        // PRESENT / ABSENT / RETARD / EXCUSE
    private String observation;
    private boolean valideParEnseignant;
    private Timestamp dateSaisie;

    // Champs joints (pour affichage)
    private String nomEtudiant;
    private String prenomEtudiant;
    private String matricule;

    public Presence() {}

    public String getNomCompletEtudiant() { return prenomEtudiant + " " + nomEtudiant; }

    public int getIdPresence() { return idPresence; }
    public void setIdPresence(int idPresence) { this.idPresence = idPresence; }
    public int getSeanceId() { return seanceId; }
    public void setSeanceId(int seanceId) { this.seanceId = seanceId; }
    public int getEtudiantId() { return etudiantId; }
    public void setEtudiantId(int etudiantId) { this.etudiantId = etudiantId; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getObservation() { return observation; }
    public void setObservation(String observation) { this.observation = observation; }
    public boolean isValideParEnseignant() { return valideParEnseignant; }
    public void setValideParEnseignant(boolean v) { this.valideParEnseignant = v; }
    public Timestamp getDateSaisie() { return dateSaisie; }
    public void setDateSaisie(Timestamp dateSaisie) { this.dateSaisie = dateSaisie; }
    public String getNomEtudiant() { return nomEtudiant; }
    public void setNomEtudiant(String nomEtudiant) { this.nomEtudiant = nomEtudiant; }
    public String getPrenomEtudiant() { return prenomEtudiant; }
    public void setPrenomEtudiant(String prenomEtudiant) { this.prenomEtudiant = prenomEtudiant; }
    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
}