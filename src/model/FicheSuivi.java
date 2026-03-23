package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class FicheSuivi {
    private int idFiche;
    private int coursId;
    private int classeId;
    private int anneeId;
    private int nbSeancesPrev;
    private int nbSeancesReal;
    private int nbSeancesVal;
    private int heuresPrevues;
    private BigDecimal heuresRealisees;
    private BigDecimal tauxAvancement;
    private String observations;
    private Timestamp dateGeneration;
    private int genereePar;

    // Champs joints
    private String nomCours;
    private String nomClasse;
    private String nomGenerateur;

    public FicheSuivi() {}

    public int getIdFiche() { return idFiche; }
    public void setIdFiche(int idFiche) { this.idFiche = idFiche; }
    public int getCoursId() { return coursId; }
    public void setCoursId(int coursId) { this.coursId = coursId; }
    public int getClasseId() { return classeId; }
    public void setClasseId(int classeId) { this.classeId = classeId; }
    public int getAnneeId() { return anneeId; }
    public void setAnneeId(int anneeId) { this.anneeId = anneeId; }
    public int getNbSeancesPrev() { return nbSeancesPrev; }
    public void setNbSeancesPrev(int n) { this.nbSeancesPrev = n; }
    public int getNbSeancesReal() { return nbSeancesReal; }
    public void setNbSeancesReal(int n) { this.nbSeancesReal = n; }
    public int getNbSeancesVal() { return nbSeancesVal; }
    public void setNbSeancesVal(int n) { this.nbSeancesVal = n; }
    public int getHeuresPrevues() { return heuresPrevues; }
    public void setHeuresPrevues(int h) { this.heuresPrevues = h; }
    public BigDecimal getHeuresRealisees() { return heuresRealisees; }
    public void setHeuresRealisees(BigDecimal h) { this.heuresRealisees = h; }
    public BigDecimal getTauxAvancement() { return tauxAvancement; }
    public void setTauxAvancement(BigDecimal t) { this.tauxAvancement = t; }
    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }
    public Timestamp getDateGeneration() { return dateGeneration; }
    public void setDateGeneration(Timestamp t) { this.dateGeneration = t; }
    public int getGenereePar() { return genereePar; }
    public void setGenereePar(int genereePar) { this.genereePar = genereePar; }
    public String getNomCours() { return nomCours; }
    public void setNomCours(String nomCours) { this.nomCours = nomCours; }
    public String getNomClasse() { return nomClasse; }
    public void setNomClasse(String nomClasse) { this.nomClasse = nomClasse; }
    public String getNomGenerateur() { return nomGenerateur; }
    public void setNomGenerateur(String nomGenerateur) { this.nomGenerateur = nomGenerateur; }
}