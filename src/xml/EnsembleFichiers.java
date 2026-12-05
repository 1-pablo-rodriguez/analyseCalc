package xml;

import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import calc.commandes;

public class EnsembleFichiers {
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
		
		String historiques="";
		 // Regex pour capturer tout le contenu entre <table:tracked-changes> et </table:tracked-changes>
        String regex = "<table:tracked-changes>(.*?)</table:tracked-changes>";
        // Compilation du pattern avec le flag DOTALL pour inclure les sauts de ligne
        Pattern pattern = Pattern.compile(regex, Pattern.DOTALL);
        Matcher matcher = pattern.matcher(contentT);
    
        if (matcher.find()) {
            // Capture du texte compris entre les balises
            String capturedText = matcher.group(1);
            historiques = historiques + capturedText;
            System.out.println("Texte capturé : " + capturedText);
        }
        historiques = "<table:tracked-changes>"+historiques+"</table:tracked-changes>";
        
        contentT = contentT.replaceAll(Pattern.quote(historiques), "");
        
		ListeContentTableur.add(contentT);
		ListeHistoriqueTableur.add(historiques);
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
