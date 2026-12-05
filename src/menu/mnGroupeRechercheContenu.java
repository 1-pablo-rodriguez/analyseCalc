package menu;

import javax.swing.ImageIcon;
import javax.swing.JMenu;

import fenetres.create;
import list.listeDesNodesRechercheByContenu;
import xml.node;


public class mnGroupeRechercheContenu {
	public static JMenu menu(node nod) {
		JMenu mnGroupeRechercheContenu = new JMenu("Recherche le node");
		mnGroupeRechercheContenu.setIcon( new ImageIcon(create.class.getResource("/resources/recherchemini.png")));
		
		if(listeDesNodesRechercheByContenu.isRechercheByContenu(nod)) {
			if(nod.getContenuAvecTousLesContenusDesEnfants().length()>0) {
				mnGroupeRechercheContenu.add(mnRechercheContenuExact.menu());
				mnGroupeRechercheContenu.addSeparator();
				mnGroupeRechercheContenu.add(mnRechercheContenuPlusProcheVoisin.menu());
			}

		}
		return mnGroupeRechercheContenu;
	}
}