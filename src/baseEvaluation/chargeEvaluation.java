package baseEvaluation;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.Objects;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

import baseListesEtudiants.chargeListeEtudiants;
import calc.chargementParametresFichierAnalyse;
import fenetres.ChargeFichierXML;
import xml.node;
import xml.transformeXLMtoNode;

/**
 * Charge le node évaluation avec le node sujet.
 * @author pabr6
 *
 */
public class chargeEvaluation {

	public static node retourneEvaluationAffichee(node selection) throws IOException {
		Path dossier = calc.commandes.PathBaseEvaluationDefaut ? Path.of("") : Path.of(calc.commandes.PathBaseEvaluations);
		String code = Files.readString(dossier.resolve(calc.commandes.NameBaseEvaluations));
		new transformeXLMtoNode(code, false, null);
		String date = selection.getAttributs().get("date");
		String nom = selection.getAttributs().get("name");
		for (node evaluation : transformeXLMtoNode.getNodeRoot().retourneAllEnfants("evaluation")) {
			if (Objects.equals(date, evaluation.getAttributs().get("date"))
					&& Objects.equals(nom, evaluation.getAttributs().get("name"))) {
				return evaluation;
			}
		}
		return null;
	}

	/**
	 * Charge en mémoire le node évaluation et le node sujet.<br>
	 * Le node commandes.evaluationChargeEnMemoire en mémoire.<br>
	 * Le node commandes.nameSujet en mémoire.<br>
	 * @param index
	 */
	public static void chargeEnMémoireEvaluationSelected(Integer index) {
		
		String directoryName = "";
		File file = null;
		node evaluation = new node();
		if(calc.commandes.PathBaseEvaluationDefaut) {
			directoryName = Paths.get("").toAbsolutePath().toString();
		}else {
			directoryName = calc.commandes.PathBaseEvaluations;
		}
		 
		if(calc.commandes.os.contains("Win")) {
			file = new File(directoryName + "\\" + calc.commandes.NameBaseEvaluations);
		}else {
			file = new File(directoryName + "/" + calc.commandes.NameBaseEvaluations);
		}
			
		
		if(file!=null) {
			BufferedReader br;
			try {
				br = new BufferedReader(
				        new InputStreamReader(
				            new FileInputStream(file.getAbsoluteFile()), "UTF-8"));
				String line;
				StringBuilder targetString = new StringBuilder();
				while ((line = br.readLine()) != null) {
					targetString.append(line);
				}
				evaluation = evaluation.chargeNodeEvaluationIndex(index,targetString.toString().replace("\t","").replace("\r", "").replace("\n", ""));
			}catch (Exception e) {
				JFrame frame = new JFrame("Erreur");
				JLabel texte = new JLabel("<html><h1>Erreur</h1><p>L'évaluation n'a pas été trouvé dans la base de données.</p></html>");
				JOptionPane.showMessageDialog(frame, texte);
			}
				
		
		//* Charge le node sujet provisoirement
		calc.commandes.evaluationChargeEnMemoire = evaluation;
		calc.commandes.hashCodeEvaluationSave = evaluation.hashCode();
		calc.commandes.NameEvaluationCharger= evaluation.getAttributs().get("name");
		calc.commandes.path = evaluation.getAttributs().get("path"); //Dossier des fichiers des étudiants
		
		// Chargement du node sujet depuis la base
		calc.commandes.sujet = evaluation.retourneFirstEnfant("classeur");
		calc.commandes.nameSujet = calc.commandes.sujet.getAttributs().get("analysis_filename");
		calc.commandes.PathFilenameAnalysis = evaluation.getAttributs().get("PathFilenameAnalysis");
		
		//** Les paramètres de l'évaluation
		calc.commandes.versionEvaluation = evaluation.getAttributs().get("version");
		calc.commandes.fichierStudentMoodle = Boolean.valueOf(evaluation.getAttributs().get("fichierStudentMoodle"));
		calc.commandes.sansFeeback = Boolean.valueOf(evaluation.getAttributs().get("sansFeeback"));
		calc.commandes.noDetail = Boolean.valueOf(evaluation.getAttributs().get("noDetail"));
		calc.commandes.noNote = Boolean.valueOf(evaluation.getAttributs().get("noNote"));
		calc.commandes.noAfficheProgression = Boolean.valueOf(evaluation.getAttributs().get("noAfficheProgression"));
		calc.commandes.zipfeedback = Boolean.valueOf(evaluation.getAttributs().get("zipfeedback"));
		calc.commandes.verifHisto2 = Boolean.valueOf(evaluation.getAttributs().get("verifHisto2"));
		calc.commandes.ecritNoteCSV = Boolean.valueOf(evaluation.getAttributs().get("ecritNoteCSV"));
		calc.commandes.newLogo = Boolean.valueOf(evaluation.getAttributs().get("newLogo"));
		calc.commandes.noLogo = Boolean.valueOf(evaluation.getAttributs().get("noLogo"));
		calc.commandes.nameCSV  = evaluation.getAttributs().get("nameCSV");
		
		
		if(evaluation.getAttributs().get("analyse_nombres_modifications_simultané_maxi")!=null) {
			calc.commandes.analyse_nombres_modifications_simultané_maxi = Integer.valueOf(evaluation.getAttributs().get("analyse_nombres_modifications_simultané_maxi"));
		}

		calc.commandes.nameSVG  = evaluation.getAttributs().get("nameSVG");
		
		
		node listeEnregistree = evaluation.retourneFirstEnfant("fileCSV");
		String nomListe = listeEnregistree == null ? null : listeEnregistree.getAttributs().get("nameListStudent");
		chargeListeEtudiants.chargeDansLeNodeCSVListeEtudiants(nomListe);
		if (calc.commandes.nodeCSV == null && listeEnregistree != null
				&& listeEnregistree.retourneFirstEnfant("student") != null) {
			calc.commandes.nodeCSV = listeEnregistree;
			calc.commandes.fourniCSV = true;
		}
		
		
		calc.commandes.fichierAnalyseValide = true;
		
		if(calc.commandes.sujet!=null) {
			try {
				calc.commandes.sujetSauvegarde = calc.commandes.sujet.clone();
			} catch (CloneNotSupportedException e) {
				e.printStackTrace();
			}
		}

		
		//Chargement des paramètres du fichier d'analyse
		 new chargementParametresFichierAnalyse();
		
		//** Remise à zéro de la base dans la mémoire de l'application
		calc.commandes.evaluationsBase = null;
	
		}
		
	}
	
	
	
