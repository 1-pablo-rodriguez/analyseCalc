package evaluer;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.NumberFormat;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import javax.swing.JEditorPane;
import javax.swing.SwingUtilities;
import javax.xml.datatype.DatatypeConstants;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.Duration;
import javax.xml.parsers.ParserConfigurationException;

import org.xml.sax.SAXException;

import AnalyseCalc.Classeur2;
import calc.Student;
import calc.commandes;
import calcul.calculIntervalleBaremeABCDE;
import calcul.calculNotesProgression;
import calcul.calculNombrePointEvaluation;
import calcul.enumerations;
import calcul.enumerations.typeFichier;
import calcul.formatDateWriter;
import fenetres.baliseStyle;
import outils.BaremeAttribut;
import outils.StatistiquesEvaluation;
import outils.StatistiquesEvaluation.Notes;
import outils.StatistiquesEvaluation.PlageDureesEdition;
import outils.StatistiquesEvaluation.PointGain;
import outils.StatistiquesEvaluation.PointsParSeconde;
import outils.StatistiquesEvaluation.TrancheNotes;
import outils.StatistiquesReperes;
import outils.feedback2;
import outils.feedback2.TypeAvertissement;
import xml.EnsembleFichiers;
import xml.LecturesDossiers;
import xml.Zip;
import xml.creerNodeEvaluationEtudiant;
import xml.node;
import xml.transformeXLMtoNode;

public class evaluerLesFichiersEtudiants implements Runnable{
	
	private final JEditorPane txt;
	private static final Pattern DATE_CREATION_NULLE = Pattern.compile("(?i)(?:0|null|0000-00-00(?:T.*)?|00/00/0000(?:[ ,]+.*)?)");
	private static final DatatypeFactory DUREES_ODF = DatatypeFactory.newDefaultInstance();
	private static final Duration ECART_DUREE_MAXIMAL = DUREES_ODF.newDuration("PT1M");
	private static final double ECART_NOTE_MAXIMAL = 0.5;

	private record DateEtGenerateur(String dateCreation, String generateur) {}
	private record Copie(creerNodeEvaluationEtudiant analyse, Duration duree, double note, boolean avecHistorique) {}
	private record GainParSeconde(creerNodeEvaluationEtudiant analyse, double ratio) {}
	private record DureeEditionEtudiant(String nom, java.time.Duration duree) {}
	private record DistributionPointsParSeconde(double[] ratiosTries, PointsParSeconde statistiques,
			List<GainParSeconde> gainsParClasseur, List<GainParSeconde> gainsEleves) {}
	

