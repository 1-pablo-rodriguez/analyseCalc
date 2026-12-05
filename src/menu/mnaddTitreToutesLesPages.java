package menu;

import javax.swing.ImageIcon;
import javax.swing.JMenu;

import actions.addTitreToutesLesPagesFalse;
import actions.addTitreToutesLesPagesTrue;
import fenetres.create;

public class mnaddTitreToutesLesPages {
	public static JMenu menu() {
		JMenu mnaddTitreToutesLesPages = new JMenu("Ajoute un titre à toutes les pages");
		mnaddTitreToutesLesPages.setIcon( new ImageIcon(create.class.getResource("/resources/ajoutetitretouteslespagesmini.png")));
		mnaddTitreToutesLesPages.add(new addTitreToutesLesPagesTrue());
		mnaddTitreToutesLesPages.add(new addTitreToutesLesPagesFalse());
		return mnaddTitreToutesLesPages;
	}
}
