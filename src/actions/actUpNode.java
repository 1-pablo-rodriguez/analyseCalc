package actions;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.tree.DefaultMutableTreeNode;

import fenetres.create;
import xml.node;


public class actUpNode extends AbstractAction{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	{
        putValue( Action.NAME, "Monter le nodeAC" );
        putValue( Action.SMALL_ICON, new ImageIcon(create.class.getResource("/resources/upnodemini.png")) );
        putValue( Action.SHORT_DESCRIPTION, "Monter le nodeAC" ); 
    }
	@Override
	public void actionPerformed(ActionEvent e) {
 	   if(fenetres.create.getTree().getSelectionPath()!=null) {
		   DefaultMutableTreeNode selectNode = (DefaultMutableTreeNode) fenetres.create.getTree().getSelectionPath().getLastPathComponent();
		   
		   int a = JOptionPane.showConfirmDialog(null,"Voulez-vous monter le node " + selectNode.toString() + "?", "Sélectionner un choix", JOptionPane.YES_NO_OPTION);
    	   
    	   if(a == JOptionPane.YES_NO_OPTION) {
   			 node nod = (node) selectNode.getUserObject();
   			if(!nod.getAllNameParents().contains("setting")) {
   				nod.moveUp();
       			fenetres.create.constructionTree();
   			}else {
   			 JOptionPane.showMessageDialog(null,"Vous ne devez pas déplacer ce node !", "Oh non!!!", JOptionPane.INFORMATION_MESSAGE);
   			}
    	   }
 	   }	
	}

}
