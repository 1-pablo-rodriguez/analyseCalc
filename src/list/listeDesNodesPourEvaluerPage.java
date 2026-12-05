package list;

import xml.node;

public class listeDesNodesPourEvaluerPage {
	
	/**
	 * Retourne TRUE si c'est une page.</br>
	 * @param nod
	 * @return
	 */
	public static Boolean isPage(node nod) {
		if(nod.getNameNode().equals("page")) return true;
		return false;
	}
}