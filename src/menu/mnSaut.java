package menu;

import javax.swing.ImageIcon;
import javax.swing.JMenu;

import actions.actsautfalse;
import actions.actsauttrue;
import fenetres.create;



public class mnSaut {

	public static JMenu menu() {
		JMenu mnSaut = new JMenu("Saut de ligne avant");
		mnSaut.setIcon( new ImageIcon(create.class.getResource("/resources/sautmini.png")));
		mnSaut.add(new actsauttrue());
		mnSaut.add(new actsautfalse());
		return mnSaut;
	}
}