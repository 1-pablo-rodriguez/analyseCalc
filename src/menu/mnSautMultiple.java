package menu;

import javax.swing.ImageIcon;
import javax.swing.JMenu;

import actions.actsautmultiplefalse;
import actions.actsautmultipletrue;
import fenetres.create;



public class mnSautMultiple {
	public static JMenu menu() {
		JMenu mnSautMultiple = new JMenu("Saut de ligne entre les nodes");
		mnSautMultiple.setIcon( new ImageIcon(create.class.getResource("/resources/sautmultiplemini.png")));
		mnSautMultiple.add(new actsautmultipletrue());
		mnSautMultiple.add(new actsautmultiplefalse());
		return mnSautMultiple;
	}
}
