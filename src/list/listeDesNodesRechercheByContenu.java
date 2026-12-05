package list;

import xml.node;

public class listeDesNodesRechercheByContenu {

	/**
	 * Retourne TRUE si on peut utiliser la recherche par contenu textuel.</br>
	 * La rechercher par contenu se réalise par les méthodes suivantes:</br>
	 *   1-Recherche par le contenu exact (ignore la case, et les espace au début et fin).</br>
	 *   2-Recherche par le contenu du plus proche voisin.</br>
	 *   3-Recherche par l'index;</br>
	 * @param nod
	 * @return
	 */
	public static Boolean isRechercheByContenu(node nod) {
		if(nod.getNameNode().contains("text:p")) return true;
		if(nod.getNameNode().contains("text:line-break")) return true;
		if(nod.getNameNode().contains("text:h")) return true;
		if(nod.getNameNode().contains("text:span")) return true;
		if(nod.getNameNode().equals("draw:text-box")) return true;
		if(nod.getNameNode().equals("text:soft-page-break")) return true;
		if(nod.getNameNode().contains("text:list")) return true;
		if(nod.getNameNode().contains("text:section")) return true;
		if(nod.getNameNode().equals("table:table-cell")) return true;
		if(nod.getNameNode().equals("table:table-row")) return true;
		if(nod.getNameNode().equals("draw:frame")) return true;
		return false;
	}
	
	
}