	public evaluerLesFichiersEtudiants(JEditorPane txt) {
		commandes.analyse=true;
		this.txt=txt;
		this.txt.setContentType("text/plain");
	}
	
	
	@Override
	public synchronized void run() {
		String repereInvalide = premierRepereMalForme(commandes.sujet);
		if (repereInvalide != null) {
			SwingUtilities.invokeLater(() -> {
				txt.setText("L’évaluation ne peut pas commencer. Repère statistique invalide.\n"
						+ repereInvalide + "\nFormat attendu : ‽40-rep:formuleMoyenne");
				txt.setCaretPosition(0);
			});
			return;
		}
		boolean zipperFeedbacks = commandes.zipfeedback;
		Path dossierFeedbacks = Paths.get(commandes.path);
		
		commandes.message = new StringBuilder();
		commandes.message.append(baliseStyle.balise());
		commandes.message.append("<hr><h1>*** LES FICHIERS DES ETUDIANTS ANALYSÉS ET ÉVALUÉS ***</h1><hr>");
		commandes.message.append("<p>Dossier contenant les fichiers des étudiants.</p>");
		commandes.message.append("<p><b>" + commandes.path + "</b></p>");
		commandes.message.append("<br>");
		
		if(commandes.analyse_baremeABC) {
			commandes.message.append("<p>Barème alphabétique ABCDE.<p>");
			commandes.message.append("<p>progression=" + String.valueOf(commandes.analyse_progression) + "<p>");
			calculIntervalleBaremeABCDE C = new calculIntervalleBaremeABCDE(commandes.analyse_progression);
			commandes.message.append("<p>" + C.getMessageLigne() +"</p>");
			commandes.message.append("<br>");
		}
		
		if(commandes.ecritNoteCSV) {
			commandes.message.append("<p>Un fichiers CSV contenant les notes a été créé dans le dossier contenant les fichiers des étudiants.</p>");	
			commandes.message.append("<br>");
		}
		
		commandes.message.append("<hr>");
		
		LecturesDossiers.getEC().Initialise();
		
		if(commandes.fichierStudentMoodle) {
			commandes.tousLesResultats.clear();
			txt.setText("");
			try {
				new LecturesDossiers(enumerations.LocationFile.UniquementFichier, commandes.path);
			} catch (ParserConfigurationException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (SAXException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}else {
			try {
				new LecturesDossiers(enumerations.LocationFile.DansDossier, commandes.path);
			} catch (ParserConfigurationException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (SAXException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		

		//*****************************************
		//** Nombre de fichier writer à analyser **
		//*****************************************
		
		int nbClasseur = EnsembleFichiers.getListeContentTableur().size();
		boolean verifierCorrespondances = commandes.verifHisto2;
		boolean comparerHistoriques = commandes.verifHisto || verifierCorrespondances;
		boolean verifierDates = commandes.analyse_controleDateModificationMini;
		Instant debutControle = verifierDates ? commandes.analyse_modificationDateMini : null;
		int dureeEvaluation = commandes.controleDureeEvaluation ? commandes.dureeEvaluationMinutes : 0;
		int dureeEditionMinimale = commandes.dureeEditionMinimale;
		boolean[] historiquesDisponibles = new boolean[nbClasseur];
		String[] datesAnterieures = new String[nbClasseur];
		verificationHistorique comparaisonHistorique = null;
		String NbFichiers = String.valueOf(nbClasseur);
		commandes.analyse_Nbre_Fichier_Student = nbClasseur;
		commandes.message.append("<br>");
		commandes.message.append("<p>Nombre de fichier à analyser et à évaluer : " + NbFichiers + "</p>");
		commandes.message.append("<br>");
		commandes.message.append("<hr>");
		
		//***************************************
		//** -verif ou -use file.xml -verifcsv **
		//***************************************
		node verification = new node("verification");
		if (comparerHistoriques || debutControle != null) {
			verification.addAttribut("nombre_fichier", String.valueOf(nbClasseur));
			for(int i = 0 ; i < nbClasseur ; i++) {
				txt.setText("Lecture de l’historique du fichier " + (i + 1) + " / " + nbClasseur);
				new transformeXLMtoNode(EnsembleFichiers.getListeHistoriqueTableur().get(i), false, null);
				node nodHisto = transformeXLMtoNode.getNodeRoot();

				if (debutControle != null) datesAnterieures[i] = dateModificationAnterieure(nodHisto, debutControle);
				if (comparerHistoriques) {
					new transformeXLMtoNode(EnsembleFichiers.getListeContentTableur().get(i), false, null);
					node nod = transformeXLMtoNode.getNodeRoot();
					node nodStudent = Student.LectureFichierEtudiantPourVerification(nod, nodHisto, i);
					historiquesDisponibles[i] = nodHisto.retourneAllEnfants("table:tracked-changes")
							.stream().anyMatch(node::isHasEnfant);
					verification.addEnfant(nodStudent);
				}
			}
		}

		if (comparerHistoriques) {
			txt.setText("\nRecherche des concordances temporelles et d'auteur dans l'historique des modifications des " + nbClasseur + " fichiers."
					+ "\nPatientez, cela peut prendre quelques secondes ou minutes.");
			
			//********************************
			//** Ecriture du node verif.xml **
			comparaisonHistorique = new verificationHistorique(verification, txt);
			boolean rapportEnregistre = comparaisonHistorique.getVerif().saveNodeEnXMLinNewFile("Verif", commandes.pathApp);
			commandes.message.append("<br>");
			commandes.message.append(rapportEnregistre
					? "<hr><h1> *** Ecriture du fichier Verif.xml dans le dossier d'analyse *** </h1><hr>"
					: "<p>Impossible d'enregistrer le rapport Verif.xml.</p>");
			commandes.message.append("<br>");
			if(!commandes.analyse) {
				//** bye bye analyseWriter
				commandes.clotureApplication();
			}
		}
		
		//*****************************************************
		//** Parcours l'ensemble des fichiers des étudiants ***
		//*****************************************************
		List<creerNodeEvaluationEtudiant> analyses = new ArrayList<>();
		Map<DateEtGenerateur, List<Copie>> copiesParMetadonnees = new HashMap<>();
		for(int i = 0 ; i < nbClasseur ; i++) {

			String texteAfficher = "Evaluation du fichier n° " + String.valueOf(i+1) + "/" + String.valueOf(nbClasseur) + " fichier(s)\n" + txt.getText() ;
			txt.setText(texteAfficher);
			
			//index de l'étudiant
			commandes.analyse_index_Fichier_Student = i;
			
			//***********************************************************
			//** Lecture et transformation en node du fichier étudiant **
			//***********************************************************
			new transformeXLMtoNode(EnsembleFichiers.getListeContentTableur().get(i),false,null);
			node nod = transformeXLMtoNode.getNodeRoot();			
			if(!nod.isHasEnfant()) continue;
			
			Classeur2 ClasseurStudent;
			
			try {
				String nomEtudiant = EnsembleFichiers.getListeNomDossier().get(i);
				System.out.println("--------------");
				System.out.println(nomEtudiant);
				texteAfficher = nomEtudiant + "\n" + txt.getText() ;
				txt.setText(texteAfficher);
				
				boolean borduresRepetees = commandes.analyse && BorduresRepetees.detecter(nod);
				ClasseurStudent = new Classeur2(nod,i,typeFichier.fichier_etudiant);
				node nodStudent = ClasseurStudent.convertClasseurToNode(typeFichier.fichier_etudiant);
				
				node styleAuto = nod.retourneFirstEnfant("office:document-content").retourneFirstEnfant("office:automatic-styles");
				styleAuto.addAllEnfants(nod.retourneAllEnfants("office:document-styles"));
				styleAuto.retourneFirstEnfant("office:document-styles").removeAllAttributs();
				nodStudent.retourneFirstEnfant("classeur").addEnfant(styleAuto);
				nodStudent = nodStudent.retourneFirstEnfant("classeur");
				nodStudent.getAttributs().put("nomEtudiant", nomEtudiant);
				
				nodStudent.saveNodeEnXMLinNewFile("nodStudent.xml", commandes.pathApp);
				
				if(commandes.analyse) {
					creerNodeEvaluationEtudiant ana = new creerNodeEvaluationEtudiant(nomEtudiant, i);
					// Le nom du fichier peut contenir des esperluettes littérales.
					ana.addAttribut(creerNodeEvaluationEtudiant.ATTRIBUT_NOM_CLASSEUR_REMIS,
							nomClasseurRemis(i).replace("&", "&amp;"));
					signalerMetadonnees(nod, EnsembleFichiers.contientMetaXml(i), ana, dureeEditionMinimale, dureeEvaluation);
					if (datesAnterieures[i] != null) {
						ana.addAttribut(creerNodeEvaluationEtudiant.ATTRIBUT_DATE_MODIFICATION_ANTERIEURE, datesAnterieures[i]);
					}
					if (borduresRepetees) {
						ana.addAttribut(creerNodeEvaluationEtudiant.ATTRIBUT_BORDURES_REPETEES, "true");
					}
					if (comparaisonHistorique != null) {
						String noms = comparaisonHistorique.nomsDesCorrespondances(i);
						if (!noms.isBlank()) {
							ana.addAttribut(creerNodeEvaluationEtudiant.ATTRIBUT_CORRESPONDANCES_HISTORIQUE, noms);
						}
					}
					new evaluerNodesClasseurStudent(ana, nodStudent);
					ana.calculResultatDuNode();
					analyses.add(ana);
					if (verifierCorrespondances) {
						ajouterCopiePourComparaison(copiesParMetadonnees, historiquesDisponibles[i], ana);
					}
				}
				
				
			} catch (CloneNotSupportedException | IOException e) {
				e.printStackTrace();
			}
		}// ** Parcours l'ensemble des fichiers des étudiants ***

		DistributionPointsParSeconde distribution = calculerDistributionPointsParSeconde(analyses);
		for (GainParSeconde gain : distribution.gainsEleves()) {
			gain.analyse().addAttribut(creerNodeEvaluationEtudiant.ATTRIBUT_GAIN_PAR_SECONDE_ELEVE, "true");
		}
		signalerFichiersIdentiques(copiesParMetadonnees);
		StringBuilder fichierCSV = new StringBuilder("nomEtudiant;note;pourcentage\n");
		for (creerNodeEvaluationEtudiant analyse : analyses) {
			if (analyse.dureeEditionCourtePenalisee()
					|| Boolean.parseBoolean(analyse.getAttributs().get(creerNodeEvaluationEtudiant.ATTRIBUT_FICHIER_IDENTIQUE))) {
				analyse.calculResultatDuNode();
			}
			String csv = analyse.retourneFirstEnfant("csv").lireTexteXML();
			fichierCSV.append(csv).append('\n');
			commandes.tousLesResultats.addEnfant(analyse);
			txt.setText("------------------------------\n" + csv + "\n" + txt.getText());
		}
		commandes.tousLesResultats.saveNodeEnXMLinNewFile("ana.xml", commandes.pathApp);

		// Exportation au format CSV avec les identifiants des étudiants
		if (commandes.ecritNoteCSV && commandes.fourniCSV) {
			try {
				ecritureCSV(commandes.tousLesResultats, commandes.nodeCSV, commandes.sujet.retourneFirstEnfantsByName("setting"));
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		saveCSV(commandes.pathApp, fichierCSV);

		Notes notes = calculerStatistiquesNotes(analyses);
		StatistiquesEvaluation statistiques = preparerStatistiquesFeedback(notes, distribution, analyses, dureeEditionMinimale);
		Map<TypeAvertissement, Integer> nombreMessages = new EnumMap<>(TypeAvertissement.class);
		Set<String> etudiantsAvecMessages = new HashSet<>();
		String bilanArchive = "";
		try {
			if (zipperFeedbacks && analyses.isEmpty()) {
				bilanArchive = "Aucun feedback à archiver.\n\n";
			} else if (zipperFeedbacks) {
				Path archive = Zip.creerArchiveFeedbacks(dossierFeedbacks,
						zip -> genererFeedbacks(analyses, statistiques, dossierFeedbacks, zip, nombreMessages, etudiantsAvecMessages));
				bilanArchive = "Archive des feedbacks = " + archive.getFileName() + " (" + analyses.size() + " feedbacks)\n\n";
			} else {
				genererFeedbacks(analyses, statistiques, dossierFeedbacks, null, nombreMessages, etudiantsAvecMessages);
			}
		} catch (IOException e) {
			nombreMessages.clear();
			etudiantsAvecMessages.clear();
			bilanArchive = "Impossible de créer l’archive des feedbacks. " + e.getMessage() + "\n\n";
		}

		String controleDates = verifierDates && debutControle == null
				? "Contrôle des dates non effectué : la date de début est absente ou invalide.\n" : "";
		String finEvaluation = "** FIN**\n\n" + bilanDesNotes(notes) + "\n"
				+ bilanDesPointsParSeconde(distribution, analyses.size())
				+ bilanDesDureesSousLeMinimum(analyses, dureeEditionMinimale)
				+ bilanDesPenalitesEdition(analyses)
				+ bilanDesReperes(analyses)
				+ bilanDesMessages(etudiantsAvecMessages.size(), nombreMessages) + "\n" + controleDates + bilanArchive;
		SwingUtilities.invokeLater(() -> {
			txt.setText(finEvaluation + txt.getText());
			txt.setCaretPosition(0);
		});
	}// Run

	private static String premierRepereMalForme(node element) {
		if (element == null) return null;
		for (var attribut : element.getAttributs().entrySet()) {
			if (BaremeAttribut.lire(attribut.getValue()).repereMalForme()) {
				return "Attribut « " + attribut.getKey() + " » du nœud « " + element.getNameNode()
						+ " » = " + attribut.getValue();
			}
		}
		for (node enfant : element.getEnfants()) {
			String erreur = premierRepereMalForme(enfant);
			if (erreur != null) return erreur;
		}
		return null;
	}

	private static String nomClasseurRemis(int index) {
		return EnsembleFichiers.getListeFichierods().get(index).replace("<root>", "").replace("</root>", "");
	}

	private static void genererFeedbacks(List<creerNodeEvaluationEtudiant> analyses, StatistiquesEvaluation statistiques, Path dossierFeedbacks,
			ZipOutputStream zip, Map<TypeAvertissement, Integer> nombreMessages, Set<String> etudiantsAvecMessages)
			throws IOException {
		Set<Path> feedbacksGeneres = new HashSet<>();
		for (creerNodeEvaluationEtudiant analyse : analyses) {
			int index = Integer.parseInt(analyse.getAttributs().get("indexFichier"));
			String nomFichier = nomClasseurRemis(index).replaceFirst("\\.ods$", "");
			String dossierEtudiant = EnsembleFichiers.getListeNomFichierFeedBack().get(index);
			String nomFeedback = dossierEtudiant + "_" + nomFichier;
			Path cheminFeedback = dossierFeedbacks.resolve(nomFeedback + ".html");
			for (int numero = 1; feedbacksGeneres.contains(cheminFeedback); numero++) {
				cheminFeedback = dossierFeedbacks.resolve(nomFeedback + "(" + numero + ").html");
			}
			try {
				feedback2.FeedbackHtml feedback = feedback2.preparerFeedback(analyse, statistiques);
				if (zip == null) {
					Files.writeString(cheminFeedback, feedback.html(), StandardCharsets.UTF_8);
				} else {
					zip.putNextEntry(new ZipEntry(cheminFeedback.getFileName().toString()));
					zip.write(feedback.html().getBytes(StandardCharsets.UTF_8));
					zip.closeEntry();
				}
				feedbacksGeneres.add(cheminFeedback);
				Set<TypeAvertissement> avertissements = feedback.avertissements();
				if (!avertissements.isEmpty()) {
					String etudiant = dossierEtudiant.isEmpty() ? analyse.getAttributs().get("nomEtudiant") : dossierEtudiant;
					etudiantsAvecMessages.add(etudiant);
					for (TypeAvertissement avertissement : avertissements) {
						nombreMessages.merge(avertissement, 1, Integer::sum);
					}
				}
			} catch (IOException e) {
				if (zip != null) throw e;
				e.printStackTrace();
			}
		}
	}

	private static Notes calculerStatistiquesNotes(List<creerNodeEvaluationEtudiant> analyses) {
		double[] notes = analyses.stream()
				.mapToDouble(analyse -> Double.parseDouble(analyse.getAttributs().get("noteFinale")))
				.filter(Double::isFinite).sorted().toArray();
		int nombreNotes = notes.length;
		if (nombreNotes == 0) return null;

		double bareme = Double.parseDouble(analyses.get(0).getAttributs().get("bareme"));
		double seuil = bareme / 2;
		double moyenne = Arrays.stream(notes).average().orElseThrow();
		double mediane = notes[nombreNotes / 2];
		if (nombreNotes % 2 == 0) mediane = (notes[nombreNotes / 2 - 1] + mediane) / 2;

		int sousLeSeuil = 0;
		int auDessusDuSeuil = 0;
		for (double note : notes) {
			if (note < seuil) sousLeSeuil++;
			else if (note > seuil) auDessusDuSeuil++;
		}

		return new Notes(bareme, moyenne, mediane, notes[0], notes[nombreNotes - 1], sousLeSeuil,
				auDessusDuSeuil, nombreNotes - sousLeSeuil - auDessusDuSeuil, calculerDistributionNotes(notes, bareme));
	}

	private static List<TrancheNotes> calculerDistributionNotes(double[] notesTriees, double bareme) {
		double debut = Math.min(0, notesTriees[0]);
		double maximum = notesTriees[notesTriees.length - 1];
		double fin = Double.isFinite(bareme) ? Math.max(bareme, maximum) : maximum;
		int nombreTranches = debut == fin ? 1 : 10;
		BigDecimal borneInitiale = BigDecimal.valueOf(debut);
		BigDecimal largeur = BigDecimal.valueOf(fin).subtract(borneInitiale).divide(BigDecimal.valueOf(nombreTranches));
		double[] bornes = new double[nombreTranches + 1];
		for (int i = 0; i <= nombreTranches; i++) {
			bornes[i] = borneInitiale.add(largeur.multiply(BigDecimal.valueOf(i))).doubleValue();
		}

		int[] effectifs = new int[nombreTranches];
		int tranche = 0;
		for (double note : notesTriees) {
			while (tranche < nombreTranches - 1 && note >= bornes[tranche + 1]) tranche++;
			effectifs[tranche]++;
		}
		List<TrancheNotes> distribution = new ArrayList<>(nombreTranches);
		for (int i = 0; i < nombreTranches; i++) {
			distribution.add(new TrancheNotes(bornes[i], bornes[i + 1], effectifs[i]));
		}
		return List.copyOf(distribution);
	}

	private static String bilanDesNotes(Notes notes) {
		if (notes == null) return "Bilan des notes\nAucune note calculée.\n";
		NumberFormat format = NumberFormat.getNumberInstance(Locale.FRANCE);
		format.setMinimumFractionDigits(2);
		format.setMaximumFractionDigits(2);
		String baremeAffiche = format.format(notes.bareme());
		String seuilAffiche = format.format(notes.bareme() / 2);
		String bilan = """
				Bilan des notes
				Moyenne des notes = %s / %s
				Médiane = %s / %s
				Note minimale = %s / %s
				Note maximale = %s / %s
				Nombre de notes sous %s = %d
				Nombre de notes au-dessus de %s = %d
				""".formatted(format.format(notes.moyenne()), baremeAffiche, format.format(notes.mediane()), baremeAffiche,
				format.format(notes.minimum()), baremeAffiche, format.format(notes.maximum()), baremeAffiche,
				seuilAffiche, notes.sousLeDemiBareme(), seuilAffiche, notes.auDessusDuDemiBareme());
		int auSeuil = notes.auDemiBareme();
		if (auSeuil > 0) bilan += "Nombre de notes égales à " + seuilAffiche + " = " + auSeuil + "\n";
		return bilan;
	}

	private static DistributionPointsParSeconde calculerDistributionPointsParSeconde(List<creerNodeEvaluationEtudiant> analyses) {
		List<GainParSeconde> gains = new ArrayList<>();
		for (creerNodeEvaluationEtudiant analyse : analyses) {
			var attributs = analyse.getAttributs();
			double ratio = StatistiquesEvaluation.calculerPointsParSeconde(attributs.get("pointGagner"),
					attributs.get(creerNodeEvaluationEtudiant.ATTRIBUT_DUREE_EDITION));
			if (Double.isFinite(ratio)) gains.add(new GainParSeconde(analyse, ratio));
		}
		double[] ratios = gains.stream().mapToDouble(GainParSeconde::ratio).sorted().toArray();
		double quartile1 = quantile(ratios, 0.25);
		double mediane = quantile(ratios, 0.50);
		double quartile3 = quantile(ratios, 0.75);
		double borneMinimale = calculerBorneHauteMinimale(quartile1, mediane, quartile3);
		double borneHaute = calculerBorneHauteDesGains(ratios, quartile3, borneMinimale);
		double[] ratiosJusquaBorne = Arrays.stream(ratios).takeWhile(ratio -> ratio <= borneHaute).toArray();
		double moyenne = Arrays.stream(ratiosJusquaBorne).takeWhile(ratio -> ratio < borneHaute).average().orElse(Double.NaN);
		double moyennePourEcartType = Arrays.stream(ratiosJusquaBorne).average().orElse(Double.NaN);
		double variance = Arrays.stream(ratiosJusquaBorne).map(ratio -> {
			double ecart = ratio - moyennePourEcartType;
			return ecart * ecart;
		}).average().orElse(Double.NaN);
		double ecartType = Math.sqrt(variance);
		List<GainParSeconde> gainsEleves = gains.stream().filter(gain -> gain.ratio() > borneHaute)
				.sorted(Comparator.comparingDouble(GainParSeconde::ratio)).toList();
		return new DistributionPointsParSeconde(ratios,
				new PointsParSeconde(quartile1, mediane, quartile3, borneHaute, moyenne, ecartType), gains, gainsEleves);
	}

	private static double calculerBorneHauteMinimale(double quartile1, double mediane, double quartile3) {
		return quartile3 + Math.max(quartile3 - mediane, mediane - quartile1);
	}

	private static double calculerBorneHauteDesGains(double[] ratiosTries, double quartile3, double borneMinimale) {
		if (ratiosTries.length == 0) return Double.NaN;
		double maximum = ratiosTries[ratiosTries.length - 1];
		if (maximum <= borneMinimale) return maximum;

		double[] ecartsTries = new double[ratiosTries.length - 1];
		int nombreEcarts = 0;
		for (int i = 1; i < ratiosTries.length; i++) {
			double precedent = ratiosTries[i - 1];
			if (precedent <= quartile3) continue;

			double suivant = ratiosTries[i];
			double ecart = suivant - precedent;
			if (ecart == 0) continue;
			if (precedent >= borneMinimale && nombreEcarts >= 3) {
				double premierQuartileEcarts = quantile(ecartsTries, nombreEcarts, 0.25);
				double troisiemeQuartileEcarts = quantile(ecartsTries, nombreEcarts, 0.75);
				double seuilEcart = troisiemeQuartileEcarts + 2.5 * (troisiemeQuartileEcarts - premierQuartileEcarts);
				if (ecart > seuilEcart + 4 * Math.ulp(suivant)) return precedent;
			}

			int position = Arrays.binarySearch(ecartsTries, 0, nombreEcarts, ecart);
			if (position < 0) position = -position - 1;
			System.arraycopy(ecartsTries, position, ecartsTries, position + 1, nombreEcarts - position);
			ecartsTries[position] = ecart;
			nombreEcarts++;
		}
		return maximum;
	}

	private static StatistiquesEvaluation preparerStatistiquesFeedback(Notes notes, DistributionPointsParSeconde distribution,
			List<creerNodeEvaluationEtudiant> analyses, int dureeEditionMinimale) {
		List<PointGain> pointsNuage = distribution.gainsParClasseur().stream()
				.map(gain -> new PointGain(gain.ratio(), Double.parseDouble(gain.analyse().getAttributs().get("noteFinale")) == 0))
				.toList();
		PointsParSeconde points = pointsNuage.isEmpty() ? null : distribution.statistiques();
		double gainPourDureeMinimale = points != null && dureeEditionMinimale > 0
				? (double) calculNombrePointEvaluation.calculPointDansToutExercice().total() / dureeEditionMinimale
				: Double.NaN;
		long nombreNotesRameneesAZero = analyses.stream().filter(creerNodeEvaluationEtudiant::aUneNoteRameneeAZero).count();
		return new StatistiquesEvaluation(notes, points, pointsNuage, calculerPlageDureesEditionPenalisees(analyses),
				gainPourDureeMinimale, nombreNotesRameneesAZero);
	}

	private static PlageDureesEdition calculerPlageDureesEditionPenalisees(List<creerNodeEvaluationEtudiant> analyses) {
		java.time.Duration minimum = null;
		java.time.Duration maximum = null;
		for (creerNodeEvaluationEtudiant analyse : analyses) {
			if (!analyse.dureeEditionCourtePenalisee()) continue;
			var duree = StatistiquesEvaluation.lireDureeEdition(
					analyse.getAttributs().get(creerNodeEvaluationEtudiant.ATTRIBUT_DUREE_EDITION));
			if (duree == null) continue;
			if (minimum == null || duree.compareTo(minimum) < 0) minimum = duree;
			if (maximum == null || duree.compareTo(maximum) > 0) maximum = duree;
		}
		return minimum == null ? null : new PlageDureesEdition(minimum, maximum);
	}

	private static String bilanDesPointsParSeconde(DistributionPointsParSeconde distribution, int nombreRemises) {
		PointsParSeconde statistiques = distribution.statistiques();
		double[] ratios = distribution.ratiosTries();
		StringBuilder bilan = new StringBuilder("Bilan des points gagnés par seconde d’édition\n")
				.append("Calcul = points gagnés avant pénalité / durée d’édition enregistrée en secondes\n")
				.append("Remises incluses = ").append(ratios.length).append('\n')
				.append("Remises sans ratio exploitable = ").append(nombreRemises - ratios.length).append('\n');
		if (ratios.length == 0) return bilan.append("Aucun ratio calculable.\n\n").toString();

		List<GainParSeconde> gainsEleves = distribution.gainsEleves();
		NumberFormat format = NumberFormat.getNumberInstance(Locale.FRANCE);
		format.setMinimumFractionDigits(3);
		format.setMaximumFractionDigits(3);
		double ecartInterquartile = statistiques.quartile3() - statistiques.quartile1();
		String formuleBorne = "";
		if (ecartInterquartile > 0) {
			double coefficient = (statistiques.borneHaute() - statistiques.quartile3()) / ecartInterquartile;
			formuleBorne = " (Q3 + " + NumberFormat.getNumberInstance(Locale.FRANCE).format(coefficient)
					+ " × écart interquartile)";
		}
		double borneMinimale = calculerBorneHauteMinimale(statistiques.quartile1(), statistiques.mediane(), statistiques.quartile3());
		String moyenne = Double.isFinite(statistiques.moyenne()) ? format.format(statistiques.moyenne()) + " pt/s" : "Non calculable";
		String methodeBorne = gainsEleves.isEmpty() ? "maximum observé faute d’un écart inhabituel retenu"
				: "début du premier écart inhabituel parmi les vitesses au-dessus de Q3";
		bilan.append("""
				Minimum = %s pt/s
				Premier quartile (Q1) = %s pt/s
				Médiane = %s pt/s
				Troisième quartile (Q3) = %s pt/s
				Moyenne = %s
				Écart-type = %s pt/s
				Maximum = %s pt/s
				Vitesse minimale pour retenir un écart = %s pt/s
				Borne haute indicative%s = %s pt/s
				Méthode = %s
				Remises au-dessus de la borne haute = %d
				""".formatted(format.format(ratios[0]), format.format(statistiques.quartile1()), format.format(statistiques.mediane()),
				format.format(statistiques.quartile3()), moyenne,
				format.format(statistiques.ecartType()), format.format(ratios[ratios.length - 1]),
				format.format(borneMinimale), formuleBorne, format.format(statistiques.borneHaute()), methodeBorne, gainsEleves.size()));
		if (!gainsEleves.isEmpty()) {
			bilan.append("Écart retenu = ").append(format.format(statistiques.borneHaute())).append(" → ")
					.append(format.format(gainsEleves.get(0).ratio())).append(" pt/s\n");
		}
		ajouterListeDesGains(bilan, gainsEleves, format);
		return bilan.append('\n').toString();
	}

	private static String bilanDesDureesSousLeMinimum(List<creerNodeEvaluationEtudiant> analyses, int seuilSecondes) {
		java.time.Duration seuil = java.time.Duration.ofSeconds(seuilSecondes);
		List<DureeEditionEtudiant> dureesCourtes = new ArrayList<>();
		for (creerNodeEvaluationEtudiant analyse : analyses) {
			var duree = StatistiquesEvaluation.lireDureeEdition(
					analyse.getAttributs().get(creerNodeEvaluationEtudiant.ATTRIBUT_DUREE_EDITION));
			if (duree != null && duree.compareTo(seuil) < 0) {
				dureesCourtes.add(new DureeEditionEtudiant(analyse.getAttributs().get("nomEtudiant"), duree));
			}
		}
		dureesCourtes.sort(Comparator.comparing(DureeEditionEtudiant::duree));
		StringBuilder bilan = new StringBuilder("Étudiants sous la durée d’édition minimale (")
				.append(seuilSecondes).append(" s) = ").append(dureesCourtes.size()).append('\n');
		for (DureeEditionEtudiant etudiant : dureesCourtes) {
			bilan.append("  ").append(etudiant.nom()).append(" — ")
					.append(StatistiquesEvaluation.formaterDureeEdition(etudiant.duree())).append('\n');
		}
		return bilan.append('\n').toString();
	}

	private static String bilanDesPenalitesEdition(List<creerNodeEvaluationEtudiant> analyses) {
		List<GainParSeconde> gainsPenalises = analyses.stream()
				.filter(creerNodeEvaluationEtudiant::dureeEditionCourtePenalisee)
				.map(analyse -> new GainParSeconde(analyse, StatistiquesEvaluation.calculerPointsParSeconde(
						analyse.getAttributs().get("pointGagner"),
						analyse.getAttributs().get(creerNodeEvaluationEtudiant.ATTRIBUT_DUREE_EDITION))))
				.sorted(Comparator.comparingDouble(GainParSeconde::ratio)).toList();
		StringBuilder bilan = new StringBuilder("Remises mises à zéro pour durée d’édition courte ou vitesse de gain élevée = ")
				.append(gainsPenalises.size()).append('\n');
		NumberFormat format = NumberFormat.getNumberInstance(Locale.FRANCE);
		format.setMinimumFractionDigits(3);
		format.setMaximumFractionDigits(3);
		ajouterListeDesGains(bilan, gainsPenalises, format);
		return bilan.append('\n').toString();
	}

	private static void ajouterListeDesGains(StringBuilder bilan, List<GainParSeconde> gains, NumberFormat format) {
		for (int i = gains.size() - 1; i >= 0; i--) {
			GainParSeconde gain = gains.get(i);
			bilan.append("  ").append(gain.analyse().getAttributs().get("nomEtudiant"));
			if (Double.isFinite(gain.ratio())) {
				bilan.append(" — ").append(format.format(gain.ratio())).append(" pt/s");
			}
			bilan.append('\n');
		}
	}

	private static double quantile(double[] valeursTriees, double proportion) {
		return quantile(valeursTriees, valeursTriees.length, proportion);
	}

	private static double quantile(double[] valeursTriees, int nombreValeurs, double proportion) {
		if (nombreValeurs == 0) return Double.NaN;
		double position = proportion * (nombreValeurs - 1);
		int indice = (int) position;
		double bas = valeursTriees[indice];
		double haut = valeursTriees[Math.min(indice + 1, nombreValeurs - 1)];
		return bas + (position - indice) * (haut - bas);
	}

	private static String bilanDesMessages(int nombreEtudiants, Map<TypeAvertissement, Integer> nombreMessages) {
		StringBuilder bilan = new StringBuilder("Nombre d’étudiants avec au moins un message sous la note = ")
				.append(nombreEtudiants).append('\n');
		for (TypeAvertissement avertissement : TypeAvertissement.values()) {
			bilan.append("Nombre de messages « ").append(avertissement.libelle()).append(" » = ")
					.append(nombreMessages.getOrDefault(avertissement, 0)).append('\n');
		}
		return bilan.toString();
	}

	private static String bilanDesReperes(List<creerNodeEvaluationEtudiant> analyses) {
		StatistiquesReperes statistiques = new StatistiquesReperes();
		for (creerNodeEvaluationEtudiant analyse : analyses) {
			for (node resultat : analyse.retourneAllEnfants("resultat")) {
				statistiques.ajouterResultat(resultat.getAttributs()::get);
			}
		}
		var reperes = statistiques.bilans();
		if (reperes.isEmpty()) return "";

		StringBuilder bilan = new StringBuilder("Bilan par repère\n");
		for (var repere : reperes) {
			long reussites = repere.reussites();
			long echecs = repere.total() - reussites;
			bilan.append(repere.nom()).append(" = ").append(reussites).append(reussites <= 1 ? " réussite sur " : " réussites sur ")
					.append(repere.total()).append(" (").append(repere.taux()).append("), ")
					.append(echecs).append(echecs <= 1 ? " échec\n" : " échecs\n");
		}
		return bilan.append('\n').toString();
	}

	private static String dateModificationAnterieure(node historique, Instant debutControle) {
		for (node modification : historique.retourneAllEnfants("office:change-info")) {
			String valeur = valeurMeta(modification, "dc:date");
			Instant date = formatDateWriter.lireDateHeureODF(valeur);
			if (date != null && date.isBefore(debutControle)) return valeur;
		}
		return null;
	}

	private static void ajouterCopiePourComparaison(Map<DateEtGenerateur, List<Copie>> groupes,
			boolean avecHistorique, creerNodeEvaluationEtudiant analyse) {
		var attributs = analyse.getAttributs();
		String date = attributs.getOrDefault(creerNodeEvaluationEtudiant.ATTRIBUT_DATE_CREATION, "");
		String generateur = attributs.getOrDefault(creerNodeEvaluationEtudiant.ATTRIBUT_GENERATEUR, "");
		String dureeEdition = attributs.getOrDefault(creerNodeEvaluationEtudiant.ATTRIBUT_DUREE_EDITION, "");
		if (date.isEmpty() || DATE_CREATION_NULLE.matcher(date).matches() || generateur.isEmpty() || dureeEdition.isEmpty()) return;

		try {
			if (!DatatypeConstants.DATETIME.equals(DUREES_ODF.newXMLGregorianCalendar(date).getXMLSchemaType())) return;
			Duration duree = DUREES_ODF.newDuration(dureeEdition);
			double total = Double.parseDouble(analyse.getAttributs().get("nbrPointTotal"));
			if (duree.getSign() < 0 || total <= 0) return;
			double bareme = Double.parseDouble(analyse.getAttributs().get("bareme"));
			double points = Double.parseDouble(analyse.getAttributs().get("pointGagner"));
			double progression = calculNotesProgression.lireCoefficient(attributs.get(creerNodeEvaluationEtudiant.ATTRIBUT_PROGRESSION));
			double note = creerNodeEvaluationEtudiant.calculNoteFinale(bareme, points, total, progression, false);
			if (Double.isFinite(note)) {
				groupes.computeIfAbsent(new DateEtGenerateur(date, generateur), cle -> new ArrayList<>())
						.add(new Copie(analyse, duree, note, avecHistorique));
			}
		} catch (IllegalArgumentException | IllegalStateException e) {
			// Les métadonnées inexploitables ne permettent pas cette comparaison.
		}
	}

	private static void signalerFichiersIdentiques(Map<DateEtGenerateur, List<Copie>> groupes) {
		for (List<Copie> copies : groupes.values()) {
			for (int i = 0; i < copies.size(); i++) {
				Copie premiere = copies.get(i);
				for (int j = i + 1; j < copies.size(); j++) {
					Copie seconde = copies.get(j);
					if (premiere.avecHistorique() && seconde.avecHistorique()) continue;
					double margeArrondi = Math.ulp(Math.max(Math.abs(premiere.note()), Math.abs(seconde.note())));
					if (Math.abs(premiere.note() - seconde.note()) > ECART_NOTE_MAXIMAL + margeArrondi) continue;
					if (premiere.duree().compare(seconde.duree().add(ECART_DUREE_MAXIMAL)) <= DatatypeConstants.EQUAL
							&& seconde.duree().compare(premiere.duree().add(ECART_DUREE_MAXIMAL)) <= DatatypeConstants.EQUAL) {
						premiere.analyse().addAttribut(creerNodeEvaluationEtudiant.ATTRIBUT_FICHIER_IDENTIQUE, "true");
						seconde.analyse().addAttribut(creerNodeEvaluationEtudiant.ATTRIBUT_FICHIER_IDENTIQUE, "true");
					}
				}
			}
		}
	}

	private static void signalerMetadonnees(node document, boolean metaXmlPresent, creerNodeEvaluationEtudiant analyse,
			int dureeEditionMinimale, int dureeEvaluation) {
		if (!metaXmlPresent) {
			analyse.addAttribut(creerNodeEvaluationEtudiant.ATTRIBUT_META_XML_ABSENT, "true");
			return;
		}

		node meta = document.retourneFirstEnfant("office:document-meta");
		String date = valeurMeta(meta, "meta:creation-date");
		String dureeEdition = valeurMeta(meta, "meta:editing-duration");
		analyse.addAttribut(creerNodeEvaluationEtudiant.ATTRIBUT_GENERATEUR, valeurMeta(meta, "meta:generator"));
		analyse.addAttribut(creerNodeEvaluationEtudiant.ATTRIBUT_DUREE_EDITION, dureeEdition);
		analyse.addAttribut(creerNodeEvaluationEtudiant.ATTRIBUT_NOMBRE_REVISIONS, valeurMeta(meta, "meta:editing-cycles"));
		analyse.addAttribut(creerNodeEvaluationEtudiant.ATTRIBUT_DATE_CREATION, date);
		if (DATE_CREATION_NULLE.matcher(date).matches()) {
			analyse.addAttribut(creerNodeEvaluationEtudiant.ATTRIBUT_DATE_CREATION_NULLE, "true");
		}
		if ("openpyxl".equalsIgnoreCase(valeurMeta(meta, "meta:initial-creator"))) {
			analyse.addAttribut(creerNodeEvaluationEtudiant.ATTRIBUT_CREATEUR_OPENPYXL, "true");
		}
		if (dureeEditionCourte(dureeEdition, dureeEditionMinimale)) {
			analyse.addAttribut(creerNodeEvaluationEtudiant.ATTRIBUT_DUREE_EDITION_COURTE, "true");
		}
		ajusterProgressionPourDuree(dureeEdition, dureeEvaluation, analyse);
	}

	private static void ajusterProgressionPourDuree(String dureeEdition, int dureeEvaluation,
			creerNodeEvaluationEtudiant analyse) {
		if (dureeEvaluation <= 0 || dureeEdition.isEmpty()) return;
		try {
			java.time.Duration depassement = java.time.Duration.parse(dureeEdition).minusMinutes(dureeEvaluation);
			if (depassement.isNegative() || depassement.isZero()) return;
			double secondes = depassement.getSeconds() + depassement.getNano() / 1_000_000_000.0;
			double progression = calculNotesProgression.lireCoefficient(
					analyse.getAttributs().get(creerNodeEvaluationEtudiant.ATTRIBUT_PROGRESSION));
			double progressionAjustee = progression + 0.1 * (secondes / 60);
			analyse.addAttribut(creerNodeEvaluationEtudiant.ATTRIBUT_PROGRESSION_AJUSTEE, Double.toString(progressionAjustee));
		} catch (DateTimeParseException | ArithmeticException e) {
			// La durée enregistrée n'est pas exploitable pour ce calcul.
		}
	}

	private static String valeurMeta(node meta, String nom) {
		node propriete = meta == null ? null : meta.retourneFirstEnfant(nom);
		return propriete == null ? "" : propriete.getContenuAvecTousLesContenusDesEnfants().strip();
	}

	private static boolean dureeEditionCourte(String valeur, int seuilSecondes) {
		if (seuilSecondes <= 0 || valeur.isBlank()) return false;
		try {
			Duration duree = DUREES_ODF.newDuration(valeur);
			Duration seuil = DUREES_ODF.newDuration("PT" + seuilSecondes + "S");
			return duree.getSign() >= 0 && duree.compare(seuil) == DatatypeConstants.LESSER;
		} catch (IllegalArgumentException e) {
			return false;
		}
	}
	


	public static boolean saveCSV(String filePath, StringBuilder content) {
		String path = filePath + "/ensembleResultats.csv";		
	    try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
	        writer.write(content.toString()); // Écrit le contenu dans le fichier
	        System.out.println("✅ Fichier CSV sauvegardé avec succès : " + filePath);
	        return true;
	    } catch (IOException e) {
	        System.err.println("❌ Erreur lors de la sauvegarde du fichier CSV : " + e.getMessage());
	        e.printStackTrace(); // Affiche la trace de l'erreur pour le débogage
	        return false;
	    }
	}
	
	
	/**
	 * Ecriture du fichier CSV  sans vérification.<br>
	 * Mais avec rechercher des identifiants des étudiants.<br>
	 * @param ana
	 * @param verif
	 * @param nodeCVS
	 * @param verification
	 * @throws IOException
	 */
	public static void ecritureCSV(node ana, node nodeCVS, node setting) throws IOException {
		
		String separator =";"; //valeur par défaut du séparteur
		Charset encoding = StandardCharsets.UTF_8; //valeur par défaut
		String champMoodleEmail = "adresse";
		String champMoodleNumeroEtudiant = "identification";
		String champPrenom = "prenom";
		String champNom= "nom";
		
		if(commandes.nodeCSV==null) return ;
		
			node csv = commandes.nodeCSV;
			if(csv.getAttributs().get("separator")!=null)separator = csv.getAttributs().get("separator");
			if(csv.getAttributs().get("encoding")!=null) {
				if(csv.getAttributs().get("encoding").equals("UFT-8")) encoding = StandardCharsets.UTF_8;
				if(csv.getAttributs().get("encoding").equals("ISO-8859-1")) encoding = StandardCharsets.ISO_8859_1;
				if(csv.getAttributs().get("encoding").equals("US-ASCII")) encoding = StandardCharsets.US_ASCII;
				if(csv.getAttributs().get("encoding").equals("UTF-16")) encoding = StandardCharsets.UTF_16;
				if(csv.getAttributs().get("encoding").equals("UTF-16BE")) encoding = StandardCharsets.UTF_16BE;
				if(csv.getAttributs().get("encoding").equals("UTF-16LE")) encoding = StandardCharsets.UTF_16LE;
				if(csv.getAttributs().get("email")!=null) champMoodleEmail=csv.getAttributs().get("email");
				if(csv.getAttributs().get("id")!=null) champMoodleNumeroEtudiant=csv.getAttributs().get("id");
				if(csv.getAttributs().get("firstname")!=null) champPrenom=csv.getAttributs().get("firstname");
				if(csv.getAttributs().get("name")!=null) champNom=csv.getAttributs().get("name");
			}

		
		Date aujourdhui = new Date();
		Path outputFilePath = Paths.get(commandes.path + "/DateLong" + aujourdhui.getTime()+ "-Notes.csv");
		if(commandes.fourniDossierDestination) outputFilePath = Paths.get(commandes.path +"/"+ commandes.path + "/DateLong" + aujourdhui.getTime()+ "-Notes.csv");
		
		if(!commandes.fourniDossierDestination) System.out.println(commandes.path +"\\DateLong" + aujourdhui.getTime()+ "-Notes.csv");
		if(commandes.fourniDossierDestination) System.out.println(commandes.path +"\\"+ commandes.path + "\\DateLong" + aujourdhui.getTime()+ "-Notes.csv");
		
		BufferedWriter  fichier = Files.newBufferedWriter(outputFilePath, encoding);
		fichier.write("prénom nom"+separator+"email"+separator+"identifiant"+separator+"note\n");
		
		for (int i = 0 ; i < ana.getEnfants().size() ; i++) {
			node resultat = ana.getEnfants().get(i);
			String identification = resultat.getAttributs().get("nomEtudiant");
			String mail = "-";
			String numeroEtudiant = "-";
			double bareme = Double.parseDouble(resultat.getAttributs().get("bareme"));
			double nbrPointTotal = Double.parseDouble(resultat.getAttributs().get("nbrPointTotal"));
			double pointGagner = Double.parseDouble(resultat.getAttributs().get("pointGagner"));
			double progression = calculNotesProgression.lireCoefficient(resultat.getAttributs().get(creerNodeEvaluationEtudiant.ATTRIBUT_PROGRESSION));
			double note = creerNodeEvaluationEtudiant.calculNoteFinale(
					resultat.getAttributs()::get, bareme, pointGagner, nbrPointTotal, progression);
			
			//** rechercher les correspondances avec le prénom et le nom de l'étudiant
			//** correction des noms ayant des " - - " ou "- -" en "--"
			if(identification.contains(" - - ")) identification = identification.replaceAll(" - - ", "--");
			if(identification.contains("- -")) identification = identification.replaceAll("- -", "--");
			if(identification.contains(" - ")) identification = identification.replaceAll(" - ", "-");
			String[] ident = identification.split(" "); //séparateur entre le prénom et le nom par un espace
			node A=null;
			if(ident.length==2) {
				A = retourneNodeByNameAttributValuePourPrenomNom(nodeCVS, "student", champPrenom, ident[0], champNom, ident[1]);
				if(A!=null) {
					mail = A.getAttributs().get("\"" + champMoodleEmail + "\"");
					if(mail==null) mail = A.getAttributs().get("'"+ champMoodleEmail +"'");
					if(mail==null) mail = A.getAttributs().get(champMoodleEmail);
					numeroEtudiant = A.getAttributs().get("\"" + champMoodleNumeroEtudiant + "\"");
					if(numeroEtudiant==null) numeroEtudiant = A.getAttributs().get("'" + champMoodleNumeroEtudiant + "'");
					if(numeroEtudiant==null) numeroEtudiant = A.getAttributs().get(champMoodleNumeroEtudiant);
				}
			}
			if(ident.length==3) {
				A = retourneNodeByNameAttributValuePourPrenomNom(nodeCVS, "student", champPrenom, "\"" + ident[0] + " " + ident[1] +"\"", champNom, ident[2]);
				if(A!=null) {
					mail = A.getAttributs().get("\"" + champMoodleEmail + "\"");
					if(mail==null) mail = A.getAttributs().get("'"+ champMoodleEmail +"'");
					if(mail==null) mail = A.getAttributs().get(champMoodleEmail);
					numeroEtudiant = A.getAttributs().get("\"" + champMoodleNumeroEtudiant + "\"");
					if(numeroEtudiant==null) numeroEtudiant = A.getAttributs().get("'" + champMoodleNumeroEtudiant + "'");
					if(numeroEtudiant==null) numeroEtudiant = A.getAttributs().get(champMoodleNumeroEtudiant);
				} 
				if(A==null) {
					A = retourneNodeByNameAttributValuePourPrenomNom(nodeCVS, "student", champPrenom, ident[0], champNom, "\"" +ident[1] + " " + ident[2] + "\"");
					if(A!=null) {
						mail = A.getAttributs().get("\"" + champMoodleEmail + "\"");
						if(mail==null) mail = A.getAttributs().get("'"+ champMoodleEmail +"'");
						if(mail==null) mail = A.getAttributs().get(champMoodleEmail);
						numeroEtudiant = A.getAttributs().get("\"" + champMoodleNumeroEtudiant + "\"");
						if(numeroEtudiant==null) numeroEtudiant = A.getAttributs().get("'" + champMoodleNumeroEtudiant + "'");
						if(numeroEtudiant==null) numeroEtudiant = A.getAttributs().get(champMoodleNumeroEtudiant);
					}
				}
			}
			if(ident.length==4) {
				A = retourneNodeByNameAttributValuePourPrenomNom(nodeCVS, "student", champPrenom, ident[0], champNom, "\"" + ident[1] + " " + ident[2] + " " + ident[3] + "\"");
				if(A!=null) {
					mail = A.getAttributs().get("\"" + champMoodleEmail + "\"");
					if(mail==null) mail = A.getAttributs().get("'"+ champMoodleEmail +"'");
					if(mail==null) mail = A.getAttributs().get(champMoodleEmail);
					numeroEtudiant = A.getAttributs().get("\"" + champMoodleNumeroEtudiant + "\"");
					if(numeroEtudiant==null) numeroEtudiant = A.getAttributs().get("'" + champMoodleNumeroEtudiant + "'");
					if(numeroEtudiant==null) numeroEtudiant = A.getAttributs().get(champMoodleNumeroEtudiant);
				} 
				if(A==null) {
					A = retourneNodeByNameAttributValuePourPrenomNom(nodeCVS, "student", champPrenom, "\"" + ident[0] + " " + ident[1] +"\"", champNom, "\"" + ident[2] + " " + ident[3] + "\"");
					if(A!=null) {
						mail = A.getAttributs().get("\"" + champMoodleEmail + "\"");
						if(mail==null) mail = A.getAttributs().get("'"+ champMoodleEmail +"'");
						if(mail==null) mail = A.getAttributs().get(champMoodleEmail);
						numeroEtudiant = A.getAttributs().get("\"" + champMoodleNumeroEtudiant + "\"");
						if(numeroEtudiant==null) numeroEtudiant = A.getAttributs().get("'" + champMoodleNumeroEtudiant + "'");
						if(numeroEtudiant==null) numeroEtudiant = A.getAttributs().get(champMoodleNumeroEtudiant);
					}
				}
				if(A==null) {
					A = retourneNodeByNameAttributValuePourPrenomNom(nodeCVS, "student", champPrenom, "\"" + ident[0] + " " + ident[1] + ident[2] + "\"", champNom, ident[3]);
					if(A!=null) {
						mail = A.getAttributs().get("\"" + champMoodleEmail + "\"");
						if(mail==null) mail = A.getAttributs().get("'"+ champMoodleEmail +"'");
						if(mail==null) mail = A.getAttributs().get(champMoodleEmail);
						numeroEtudiant = A.getAttributs().get("\"" + champMoodleNumeroEtudiant + "\"");
						if(numeroEtudiant==null) numeroEtudiant = A.getAttributs().get("'" + champMoodleNumeroEtudiant + "'");
						if(numeroEtudiant==null) numeroEtudiant = A.getAttributs().get(champMoodleNumeroEtudiant);
					}
				}
			}
			
			
			fichier.write(identification + separator + mail + separator + numeroEtudiant + separator + String.valueOf(note) + "\n");
			

		}
		fichier.close();
		
		commandes.message.append("\n");
		commandes.message.append("*-***********************");
		commandes.message.append("\n");
		commandes.message.append("\nLe fichier au format CSV a été généré.");
		commandes.message.append("\n" + outputFilePath.toString());
		commandes.message.append("\n");
		commandes.message.append("*************************");
	}
	
	
	
	/**
	 * Traitement de la durée d'édition.<br>
	 * <br>
	 * @param dureeEdition
	 * @return
	 */
	public static String traitementDureeEdition(String dureeEdition) {
		dureeEdition = dureeEdition.replace("P", "");
		dureeEdition = dureeEdition.replace("D", " j ");
		dureeEdition = dureeEdition.replace("T", " ");
		dureeEdition = dureeEdition.replace("H", " h ");
		dureeEdition = dureeEdition.replace("M", " min ");
		dureeEdition = dureeEdition.replace("S", " s");
		return dureeEdition;
	}
	
	/**
	 * Remplace la virgule par un point.<br>
	 * <br>
	 * @param note
	 * @return
	 */
	@SuppressWarnings("unused")
	private static String traitementNote(String note) {
		if(note==null) return note;
		note = note.replace(",", ".");
		return note;
	}
	
	private static node retourneNodeByNameAttributValuePourPrenomNom(node nod ,String nameNode, String nameAttrib1, String prenom, String nameAttrib2, String nom) {
		
		if(nod==null) return null;
		if(nameNode==null) return null;
		if(nameNode.isEmpty()) return null;
 		if(prenom==null) return null;
		if(prenom.isEmpty()) return null;
		if(nameAttrib1==null) return null;
		if(nom==null) return null;
		if(nom.isEmpty()) return null;
		if(nameAttrib2==null) return null;
		
		prenom = NetTexte(prenom);
		nom = NetTexte(nom);
		
		if(nom.contains(" - - ")) nom = nom.replaceAll(" - - ", "--");
		if(nom.contains("- -")) nom = nom.replaceAll("- -", "--");
		if(nom.contains(" - ")) nom = nom.replaceAll(" - ", "-");
		
		node NewNode = null;
		if(nod.getNameNode().equals(nameNode)) {
			if(nod.getAttributs().get(nameAttrib1)!=null && nod.getAttributs().get(nameAttrib2)!=null) {
				if(NetTexte(nod.getAttributs().get(nameAttrib1)).equals(prenom) && NetTexte(nod.getAttributs().get(nameAttrib2)).equals(nom) ) {
						return nod;
				}
			}
		}
		if(nod.getEnfants().size()>0) {
			for(int i = 0 ; i < nod.getEnfants().size() ; i++) {
				NewNode = retourneNodeByNameAttributValuePourPrenomNom(nod.getEnfants().get(i), nameNode, nameAttrib1, prenom, nameAttrib2, nom ) ;
				if (NewNode !=null) return NewNode;
			}
		}
	
		return NewNode;
	}



	
	/**
	 * Supprime les carcatères spéciaux, la pontuaction, tous les espaces, et les chiffres<br>
	 * Bascule  le texte en minuscule.<br>
	 * @param Le texte qui doit être nettoyé.
	 * @return Le texte nettoyé.
	 */
	private static String NetTexte(String A) {
	    if (A != null) {
	        // Convertir en minuscules et enlever les espaces en début et fin
	        A = A.toLowerCase().trim();
	
	        // Enlever les entités HTML
	        A = A.replace("&apos;", "").replace("&quot;", "")
	                .replace("&nbsp;", "").replace("&lt;", "")
	                .replace("&gt;", "").replace("&amp;", "")
	                .replace("&copy;", "").replace("&reg;", "")
	                .replace("&euro;", "");
	
	        // Utiliser StringBuilder pour une meilleure performance
	        StringBuilder sb = new StringBuilder();
	        Pattern pt = Pattern.compile("[a-z0-9]"); // garder uniquement les lettres et chiffres
	        Matcher match = pt.matcher(A);
	        
	        // Ajouter les caractères valides au StringBuilder
	        while (match.find()) {
	            sb.append(match.group());
	        }
	
	        // Supprimer les chiffres
	        String result = sb.toString().replaceAll("[0-9]", "");
	
	        return result;
	    }
	    return A;
	}
	


	
}









			//**********************************
			//** Analyse des fichiers student **
			//**********************************
//			if(commandes.analyse||commandes.ecritNodeAnalyse) {
//				
//				
//				
//				
//					Run.ecritureNodeEnXML(nodStudent, "fichier student","",false,""); //écriture du node nodStudent de l'étudiant
//					node ana = analyseFichier.analyse(nodStudent, commandes.sujet, i, a, txt,texteAfficher);
//					try {
//						Run.ecritureNodeEnXML(ana, "analyse", commandes.path, Run.TypeFile.Verif);
//					} catch (IOException e1) {
//						// TODO Auto-generated catch block
//						e1.printStackTrace();
//					}
//					//**************************************************
//					//** Ecriture des fichiers d'analyse des students **
//					//**************************************************
//					if(commandes.ecritNodeAnalyse) {
//						
//					
//						
//						try {
//							Run.ecritureNodeEnXML(ana, "nodana"+ana.retourneFirstEnfantsByName("ouverture").getAttributs().get("dossier"),commandes.path,Run.TypeFile.Analyse);
//						} catch (IOException e) {
//							e.printStackTrace();
//						}
//					}
//					
//					//****************************
//					//** Création des feedbacks **
//					//****************************
//					if(!commandes.sansFeeback&&!commandes.ecritNodeAnalyse) {
//						if(!commandes.zipfeedback) {
//							//feedback(ana, verif); //classique directement dans le répertoire
//							try {
////								feedbacks.feedback(ana,verif, false,false);
//							} catch (IOException e) {
//								e.printStackTrace();
//							} catch (ParseException e) {
//								e.printStackTrace();
//							}
//						}
//						if(commandes.zipfeedback) { // Dans une archive pour Moodle
//							try {
////								a.AddStreamToZip(feedbacks.feedback(ana, verif, true,false), meptl.retourneLeNomDuFeedback(a.getLectDossiers().getEC().getListeNomFichierFeedBack().get(i),ana, verif),commandes.analyse_size,commandes.analyse_nameZip);						
//								// Modification imposé par Moodle 4
//								if(commandes.fichierStudentMoodle) {
////									a.AddStreamToZip(feedbacks.feedback(ana, verif, true,false), meptl.retourneLeNomDuFeedbackMoodle4(a.getLectDossiers().getEC().getListeFichierodt().get(i),ana, verif),commandes.analyse_size,commandes.analyse_nameZip);
//								}else {
////									String nomFichiermoodle4 = a.getLectDossiers().getEC().getListeNomFichierFeedBack().get(i)+"_"+a.getLectDossiers().getEC().getListeFichierodt().get(i);
////									a.AddStreamToZip(feedbacks.feedback(ana, verif, true,false), meptl.retourneLeNomDuFeedbackMoodle4(nomFichiermoodle4,ana, verif),commandes.analyse_size,commandes.analyse_nameZip);
//								}
//								
//							} catch (ZipException e) {
//								e.printStackTrace();
//							} catch (IOException e) {
//								e.printStackTrace();
//							} catch (ParseException e) {
//								e.printStackTrace();
//							}
//						}
//					}
//
//					********************************************************************************
//					** Ajoute au node ensembleanalyse lorsque -csv file.csv ou -verifcsv file.scv **
//					********************************************************************************
//					if(commandes.ecritNoteCSV) ensembleanalyse.addNode(ana);
//					
					//*********************************************************
					//** Message dans la console sur l'analyse de l'étudiant **
					//*********************************************************
//					commandes.message.append(meptl.messageSystem(ana).toString());
//			}
//		}
//		
//
//		
//		//*****************************************************
//		//** Exportation au format CSV  si -csv ou -verifcsv **
//		//*****************************************************
//		if(commandes.ecritNoteCSV && !commandes.fourniCSV) {
//			if(!commandes.verifHisto2)
//				try {
//					meptl.ecritureCSV(ensembleanalyse);
//				} catch (IOException e) {
//					e.printStackTrace();
//				}
//			if(commandes.verifHisto2)
//				try {
//					meptl.ecritureCSV(ensembleanalyse,verif,a,commandes.sujet.retourneFirstEnfantsByName("setting"));
//				} catch (IOException e) {
//					e.printStackTrace();
//				}
//		}
//		
//		//***********************************************************************
//		//** Exportation au format CSV  si -csv file.csv ou -verifcsv file.csv **
//		//***********************************************************************
//		if(commandes.ecritNoteCSV && commandes.fourniCSV) {
//			try {
//				meptl.ecritureCSV(ensembleanalyse,verif,a,commandes.nodeCSV, commandes.sujet.retourneFirstEnfantsByName("setting"));
//			} catch (IOException e) {
//				e.printStackTrace();
//			}
//			//a.ecritureNodeEnXML(ensembleanalyse, "ensembleAnalyse"); //écriture du node de l'étudiant
//		}
//		
//		//**************************************
//		//** Mise à jour du fichier d'analyse **
//		//**************************************
//		if(commandes.MAJFichierAnalyse||commandes.MAJnameAnalysisFile) {
//			try {
//				verificationFichierAnalyse_node_commandesSujet.MiseAJourFichierAnalyse();
//			} catch (CloneNotSupportedException | IOException e) {
//				e.printStackTrace();
//			}
//			verificationFichierAnalyse_node_commandesSujet.messagMiseAJourFichierAnalyseAprèsAnalyse();
//		}
//		
//		txt.setContentType("text/html");
//		txt.setText(commandes.message.toString());
//		
//	}
	
