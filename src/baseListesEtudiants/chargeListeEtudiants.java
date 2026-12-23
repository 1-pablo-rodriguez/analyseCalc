package baseListesEtudiants;

import java.io.IOException;

import javax.swing.JOptionPane;

import calc.commandes;
import xml.node;

public class chargeListeEtudiants {
	public static void chargeDansleNodeCSVListeEtudiants(Integer index) {
		commandes.nodeCSV = null;
		commandes.fourniCSV = false;
		if (commandes.listesEtudiants == null || index == null || index < 0
				|| index >= commandes.listesEtudiants.getNbrEnfants()) return;
		try {
			commandes.nodeCSV = IndexBaseEtudiants.charger(IndexBaseEtudiants.fichierParDefaut(),
					commandes.listesEtudiants.getEnfant(index));
			commandes.fourniCSV = true;
		} catch (IOException e) {
			signalerErreur(e);
		}
	}

	public static void chargeDansLeNodeCSVListeEtudiants(String nameListe) {
		commandes.nodeCSV = null;
		commandes.fourniCSV = false;
		if (nameListe == null || nameListe.isBlank()) return;
		try {
			node index = IndexBaseEtudiants.lire(IndexBaseEtudiants.fichierParDefaut());
			commandes.listesEtudiants = index;
			node entree = IndexBaseEtudiants.chercherParNom(index, nameListe);
			if (entree != null) {
				commandes.nodeCSV = IndexBaseEtudiants.charger(IndexBaseEtudiants.fichierParDefaut(), entree);
				commandes.fourniCSV = true;
			}
		} catch (IOException e) {
			signalerErreur(e);
		}
	}

	private static void signalerErreur(IOException erreur) {
		JOptionPane.showMessageDialog(null, "Impossible de charger la liste d’étudiants.\n"
				+ erreur.getMessage(), "Base des étudiants", JOptionPane.ERROR_MESSAGE);
	}
}