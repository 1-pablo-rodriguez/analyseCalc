package menu;

import javax.swing.ImageIcon;
import javax.swing.JMenu;

import actions.actSupprimeTitre;
import actions.actTitre1;
import actions.actTitre2;
import actions.actTitre3;
import actions.actTitrePrincipal;
import fenetres.create;


public class mnTitre {
	public static JMenu menu() {
		JMenu mnTitre = new JMenu("Titre");
		mnTitre.setIcon( new ImageIcon(create.class.getResource("/resources/titremini.png")));
		mnTitre.add(new actTitrePrincipal());
		mnTitre.add(new actTitre1());
		mnTitre.add(new actTitre2());
		mnTitre.add(new actTitre3());
		mnTitre.addSeparator();
		mnTitre.add(new actSupprimeTitre());
		return mnTitre;
	}
}