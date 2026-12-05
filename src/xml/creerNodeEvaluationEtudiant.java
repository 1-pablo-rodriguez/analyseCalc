package xml;

import java.text.ParseException;
import java.util.Date;
import java.util.function.Function;

import calc.commandes;
import calcul.formatDateWriter;

/**
 * Cette class contient tous les résultats d'un seul étudiant.<br>
 * Les resultats sont stockés dans le node ana (node analyse).
 * @author pabr6
 *
 */
public class creerNodeEvaluationEtudiant extends node{

	public static final String ATTRIBUT_BORDURES_REPETEES = "borduresIdentiquesRepetees";
	public static final String ATTRIBUT_META_XML_ABSENT = "metaXmlAbsent";
	public static final String ATTRIBUT_DATE_CREATION_NULLE = "dateCreationNulle";
	public static final String ATTRIBUT_CREATEUR_OPENPYXL = "createurOpenpyxl";
	public static final String ATTRIBUT_DUREE_EDITION_COURTE = "dureeEditionCourte";
	public static final String ATTRIBUT_FICHIER_IDENTIQUE = "fichierIdentique";

	
	public creerNodeEvaluationEtudiant() {
		
	}
	
	
	public creerNodeEvaluationEtudiant(String nomEtudiant, Integer indexFichier) {
		this.nameNode="analyse";
		this.attributs.put("nomEtudiant", nomEtudiant);
		this.attributs.put("indexFichier", String.valueOf(indexFichier));
		try {
			this.attributs.put("dateEvaluation", String.valueOf(formatDateWriter.DateLibreOffice(new Date())));
		} catch (ParseException e) {
			e.printStackTrace();
		}
		this.attributs.put("nbrPointTotal", "0");
		this.attributs.put("pointGagner", "0");
		this.attributs.put("bareme",String.valueOf(commandes.analyse_bareme));
		this.attributs.put("baremeABC",String.valueOf(commandes.analyse_baremeABC));
	}
	
	
	/**
	 * Calcul le total des points de l'étudiants.<br>
	 * Ajoute les attributs nbrPointTotal et pointGagner.<br>
	 */
	public void calculResultatDuNode() {
		int total= 0;
		int point = 0 ;
		node root = this.retourneRoot();
		for (node enfant : root.retourneAllEnfants("resultat")) {
			total = total + Integer.valueOf(enfant.getAttributs().get("total"));
			point = point + Integer.valueOf(enfant.getAttributs().get("point"));
		}
		root.getAttributs().put("nbrPointTotal", String.valueOf(total));
		root.getAttributs().put("pointGagner", String.valueOf(point));
		boolean noteNulle = noteForceeAZero(root.getAttributs()::get);
		double bareme = Double.parseDouble(root.getAttributs().getOrDefault("bareme", String.valueOf(commandes.analyse_bareme)));
		double note = calculNoteFinale(bareme, point, total, noteNulle);
		root.addAttribut("noteFinale", String.valueOf(note));
		notationEtudiant(root, total, point, note);
	}

	public static double calculNoteFinale(double bareme, double pointsGagnes, double total, boolean noteNulle) {
		return noteNulle || total == 0 ? 0.0 : bareme * (pointsGagnes / total);
	}

	public static boolean noteForceeAZero(Function<String, String> lireAttribut) {
		return Boolean.parseBoolean(lireAttribut.apply(ATTRIBUT_META_XML_ABSENT))
				|| Boolean.parseBoolean(lireAttribut.apply(ATTRIBUT_DATE_CREATION_NULLE))
				|| Boolean.parseBoolean(lireAttribut.apply(ATTRIBUT_BORDURES_REPETEES))
				|| Boolean.parseBoolean(lireAttribut.apply(ATTRIBUT_CREATEUR_OPENPYXL))
				|| Boolean.parseBoolean(lireAttribut.apply(ATTRIBUT_DUREE_EDITION_COURTE))
				|| Boolean.parseBoolean(lireAttribut.apply(ATTRIBUT_FICHIER_IDENTIQUE));
	}

	private void notationEtudiant(node root, int total, int point, double noteFinale) {
		node csv = root.retourneFirstEnfant("csv");
		if (csv == null) csv = new node("csv", root);
		double note = commandes.analyse_baremeABC ? 0.0 : noteFinale;
		double pourcentageReussite = commandes.analyse_baremeABC || total == 0 ? 0.0 : (double) point / total;
		csv.removeAllContenu();
		csv.addContenu(root.getAttributs().get("nomEtudiant") + ";" +String.valueOf(note) + ";" + String.valueOf(pourcentageReussite));
	}

	

	
}
