package model;

public class CahierDeTexte {

    private int idCahier;
    private String anneeScolaire;
    private Classe classe;

    public CahierDeTexte() {
    }

	public int getIdCahier() {
		return idCahier;
	}

	public void setIdCahier(int idCahier) {
		this.idCahier = idCahier;
	}

	public String getAnneeScolaire() {
		return anneeScolaire;
	}

	public void setAnneeScolaire(String anneeScolaire) {
		this.anneeScolaire = anneeScolaire;
	}

	public Classe getClasse() {
		return classe;
	}

	public void setClasse(Classe classe) {
		this.classe = classe;
	}

}
