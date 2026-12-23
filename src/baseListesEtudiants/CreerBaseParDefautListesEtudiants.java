package baseListesEtudiants;

import java.io.IOException;

import calc.commandes;

/** Initialise la base indexée au démarrage de l'application. */
public class CreerBaseParDefautListesEtudiants {
	public Boolean isExist() throws IOException {
		commandes.listesEtudiants = IndexBaseEtudiants.lire(IndexBaseEtudiants.fichierParDefaut());
		return commandes.listesEtudiants.isHasEnfant();
	}
}