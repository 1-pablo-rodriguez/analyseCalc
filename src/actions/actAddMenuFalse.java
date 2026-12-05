package actions;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;

import xml.node;


public class actAddMenuFalse extends AbstractAction{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	{
		putValue( Action.NAME, "false" );
		putValue( Action.SHORT_DESCRIPTION, "false" ); 
	}

	@Override
	public void actionPerformed(ActionEvent e) {
 	   node nod = (node)  fenetres.create.getSelectNode().getUserObject();
 	   nod.addMenu(false);
 	   fenetres.create.getTextNodeSelect().refreshAffichage(nod);
	}

}
