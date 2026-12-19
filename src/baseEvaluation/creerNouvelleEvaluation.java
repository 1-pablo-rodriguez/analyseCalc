package baseEvaluation;

import java.io.IOException;
import java.nio.file.Path;
import java.text.ParseException;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

import javax.swing.JOptionPane;
import calc.*;
import xml.node;

public class creerNouvelleEvaluation {
	
	boolean majBase = false;
	boolean importation = false;
	private boolean enregistree;

	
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

	public boolean isEnregistree() {
		return enregistree;
	}

	public static boolean modifierInformations(node evaluation, String nom, String niveau, String titre,
			String nomFichierAnalyse) throws IOException {
		String nomEvaluation = nom.strip();
		String nomFichier = nomFichierAnalyse.strip();
		if (nomEvaluation.isEmpty()) throw new IllegalArgumentException("Saisissez un nom pour l’évaluation.");
		if (nomFichier.length() <= 4 || !nomFichier.toLowerCase(Locale.ROOT).endsWith(".xml")) {
			throw new IllegalArgumentException("Le nom du fichier d’analyse doit se terminer par .xml.");
		}
		node classeur = evaluation.retourneFirstEnfant("classeur");
		if (classeur == null) throw new IOException("Le classeur de l’évaluation est introuvable.");

		String date;
		try {
			date = calcul.formatDateWriter.dateTodayLibreOffice();
		} catch (ParseException e) {
			throw new IOException("Impossible de déterminer la date de modification.", e);
		}

		Path base = IndexBaseEvaluation.fichierActif();
		boolean indexee = IndexBaseEvaluation.estIndex(base);
		node enMemoire = commandes.evaluationChargeEnMemoire;
		boolean memeEvaluation = enMemoire != null && (indexee ? IndexBaseEvaluation.memeEvaluation(evaluation, enMemoire)
				: Objects.equals(evaluation.getAttributs().get("date"), enMemoire.getAttributs().get("date"))
						&& Objects.equals(evaluation.getAttributs().get("name"), enMemoire.getAttributs().get("name")));
		boolean enMemoireDejaEnregistree = memeEvaluation && enMemoire.hashCode() == commandes.hashCodeEvaluationSave;

		appliquerInformations(evaluation, classeur, nomEvaluation, niveau, titre, nomFichier, date);
		if (indexee) IndexBaseEvaluation.enregistrer(base, evaluation);
		else if (!new ecritureBaseEvaluation(evaluation).isEnregistree()) return false;

		if (memeEvaluation) {
			node classeurEnMemoire = enMemoire.retourneFirstEnfant("classeur");
			appliquerInformations(enMemoire, classeurEnMemoire, nomEvaluation, niveau, titre, nomFichier, date);
			if (commandes.sujet != classeurEnMemoire) appliquerInformationsClasseur(commandes.sujet, titre, nomFichier, date);
			appliquerInformationsClasseur(commandes.sujetSauvegarde, titre, nomFichier, date);
			commandes.NameEvaluationCharger = nomEvaluation;
			commandes.nameSujet = nomFichier;
			commandes.analysis_filename = nomFichier;
			commandes.analyse_titre = titre;
			if (enMemoireDejaEnregistree) commandes.hashCodeEvaluationSave = enMemoire.hashCode();
		}
		return true;
	}

	private static void appliquerInformations(node evaluation, node classeur, String nom, String niveau,
			String titre, String nomFichier, String date) {
		evaluation.addAttribut("name", nom);
		evaluation.addAttribut("niveau", niveau);
		evaluation.addAttribut("dateModification", date);
		if (evaluation.getAttributs().containsKey("analysis_filename")) {
			evaluation.addAttribut("analysis_filename", nomFichier);
		}
		appliquerInformationsClasseur(classeur, titre, nomFichier, date);
	}

