package menu;

import javax.swing.ImageIcon;
import javax.swing.JMenu;

import fenetres.create;
import xml.node;


public class MnGroupePourFeedbackNiveau1 {
	public static JMenu menu(node nod) {
		JMenu mnNiveau1 = new JMenu("Représentation dans le feedback");
		mnNiveau1.setIcon( new ImageIcon(create.class.getResource("/resources/feedbackmini.png"))); ///resources/attributanalysewritermini.png
		mnNiveau1.add(mnSautNiveau1.menu());
		mnNiveau1.addSeparator();
		mnNiveau1.add(mnTitreNiveau1.menu());
		if(nod.getLevel()>1) {
			mnNiveau1.addSeparator();
			mnNiveau1.add(mnAddMenuNiveau1.menu());
		}
		if(nod.getNameNode().equals("structurepage")) {
			mnNiveau1.addSeparator();
			mnNiveau1.add(mnaddTitreToutesLesPages.menu());
		}
		return mnNiveau1;
	}
}
