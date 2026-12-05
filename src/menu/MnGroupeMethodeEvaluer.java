package menu;

import javax.swing.ImageIcon;
import javax.swing.JMenu;

import actions.actAllContent;
import actions.actEvalFormatageDirect;
import actions.actEvalInitialCreator;
import actions.actEvalNameNodeOui;
import actions.actevalNameCreator;
import fenetres.create;
import list.listeDesNodesAllContent;
import list.listeDesNodesFormatageDirect;
import list.listeEvalNameNode;
import xml.node;


public class MnGroupeMethodeEvaluer {
	public static JMenu menu(node nod) {
		JMenu mnGroupeMethodeEvaluer = new JMenu("Evaluer le node");
		
		//Image pour evaluer le node
		mnGroupeMethodeEvaluer.setIcon( new ImageIcon(create.class.getResource("/resources/evaluatemini.png")));
		

		
		// Pour la méthode AllContent
		if(listeDesNodesAllContent.isAllContent(nod) ) {
//			mnGroupeMethodeEvaluer.addSeparator();
			mnGroupeMethodeEvaluer.add(new actAllContent());
		}
		
		// Pour la méthode evalFormatageDirect
		if(listeDesNodesFormatageDirect.isFormatageDirect(nod)) {
			mnGroupeMethodeEvaluer.addSeparator();
			mnGroupeMethodeEvaluer.add(new actEvalFormatageDirect());
			
		}

		// Pour la méthode evalNameNode
		if(listeEvalNameNode.isNodeEvalNameNode(nod)) {
			mnGroupeMethodeEvaluer.addSeparator();
			mnGroupeMethodeEvaluer.add(new actEvalNameNodeOui());
		}
		

		
		if(nod.getNameNode().equals("meta:initial-creator")) {
			mnGroupeMethodeEvaluer.addSeparator();
			mnGroupeMethodeEvaluer.add(new actEvalInitialCreator());
		}
		if(nod.getNameNode().equals("dc:creator")) {
			mnGroupeMethodeEvaluer.addSeparator();
			mnGroupeMethodeEvaluer.add(new actevalNameCreator());
		}


		if(nod.getNameNode().equals("text:user-defined") ) { //nod.getNomElt().equals("meta:user-defined")
			mnGroupeMethodeEvaluer.addSeparator();
			mnGroupeMethodeEvaluer.add(mnEvalTextUserDefined.menu());
		}
		

		
		return mnGroupeMethodeEvaluer;

	}
}
