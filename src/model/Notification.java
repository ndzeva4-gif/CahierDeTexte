package model;

import java.sql.Timestamp;

public class Notification {
    private int idNotification;
    private String message;
    private String typeNotif;
    private int destinataireId;
    private int expediteurId;
    private int seanceIdNotif;
    private String etat;
    private Timestamp dateEnvoi;

    public Notification() {}

    public int getIdNotification() { return idNotification; }
    public void setIdNotification(int id) { this.idNotification = id; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getTypeNotif() { return typeNotif; }
    public void setTypeNotif(String typeNotif) { this.typeNotif = typeNotif; }
    public int getDestinataireId() { return destinataireId; }
    public void setDestinataireId(int id) { this.destinataireId = id; }
    public int getExpediteurId() { return expediteurId; }
    public void setExpediteurId(int id) { this.expediteurId = id; }
    public int getSeanceIdNotif() { return seanceIdNotif; }
    public void setSeanceIdNotif(int id) { this.seanceIdNotif = id; }
    public String getEtat() { return etat; }
    public void setEtat(String etat) { this.etat = etat; }
    public Timestamp getDateEnvoi() { return dateEnvoi; }
    public void setDateEnvoi(Timestamp dateEnvoi) { this.dateEnvoi = dateEnvoi; }
}