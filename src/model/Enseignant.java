package model;

public class Enseignant extends Utilisateur {

    private String specialite;
    private String grade;

    public Enseignant() {
        super();
    }

    public Enseignant(int id, String nom, String email, String motDePasse, String role,
                      String specialite, String grade) {

        super(id, nom, email, motDePasse, role);

        this.specialite = specialite;
        this.grade = grade;
    }

    // GETTERS

    public String getSpecialite() {
        return specialite;
    }

    public String getGrade() {
        return grade;
    }

    // SETTERS

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

}