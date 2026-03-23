package model;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

public class Seance {
    private int idSeance;
    private int coursId;
    private String salle;
    private Date dateSeance;
    private Time heureDebut;
    private int dureeMinutes;
    private String chapitre;
    private String contenu;
    private String objectifs;
    private String observations;
    private String travauxDonnes;
    private String statutValidation;
    private Timestamp dateCreation;
    private Timestamp dateModification;

    public Seance() {}

    public int getIdSeance() { return idSeance; }
    public void setIdSeance(int idSeance) { this.idSeance = idSeance; }
    public int getCoursId() { return coursId; }
    public void setCoursId(int coursId) { this.coursId = coursId; }
    public String getSalle() { return salle; }
    public void setSalle(String salle) { this.salle = salle; }
    public Date getDateSeance() { return dateSeance; }
    public void setDateSeance(Date dateSeance) { this.dateSeance = dateSeance; }
    public Time getHeureDebut() { return heureDebut; }
    public void setHeureDebut(Time heureDebut) { this.heureDebut = heureDebut; }
    public int getDureeMinutes() { return dureeMinutes; }
    public void setDureeMinutes(int dureeMinutes) { this.dureeMinutes = dureeMinutes; }
    public String getChapitre() { return chapitre; }
    public void setChapitre(String chapitre) { this.chapitre = chapitre; }
    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }
    public String getObjectifs() { return objectifs; }
    public void setObjectifs(String objectifs) { this.objectifs = objectifs; }
    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }
    public String getTravauxDonnes() { return travauxDonnes; }
    public void setTravauxDonnes(String travauxDonnes) { this.travauxDonnes = travauxDonnes; }
    public String getStatutValidation() { return statutValidation; }
    public void setStatutValidation(String statutValidation) { this.statutValidation = statutValidation; }
    public Timestamp getDateCreation() { return dateCreation; }
    public void setDateCreation(Timestamp dateCreation) { this.dateCreation = dateCreation; }
    public Timestamp getDateModification() { return dateModification; }
    public void setDateModification(Timestamp dateModification) { this.dateModification = dateModification; }
}