package controller;

import database.SeanceDAO;
import model.Seance;

public class SeanceController {

    private SeanceDAO dao = new SeanceDAO();

    public void ajouterSeance(Seance s) {
        dao.save(s);
    }

    public void validerSeance(Seance s) {
        s.setStatutValidation("VALIDE");
    }

    public void rejeterSeance(Seance s) {
        s.setStatutValidation("REJETE");
    }

}
