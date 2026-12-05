package menu;

import javax.swing.ImageIcon;
import javax.swing.JMenu;

import actions.actRechercheContenuPlusProcheVoisinfalse;
import actions.actRechercheContenuPlusProcheVoisintrue;
import fenetres.create;



public class mnRechercheContenuPlusProcheVoisin {
	public static JMenu menu(){
		JMenu mnRechercheContenuPlusProcheVoisin2 = new JMenu("Recherche par le plus proche voisin");
		mnRechercheContenuPlusProcheVoisin2.setIcon(new ImageIcon(create.class.getResource("/resources/recherchecontenuplusprochevoisinmini.png")));
		mnRechercheContenuPlusProcheVoisin2.add( new actRechercheContenuPlusProcheVoisintrue());
		mnRechercheContenuPlusProcheVoisin2.add(new actRechercheContenuPlusProcheVoisinfalse());
		return mnRechercheContenuPlusProcheVoisin2;
	}
}