	private static void appliquerInformationsClasseur(node classeur, String titre, String nomFichier, String date) {
		if (classeur == null || !"classeur".equals(classeur.getNameNode())) return;
		classeur.addAttribut("titre", titre);
		classeur.addAttribut("analysis_filename", nomFichier);
		classeur.addAttribut("dateModification", date);
		if (classeur.getAttributs().containsKey("filenameAnalyse")) {
			classeur.addAttribut("filenameAnalyse", nomFichier);
		}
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
		Path fichierBase = IndexBaseEvaluation.fichierActif();
		boolean indexee = IndexBaseEvaluation.estIndex(fichierBase);
		boolean nouvelle = !majBase && !importation;
		if (indexee && importation) {
			IndexBaseEvaluation.oublierIdentifiant(evaluation);
			enregistrerDansIndex(fichierBase, evaluation, false);
			return evaluation;
		}
		
		// La date est modifiée à la création de l'évaluation.
		Date aujourdhui = new Date();
		try {
			if (nouvelle) {
				//nouvelle évaluation
				evaluation.getAttributs().put("date", calcul.formatDateWriter.DateLibreOffice(aujourdhui));
				evaluation.getAttributs().put("dateModification", calcul.formatDateWriter.DateLibreOffice(aujourdhui));
				evaluation.getAttributs().putIfAbsent("niveau", "");
				evaluation.getEnfants().add(commandes.sujet);
			}else {
				//Mise à jour
				if(!importation) evaluation.getAttributs().put("dateModification", calcul.formatDateWriter.DateLibreOffice(aujourdhui));
			}
		} catch (ParseException e) {
			e.printStackTrace();
		}

		if (indexee && !nouvelle && evaluation != commandes.evaluationChargeEnMemoire) {
			evaluation.addAttribut("name", nameEvaluation);
			enregistrerDansIndex(fichierBase, evaluation, false);
			return evaluation;
		}

		if (!nouvelle && !importation && evaluation == commandes.evaluationChargeEnMemoire
				&& "classeur".equals(commandes.sujet.getNameNode())) {
			node sujetEnregistre = evaluation.retourneFirstEnfant("classeur");
			if (sujetEnregistre != commandes.sujet) {
				int position = evaluation.getEnfants().indexOf(sujetEnregistre);
				if (position >= 0) evaluation.getEnfants().set(position, commandes.sujet);
				else evaluation.getEnfants().add(commandes.sujet);
			}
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
		
		
		if (!importation && (nouvelle || evaluation == commandes.evaluationChargeEnMemoire)) {
			enregistreListeEtudiants(evaluation);
		}

		if (indexee) {
			enregistrerDansIndex(fichierBase, evaluation, nouvelle);
			return evaluation;
		}
		
		enregistree = new ecritureBaseEvaluation(evaluation, nouvelle).isEnregistree();
		if (!enregistree) return evaluation;
		if (nouvelle) {
			commandes.evaluationChargeEnMemoire = evaluation;
			commandes.NameEvaluationCharger = nameEvaluation;
			commandes.IndexEvaluationCharger = 0;
		}
		if(!majBase) {
			if(commandes.evaluationsBase!=null) {
				commandes.evaluationsBase.getEnfants().add(0, evaluation);
			}
		}
		
		commandes.hashCodeEvaluationSave = evaluation.hashCode();
		
		return evaluation;
	}

	private void enregistrerDansIndex(Path fichierBase, node evaluation, boolean nouvelle) {
		try {
			int position = IndexBaseEvaluation.enregistrer(fichierBase, evaluation);
			enregistree = true;
			if (nouvelle) commandes.evaluationChargeEnMemoire = evaluation;
			if (evaluation == commandes.evaluationChargeEnMemoire) {
				commandes.IndexEvaluationCharger = position;
				commandes.NameEvaluationCharger = evaluation.getAttributs().get("name");
				commandes.hashCodeEvaluationSave = evaluation.hashCode();
			}
			JOptionPane.showMessageDialog(null, "L’évaluation a été enregistrée dans la base.");
		} catch (IOException e) {
			JOptionPane.showMessageDialog(null, "Impossible d’enregistrer l’évaluation.\n" + e.getMessage(),
					"Base des évaluations", JOptionPane.ERROR_MESSAGE);
		}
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
