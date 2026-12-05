package evaluer;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.JEditorPane;
import javax.xml.datatype.DatatypeConstants;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.Duration;
import javax.xml.parsers.ParserConfigurationException;

import org.xml.sax.SAXException;

import AnalyseCalc.Classeur2;
import calc.Student;
import calc.commandes;
import calcul.calculIntervalleBaremeABCDE;
import calcul.enumerations;
import calcul.enumerations.typeFichier;
import fenetres.baliseStyle;
import outils.feedback2;
import xml.EnsembleFichiers;
import xml.LecturesDossiers;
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
	

	public evaluerLesFichiersEtudiants(JEditorPane txt) {
		commandes.analyse=true;
		this.txt=txt;
		this.txt.setContentType("text/plain");
	}
	
	
	@Override
	public synchronized void run() {
		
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
		
		if(commandes.zipfeedback) {
			commandes.message.append("<p>Les feedbacks sont dans une archive ou des archives ZIP dans le dossier contenant les fichiers des étudiants.</p>");	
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
		boolean[] historiquesDisponibles = new boolean[nbClasseur];
		String NbFichiers = String.valueOf(nbClasseur);
		commandes.analyse_Nbre_Fichier_Student = nbClasseur;
		commandes.message.append("<br>");
		commandes.message.append("<p>Nombre de fichier à analyser et à évaluer : " + NbFichiers + "</p>");
		commandes.message.append("<br>");
		commandes.message.append("<hr>");
		
		//***************************************
		//** -verif ou -use file.xml -verifcsv **
		//***************************************
		if(commandes.verifHisto || verifierCorrespondances) {
			node verification = new node();
			verification.setNameNode("verification");
			LecturesDossiers.getEC();
			verification.getAttributs().put("nombre_fichier", String.valueOf(EnsembleFichiers.getListeFichierods().size()));
			for(int i = 0 ; i < nbClasseur ; i++) {
				txt.setText("\nChargement de l'historique du fichier n° " + String.valueOf(i) +" par comparaison avec les "+ String.valueOf(nbClasseur-1) + " autres fichiers");
								
				new transformeXLMtoNode(EnsembleFichiers.getListeContentTableur().get(i),false,null);//Run.XMLContent(a.getLectDossiers().getEC().getListeContentWriter().get(i));
				node nod = transformeXLMtoNode.getNodeRoot();
				
				new transformeXLMtoNode(EnsembleFichiers.getListeHistoriqueTableur().get(i),false,null);//Run.XMLContent(a.getLectDossiers().getEC().getListeContentWriter().get(i));
				node nodHisto = transformeXLMtoNode.getNodeRoot();
				
				node nodStudent = Student.LectureFichierEtudiantPourVerification(nod,nodHisto,i);
				historiquesDisponibles[i] = nodHisto.retourneAllEnfants("table:tracked-changes")
						.stream().anyMatch(node::isHasEnfant);
				verification.addEnfant(nodStudent);
			}
			
//			verification.saveNodeEnXMLinNewFile("histo", commandes.pathApp);
			
			//a.ecritureNodeEnXML(verification, "VerificationHistorique","",false); //écriture du node de l'étudiant
			txt.setText("\nRecherche des concordances temporelles et d'auteur dans l'historique des modifications des " + nbClasseur + " fichiers."
					+ "\nPatientez, cela peut prendre quelques secondes ou minutes.");
			
			//********************************
			//** Ecriture du node verif.xml **
			try {
				node verif = new verificationHistorique(verification,txt).getVerif();
				verif.saveNodeEnXMLinNewFile("Verif", commandes.pathApp);
			} catch (ParseException | CloneNotSupportedException e) {
				e.printStackTrace();
			} //écriture du node de vérification
			commandes.message.append("<br>");
			commandes.message.append("<hr><h1> *** Ecriture du fichier Verif.xml dans le dossier d'analyse *** </h1><hr>");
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
					signalerMetadonnees(nod, EnsembleFichiers.contientMetaXml(i), ana);
					if (borduresRepetees) {
						ana.addAttribut(creerNodeEvaluationEtudiant.ATTRIBUT_BORDURES_REPETEES, "true");
					}
					new evaluerNodesClasseurStudent(ana, nodStudent);
					ana.calculResultatDuNode();
					analyses.add(ana);
					if (verifierCorrespondances) {
						ajouterCopiePourComparaison(copiesParMetadonnees, nod, historiquesDisponibles[i], ana);
					}
				}
				
				
			} catch (CloneNotSupportedException | IOException e) {
				e.printStackTrace();
			}
		}// ** Parcours l'ensemble des fichiers des étudiants ***

		signalerFichiersIdentiques(copiesParMetadonnees);
		StringBuilder fichierCSV = new StringBuilder("nomEtudiant;note;pourcentage\n");
		for (creerNodeEvaluationEtudiant analyse : analyses) {
			if (Boolean.parseBoolean(analyse.getAttributs().get(creerNodeEvaluationEtudiant.ATTRIBUT_FICHIER_IDENTIQUE))) {
				analyse.calculResultatDuNode();
			}
			String csv = analyse.retourneFirstEnfant("csv").getContenu(0);
			fichierCSV.append(csv).append('\n');
			commandes.tousLesResultats.addEnfant(analyse);
			txt.setText("------------------------------\n" + csv + "\n" + txt.getText());

			int index = Integer.parseInt(analyse.getAttributs().get("indexFichier"));
			String nomFichier = EnsembleFichiers.getListeFichierods().get(index)
					.replaceAll("<root>", "").replaceAll("</root>", "").replaceAll(".ods", "");
			String nomFeedback = EnsembleFichiers.getListeNomFichierFeedBack().get(index) + "_" + nomFichier;
			try {
				feedback2.generateFeedbackHtml(analyse, Paths.get(commandes.path, nomFeedback + ".html"));
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		commandes.tousLesResultats.saveNodeEnXMLinNewFile("ana.xml", commandes.pathApp);
		
		//***********************************************************************
		//** Exportation au format CSV  si -csv file.csv ou -verifcsv file.csv **
		//***********************************************************************
		if(commandes.ecritNoteCSV && commandes.fourniCSV) {
			try {
				ecritureCSV(commandes.tousLesResultats,commandes.nodeCSV, commandes.sujet.retourneFirstEnfantsByName("setting"));
			} catch (IOException e) {
				e.printStackTrace();
			}
			//a.ecritureNodeEnXML(ensembleanalyse, "ensembleAnalyse"); //écriture du node de l'étudiant
		}
		
		
		
		txt.setText("** FIN**\n" + txt.getText());	
		saveCSV(commandes.pathApp, fichierCSV);
	}// Run

	private static void ajouterCopiePourComparaison(Map<DateEtGenerateur, List<Copie>> groupes,
			node document, boolean avecHistorique, creerNodeEvaluationEtudiant analyse) {
		node meta = document.retourneFirstEnfant("office:document-meta");
		String date = valeurMeta(meta, "meta:creation-date");
		String generateur = valeurMeta(meta, "meta:generator");
		String dureeEdition = valeurMeta(meta, "meta:editing-duration");
		if (date.isEmpty() || DATE_CREATION_NULLE.matcher(date).matches() || generateur.isEmpty() || dureeEdition.isEmpty()) return;

		try {
			if (!DatatypeConstants.DATETIME.equals(DUREES_ODF.newXMLGregorianCalendar(date).getXMLSchemaType())) return;
			Duration duree = DUREES_ODF.newDuration(dureeEdition);
			double total = Double.parseDouble(analyse.getAttributs().get("nbrPointTotal"));
			if (duree.getSign() < 0 || total <= 0) return;
			double bareme = Double.parseDouble(analyse.getAttributs().get("bareme"));
			double points = Double.parseDouble(analyse.getAttributs().get("pointGagner"));
			double note = creerNodeEvaluationEtudiant.calculNoteFinale(bareme, points, total, false);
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

	private static void signalerMetadonnees(node document, boolean metaXmlPresent, creerNodeEvaluationEtudiant analyse) {
		if (!metaXmlPresent) {
			analyse.addAttribut(creerNodeEvaluationEtudiant.ATTRIBUT_META_XML_ABSENT, "true");
			return;
		}

		node meta = document.retourneFirstEnfant("office:document-meta");
		String date = valeurMeta(meta, "meta:creation-date");
		if (date.isEmpty() || DATE_CREATION_NULLE.matcher(date).matches()) {
			analyse.addAttribut(creerNodeEvaluationEtudiant.ATTRIBUT_DATE_CREATION_NULLE, "true");
		}
		if ("openpyxl".equalsIgnoreCase(valeurMeta(meta, "meta:initial-creator"))) {
			analyse.addAttribut(creerNodeEvaluationEtudiant.ATTRIBUT_CREATEUR_OPENPYXL, "true");
		}
		if (dureeEditionCourte(valeurMeta(meta, "meta:editing-duration"))) {
			analyse.addAttribut(creerNodeEvaluationEtudiant.ATTRIBUT_DUREE_EDITION_COURTE, "true");
		}
	}

	private static String valeurMeta(node meta, String nom) {
		node propriete = meta == null ? null : meta.retourneFirstEnfant(nom);
		return propriete == null ? "" : propriete.getContenuAvecTousLesContenusDesEnfants().strip();
	}

	private static boolean dureeEditionCourte(String valeur) {
		int seuilSecondes = commandes.dureeEditionMinimale;
		if (seuilSecondes <= 0) return false;
		// Calc affiche 00:00:00 lorsque la durée d'édition est absente.
		if (valeur.isEmpty()) return true;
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
			boolean noteNulle = creerNodeEvaluationEtudiant.noteForceeAZero(resultat.getAttributs()::get);
			double note = creerNodeEvaluationEtudiant.calculNoteFinale(bareme, pointGagner, nbrPointTotal, noteNulle);
			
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
	
