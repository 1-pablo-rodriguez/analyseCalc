package menu;

import javax.swing.ImageIcon;
import javax.swing.JMenu;

import actions.actRechercheContenufalse;
import actions.actRechercheContenutrue;
import fenetres.create;


public class mnRechercheContenuExact {
	public static JMenu menu(){
		JMenu mnRechercheContenu = new JMenu("Recherche par le contenu exact");
		mnRechercheContenu.setIcon(new ImageIcon(create.class.getResource("/resources/recherchecontenumini.png")));
		mnRechercheContenu.add( new actRechercheContenutrue());
		mnRechercheContenu.add( new actRechercheContenufalse());
		return mnRechercheContenu;
	}
}
