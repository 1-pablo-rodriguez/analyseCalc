package calc;


import java.io.IOException;
import java.nio.file.Paths;
import java.time.Instant;

import javax.swing.JTree;

import xml.node;


/**
 * 
 * @author pablo rodriguez
 *
 */
public class commandes {
	
	//** Le node du fichier d'analyse
	public static node sujet = new node();
	public static node tousLesResultats = new node("Tous");
	public static node sujetSauvegarde = new node();
	public static JTree tree = new JTree();
	public static node nodeACCSV = null;
	public static String pathApp = Paths.get("").toAbsolutePath().toString();
	
	//*************************
	//**       version       **
	//*************************
	public static String version ="V3.1.0"; // La version actuelle
	public static Boolean newVersion = false;
	public static String nameNewVersion = "";
	public static String branch = "Origin";
	public static String Annee ="2024";
	public static String versionEvaluation = "";
	
	
	//*********************************************
	//** Le node base de données des évaluations **
	//*********************************************
	/** node des évalations (contient toutes les évaluations) */
	public static node evaluationsBase = null;
	/** node de l'évaluation chargée en mémoire */
	public static node evaluationChargeEnMemoire = null;
	/** Hash code de l'évaluation enregistrée */
	public static int hashCodeEvaluationSave = 0;
	/** Chemin vers le dossier de la base de données */
	public static String PathBaseEvaluations = Paths.get("").toAbsolutePath().toString();
	/** Base de données par défaut qui se trouve dans le même dossier que l'application */
	public static boolean PathBaseEvaluationDefaut = true; //Flag si ce n'est pas le chemin par défaut vers la base de données
	/** Nom du fichier de la base de données des évaluation*/
	public static String NameBaseEvaluations="base_evaluations_analyseCalc.xml"; //Nom par défaut de la base de données
	/** Nom de l'évaluation chargée en mémoire */
	public static String NameEvaluationCharger = "";
	/** Index dans la table de l'évaluation chargée en mémoire */
	public static int IndexEvaluationCharger = -1;
	
	
	//*******************************************
	//**         La liste des étudiant         **
	//*******************************************
	/** Le node contenant la liste des étudiants **/
	public static node listesEtudiants = null;
	//** Le node CSV - liste des étudiants **/
	public static node nodeCSV = new node();
	//** Imporatation par défaut d'un CSV liste d'étudiant
	public static String defaut_separator = ";";
    public static String defaut_encoding = "UTF-8";
    public static String defaut_nameid = "identification";
    public static String defaut_nameemail = "adresse";
    public static String defaut_nameStudent = "nom";
    public static String defaut_firstnameStudent = "prenom";
	
	
	//***************************************************
	//** Les commandes par défaut à travers la console **
	//***************************************************
	public static String nameSujet = "";  //sujet par défaut
	public static boolean analyse = false; //analyse les fichiers étudiants. Si vrai alors évalue les fichiers des étudiants.
	public static boolean ecritCode = false; // -write : ecriture du code du sujet
	public static boolean ecritSujet = false; // -sujet : ecriture 2 du code du sujet, uniquement lesnodeACs évalués
	public static boolean ecritNodeAnalyse = false;
	public static boolean ecritNoteCSV = false; // ecriture note.csv
	public static boolean writefiles = false; // -writefiles permet d'écrire tous les fichiers XML après la lecture ennodeAC
	public static boolean calculLeHashDuFichier = false; //  -hash retourne le hash du fichier d'analyse
	public static boolean sansFeeback = false; // pas de feedback étudiant
	public static boolean verifHisto = false; // vérification des historiques correspond à la commande -verif
	public static boolean verifHisto2 = false; // vérification des historiques lorsqu'il y a aussi analyse
	public static boolean fourniCSV = false; // fourni le fichier CSV contenant la liste des étudiants
	public static boolean badCommand = false ; //erreur dans les commandes
	public static boolean noNote =false; // pas de note dans les feedbacks
	public static boolean noLogo =false; // pas de logo dans les feedbacks
	public static boolean newLogo=false; // un nouveau logo dans le feedback
	public static boolean licence = false; // affiche la licence
	
