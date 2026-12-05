package actions;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;

import fenetres.baliseStyle;
import fenetres.create;
import xml.node;



public class actCopy extends AbstractAction{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	{
        putValue( Action.NAME, "Copier" );
        putValue( Action.SMALL_ICON, new ImageIcon( getClass().getResource("/resources/copy.png") ) );
        putValue( Action.SHORT_DESCRIPTION, "Copier (CTRL+C)" );
        putValue( Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_C, KeyEvent.CTRL_DOWN_MASK ) ); 
      }
	
	@Override
	public void actionPerformed(ActionEvent e) {
		var selection = create.getSelectNode();
		if (selection == null || !(selection.getUserObject() instanceof node nod)) return;

		try {
			copierNoeud(nod, Toolkit.getDefaultToolkit().getSystemClipboard());
			create.getTextNodeSelect().setText(baliseStyle.balise() + "<hr><h2>Le nœud a été copié dans le presse-papiers.</h2><hr>");
		} catch (IllegalStateException erreur) {
			JOptionPane.showMessageDialog(create.getTree(), "Le presse-papiers est indisponible.",
					"Copier", JOptionPane.WARNING_MESSAGE);
		}
	}

	static void copierNoeud(node nod, Clipboard pressePapier) {
		pressePapier.setContents(new StringSelection(nod.ecritureXML().toString()), null);
	}

}
