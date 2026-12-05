package fenetres;

import java.util.Map.Entry;

import xml.node;

public class TotalPointDansSujet {

	private node nSujet ; 
	private int nbrTotalpointDansSujet = 0;
	
	public TotalPointDansSujet(node nSujet){
		this.nSujet = nSujet;
		node classeurSujet = this.nSujet.retourneFirstEnfant("classeur");
		classeurSujet.supprimeTousLesNodesEvaluerFalseOuNull();
		calculNbrPointTotalSujet(classeurSujet);
		
	}
	
	
	private void calculNbrPointTotalSujet(node Node) {
		for(node enfant : Node.getEnfants()) {
			if(enfant.isHasEnfant()) {
				calculNbrPointTotalSujet(enfant);
			}
			for(Entry<String, String> attribut  : enfant.getAttributs().entrySet()) {
				// Recupération des points et suppression de texte ‽point.
				if (attribut.getValue() != null && attribut.getValue().contains("‽")) {
				   String Valeur = attribut.getValue().substring(attribut.getValue().indexOf("‽")+1, attribut.getValue().length());
				   nbrTotalpointDansSujet = Integer.valueOf(Valeur) + nbrTotalpointDansSujet;
				}
			}
		}
	}
		
	public int getnbrTotalpointDansSujet() {
		return nbrTotalpointDansSujet;
	}
	
	
}
