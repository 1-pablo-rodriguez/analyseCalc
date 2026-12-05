package actions;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;

import fenetres.create;
import xml.node;



public class actRechercheContenuPlusProcheVoisintrue extends AbstractAction{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	{
        putValue( Action.NAME, "true" );
        putValue( Action.SHORT_DESCRIPTION, "Recherche par le contenu du plus proche voisin.");
        putValue( Action.SMALL_ICON, new ImageIcon(create.class.getResource("/resources/truemini.png")));
    }
	@Override
	public void actionPerformed(ActionEvent e) {
		node nod = (node) create.getSelectNode().getUserObject();
		nod.getAttributs().put("recherche_contenu_plus_proche_voisin", "true");
		create.getTextNodeSelect().refreshAffichage(nod);
	}

}
