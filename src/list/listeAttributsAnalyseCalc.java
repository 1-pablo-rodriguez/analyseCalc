package list;

public class listeAttributsAnalyseCalc {
	public static final String SUIVI_ERREUR = "suivi_erreur";
	
	public listeAttributsAnalyseCalc() {
		
	}
	
	/**
	 * 
	 * retourne true si c'est un attribut utilisé par analyseWriter.<br>
	 * @param attribut
	 * @return
	 */
	public static boolean isAttributAnalyseCalc(String attribut) {
		
		if(attribut.equals("evaluer")) return true;
		if(attribut.equals(SUIVI_ERREUR)) return true;
		if(attribut.equals("menu")) return true;
		if(attribut.equals("addmenu")) return true;
		if(attribut.equals("saut")) return true;
		if(attribut.equals("titre")) return true;
		if(attribut.equals("titre1")) return true;
		if(attribut.equals("titre2")) return true;
		if(attribut.equals("titre3")) return true;
		if(attribut.equals("poids")) return true;
		if(attribut.equals("analyseStyle")) return true;
		if(attribut.equals("allContent")) return true;
		if(attribut.equals("index")) return true;
		if(attribut.equals("recherche_index")) return true;
		if(attribut.equals("recherche_contenu_exact")) return true;
		if(attribut.equals("evalNameNode")) return true;
		if(attribut.equals("styletitre")) return true; //ancienne version, il faudra les supprimer au fur plus ajouter depuis la version v4.1.2
		if(attribut.equals("evalNameCreator")) return true;
		if(attribut.equals("evalNameInitialCreator")) return true;
		if(attribut.equals("recherche_anchor-page-number")) return true;
		if(attribut.equals("recherche_contenu_plus_proche_voisin")) return true;
		if(attribut.equals("communication")) return true;
		if(attribut.equals("link")) return true;
		if(attribut.equals("linktitle")) return true;
		
		
		
		//Les attribut placer dans le node fichier du fichier d'analyse
		if(attribut.equals("analysis_filename")) return true;
		if(attribut.equals("auteur")) return true;
		if(attribut.equals("baremeABC")) return true;
		if(attribut.equals("controleDateCreation")) return true;
		if(attribut.equals("controle_Initial_Creator")) return true;
		if(attribut.equals("creationDate")) return true;
		if(attribut.equals("date")) return true;
		if(attribut.equals("dateModification")) return true;
		if(attribut.equals("dureeEdition")) return true;
		if(attribut.equals("filename")) return true;
		if(attribut.equals("hash")) return true;
		if(attribut.equals("historiquePresent")) return true;
		if(attribut.equals("link_help")) return true;
		if(attribut.equals("link_sujet")) return true;
		if(attribut.equals("metaSujet")) return true;
		if(attribut.equals("notefrom")) return true;
		if(attribut.equals("presenceMetaSujet")) return true;
		if(attribut.equals("producteur")) return true;
		if(attribut.equals("progression")) return true;
		if(attribut.equals("version")) return true;
		
		
		return false;
	}

}
