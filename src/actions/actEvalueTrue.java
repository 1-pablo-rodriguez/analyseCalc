package actions;

import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;
import javax.swing.KeyStroke;

import fenetres.create;
import xml.node;

public class actEvalueTrue extends AbstractAction{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	{
		putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_E, InputEvent.ALT_DOWN_MASK));
           putValue( Action.NAME, "Evaluer true" );
           putValue( Action.SMALL_ICON, new ImageIcon(create.class.getResource("/resources/evaluertruemini.png")) );
           putValue( Action.SHORT_DESCRIPTION, "Evaluer ce nodeAC par l'application" ); 
       }
	@Override
	public void actionPerformed(ActionEvent e) {
		node nod = (node) fenetres.create.getSelectNode().getUserObject();
		nod.evaluerTrue();
		if(nod.getLevel()==1) {
				nod.addMenu(true);
		}
		fenetres.create.getTextNodeSelect().refreshAffichage(nod);	
	}

}
