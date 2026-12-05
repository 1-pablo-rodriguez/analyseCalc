package list;

public class listeAttributWriterPasEvaluableAvecCodeEvaluateur {

	public listeAttributWriterPasEvaluableAvecCodeEvaluateur(){
		
	}
	
	/**
	 * Liste des attributs Writer qui ne peuvent pas être évaluer par un code évaluateurs
	 * @param nameAttribut
	 * @return
	 */
	public static boolean isEvaluable(String nameAttribut) {
		if(nameAttribut.equals("style:page-layout-name")) return true;
		if(nameAttribut.equals("style:family")) return true;
		if(nameAttribut.equals("text:name")) return true;
		if(nameAttribut.equals("text:style-name")) return true;
		return false;
	}
	
}