	public  static node retourneLeNodeEvaluation(String date) {
		
		String directoryName = "";
		File file = null;
		node evaluation = new node();
		if(calc.commandes.PathBaseEvaluationDefaut) {
			directoryName = Paths.get("").toAbsolutePath().toString();
		}else {
			directoryName = calc.commandes.PathBaseEvaluations;
		}
		 
		if(calc.commandes.os.contains("Win")) {
			file = new File(directoryName + "\\" + calc.commandes.NameBaseEvaluations);
		}else {
			file = new File(directoryName + "/" + calc.commandes.NameBaseEvaluations);
		}
			
		
		if(file!=null) {
			BufferedReader br;
			try {
				br = new BufferedReader(
				        new InputStreamReader(
				            new FileInputStream(file.getAbsoluteFile()), "UTF-8"));
				String line;
				StringBuilder targetString = new StringBuilder();
				while ((line = br.readLine()) != null) {
					targetString.append(line);
				}
				String CodeTexte = targetString.toString().replace("\t","").replace("\r", "").replace("\n", "");
				evaluation = evaluation.chargeNodeEvaluationIndex(null, CodeTexte);
						
				return evaluation;
				
			}catch (Exception e) {
				JFrame frame = new JFrame("Erreur");
				JLabel texte = new JLabel("<html><h1>Erreur</h1><p>L'évaluation n'a pas été trouvé dans la base de données.</p></html>");
				JOptionPane.showMessageDialog(frame, texte);
			}
			
		}
		
		
		return null;
	}
	
	
	/**
	 * Retourne le node évaluation sélectionné.<br>
	 * @param index
	 * @return
	 */
	public static node retourneEvaluationSelected(Integer index) {
		String directoryName = "";
		File file = null;
		node evaluation = new node();
		if(calc.commandes.PathBaseEvaluationDefaut) {
			directoryName = Paths.get("").toAbsolutePath().toString();
		}else {
			directoryName = calc.commandes.PathBaseEvaluations;
		}
		 
		if(calc.commandes.os.contains("Win")) {
			file = new File(directoryName + "\\" + calc.commandes.NameBaseEvaluations);
		}else {
			file = new File(directoryName + "/" + calc.commandes.NameBaseEvaluations);
		}
		
		if(file!=null) {
			BufferedReader br;
			try {
				br = new BufferedReader(
				        new InputStreamReader(
				            new FileInputStream(file.getAbsoluteFile()), "UTF-8"));
				String line;
				StringBuilder targetString = new StringBuilder();
				while ((line = br.readLine()) != null) {
					targetString.append(line);
				}
				evaluation = evaluation.chargeNodeEvaluationIndex(index,targetString.toString().replace("\t","").replace("\r", "").replace("\n", ""));
			}catch (Exception e) {
				JFrame frame = new JFrame("Erreur");
				JLabel texte = new JLabel("<html><h1>Erreur</h1><p>L'évaluation n'a pas été trouvé dans la base de données.</p></html>");
				JOptionPane.showMessageDialog(frame, texte);
			}
		}
		return evaluation;
	}
	