	public static boolean fichierStudentMoodle = false;  // Les fichiers étudiants sont directement dans le dossier courant de l'application.
	public static boolean fourniDossierDestination = false; //répertoire de destination des feedbacks et CSV;
	public static String nameCSV =""; //le nom du fichier CSV
	public static String nameSVG =""; //le nom du nouveau logo
	public static String contenuFichierSVG =""; // Le nouveau logo
	public static String path ="";
	public static String pathUserHome = System.getProperty("user.home"); //le dossier Mes documents d'un utilisateur
	public static String Command =""; //récupère le texte de la commande dans la console
	public static String os = System.getProperty("os.name");
	public static boolean noDetail = false;
	public static boolean noAfficheProgression = false;
	
	
	//** setting valeur par défaut
	public static String culture = "FR";
	
	//** Variables de mise à jour du fichier d'analyse
	public static boolean MAJnameAnalysisFile =false;
	public static boolean MAJFichierAnalyse = false;
	public static String hash ="0";
	
	//** Variables du node evaluation
	public static String setting_culture = "FR";
	public static boolean setting_historiquePresent=false;
	public static String csv_encoding = "UTF-8";
	public static String csv_separator = ";";
	public static String import_moodle_email ="adresse";
	public static String import_moodle_name ="nom";
	public static String import_moodle_firstname ="prenom";
	public static String import_moodle_id ="identification";
	public static long zip_size = 98000000;
	public static String nameZip = "feedbackMoodle"; 
	public static boolean zipfeedback = false;  // Les feedback dans une archive ZIP
	public static int tolerance_characters = 5;
	public static double tolerance_text = 0.79;
	public static int number_match = 2;
	public static int mini_number_modification = 0;
	public static int nombres_modifications_simultané_maxi = 100;
	public static int tolerance_rouge = 30;
	public static int tolerance_vert = 30;
	public static int tolerance_bleu = 30;
	
	//** Variable du node classeur
	public static String analyse_metaSujet="";
	public static String analyse_auteur="";
	public static String analyse_Initial_Creator="";
	public static String analyse_version="";
	public static String analyse_creationDate="";
	public static String analyse_titre="";
	public static String analyse_link_sujet="";
	public static String analyse_link_help="";
	public static String analyse_date="";
	public static boolean analyse_presenceMetaSujet=false;
	public static boolean analyse_controleDateCreation=false;
	public static boolean analyse_controle_Initial_Creator=false;
	public static boolean analyse_baremeABC=false;
	public static double analyse_progression=1;
	public static double analyse_bareme=20;
	public static int analyse_tolerance_characters = 5;
	public static double analyse_tolerance_text = 0.79;
	public static int analyse_number_match = 2;
	public static int analyse_mini_number_modification = 0;
	public static int analyse_nombres_modifications_simultané_maxi = 100;


	public static String analyse_hash = "";
	public static String analysis_filename = "";
	public static int analysis_nbr_feuilles = 0;
	public static String analysis_producteur = "";
	public static boolean analyse_exclure_name_creator = false;
	public static String analyse_auteur_exclure_historique ="";
	public static boolean analyse_controleDateModificationMini = false;
	public static double analyse_notefrom=20;
	public static Instant analyse_modificationDateMini = null;
	public static final String ATTRIBUT_DUREE_EDITION_MINIMALE = "dureeEditionMinimale";
	public static final int DUREE_EDITION_MINIMALE_PAR_DEFAUT = 300;
	public static int dureeEditionMinimale = DUREE_EDITION_MINIMALE_PAR_DEFAUT;
	public static final String ATTRIBUT_PRIORITE_DUREE_MINIMALE_EDITION = "prioriteDureeMinimaleEdition";
	public static boolean prioriteDureeMinimaleEdition = false;
	public static final String ATTRIBUT_DUREE_EVALUATION_MINUTES = "dureeEvaluationMinutes";
	public static final String ATTRIBUT_CONTROLE_DUREE_EVALUATION = "controleDureeEvaluation";
	public static int dureeEvaluationMinutes = 0;
	public static boolean controleDureeEvaluation = false;
	private static final int NOMBRE_MAXIMAL_LIGNES_PAR_DEFAUT = 130;
	public static int analysis_nbr_Ligne_maxi = NOMBRE_MAXIMAL_LIGNES_PAR_DEFAUT;
	public static int NbrColonneMax = 30;
	
