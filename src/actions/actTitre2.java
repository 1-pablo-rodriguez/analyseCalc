package actions;

import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;

import fenetres.create;
import xml.node;

public class actTitre2 extends AbstractAction{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	{
        putValue( Action.NAME, "Titre 2" );
        putValue( Action.SHORT_DESCRIPTION, "Titre 2" ); 
        putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_2, InputEvent.CTRL_DOWN_MASK));
    }
	@Override
	public void actionPerformed(ActionEvent e) {
		var selection = create.getSelectNode();
		if (selection == null || !(selection.getUserObject() instanceof node nod)) return;

		String titre = nod.getAttributs().get("titre2");
		String saisie = (String) JOptionPane.showInputDialog(create.getTree(), "Quel est le titre ?",
				(String) getValue(Action.NAME), JOptionPane.PLAIN_MESSAGE, null, null, titre == null ? "" : titre);
		if (saisie == null) return;
		nod.titre2(saisie);
		create.getTextNodeSelect().refreshAffichage(nod);
	}

}
