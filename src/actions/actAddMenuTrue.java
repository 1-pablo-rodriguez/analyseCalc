package actions;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;

import xml.node;

public class actAddMenuTrue extends AbstractAction{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	{
        putValue( Action.NAME, "true" );
        putValue( Action.SHORT_DESCRIPTION, "true" ); 
    }
	
	@Override
	public void actionPerformed(ActionEvent e) {
		node nod = (node) fenetres.create.getSelectNode().getUserObject();
		nod.addMenu(true);
		fenetres.create.getTextNodeSelect().refreshAffichage(nod);
	}

}
