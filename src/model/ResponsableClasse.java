package model;

public class ResponsableClasse extends Utilisateur {

    public void consulterCahier() {
        System.out.println("Consultation du cahier de texte");
    }

    public void validerSeance(Seance seance) {
        seance.setStatutValidation("VALIDE");
        System.out.println("Séance validée");
    }

    public void rejeterSeance(Seance seance) {
        seance.setStatutValidation("REJETE");
        System.out.println("Séance rejetée");
    }

    public void ajouterCommentaire(Commentaire commentaire) {
        System.out.println("Commentaire ajouté : " + commentaire.getContenu());
    }

    public void voirAvancementProgramme() {
        System.out.println("Consultation de l'avancement du programme");
    }

} 