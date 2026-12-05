package menu;

import javax.swing.JMenu;

import actions.actCollapseAll;
import actions.actCollapseNode;
import actions.actDownNode;
import actions.actExpandAll;
import actions.actExpandNode;
import actions.actUpNode;


public class mnArbre {
	public static JMenu menu() {
		JMenu mnManageTree = new JMenu("Arbre");
		mnManageTree.add(new actUpNode());
		mnManageTree.add(new actDownNode());
		mnManageTree.addSeparator();
		mnManageTree.add(new actExpandAll());
		mnManageTree.add(new actExpandNode());
		mnManageTree.addSeparator();
		mnManageTree.add(new actCollapseAll());
		mnManageTree.add(new actCollapseNode());
		return mnManageTree;
	}
}