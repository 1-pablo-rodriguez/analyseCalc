package actions;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;

import xml.node;

public class actEvalNamePageNon extends AbstractAction{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	{
        putValue( Action.NAME, "Supprime évaluer le nom de la page" );
        putValue( Action.SHORT_DESCRIPTION, "Supprime l'évaluation du nom de la page." ); 
    }
	@Override
	public void actionPerformed(ActionEvent e) {
		node nod = (node) fenetres.create.getSelectNode().getUserObject();
		nod.supprimeAttribut("evalNamePage");
		fenetres.create.getTextNodeSelect().refreshAffichage(nod);
	}

}
