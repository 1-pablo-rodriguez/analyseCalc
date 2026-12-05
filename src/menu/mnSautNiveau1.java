package menu;

import javax.swing.ImageIcon;
import javax.swing.JMenu;

import actions.actsautfalse;
import actions.actsauttrue;
import fenetres.create;



public class mnSautNiveau1 {
	public static JMenu menu(){
		JMenu mnSautNiveau1 = new JMenu("Saut de ligne avant");
		mnSautNiveau1.setIcon( new ImageIcon(create.class.getResource("/resources/sautmini.png")));
		mnSautNiveau1.add(new actsauttrue());
		mnSautNiveau1.add(new actsautfalse());
		return mnSautNiveau1;
	}
}
