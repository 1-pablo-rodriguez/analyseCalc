package actions;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;

import fenetres.create;
import xml.node;



public class actmarquenodetrue extends AbstractAction{
	{
        putValue( Action.NAME, "true" );
        putValue( Action.SHORT_DESCRIPTION, "true" );
        putValue( Action.SMALL_ICON, new ImageIcon(create.class.getResource("/resources/truemini.png")));
    }
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void actionPerformed(ActionEvent e) {
		node nod = (node) create.getSelectNode().getUserObject();
		for(int i = 0 ; i < nod.getEnfants().size();i++) {
			nod.getEnfants().get(i).getAttributs().put("saut", "true");
			nod.getEnfants().get(i).getAttributs().put("marquenode", "** node ** " + nod.getEnfants().get(i).getNameNode() );
		}
		create.getTextNodeSelect().refreshAffichage(nod);
	}

}
