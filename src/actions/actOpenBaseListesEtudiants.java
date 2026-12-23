package actions;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;

import baseListesEtudiants.recupeNodeBaseListesEtudiants;
import baseListesEtudiants.IndexBaseEtudiants;
import baseListesEtudiants.chargeListeEtudiants;
import calc.commandes;
import fenetres.baseDonneesListesEtudiants;
import fenetres.create;
import xml.node;

public class actOpenBaseListesEtudiants extends AbstractAction{

	private static final long serialVersionUID = 1L;
	{
        putValue( Action.NAME, "Ouvrir la base de données des listes des étudiants" );
        putValue( Action.SMALL_ICON, new ImageIcon(create.class.getResource("/resources/baselisteetudiantmini.png")) );
        putValue( Action.LARGE_ICON_KEY, new ImageIcon(create.class.getResource("/resources/baselisteetudiant.png")) );
        putValue( Action.SHORT_DESCRIPTION, "Ouvrir la base de données des listes des étudiants" );
    }
	@Override
	public void actionPerformed(ActionEvent e) {
		new recupeNodeBaseListesEtudiants();
		if(commandes.listesEtudiants!=null) {
			int index = -1;
			if (commandes.nodeCSV != null) {
				node entree = IndexBaseEtudiants.chercherParNom(commandes.listesEtudiants,
						commandes.nodeCSV.getAttributs().get("nameListStudent"));
				if (entree != null) {
					index = commandes.listesEtudiants.getEnfants().indexOf(entree);
					chargeListeEtudiants.chargeDansleNodeCSVListeEtudiants(index);
				}
			}
			baseDonneesListesEtudiants.getInstance(index);
		}
	}
}
