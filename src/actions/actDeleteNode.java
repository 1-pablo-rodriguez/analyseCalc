package actions;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;

import fenetres.create;
import xml.node;

public class actDeleteNode extends AbstractAction{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	{
        putValue( Action.NAME, "Supprime" );
        putValue( Action.SMALL_ICON, new ImageIcon(create.class.getResource("/resources/supprimemini.png")) );
        putValue( Action.SHORT_DESCRIPTION, "Supprime" );
        putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0));
    }
	@Override
	public void actionPerformed(ActionEvent e) {
		var selection = create.getSelectNode();
		if (selection == null || !(selection.getUserObject() instanceof node nod)) return;

		int choix = JOptionPane.showConfirmDialog(null, "Voulez-vous supprimer le nodeAC " + selection + "?",
				"Sélectionner un choix", JOptionPane.YES_NO_OPTION);
		if (choix != JOptionPane.YES_OPTION) return;

		String nom = nod.getNameNode();
		if (selection.getParent() == null || nom.equals("setting") || nom.equals("csv")
				|| nom.equals("import_moodle") || nom.equals("zip") || nom.equals("plagiarism")
				|| nom.equals("text:similarity") || nom.equals("color") || nom.equals("translation")) {
			JOptionPane.showMessageDialog(null, "Vous ne devez pas supprimer ce nodeAC !",
					"Oh non!!!", JOptionPane.INFORMATION_MESSAGE);
			return;
		}

		create.supprimerNoeudSelectionne();
	}
}
