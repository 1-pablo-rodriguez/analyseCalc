package fenetres;

import java.util.Map.Entry;

import outils.outils;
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
				nbrTotalpointDansSujet += outils.lireBareme(attribut.getValue());
			}
		}
	}
		
	public int getnbrTotalpointDansSujet() {
		return nbrTotalpointDansSujet;
	}
	
	
}