	public static int analyse_nombreAuteurMaximum = 1;
	
	//** Variables pour l'interface du logiciel
	public static String Titre = "analyseCalc";
	public static String PathFilenameAnalysis="";
	public static boolean fichierAnalyseValide = false; //mise à jour de la valeur dans MEPTL.verificationFichierAnalyse
	public static int analyse_Nbre_Fichier_Student = 0;
	public static int analyse_index_Fichier_Student = 0;
	public static StringBuilder message = new StringBuilder();
	
	/**
	 * Initialisation des paramètres pour l'application.<br>
	 */
	public static void initialiseParametresSettingsProprietes() {
		
		//** setting valeur par défaut
		 culture = "FR";
		 tolerance_characters = 5;
		 tolerance_text = 0.79;
		 number_match = 2;
		 mini_number_modification = 0;
		 nombres_modifications_simultané_maxi = 100;
		 tolerance_rouge = 30;
		 tolerance_vert = 30;
		 tolerance_bleu = 30;
		 csv_encoding = "UTF-8";
		 csv_separator = ";";
		 import_moodle_email = "adresse";
		 import_moodle_firstname = "prenom";
		 import_moodle_id = "identification";
		 import_moodle_name = "nom";
		
		
		//** Variables du fichier d'analyse
		 setting_culture = "FR";
		 analyse_metaSujet="";
		 analyse_auteur="";
		 analyse_Initial_Creator="";
		 analyse_version="";
		 analyse_creationDate="";
		 analyse_titre="";
		 analyse_link_sujet="";
		 analyse_link_help="";
		 analyse_date="";
		 setting_historiquePresent=false;
		 analyse_controleDateModificationMini = false;
		 analyse_modificationDateMini = null;
		 analyse_presenceMetaSujet=false;
		 analyse_controleDateCreation=false;
		 analyse_controle_Initial_Creator=false;
		 analyse_baremeABC=false;
		 analyse_progression=1;
		 analyse_bareme=20;
		 dureeEditionMinimale = DUREE_EDITION_MINIMALE_PAR_DEFAUT;
		 prioriteDureeMinimaleEdition = false;
		 dureeEvaluationMinutes = 0;
		 controleDureeEvaluation = false;
		 analyse_tolerance_characters = 5;
		 analyse_tolerance_text = 0.79;
		 analyse_number_match = 2;
		 analyse_mini_number_modification = 0;
		 analyse_nombres_modifications_simultané_maxi = 100;
//		 analyse_tolerance_rouge = 30;
//		 analyse_tolerance_vert = 30;
//		 analyse_tolerance_bleu = 30;
		 zip_size = 98000000;
		 nameZip = "feedbackMoodle"; 
		 analyse_hash = "";
		 analysis_filename = "";
		 analysis_nbr_feuilles = 0;
		 analysis_producteur = "";
		 analysis_nbr_Ligne_maxi = NOMBRE_MAXIMAL_LIGNES_PAR_DEFAUT;
		
		
		//** Variables pour l'interface du logiciel
		 analyse_Nbre_Fichier_Student = 0;
		 analyse_index_Fichier_Student = 0;
		 message = new StringBuilder();
	}

