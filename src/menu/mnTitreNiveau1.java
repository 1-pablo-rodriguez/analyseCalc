package menu;

import javax.swing.ImageIcon;
import javax.swing.JMenu;

import actions.actSupprimeTitre;
import actions.actTitre1;
import actions.actTitre2;
import actions.actTitre3;
import actions.actTitrePrincipal;
import fenetres.create;


public class mnTitreNiveau1 {
	public static JMenu menu() {
		JMenu mnTitreNiveau1 = new JMenu("Titre");
		mnTitreNiveau1.setIcon( new ImageIcon(create.class.getResource("/resources/titremini.png")));
		mnTitreNiveau1.add(new actTitrePrincipal());
		mnTitreNiveau1.add(new actTitre1());
		mnTitreNiveau1.add(new actTitre2());
		mnTitreNiveau1.add(new actTitre3());
		mnTitreNiveau1.addSeparator();
		mnTitreNiveau1.add(new actSupprimeTitre());
		return mnTitreNiveau1;
	}
}
