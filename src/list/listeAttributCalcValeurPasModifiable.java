package list;

public class listeAttributCalcValeurPasModifiable {

	public listeAttributCalcValeurPasModifiable() {
		
	}
	
	
	public static boolean isModifiable(String nameAttribut) {
		if(nameAttribut.equals("style:name")) return true;
		if(nameAttribut.equals("style:display-name")) return true;
		if(nameAttribut.equals("style:next-style-name")) return true;
		if(nameAttribut.equals("style:parent-style-name")) return true;
		if(nameAttribut.equals("style:family")) return true;
		if(nameAttribut.equals("style:page-layout-name")) return true;
		if(nameAttribut.equals("draw:style-name")) return true;
		if(nameAttribut.equals("text:style-name")) return true;
		if(nameAttribut.equals("text:name")) return true;
		if(nameAttribut.equals("RefLigne")) return true;
		if(nameAttribut.equals("styleLigne")) return true;
		if(nameAttribut.equals("RefLigDansClasseur")) return true;
		if(nameAttribut.equals("RefColonne")) return true;
		if(nameAttribut.equals("RefColDansClasseur")) return true;
		if(nameAttribut.equals("Style")) return true;
		if(nameAttribut.equals("StyleDefautCell")) return true;
		
		
		
		return false;
	}
	
}
