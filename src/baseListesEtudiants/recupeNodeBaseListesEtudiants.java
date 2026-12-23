package baseListesEtudiants;

import java.io.IOException;

import javax.swing.JOptionPane;

import calc.commandes;

/** Charge le catalogue des listes, sans lire les étudiants des autres listes. */
public class recupeNodeBaseListesEtudiants {
	private boolean Hasliste = false;

	public recupeNodeBaseListesEtudiants() {
		try {
			commandes.listesEtudiants = IndexBaseEtudiants.lire(IndexBaseEtudiants.fichierParDefaut());
			Hasliste = commandes.listesEtudiants.isHasEnfant();
		} catch (IOException e) {
			commandes.listesEtudiants = null;
			JOptionPane.showMessageDialog(null, "Impossible de charger la base des listes d’étudiants.\n"
					+ e.getMessage(), "Base des étudiants", JOptionPane.ERROR_MESSAGE);
		}
	}

	public boolean isHasliste() {
		return Hasliste;
	}

	public void setHasliste(boolean hasliste) {
		Hasliste = hasliste;
	}
}