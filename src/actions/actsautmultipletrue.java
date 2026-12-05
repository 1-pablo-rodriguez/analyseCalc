package actions;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;

import fenetres.create;
import xml.node;



public class actsautmultipletrue extends AbstractAction{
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
		boolean informations = false;
		if(JOptionPane.showConfirmDialog(null,"Voulez-vous placer l'information du node juste après le saut?", "Information", JOptionPane.YES_NO_OPTION,JOptionPane.QUESTION_MESSAGE)==JOptionPane.YES_OPTION) {
			informations=true;
   		}
		for(int i = 0 ; i < nod.getEnfants().size();i++) {
			nod.getEnfants().get(i).getAttributs().put("saut", "true");
			if(informations) {
				String content = nod.getEnfants().get(i).getContenuAvecTousLesContenusDesEnfants();
				if(!content.isEmpty()) if(content.replaceAll(" ", "").length()==0) content=content.replaceAll(" ", "");
				if(content.length()>300) content = content.substring(0, 299);
				
				content = nod.getEnfants().get(i).getNameNode() + " : " + content;
				nod.getEnfants().get(i).getAttributs().put("information", content);
			}
		}
		
		//Pour le node page
		if(informations) {
			String content = nod.getContenuAvecTousLesContenusDesEnfants();
			if(!content.isEmpty()) if(content.replaceAll(" ", "").length()==0) content=content.replaceAll(" ", "");
			if(content.length()>300) content = content.substring(0, 299);
			
			content = nod.getNameNode() + " : " + content;
			nod.getAttributs().put("information", content);
		}
		
		create.getTextNodeSelect().refreshAffichage(nod);
	}

}
