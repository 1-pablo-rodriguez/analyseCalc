package calc;

import calcul.calculNotesProgression;
import calcul.formatDateWriter;
import xml.node;

public class chargementParametresFichierAnalyse {

	private static int lireDuree(node sujet, String attribut, int defaut) {
		if (sujet != null) {
			String valeur = sujet.getAttributs().get(attribut);
			if (valeur != null) {
				try {
					int duree = Integer.parseInt(valeur.strip());
					if (duree >= 0) return duree;
				} catch (NumberFormatException e) {
					// Une ancienne valeur invalide est remplacée par le seuil par défaut en mémoire.
				}
			}
		}
		return defaut;
	}

	/**
	 * Chargement des paramètres du fichier d'analyse.</br>
	 */
	public  chargementParametresFichierAnalyse() {
		node sujet = commandes.sujet;
		commandes.dureeEditionMinimale = lireDuree(sujet, commandes.ATTRIBUT_DUREE_EDITION_MINIMALE,
				commandes.DUREE_EDITION_MINIMALE_PAR_DEFAUT);
		commandes.prioriteDureeMinimaleEdition = sujet != null
				&& Boolean.parseBoolean(sujet.getAttributs().get(commandes.ATTRIBUT_PRIORITE_DUREE_MINIMALE_EDITION));
		commandes.dureeEvaluationMinutes = lireDuree(sujet, commandes.ATTRIBUT_DUREE_EVALUATION_MINUTES, 0);
		commandes.controleDureeEvaluation =
				sujet != null && Boolean.parseBoolean(sujet.getAttributs().get(commandes.ATTRIBUT_CONTROLE_DUREE_EVALUATION));
		commandes.analyse_controleDateModificationMini =
				sujet != null && Boolean.parseBoolean(sujet.getAttributs().get("controleDateModificationMini"));
		commandes.analyse_modificationDateMini = sujet == null ? null
				: formatDateWriter.lireDateHeureODF(sujet.getAttributs().get("modificationDateMini"));
		node evaluation = commandes.evaluationChargeEnMemoire;
		if (evaluation == null) evaluation = new node();
		
		try {
			
			//** Chargement du titre de l'exercice
			if(commandes.sujet.getAttributs().get("titre")!=null) {
				commandes.analyse_titre=commandes.sujet.getAttributs().get("titre");
			}else {
				commandes.analyse_titre = "";
			}
			
			// Chargement de la progression
			commandes.analyse_progression = calculNotesProgression.lireCoefficient(commandes.sujet.getAttributs().get("progression"));
			
			// Chargement de la notefrom
			if(commandes.sujet.getAttributs().get("bareme")!=null) {
				commandes.analyse_notefrom= Double.valueOf(commandes.sujet.getAttributs().get("bareme"));
				commandes.analyse_bareme= Double.valueOf(commandes.sujet.getAttributs().get("bareme"));
			}else {
				commandes.analyse_notefrom = 20.0;
				commandes.analyse_bareme = 20.0;
			}
			
			// Chargement de la date de creation
			if(commandes.sujet.getAttributs().get("creationDate")!=null) {
				commandes.analyse_creationDate= commandes.sujet.getAttributs().get("creationDate");
			}else {
				commandes.analyse_creationDate = "";
			}
			
			// Chargement de la version
			if(commandes.sujet.getAttributs().get("version")!=null) {
				commandes.analyse_version= commandes.sujet.getAttributs().get("version");
			}else {
				commandes.analyse_version = "";
			}
			
			// Chargement du link_sujet
			if(commandes.sujet.getAttributs().get("link_sujet")!=null) {
				commandes.analyse_link_sujet= commandes.sujet.getAttributs().get("link_sujet");
			}else {
				commandes.analyse_link_sujet = "";
			}
			
			// Chargement du link_help
			if(commandes.sujet.getAttributs().get("link_help")!=null) {
				commandes.analyse_link_help= commandes.sujet.getAttributs().get("link_help");
			}else {
				commandes.analyse_link_help = "";
			}
			
			// Chargement du controleDateCreation
			if(commandes.sujet.getAttributs().get("controleDateCreation")!=null) {
				commandes.analyse_controleDateCreation = Boolean.valueOf(commandes.sujet.getAttributs().get("controleDateCreation"));
			}else {
				commandes.analyse_controleDateCreation = false;
			}
			
			// Chargement du presenceMetaSujet
			if(commandes.sujet.getAttributs().get("presenceMetaSujet")!=null) {
				commandes.analyse_presenceMetaSujet = Boolean.valueOf(commandes.sujet.getAttributs().get("presenceMetaSujet"));
			}else {
				commandes.analyse_presenceMetaSujet = false;
			}
			
			// Chargement du historiquePresent
			if(commandes.sujet.getAttributs().get("historiquePresent")!=null) {
				commandes.setting_historiquePresent = Boolean.valueOf(commandes.sujet.getAttributs().get("historiquePresent"));
			}else {
				commandes.setting_historiquePresent = false;
			}
			
			// Chargement du baremeABC
			if(commandes.sujet.getAttributs().get("baremeABC")!=null) {
				commandes.analyse_baremeABC = Boolean.valueOf(commandes.sujet.getAttributs().get("baremeABC"));
			}else {
				commandes.analyse_baremeABC = false;
			}
			
			// Chargement du controle_Initial_Creator
			if(commandes.sujet.getAttributs().get("controle_Initial_Creator")!=null) {
				commandes.analyse_controle_Initial_Creator = Boolean.valueOf(commandes.sujet.getAttributs().get("controle_Initial_Creator"));
			}else {
				commandes.analyse_controle_Initial_Creator = false;
			}
			
			// Chargement du metaSujet
			if(commandes.sujet.getAttributs().get("metaSujet")!=null) {
				commandes.analyse_metaSujet= commandes.sujet.getAttributs().get("metaSujet");
			}else {
				commandes.analyse_metaSujet = "?";
			}
			
			// Chargement du auteur
			if(commandes.sujet.getAttributs().get("auteur")!=null) {
				commandes.analyse_auteur= commandes.sujet.getAttributs().get("auteur");
			}else {
				commandes.analyse_auteur = "";
			}
			
			// Chargement du Initial_Creator
			if(commandes.sujet.getAttributs().get("Initial_Creator")!=null) {
				commandes.analyse_Initial_Creator= commandes.sujet.getAttributs().get("Initial_Creator");
			}else {
				commandes.analyse_Initial_Creator = "";
			}
			
			// Chargement du date
			if(commandes.sujet.getAttributs().get("date")!=null) {
				commandes.analyse_date= commandes.sujet.getAttributs().get("date");
			}else {
				commandes.analyse_date = "";
			}
			
			//Charge le hash
			if(commandes.sujet.getAttributs().get("hash")!=null) {
				commandes.analyse_hash= commandes.sujet.getAttributs().get("hash");
			}else {
				commandes.analyse_hash = "";
			}
			
			//Charge le analysis_filename
			if(commandes.sujet.getAttributs().get("analysis_filename")!=null) {
				commandes.analysis_filename= commandes.sujet.getAttributs().get("analysis_filename");
			}else {
				commandes.analysis_filename ="";
			}
			

			//**********************************
			//** importation des fichier CSV  **
			//**********************************
			if(evaluation.isHasAttributs("csv_encoding")) {
				commandes.csv_encoding = evaluation.getAttributs().get("csv_encoding");
			}
			if(evaluation.isHasAttributs("csv_separator")) {
				commandes.csv_separator = evaluation.getAttributs().get("csv_separator");
			}
			if(evaluation.isHasAttributs("import_moodle_email")) {
				commandes.import_moodle_email = evaluation.getAttributs().get("import_moodle_email");
			}
			if(evaluation.isHasAttributs("import_moodle_name")) {
				commandes.import_moodle_name = evaluation.getAttributs().get("import_moodle_name");
			}
			if(evaluation.isHasAttributs("import_moodle_firstname")) {
				commandes.import_moodle_firstname = evaluation.getAttributs().get("import_moodle_firstname");
			}
			if(evaluation.isHasAttributs("import_moodle_id")) {
				commandes.import_moodle_id = evaluation.getAttributs().get("import_moodle_id");
			}
			
			
			
			
			//*******************************************************************
			//** Charge pour la taille et le nom de l'archive de l'archive ZIP **
			//*******************************************************************
			if(evaluation.isHasAttributs("zip_size")) {
				commandes.zip_size =  Long.valueOf(evaluation.getAttributs().get("zip_size"));
			}
			if(evaluation.isHasAttributs("zip_name")) {
				commandes.nameZip =  evaluation.getAttributs().get("nameZip");
			}
			
			
			
			
			//************************************************
			//** Charge les nouvelles tolérances pour texte **
			//************************************************
			if(evaluation.isHasAttributs("tolerance_characters")) {
				commandes.tolerance_characters = Integer.valueOf(evaluation.getAttributs().get("tolerance_characters"));
			}
			if(evaluation.isHasAttributs("tolerance_text")) {
				commandes.tolerance_text = Double.valueOf(evaluation.getAttributs().get("tolerance_text"));
			}
			
						
			//************************************************************
			//** Charge les paramètres pour analyse de l'historique     **
			//************************************************************
			if(evaluation.isHasAttributs("number_match")) {
				commandes.number_match = Integer.valueOf(evaluation.getAttributs().get("number_match"));
			}
			if(evaluation.isHasAttributs("mini_number_modification")) {
				commandes.mini_number_modification = Integer.valueOf(evaluation.getAttributs().get("mini_number_modification"));
			}
			if(evaluation.isHasAttributs("nombres_modifications_simultané_maxi")) {
				commandes.nombres_modifications_simultané_maxi = Integer.valueOf(evaluation.getAttributs().get("nombres_modifications_simultané_maxi"));
			}
			
			
			if(commandes.sujet.containChildByName("plagiarism")) {
				node plagiarism = commandes.sujet.retourneFirstEnfant("plagiarism");
				if(plagiarism.getAttributs().get("number_match") != null) commandes.number_match = Integer.valueOf(plagiarism.getAttributs().get("number_match"));
				if(plagiarism.getAttributs().get("mini_number_modification") != null) commandes.mini_number_modification = Integer.valueOf(plagiarism.getAttributs().get("mini_number_modification"));
				if(plagiarism.getAttributs().get("nombres_modifications_simultané_maxi") != null) commandes.nombres_modifications_simultané_maxi = Integer.valueOf(plagiarism.getAttributs().get("nombres_modifications_simultané_maxi"));
				if(plagiarism.getAttributs().get("analyse_exclure_name_creator") != null) commandes.analyse_exclure_name_creator = Boolean.valueOf(plagiarism.getAttributs().get("analyse_exclure_name_creator"));
				if(plagiarism.getAttributs().get("analyse_auteur_exclure_historique") != null) commandes.analyse_auteur_exclure_historique = String.valueOf(plagiarism.getAttributs().get("analyse_auteur_exclure_historique"));
			}
			
			//**************************************
			//** Charge tolerance pour la couleur **
			//**************************************
			if(commandes.sujet.containChildByName("color")) {
				node color = commandes.sujet.retourneFirstEnfant("color");
				if(color.getAttributs().get("tolerance_rouge") != null) commandes.tolerance_rouge= Integer.valueOf(color.getAttributs().get("tolerance_rouge"));
				if(color.getAttributs().get("tolerance_vert") != null) commandes.tolerance_vert= Integer.valueOf(color.getAttributs().get("tolerance_vert"));
				if(color.getAttributs().get("tolerance_bleu") != null) commandes.tolerance_bleu= Integer.valueOf(color.getAttributs().get("tolerance_bleu"));
			}
			
		}catch (Exception e) {
			System.out.println(e);
		}
		
		
		
		//** Adéquation par les valeurs par défaut si pas dans le fichier d'analyse
		commandes.setting_culture = commandes.culture;
		commandes.analyse_tolerance_characters = commandes.tolerance_characters;
		commandes.analyse_tolerance_text  = commandes.tolerance_text;
		
		
		
	}
	
}
