package actions;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;

import fenetres.create;
import list.listeDesNodesInfos;
import xml.node;



public class actInsereInformationMultipleTrue extends AbstractAction{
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
			if(listeDesNodesInfos.isInfo(nod.getEnfants().get(i))) {
				String content = nod.getEnfants().get(i).getContenuAvecTousLesContenusDesEnfants();
				if(!content.isEmpty()) if(content.replaceAll(" ", "").length()==0) content=content.replaceAll(" ", "");
				if(content.length()>300) content = content.substring(0, 299);
				content = nod.getEnfants().get(i).getNameNode() + " : " + content;
				nod.getEnfants().get(i).getAttributs().put("information", content);
			}
		}

		create.getTextNodeSelect().refreshAffichage(nod);
	}

}
