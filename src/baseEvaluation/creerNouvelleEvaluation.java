package baseEvaluation;

import java.text.ParseException;
import java.util.Date;

import javax.swing.JOptionPane;
import calc.*;
import xml.node;

public class creerNouvelleEvaluation {
	
	boolean majBase = false;
	boolean importation = false;

	
	/**
	 * Mise à jour d'une évaluation.
	 * @param evaluation
	 */
	public creerNouvelleEvaluation(node evaluation) {
		this.majBase=true;
		this.importation = false;
		nouvelleEvaluation(evaluation, evaluation.getAttributs().get("name"));
	}

	/**
	 * Pour réaliser une mise à jour, ou une création, ou encore une importation.<br>
	 * majBase = true pour une mise à jour.<br>
	 * majBase = false pour une création.<br>
	 * importation = true = importation d'une évaluation.<br>
	 * @param evaluation
	 * @param name
	 * @param majBase
	 * @param importation
	 */
	public creerNouvelleEvaluation(node evaluation, String nameEvaluation, boolean majBase, boolean importation) {
		this.majBase = majBase;
		this.importation = importation;
		nouvelleEvaluation(evaluation, nameEvaluation);
	}

	
	private node nouvelleEvaluation(node evaluation, String nameEvaluation) {

		if(nameEvaluation==null) {
			JOptionPane.showMessageDialog(null, "L'évaluation ne possède pas de nom");
			return evaluation;
		} else if (nameEvaluation.isBlank()) {
			JOptionPane.showMessageDialog(null, "L'évaluation ne possède pas de nom");
			return evaluation;
		}
		
		// création du nouveau node evaluation
		evaluation.setNameNode("evaluation");
		
		// La date est modifiée à la création de l'évaluation.
		Date aujourdhui = new Date();
		try {
			if(!majBase && !importation) {
				//nouvelle évaluation
				evaluation.getAttributs().put("date", calcul.formatDateWriter.DateLibreOffice(aujourdhui));
				evaluation.getAttributs().put("dateModification", calcul.formatDateWriter.DateLibreOffice(aujourdhui));
				evaluation.getEnfants().add(commandes.sujet);
				commandes.evaluationChargeEnMemoire = evaluation;
			}else {
				//Mise à jour
				if(!importation) evaluation.getAttributs().put("dateModification", calcul.formatDateWriter.DateLibreOffice(aujourdhui));
			}
		} catch (ParseException e) {
			e.printStackTrace();
		}
		
		// informations de l'évaluation en création ou MAJ
		evaluation.getAttributs().put("version", commandes.version);
		evaluation.getAttributs().put("name", nameEvaluation);
		evaluation.getAttributs().put("PathFilenameAnalysis", commandes.PathFilenameAnalysis);
		evaluation.getAttributs().put("path",  commandes.path);
		evaluation.getAttributs().put("fichierStudentMoodle", String.valueOf(commandes.fichierStudentMoodle));
		evaluation.getAttributs().put("sansFeeback", String.valueOf(commandes.sansFeeback) );
		evaluation.getAttributs().put("noDetail", String.valueOf(commandes.noDetail) );
		evaluation.getAttributs().put("noNote", String.valueOf(commandes.noNote) );
		evaluation.getAttributs().put("noAfficheProgression", String.valueOf(commandes.noAfficheProgression) );
		evaluation.getAttributs().put("zipfeedback", String.valueOf(commandes.zipfeedback) );
		evaluation.getAttributs().put("verifHisto2", String.valueOf(commandes.verifHisto2) );
		evaluation.getAttributs().put("ecritNoteCSV", String.valueOf(commandes.ecritNoteCSV) );
		evaluation.getAttributs().put("newLogo", String.valueOf(commandes.newLogo) );
		evaluation.getAttributs().put("noLogo", String.valueOf(commandes.noLogo) );
		evaluation.getAttributs().put("analyse_nombres_modifications_simultané_maxi", String.valueOf(commandes.analyse_nombres_modifications_simultané_maxi) );

		evaluation.getAttributs().put("historiquePresent", String.valueOf(commandes.setting_historiquePresent));

		
		evaluation.getAttributs().put("csv_encoding", commandes.csv_encoding);
		evaluation.getAttributs().put("csv_separator", commandes.csv_separator);
		evaluation.getAttributs().put("import_moodle_email", commandes.import_moodle_email);
		evaluation.getAttributs().put("import_moodle_name", commandes.import_moodle_name);
		evaluation.getAttributs().put("import_moodle_firstname", commandes.import_moodle_firstname);
		evaluation.getAttributs().put("import_moodle_id", commandes.import_moodle_id);
		
		evaluation.getAttributs().put("zip_size",String.valueOf(commandes.zip_size));
		evaluation.getAttributs().put("nameZip",commandes.nameZip);
		
		evaluation.getAttributs().put("tolerance_characters",String.valueOf(commandes.analyse_tolerance_characters));
		evaluation.getAttributs().put("tolerance_text",String.valueOf(commandes.tolerance_text));
		
		evaluation.getAttributs().put("number_match",String.valueOf(commandes.number_match));
		evaluation.getAttributs().put("mini_number_modification",String.valueOf(commandes.mini_number_modification));
		evaluation.getAttributs().put("mini_number_modification",String.valueOf(commandes.mini_number_modification));
		
		evaluation.getAttributs().put("tolerance_rouge",String.valueOf(commandes.tolerance_rouge));
		evaluation.getAttributs().put("tolerance_vert",String.valueOf(commandes.tolerance_vert));
		evaluation.getAttributs().put("tolerance_bleu",String.valueOf(commandes.tolerance_bleu));
		
		
		if (!importation && evaluation == commandes.evaluationChargeEnMemoire) {
			enregistreListeEtudiants(evaluation);
		}
		
		// Création d'une évaluation
		// Insère au début de la liste
		if(!majBase) {
			if(commandes.evaluationsBase!=null) {
				commandes.evaluationsBase.getEnfants().add(0, evaluation);
				commandes.IndexEvaluationCharger=0;
			}
		}
		
		new ecritureBaseEvaluation(evaluation);
		commandes.hashCodeEvaluationSave = evaluation.hashCode();
		
		return evaluation;
	}

	private void enregistreListeEtudiants(node evaluation) {
		node liste = commandes.nodeCSV;
		String nomListe = liste == null ? null : liste.getAttributs().get("nameListStudent");
		boolean listeSelectionnee = nomListe != null && !nomListe.isBlank()
				&& "fileCSV".equals(liste.getNameNode());
		evaluation.addAttribut("fourniCSV", String.valueOf(listeSelectionnee));

		// Une ancienne évaluation peut contenir sa propre liste d'étudiants.
		if (listeSelectionnee && liste == evaluation.retourneFirstEnfant("fileCSV")) {
			return;
		}

		evaluation.removeAllEnfantWithThisName("fileCSV");
		if (listeSelectionnee) {
			node referenceListe = new node("fileCSV");
			referenceListe.getAttributs().putAll(liste.getAttributs());
			evaluation.addEnfant(referenceListe);
		}
	}
	
}
