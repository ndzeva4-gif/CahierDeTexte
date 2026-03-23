package model;

import java.util.Date;

public class Commentaire {

    private int idCommentaire;
    private String contenu;
    private Date date;
    private ResponsableClasse auteur;

    public Commentaire() {
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

	public int getIdCommentaire() {
		return idCommentaire;
	}

	public void setIdCommentaire(int idCommentaire) {
		this.idCommentaire = idCommentaire;
	}

	public Date getDate() {
		return date;
	}

	public void setDate(Date date) {
		this.date = date;
	}

	public ResponsableClasse getAuteur() {
		return auteur;
	}

	public void setAuteur(ResponsableClasse auteur) {
		this.auteur = auteur;
	}
    
    

}