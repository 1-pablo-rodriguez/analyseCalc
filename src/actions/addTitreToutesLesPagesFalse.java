package actions;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;

import fenetres.create;
import xml.node;


public class addTitreToutesLesPagesFalse extends AbstractAction {
	{
        putValue( Action.NAME, "Supprime tous les titres des pages" );
        putValue( Action.SHORT_DESCRIPTION, "Supprime tous les titres des pages." );
        putValue( Action.SMALL_ICON, new ImageIcon(create.class.getResource("/resources/falsemini.png")) );
    }
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void actionPerformed(ActionEvent e) {
		node nod = (node) create.getSelectNode().getUserObject();
		
		if(nod.getNameNode().equals("structurepage")) {
			for(int i = 0 ; i< nod.getEnfants().size();i++) {
				nod.getEnfants().get(i).getAttributs().remove("titre");
				nod.getEnfants().get(i).getAttributs().remove("titre2");
				nod.getEnfants().get(i).getAttributs().remove("titre3");
				nod.getEnfants().get(i).getAttributs().remove("titre1");
			}
		}
		create.getTextNodeSelect().refreshAffichage(nod);
	}

}

