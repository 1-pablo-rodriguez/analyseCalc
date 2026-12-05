package list;

import xml.node;

public class listeRechercheParAnchorPageNumber {

	
	public static boolean isRechercheParAnchorPageNumber(node nod) {
		if(nod.getNameNode().equals("draw:frame")) return true;
		return false;
	}
	
}
