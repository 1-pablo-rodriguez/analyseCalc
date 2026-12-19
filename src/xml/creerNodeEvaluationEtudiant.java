package xml;

import java.text.ParseException;
import java.util.Date;
import java.util.function.Function;

import calc.commandes;
import calcul.calculNotesProgression;
import calcul.formatDateWriter;
import evaluer.PointsPlus;

/**
 * Cette class contient tous les résultats d'un seul étudiant.<br>
 * Les resultats sont stockés dans le node ana (node analyse).
 * @author pabr6
 *
 */
public class creerNodeEvaluationEtudiant extends node{

	public static final String ATTRIBUT_TITRE_EVALUATION = "titreEvaluation";
	public static final String ATTRIBUT_NOM_CLASSEUR_REMIS = "nomClasseurRemis";
	public static final String ATTRIBUT_EMPREINTE_ERREURS = "empreinteErreurs";
	public static final String ATTRIBUT_BORDURES_REPETEES = "borduresIdentiquesRepetees";
	public static final String ATTRIBUT_META_XML_ABSENT = "metaXmlAbsent";
	public static final String ATTRIBUT_DATE_CREATION_NULLE = "dateCreationNulle";
	public static final String ATTRIBUT_CREATEUR_OPENPYXL = "createurOpenpyxl";
	public static final String ATTRIBUT_GAIN_PAR_SECONDE_ELEVE = "gainParSecondeEleve";
	public static final String ATTRIBUT_FICHIER_IDENTIQUE = "fichierIdentique";
	public static final String ATTRIBUT_NOTE_DIVISEE_ERREURS_IDENTIQUES = "noteDiviseeErreursIdentiques";
	public static final String ATTRIBUT_CORRESPONDANCES_HISTORIQUE = "correspondancesHistorique";
	public static final String ATTRIBUT_DATE_MODIFICATION_ANTERIEURE = "dateModificationAnterieure";
	public static final String ATTRIBUT_GENERATEUR = "generateur";
	public static final String ATTRIBUT_DUREE_EDITION = "dureeEdition";
	public static final String ATTRIBUT_NOMBRE_REVISIONS = "nombreRevisions";
	public static final String ATTRIBUT_DATE_CREATION = "dateCreation";
	public static final String ATTRIBUT_PROGRESSION = "progression";
	public static final String ATTRIBUT_PROGRESSION_AJUSTEE = "progressionAjustee";

	
	public creerNodeEvaluationEtudiant() {
		
	}
	
	
	public creerNodeEvaluationEtudiant(String nomEtudiant, Integer indexFichier) {
		this.nameNode="analyse";
		this.attributs.put("nomEtudiant", nomEtudiant);
		this.attributs.put("indexFichier", String.valueOf(indexFichier));
		String titreEvaluation = commandes.analyse_titre;
		if (titreEvaluation != null && !titreEvaluation.isBlank()) {
			this.attributs.put(ATTRIBUT_TITRE_EVALUATION, titreEvaluation);
		}
		try {
			this.attributs.put("dateEvaluation", String.valueOf(formatDateWriter.DateLibreOffice(new Date())));
		} catch (ParseException e) {
			e.printStackTrace();
		}
		this.attributs.put("nbrPointTotal", "0");
		this.attributs.put("pointGagner", "0");
		this.attributs.put("bareme",String.valueOf(commandes.analyse_bareme));
		this.attributs.put(ATTRIBUT_PROGRESSION, String.valueOf(commandes.analyse_progression));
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
		double bareme = Double.parseDouble(root.getAttributs().getOrDefault("bareme", String.valueOf(commandes.analyse_bareme)));
		double progression = calculNotesProgression.lireCoefficient(root.getAttributs().get(ATTRIBUT_PROGRESSION));
		double note = calculNoteFinale(root.getAttributs()::get, bareme, point, total, progression);
		root.addAttribut("noteFinale", String.valueOf(note));
		notationEtudiant(root, total, point, note);
	}

	public static double calculNoteFinale(double bareme, double pointsGagnes, double total, double progression, boolean noteNulle) {
		return noteNulle || total == 0 ? 0.0 : calculNotesProgression.calculerNote(pointsGagnes / total, progression, bareme);
	}

	public static double calculNoteFinale(Function<String, String> lireAttribut, double bareme, double pointsGagnes,
			double total, double progressionInitiale) {
		return calculNoteAutomatique(lireAttribut, bareme, pointsGagnes, total, progressionInitiale)
				+ lirePointsPlus(lireAttribut, PointsPlus.NOTE);
	}

