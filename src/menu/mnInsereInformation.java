package menu;

import javax.swing.ImageIcon;
import javax.swing.JMenu;

import actions.actInsereInformationFalse;
import actions.actInsereInformationTrue;
import fenetres.create;

public class mnInsereInformation {
	public static JMenu menu() {
		JMenu mnInsereInformation = new JMenu("Insère l'information contenu du node");
		mnInsereInformation.setIcon( new ImageIcon(create.class.getResource("/resources/informationmini.png")));
		mnInsereInformation.add(new actInsereInformationTrue());
		mnInsereInformation.add(new actInsereInformationFalse());
		return mnInsereInformation;
	}
}
