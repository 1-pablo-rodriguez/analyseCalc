package menu;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import actions.actAttribut;
import actions.actCoefficient;
import actions.actCopy;
import actions.actDeleteNode;
import actions.actPaste;
import fenetres.create;
import evaluer.PointsPlus;
import list.listeDesNodesAllContent;
import list.listeDesNodesPourEvaluerPage;
import list.listeDesNodesRechercheByContenu;
import list.listeEvalNameNode;
import xml.node;



public class CreatePopupMenu extends JPopupMenu{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * Création de la popupmenu.</br>
	 * @param nod
	 */
	public CreatePopupMenu(node nod ) {
		
		if(nod!=null) {
			if ("classeur".equals(nod.getNameNode()) || PointsPlus.NOM.equals(nod.getNameNode())) {
				JMenuItem manuel = new JMenuItem(PointsPlus.NOM.equals(nod.getNameNode())
						? "Modifier POINTSPLUS…" : "Ajouter POINTSPLUS…");
				manuel.addActionListener(e -> create.editerPointsPlus());
				add(manuel);
				addSeparator();
			}
			boolean groupePoints = node.NOM_GROUPE_POINTS.equals(nod.getNameNode());
			if (groupePoints || "feuille".equals(nod.getNameNode())) {
				JMenuItem groupe = new JMenuItem(groupePoints ? "Modifier le groupe de points…" : "Ajouter un groupe de points…");
				groupe.addActionListener(e -> create.editerGroupePoints());
				add(groupe);
				addSeparator();
			}


			//**************************************************************
			//** La popupMenu qui s'affiche sur le tree pour les niveau 1 **
			//**************************************************************
			add( mnEvaluer.menu());
			if(nod.getLevel()==1 ) {
				addSeparator();
				add(new actCoefficient());
				addSeparator();
				add(MnGroupePourFeedbackNiveau1.menu(nod));
				if(nod.getNameNode().equals("structurepage")) {
					addSeparator();
					add( MnGroupeMethodeEvaluer.menu(nod));
				}
			}
			
			//********************************************
			//** Pour les nodes de niveau supérieur à 1 **
			//********************************************
			if(nod.getLevel()>1 ) {
				
				// Le groupe représentation dans le feedback
				addSeparator();
				add(MnGroupePourFeedback.menu(nod));
				
				// Le groupe méthode de recherche
				if(listeDesNodesRechercheByContenu.isRechercheByContenu(nod)) {
					addSeparator();
					add(mnGroupeRechercheContenu.menu(nod));
				}
	

				// Le groupe méthode évaluer le node
				if(listeEvalNameNode.isNodeEvalNameNode(nod)||listeDesNodesAllContent.isAllContent(nod)||
						listeDesNodesPourEvaluerPage.isPage(nod) ) {
					addSeparator();
					add(MnGroupeMethodeEvaluer.menu(nod));
				}
				
				
				// Le groupe accès aux attributs
				addSeparator();
				add(new actAttribut());

			}
			
			// Le groupe Arbre
			addSeparator();
			add(mnArbre.menu());
			addSeparator();
			add(new actCopy());
			addSeparator();
			add(new actPaste());
			addSeparator();
			add(new actDeleteNode());
			
		}	
	}
	

	
}