	public static double calculNoteAutomatique(Function<String, String> lireAttribut, double bareme, double pointsGagnes,
			double total, double progressionInitiale) {
		boolean noteNulle = noteForceeAZero(lireAttribut, bareme, pointsGagnes, total, progressionInitiale);
		double progression = progressionAppliquee(lireAttribut.apply(ATTRIBUT_PROGRESSION_AJUSTEE), progressionInitiale);
		double note = calculNoteFinale(bareme, pointsGagnes, total, progression, noteNulle);
		return Boolean.parseBoolean(lireAttribut.apply(ATTRIBUT_NOTE_DIVISEE_ERREURS_IDENTIQUES)) ? note / 2 : note;
	}

	public static double baremeFinal(Function<String, String> lireAttribut, double baremeAutomatique) {
		return baremeAutomatique + lirePointsPlus(lireAttribut, PointsPlus.BAREME);
	}

	private static double lirePointsPlus(Function<String, String> lireAttribut, String attribut) {
		String valeur = lireAttribut.apply(attribut);
		return valeur == null || valeur.isBlank() ? 0 : Double.parseDouble(valeur);
	}

	public static double progressionAppliquee(String progressionAjustee, double progressionInitiale) {
		return progressionAjustee == null || progressionAjustee.isBlank()
				? progressionInitiale : calculNotesProgression.lireCoefficient(progressionAjustee);
	}

	public boolean aUneNoteRameneeAZero() {
		String noteFinale = attributs.get("noteFinale");
		return noteFinale != null && Double.parseDouble(noteFinale) == 0 && noteAvantPenalites() > 0;
	}

	public double noteAvantPenalites() {
		double bareme = Double.parseDouble(attributs.get("bareme"));
		double points = Double.parseDouble(attributs.get("pointGagner"));
		double total = Double.parseDouble(attributs.get("nbrPointTotal"));
		double progression = progressionAppliquee(attributs.get(ATTRIBUT_PROGRESSION_AJUSTEE),
				calculNotesProgression.lireCoefficient(attributs.get(ATTRIBUT_PROGRESSION)));
		return calculNoteFinale(bareme, points, total, progression, false);
	}

	public static boolean noteForceeAZero(Function<String, String> lireAttribut, double bareme, double pointsGagnes, double total,
			double progression) {
		String correspondances = lireAttribut.apply(ATTRIBUT_CORRESPONDANCES_HISTORIQUE);
		String dateModificationAnterieure = lireAttribut.apply(ATTRIBUT_DATE_MODIFICATION_ANTERIEURE);
		return (correspondances != null && !correspondances.isBlank())
				|| (dateModificationAnterieure != null && !dateModificationAnterieure.isBlank())
				|| signaleGenerationIA(lireAttribut)
				|| gainParSecondePenalise(lireAttribut, bareme, pointsGagnes, total, progression)
				|| Boolean.parseBoolean(lireAttribut.apply(ATTRIBUT_FICHIER_IDENTIQUE));
	}

	public static boolean gainParSecondePenalise(Function<String, String> lireAttribut, double bareme,
			double pointsGagnes, double total, double progression) {
		return Boolean.parseBoolean(lireAttribut.apply(ATTRIBUT_GAIN_PAR_SECONDE_ELEVE))
				&& calculNoteFinale(bareme, pointsGagnes, total, progression, false) >= bareme / 2;
	}

	public boolean gainParSecondePenalise() {
		return gainParSecondePenalise(attributs::get, Double.parseDouble(attributs.get("bareme")),
				Double.parseDouble(attributs.get("pointGagner")), Double.parseDouble(attributs.get("nbrPointTotal")),
				calculNotesProgression.lireCoefficient(attributs.get(ATTRIBUT_PROGRESSION)));
	}

	public static boolean signaleGenerationIA(Function<String, String> lireAttribut) {
		return Boolean.parseBoolean(lireAttribut.apply(ATTRIBUT_META_XML_ABSENT))
				|| Boolean.parseBoolean(lireAttribut.apply(ATTRIBUT_DATE_CREATION_NULLE))
				|| Boolean.parseBoolean(lireAttribut.apply(ATTRIBUT_BORDURES_REPETEES))
				|| Boolean.parseBoolean(lireAttribut.apply(ATTRIBUT_CREATEUR_OPENPYXL));
	}

	private void notationEtudiant(node root, int total, int point, double noteFinale) {
		node csv = root.retourneFirstEnfant("csv");
		if (csv == null) csv = new node("csv", root);
		double note = commandes.analyse_baremeABC && !root.getAttributs().containsKey(PointsPlus.BAREME) ? 0.0 : noteFinale;
		double pourcentageReussite = commandes.analyse_baremeABC || total == 0 ? 0.0 : (double) point / total;
		csv.removeAllContenu();
		csv.addContenu(node.echappeTexteXML(root.getAttributs().get("nomEtudiant") + ";" + note + ";" + pourcentageReussite));
	}

	

	
}
