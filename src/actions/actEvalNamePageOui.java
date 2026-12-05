package actions;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JOptionPane;

import fenetres.baliseStyle;
import xml.node;

public class actEvalNamePageOui extends AbstractAction{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	{
        putValue( Action.NAME, "Oui, combien de point?" );
        putValue( Action.SHORT_DESCRIPTION, "Evaluer le nom de la page" ); 
    }
	@Override
	public void actionPerformed(ActionEvent e) {
		node nod = (node) fenetres.create.getSelectNode().getUserObject();
		int point = 0;
		if(nod.getAttributs().get("evalNamePage")!=null) {
			point =  Integer.valueOf(nod.getAttributs().get("evalNamePage"));
		}
		
		String a = JOptionPane.showInputDialog(null,"Quel est le nombre de point?",point);
 	   
		if(!a.isEmpty()) {
			try {
				point = Integer.valueOf(a);
				if(point<=0) {
					nod.getAttributs().put("evalNamePage", String.valueOf(0));
					fenetres.create.getTextNodeSelect().setText(baliseStyle.balise());
					fenetres.create.getTextNodeSelect().setText("<h2>Erreur la valeur doit être un nombre entier POSITIF supérieur à zéro.<br>Cependant,la valeur a été modifiée.<br>evalNamePage=0.</h2>");
				}else {
					nod.getAttributs().put("evalNamePage", String.valueOf(point));	
				}
			} catch (Exception e2) {
				fenetres.create.getTextNodeSelect().setText(baliseStyle.balise());
				fenetres.create.getTextNodeSelect().setText("<h2>Erreur la valeur doit être un nombre entier.<br>L'attribut n'a pas été modifiée.</h2>");
			}
		}
		fenetres.create.getTextNodeSelect().refreshAffichage(nod);
	}

}
