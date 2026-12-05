package menu;

import javax.swing.ImageIcon;
import javax.swing.JMenu;

import actions.actAddMenuFalse;
import actions.actAddMenuTrue;
import fenetres.create;


public class mnAddMenuNiveau1 {
	public static JMenu menu(){
		JMenu mnAddMenuNiveau1= new JMenu("Lien"); //addMenu
		mnAddMenuNiveau1.setIcon( new ImageIcon(create.class.getResource("/resources/addmenumini.png")));
		mnAddMenuNiveau1.add(new actAddMenuTrue());
		mnAddMenuNiveau1.add(new actAddMenuFalse());
		return mnAddMenuNiveau1;
	}
}
