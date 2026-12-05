package actions;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;

import fenetres.create;
import xml.node;

public class actDeleteNode extends AbstractAction{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	{
        putValue( Action.NAME, "Supprime" );
        putValue( Action.SMALL_ICON, new ImageIcon(create.class.getResource("/resources/supprimemini.png")) );
        putValue( Action.SHORT_DESCRIPTION, "Supprime" ); 
    }
	@Override
	public void actionPerformed(ActionEvent e) {

			
 	   if(fenetres.create.getTree().getSelectionPath()!=null) {
 		   int a = JOptionPane.showConfirmDialog(null,"Voulez-vous supprimer le nodeAC " + fenetres.create.getSelectNode().toString() + "?", "Sélectionner un choix", JOptionPane.YES_NO_OPTION);
     	   
     	   if(a == JOptionPane.YES_NO_OPTION) {
    			node nod = (node) fenetres.create.getSelectNode().getUserObject();
    			if(!(nod.getNameNode().equals("setting")||nod.getNameNode().equals("csv")||nod.getNameNode().equals("import_moodle")||nod.getNameNode().equals("zip")
    					||nod.getNameNode().equals("plagiarism")||nod.getNameNode().equals("text:similarity")||nod.getNameNode().equals("color") ||nod.getNameNode().equals("translation") )) {
    				
    				nod.getParent().removeEnfant(nod);
        			fenetres.create.constructionTree();
        			
    			}else {
    			 JOptionPane.showMessageDialog(null,"Vous ne devez pas supprimer ce nodeAC !", "Oh non!!!", JOptionPane.INFORMATION_MESSAGE);
        	  
    			}
    			
     	   }
  	   }
		
	}

}
