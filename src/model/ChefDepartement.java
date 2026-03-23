package model;

public class ChefDepartement extends Utilisateur {

    public void ajouterEnseignant(Enseignant enseignant) {
        System.out.println("Enseignant ajout� : " + enseignant.getNom());
    }

    public void ajouterResponsable(ResponsableClasse responsable) {
        System.out.println("Responsable ajout� : " + responsable.getNom());
    }

    public void assignerCours(Cours cours, Enseignant enseignant) {
        cours.setEnseignant(enseignant);
        System.out.println("Cours assign� � " + enseignant.getNom());
    }

    public void genererFicheSuivi() {
        System.out.println("Fiche de suivi g�n�r�e");
    }

    public void consulterStatistiques() {
        System.out.println("Consultation des statistiques");
    }

    public void validerCompte(Utilisateur utilisateur) {
        System.out.println("Compte valid� pour : " + utilisateur.getNom());
    }

}
