package controller;

import database.UtilisateurDAO;
import model.Utilisateur;

public class AuthController {

    private UtilisateurDAO dao = new UtilisateurDAO();

    public Utilisateur login(String email, String password) {

        Utilisateur u = dao.findByEmail(email);

        if (u != null && u.getMotDePasse().equals(password)) {
            return u;
        }

        return null;
    }
}