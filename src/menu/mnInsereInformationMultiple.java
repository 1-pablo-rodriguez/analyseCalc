package menu;

import javax.swing.ImageIcon;
import javax.swing.JMenu;

import actions.actInsereInformationMultipleFalse;
import actions.actInsereInformationMultipleTrue;
import fenetres.create;



public class mnInsereInformationMultiple {
	public static JMenu menu() {
		JMenu mnInsereInformationMultiple = new JMenu("Insère les informations contenus de tous les nodes enfants");
		mnInsereInformationMultiple.setIcon( new ImageIcon(create.class.getResource("/resources/informationmultiplemini.png")));
		mnInsereInformationMultiple.add(new actInsereInformationMultipleTrue());
		mnInsereInformationMultiple.add(new actInsereInformationMultipleFalse());
		return mnInsereInformationMultiple;
	}
}