	/**
	 * Charge le fichier d'analyse de l'évaluation.<br>
	 * @param file
	 */
	@SuppressWarnings("unused")
	private void chargeLeNodeSujet(File file) {
			
			BufferedReader br;
			try {
				br = new BufferedReader(
				        new InputStreamReader(
				            new FileInputStream(file.getAbsoluteFile()), "UTF-8"));
				String line;
				StringBuilder targetString = new StringBuilder();
				while ((line = br.readLine()) != null) {
					targetString.append(line);
				}
				
				//node.node2(targetString);
				node sujetLoad = new node(targetString.toString().replace("\t","").replace("\r", "").replace("\n", ""));
						
				// Vérification de la conformité du fichier d'analyse
				if(!ChargeFichierXML.fichierSujetValide(sujetLoad)) {
					JOptionPane.showMessageDialog(null, "Le fichier d'analyse n'est pas valide.");
				}else {
					calc.commandes.initialiseParametresSettingsProprietes();
					calc.commandes.sujet = sujetLoad;
					calc.commandes.sujetSauvegarde = calc.commandes.sujet.clone();
					
					//Chargement des paramètres du fichier d'analyse
					System.out.println( "Chargement des paramètres du fichier d'analyse");
					new chargementParametresFichierAnalyse();
					
					// Rechercher des erreurs dans le fichier d'analyse
					System.out.println( "Vérification du fichier d'analyse" );
//					new verificationFichierAnalyse_node_commandesSujet();
				}
				
			} catch (UnsupportedEncodingException e1) {
				e1.printStackTrace();
			} catch (FileNotFoundException e1) {
				e1.printStackTrace();
			} catch (Exception e) {
			}
			
		}
	
	
	/**
	 * Récupère la date de modification du fichier d'analyse.
	 * @param file
	 * @return
	 */
	@SuppressWarnings("unused")
	private Date recupereDateFichierAnalyseSource(File file) {
		BufferedReader br;
		try {
			br = new BufferedReader(
			        new InputStreamReader(
			            new FileInputStream(file.getAbsoluteFile()), "UTF-8"));
			String line;
			StringBuilder targetString = new StringBuilder();
			while ((line = br.readLine()) != null) {
				targetString.append(line);
			}
			
			//node.node2(targetString);
			node sujetLoad = new node(targetString.toString().replace("\t","").replace("\r", "").replace("\n", ""));
					
			// Vérification de la conformité du fichier d'analyse
			if(!ChargeFichierXML.fichierSujetValide(sujetLoad)) {
				JOptionPane.showMessageDialog(null, "Le fichier d'analyse n'est pas valide.");
			}else {
				if(sujetLoad.getAttributs().get("date")!=null) {
					String dateString = sujetLoad.getAttributs().get("date");
					return calcul.formatDateWriter.DateLibreOffice(dateString);
				}
				
			}
			
		} catch (UnsupportedEncodingException e1) {
			e1.printStackTrace();
		} catch (FileNotFoundException e1) {
			e1.printStackTrace();
		} catch (Exception e) {
		}
		 return null;
		
	}
	
	
}