	/**
	 * Initilalisation des paramètres pour l'évaluation des classeurs des étudiants.<br>
	 */
	public static void initialiseParametresEvaluation() {
		fourniCSV=false;
		ecritCode = false;
		ecritSujet = false;
		ecritNodeAnalyse = false;
		ecritNoteCSV = false;
		writefiles = false;
		calculLeHashDuFichier = false;
		sansFeeback = false;
		verifHisto = false;
		verifHisto2 = false;
		fourniCSV = false;
		badCommand = false;
		noNote =false;
		noDetail = false;
		noLogo =false;
		newLogo=false;
		licence = false;
		zipfeedback = false;
		fichierStudentMoodle = false;
		nameSVG="";
	}
	
	/**
	 * Chargment dans le fihier d'analyse venant d'être créer des paramètres pour les évaluations.<br>
	 * @param nodFichierAnalyseJusteCreer
	 */
	public static void chargementParametresDepuisNodeSujet() {
		commandes.analyse_bareme =  Double.valueOf(sujet.getAttributs().get("bareme"));
		commandes.analyse_version =  sujet.getAttributs().get("version");
		commandes.analyse_controleDateCreation =  Boolean.valueOf(sujet.getAttributs().get("controleDateCreation"));	
		commandes.analyse_presenceMetaSujet =  Boolean.valueOf(sujet.getAttributs().get("presenceMetaSujet"));; // 
		commandes.analyse_date =  sujet.getAttributs().get("dateModification");
		commandes.analysis_nbr_feuilles = Integer.valueOf(sujet.getAttributs().get("NbreFeuille"));
		commandes.analyse_auteur = sujet.getAttributs().get("auteur");
		commandes.analyse_baremeABC = Boolean.valueOf(sujet.getAttributs().get("baremeABC"));
		commandes.analyse_controle_Initial_Creator = Boolean.valueOf(sujet.getAttributs().get("controle_Initial_Creator"));
		commandes.setting_historiquePresent = Boolean.valueOf(sujet.getAttributs().get("historiquePresent"));
		commandes.analyse_titre = sujet.getAttributs().get("titre");
		commandes.analysis_filename = sujet.getAttributs().get("filename");
		commandes.analysis_producteur = sujet.getAttributs().get("producteur");
		commandes.hash = sujet.getAttributs().get("hash");
	}
	
	
	public static void initialiseNodeCSV() {
		nodeCSV = new node();
		nodeCSV.setNameNode("csv");
		nodeCSV.getAttributs().put("separator",defaut_separator);
		nodeCSV.getAttributs().put("encoding",defaut_encoding);
		node import_csv = new node();
		import_csv.setNameNode("import_moodle");
		import_csv.getAttributs().put("id",defaut_nameid);
		import_csv.getAttributs().put("firstname", defaut_firstnameStudent);
		import_csv.getAttributs().put("email", defaut_nameemail);
		import_csv.getAttributs().put("name", defaut_nameStudent);
		nodeCSV.getEnfants().add(import_csv);
	}
	
	/**
	 * Clôture avec une erreur de commande
	 */
	public static void clotureWithError() {
		System.out.println();
		System.out.println("\t\t┌─────────────────────────────────────────────┐");
		System.out.println("\t\t│  Vous avez commis une erreur dans votre     │");
		System.out.println("\t\t│  commande.                                  │");
		System.out.println("\t\t│                                             │");
		System.out.println("\t\t│  Lisez les informations ci-dessus et        │");
		System.out.println("\t\t│  recommencez.                               │");		
		System.out.println("\t\t│                                             │");
		System.out.println("\t\t│  (')_(')                                    │");
		System.out.println("\t\t│  ( `.° )                                    │");
		System.out.println("\t\t│  (\")__(\") .. à bientôt, analyseWriter.     │");
		System.out.println("\t\t└─────────────────────────────────────────────┘");
		System.out.println();
		System.exit(0);
	}
	
	
	/**
	 * Bye Bye the application
	 */
	public static void clotureApplication() {
		System.out.println();
		System.out.println("\t\t┌────────────────────────────────────────────────────┐");
		System.out.println("\t\t│  (')_(')                                           │");
		System.out.println("\t\t│  ( `.° )     Bravo, vous avez travaillé très dur!  │");
		System.out.println("\t\t│  (\")__(\") ... Bye Bye analyseWriter.               │");
		System.out.println("\t\t└────────────────────────────────────────────────────┘");
		System.out.println();
		commandes.message.append("\n  (')_(')");
		commandes.message.append("\n  ( `.° )     Bravo, vous avez travaillé très dur!");
		commandes.message.append("\n  (\")__(\") ... Bye Bye analyseWriter.");
		commandes.message.append("\n");
	}
	
