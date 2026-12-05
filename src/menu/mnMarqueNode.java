package menu;

import javax.swing.ImageIcon;
import javax.swing.JMenu;

import actions.actmarquenodefalse;
import actions.actmarquenodetrue;
import fenetres.create;


public class mnMarqueNode {

	public static JMenu menu() {
		JMenu mnMarqueNode = new JMenu("Marque le node évalué dans le feedback");
		mnMarqueNode.setIcon( new ImageIcon(create.class.getResource("/resources/marquenodemini.png")));
		mnMarqueNode.add(new actmarquenodetrue());
		mnMarqueNode.add(new actmarquenodefalse());
		return mnMarqueNode;
	}
}
