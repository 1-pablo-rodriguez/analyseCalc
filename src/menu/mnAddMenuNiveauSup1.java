package menu;

import javax.swing.ImageIcon;
import javax.swing.JMenu;

import actions.actAddMenuFalse;
import actions.actAddMenuTrue;
import fenetres.create;



public class mnAddMenuNiveauSup1 {
	public static JMenu menu() {
		JMenu mnAddMenuNiveauSup1= new JMenu("Lien"); //addMenu
		mnAddMenuNiveauSup1.setIcon( new ImageIcon(create.class.getResource("/resources/addmenumini.png")));
		mnAddMenuNiveauSup1.add(new actAddMenuTrue());
		mnAddMenuNiveauSup1.add(new actAddMenuFalse());
		return mnAddMenuNiveauSup1;
	}
}
