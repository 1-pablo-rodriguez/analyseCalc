package actions;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;

import fenetres.CustomInputDialogSimplePoint;
import fenetres.create;
import xml.node;


public class actEvalTextUserDefinedOui extends AbstractAction{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	{
        putValue( Action.NAME, "Oui, combien de point?" );
        putValue( Action.SHORT_DESCRIPTION, "Evaluer la valeur de la propriété personnalisé");
        putValue( Action.SMALL_ICON, new ImageIcon(create.class.getResource("/resources/evaltextuserdefinedmini.png")));
    }
	
	@Override
	public void actionPerformed(ActionEvent e) {
		node nod = (node) create.getSelectNode().getUserObject();
		CustomInputDialogSimplePoint.showCustominputDialog(nod,"evalTextUserDefined",
				"<html><p>Si ce node contient le texte de la propriété définie par l'utilisateur, <br>"
						+ "alors l'étudiant obtiendra les points ci-dessous.</p><br>"
						+ "<p>Cliquez sur le bouton supprimer pour retirer la méthode<br>"
						+ "d'évaluation evalTextUserDefined</p></html>",
				 new ImageIcon(create.class.getResource("/resources/evaltextuserdefined.png")));
		create.getTextNodeSelect().refreshAffichage(nod);
		}
	}
