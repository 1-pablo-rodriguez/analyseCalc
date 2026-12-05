package baseEvaluation;

import calc.*;

public class validatorBaseEvaluation {

	public static Boolean isVide() {
		if(commandes.evaluationsBase==null) return true;
		if(commandes.evaluationsBase.isVide()) return true;
		if(commandes.evaluationsBase.getEnfants().size()==0) return true;
		if(!commandes.evaluationsBase.getEnfants().get(0).getNameNode().equals("evaluation")) return true;
		return false;
	}
	
}