	/**
	 * 
	 */
	public static void clotureApplicationAvecErreur() {
		System.out.println();
		System.out.println("\t\t┌────────────────────────────────────────────────────┐");
		System.out.println("\t\t│  (')_(')                                           │");
		System.out.println("\t\t│  ( ;.; )     Une erreur c'est produite.            │");
		System.out.println("\t\t│  (\")__(\") ...  Bye Bye analyseWriter.              │");
		System.out.println("\t\t└────────────────────────────────────────────────────┘");
		System.out.println();
		System.exit(0);
	}
	
	
	
	public static void clotureWithHelp() {
		System.out.println();
		System.out.println("\t\t┌─────────────────────────────────────────────────────┐");
		System.out.println("\t\t│  Au-dessus, vous avez la liste des commandes.       │");
		System.out.println("\t\t│  Mais vous avez aussi la documentation sur le       │");
		System.out.println("\t\t│  le serveur de github ou chapril.                   │");
		System.out.println("\t\t│                                                     │");
		System.out.println("\t\t│  (')_(')                                            │");
		System.out.println("\t\t│  ( `.° )                                            │");
		System.out.println("\t\t│  (\")__(\") .. à bientôt, analyseWriter.             │");
		System.out.println("\t\t└─────────────────────────────────────────────────────┘");
		System.out.println();
		System.exit(0);
		System.exit(0); 
	}
	
	public static void clotureWithErrorFile(String filename) {
		int nbespace = 30-filename.length();
		if (nbespace<0) nbespace=1;
		System.out.println();
		System.out.println("\t\t┌───────────────────────────────────────────────────────────┐");
		System.out.println("\t\t│  Le fichier \""+ filename + "\" n'existe pas." + new String(new char[nbespace]).replace("\0", " ") +"│" );
		System.out.println("\t\t│                                                           │");
		System.out.println("\t\t│  (')_(')                                                  │");
		System.out.println("\t\t│  ( `.° )                                                  │");
		System.out.println("\t\t│  (\")__(\") .. see you soon, analyseWriter.                 │");
		System.out.println("\t\t└───────────────────────────────────────────────────────────┘");
		System.out.println();
		
		commandes.message.append("\n");
		commandes.message.append("\n*************************");
		commandes.message.append("\nERREUR Le fichier \""+ filename + "\" n'existe pas.");
		commandes.message.append("\n*************************");
		commandes.message.append("\n");

	}
	
	
	
	/**
	 * Nettoyage de la console.<br/>
	 * <br/>
	 * @throws InterruptedException
	 * @throws IOException
	 */
	public static void CLS() throws InterruptedException, IOException {
	   	new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
	}
	
	
	public static void ErrorFile(String filename) {
		int nbespace = 30-filename.length();
		if (nbespace<0) nbespace=1;	
		commandes.message.append("\n");
		commandes.message.append("\n*************************");
		commandes.message.append("\nERREUR Le fichier \""+ filename + "\" n'existe pas.");
		commandes.message.append("\n*************************");
		commandes.message.append("\n");
		
	}

	
	
}

