package list;

import xml.node;

public class listeEvalNameNode {

	/**
	 * Les nodes ci-dessous peuvent avoir l'attribut evalNameNode.
	 * @param nod
	 * @return
	 */
	public static boolean isNodeEvalNameNode(node nod) {
		
		if(nod.getNameNode().contains("meta:")) return true;
		if(nod.getNameNode().contains("dc:")) return true;
		if(nod.getNameNode().contains("text:")) return true;
		if(nod.getNameNode().contains("draw:")) return true;
		if(nod.getNameNode().contains("style:tab-stop")) return true;
		
		return false;
	}
	
}
