package xml;

import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import calc.commandes;

public class EnsembleFichiers {
	private static final Pattern SUIVI_MODIFICATIONS = Pattern.compile(
			"<table:tracked-changes(?=[\\s/>])[^>]*?(?:/\\s*>|>.*?</table:tracked-changes\\s*>)", Pattern.DOTALL);
	private static ArrayList<String> ListeContentTableur = new ArrayList<String>();
	private static ArrayList<String> ListeNomDossier = new ArrayList<String>();
	private static ArrayList<String> ListeNomFichierFeedBack = new ArrayList<String>();
	private static ArrayList<String> ListeFichierods = new ArrayList<String>();
	private static ArrayList<String> ListeObjetGraphicTableur = new ArrayList<String>();
	private static ArrayList<String> ListeHistoriqueTableur = new ArrayList<String>();
	private static final ArrayList<Boolean> presenceMetaXml = new ArrayList<>();


	public static int size=0;
	
	public EnsembleFichiers() {
		
	}
	
	/**
	 * 
	 */
	public void Initialise() {
		ListeNomDossier.clear();
		ListeNomFichierFeedBack.clear();
		ListeFichierods.clear();
		ListeObjetGraphicTableur.clear();
		ListeContentTableur.clear();
		ListeFichierods.clear();
		ListeHistoriqueTableur.clear();
		presenceMetaXml.clear();
		commandes.tousLesResultats = new node("Tous");
	}
	
	/**
	 * 
	 * @param NomDossier
	 * @param ContentWriter
	 * @param contentT
	 * @param contentB
	 * @param fichierodt
	 * @param fichierods
	 * @param fichierodb
	 * @param fichierObjectgraphicTableur
	 * @param fichierFeedBack
	 * @param metaXmlPresent indique si l'archive contient meta.xml
	 */
	public void AjouteEnsembleAnalyse(String NomDossier, String contentT,String fichierods, 
		String fichierObjectgraphicTableur, String fichierFeedBack, boolean metaXmlPresent) {
		
		Matcher suivi = SUIVI_MODIFICATIONS.matcher(contentT);
		StringBuilder historiques = new StringBuilder();
		while (suivi.find()) {
			historiques.append(suivi.group());
		}

		ListeContentTableur.add(suivi.reset().replaceAll(""));
		ListeHistoriqueTableur.add(historiques.toString());
		ListeNomDossier.add(NomDossier);
		ListeObjetGraphicTableur.add(fichierObjectgraphicTableur);
		ListeFichierods.add(fichierods);
		ListeNomFichierFeedBack.add(fichierFeedBack);
		presenceMetaXml.add(metaXmlPresent);
		size++;
	}


	public static ArrayList<String> getListeNomDossier() {
		return ListeNomDossier;
	}

	public static ArrayList<String> getListeFichierods() {
		return ListeFichierods;
	}


	public static int getSize() {
		return EnsembleFichiers.size;
	}


	public void setListeNomDossier(ArrayList<String> listeNomDossier) {
		ListeNomDossier = listeNomDossier;
	}

	public void setListeFichierods(ArrayList<String> listeFichierods) {
		ListeFichierods = listeFichierods;
	}


	public void setSize(int size) {
		EnsembleFichiers.size = size;
	}

	public static ArrayList<String> getListeObjetGraphicTableur() {
		return ListeObjetGraphicTableur;
	}

	public void setListeObjetGraphicTableur(ArrayList<String> listeObjetGraphicTableur) {
		ListeObjetGraphicTableur = listeObjetGraphicTableur;
	}

	public static ArrayList<String> getListeNomFichierFeedBack() {
		return ListeNomFichierFeedBack;
	}

	public void setListeNomFichierFeedBack(ArrayList<String> listeNomFichierFeedBack) {
		ListeNomFichierFeedBack = listeNomFichierFeedBack;
	}

	public static ArrayList<String> getListeContentTableur() {
		return ListeContentTableur;
	}

	public static ArrayList<String> getListeHistoriqueTableur() {
		return ListeHistoriqueTableur;
	}

	public static boolean contientMetaXml(int index) {
		return presenceMetaXml.get(index);
	}

}
