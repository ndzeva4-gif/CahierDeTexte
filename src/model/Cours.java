package model;

public class Cours {
    private int idCours;
    private String nomCours;
    private String description;
    private int volumeHoraire;
    private int enseignantId;
    private int classeId;
    private int anneeId;

    public Cours() {}

    @Override public String toString() { return nomCours; }

    public int getIdCours() { return idCours; }
    public void setIdCours(int idCours) { this.idCours = idCours; }
    public String getNomCours() { return nomCours; }
    public void setNomCours(String nomCours) { this.nomCours = nomCours; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getVolumeHoraire() { return volumeHoraire; }
    public void setVolumeHoraire(int volumeHoraire) { this.volumeHoraire = volumeHoraire; }
    public int getEnseignantId() { return enseignantId; }
    public void setEnseignantId(int enseignantId) { this.enseignantId = enseignantId; }
    public int getClasseId() { return classeId; }
    public void setClasseId(int classeId) { this.classeId = classeId; }
    public int getAnneeId() { return anneeId; }
    public void setAnneeId(int anneeId) { this.anneeId = anneeId; }
}