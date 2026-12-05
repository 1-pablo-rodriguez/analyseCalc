package fenetres;



import java.awt.Color;
import java.awt.Font;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.time.LocalDate;

import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

import baseListesEtudiants.ecritureBaseListesEtudiants;
import calc.commandes;
import xml.node;

/**
 * Class permettant de générer une<br>
 * boite de dialogue pour charger une liste d'étudiants<br>
 * dans le node commandes.NodeCSV.<br><br>
 * Cette méthode fait appel à la méthode,<br>
 *  meptl.chargementFichierCSV(nameListStudent, textFieldYear.getText())<br>
 *  <br>
 * @author pabr6
 *
 */
public class CustomInputDialogListeEtudiant {
	/**
	 * Class permettant de générer une<br>
	 * boite de dialogue pour charger une liste d'étudiants<br>
	 * dans le node commandes.NodeCSV.<br><br>
	 * Cette méthode fait appel à la méthode,<br>
	 *  meptl.chargementFichierCSV(nameListStudent, textFieldYear.getText())<br>
	 *  <br>
	 *  @return
	 *  1- Le nom de la liste des étudiants (la liste est chargé).<br>
	 *  2- Code_Annule (ce qui signifie que la liste n'a pas été chargé).<br>
	 */
	 public static String showCustominputDialog() {
		 	 String separateur ="";
		 	 String encodage ="";
			 String email ="inconnu";
			 String name = "inconnu";
			 String firstname = "inconnu";
			 String id = "inconnu";
			 String nameListStudent = "";
			 if(commandes.fichierAnalyseValide) {
				 if(commandes.fourniCSV) {
					 node CSV = commandes.sujet.retourneFirstEnfant("csv");
					 separateur = CSV.getAttributs().get("separator");
					 encodage = CSV.getAttributs().get("encoding");
					 node importCSV = CSV.retourneFirstEnfant("import_moodle");
					 if(CSV.isHasAttributs()) {
						 if(importCSV.getAttributs().get("email")!=null) {
							email =  importCSV.getAttributs().get("email");
						 }
						 if(importCSV.getAttributs().get("name")!=null) {
							name =  importCSV.getAttributs().get("name");
						 }
						 if(importCSV.getAttributs().get("firstname")!=null) {
							 firstname =  importCSV.getAttributs().get("firstname");
						 }
						 if(importCSV.getAttributs().get("id")!=null) {
							 id =  importCSV.getAttributs().get("id");
						 }
					 }
				 }
				 if(commandes.evaluationChargeEnMemoire.retourneFirstEnfant("fileCSV")!=null) {
					 if(commandes.evaluationChargeEnMemoire.retourneFirstEnfant("fileCSV").getAttributs().get("nameListStudent")!=null) {
						 nameListStudent = commandes.evaluationChargeEnMemoire.retourneFirstEnfant("fileCSV").getAttributs().get("nameListStudent");
					 }
				 }
			 }
		 
	        JLabel lblTitre = new JLabel("<html><h2>Ajouter une liste d'étudiant à l'évaluation<h2></html>");
	        lblTitre.setForeground(new Color(50,50,200));
	        
	        JLabel lblExpliaction = new JLabel("<html><p>Le fichier au format CSV pour importer une liste d'étudiant doit avoir<br>"
	        		+ "les caractéristiques suivantes :</p><br>"
	        		+ "<p>Séparateur : <b>" + separateur +"</b><br>"
	        		+ "Encodage : <b>" + encodage + "</b><br>"
	        		+ "Nom des étudiants, la colonne : <b>" + name + "</b><br>"
	        		+ "Prénom des étudiants, la colonne : <b>" + firstname + "</b><br>" 
	        		+ "Numéro des étudiants, la colonne : <b>" + id +"</b><br>"
	        		+ "Courriel des étudiants, la colonne : <b>" + email + "</b></p><br>"
	        		+ "</html>");
	        lblExpliaction.setFont(new Font("Tahoma", Font.BOLD, 12));
	        lblExpliaction.setForeground(Color.blue);
	        
	        JTextField textField = new JTextField(String.valueOf(nameListStudent));
	        textField.setFont(new Font("Tahoma", Font.BOLD, 14));
	        textField.setHorizontalAlignment(SwingConstants.LEFT);
	        ImageIcon icon = new ImageIcon(create.class.getResource("/resources/fichierCSV.png"));
	        JTextField textFieldYear = new JTextField("2024");
	        
	        Object[] message = {
	        		lblTitre,
	        		lblExpliaction,
	        		"<html><p><b>Le nom d'une liste d'étudiant doit être unique.</b><br>"
	        		+ "Sinon, les étudiants seront ajoutés à la liste existante.</p><br>"
	        		+ "<p>Quel doit être le nom de cette liste ?</p></html>",
	        		textField,
	        		"<html><p>Quel est l'année ?</p></html>",
	        		textFieldYear
	        };

	        String[] options = {"Importer la liste", "Annuler"};

	        int optionSelected = JOptionPane.showOptionDialog(
	                null,
	                message,
	                "Importer une liste d'étudiant.",
	                JOptionPane.DEFAULT_OPTION, 
	                JOptionPane.INFORMATION_MESSAGE, 
	                icon, 
	                options,
	                options[0]);

	        if (optionSelected == 0) { // Bouton "Importer la liste" sélectionné
	        	JFileChooser chooser = new JFileChooser();
				chooser.setDialogTitle("Choisir un fichier CSV");
				
			    chooser.setCurrentDirectory(new java.io.File(commandes.path));
			    chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
			    FileNameExtensionFilter filter = new FileNameExtensionFilter("Format CSV", "csv");
			    chooser.setFileFilter(filter);
			    chooser.setAcceptAllFileFilterUsed(true);

			    if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
			      System.out.println("getCurrentDirectory(): " + chooser.getCurrentDirectory());
			      System.out.println("getSelectedFile() : " + chooser.getSelectedFile().getAbsolutePath());
			      commandes.nameCSV = chooser.getSelectedFile().getAbsolutePath();
			      
			      chargementFichierCSV(nameListStudent, textFieldYear.getText());
			      
			      if(commandes.nodeCSV.getNbrEnfants()>=1) commandes.fourniCSV=true;
		    	  
			      return nameListStudent;
			    }
			      
			    return "Code_Annule";
	        } else if (optionSelected == 1) { // Bouton "Désactivé" sélectionné
	        	return "Code_Annule";
	        } else { // Si la boîte de dialogue est annulée ou fermée
	        	return "Code_Annule";
	        }
	    }
	 
	 
	 /**
		 * Charge et ajoute dans le node <b>commandes.nodeCSV</b> la liste des étudiants.<br>
		 * Par défaut : 
		 * La liste des étudiants doit contenir les champs <b>prenom</b>, <b>nom</b>, <b>identification</b>, <b>adresse</b><br>
		 * Le séparateur doit être le <b>point-virgule</b> et l'encodage <b>UTF-8</b>.<br>
		 * @param nameListStudent : le nom de la liste des étudiants.<br>
		 * @param Year : Année sous la forme d'une chaine de caractère.<br>
		 */
		public static void chargementFichierCSV(String nameListStudent, String Year) {
			
			String targetString = "";
			String cheminVersLeFichierCSV = "";
			commandes.nameCSV = commandes.nameCSV.replace("\\", "/");
			cheminVersLeFichierCSV = commandes.nameCSV;
			
			try {
				 BufferedReader br = new BufferedReader(
			        new InputStreamReader(
			            new FileInputStream(cheminVersLeFichierCSV), "UTF-8")); 
			
				String line;
				while ((line = br.readLine()) != null) {
					targetString = targetString + line + "\n";
				}
			
				br.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
			
			String[] target = targetString.split("\\n");
			node csv = commandes.sujet.retourneFirstEnfant("csv");
		    String separator = csv.getAttributs().get("separator");
		    String encoding = csv.getAttributs().get("encoding");
		    node import_csv = csv.retourneFirstEnfant("import_moodle");
		    String nameid = import_csv.getAttributs().get("id");
		    String nameemail = import_csv.getAttributs().get("email");
		    String nameStudent = import_csv.getAttributs().get("name");
		    String firstnameStudent = import_csv.getAttributs().get("firstname");
		    
		    if(nameListStudent.isBlank()) nameListStudent=commandes.nameCSV;
		    if(Year.isBlank()) Year="2024";
		    
		    commandes.nodeCSV.getAttributs().put("nameListStudent", nameListStudent);
		    commandes.nodeCSV.getAttributs().put("name", nameStudent);
		    commandes.nodeCSV.getAttributs().put("firstname", firstnameStudent);
		    commandes.nodeCSV.getAttributs().put("email", nameemail);
		    commandes.nodeCSV.getAttributs().put("id", nameid);
		    commandes.nodeCSV.getAttributs().put("separator", separator);
		    commandes.nodeCSV.getAttributs().put("encoding", encoding);
		    commandes.nodeCSV.getAttributs().put("year", Year);
		    
		    
		    
		    if(!target[0].contains(separator)||!target[0].contains(nameid)
		    		||!target[0].contains(nameemail)||!target[0].contains(nameStudent)
		    		||!target[0].contains(firstnameStudent)) {
		    	JOptionPane.showMessageDialog(null, "Le fichier CSV ne correspond pas\nà la définition des paramètres d'importation", "Erreur CSV", JOptionPane.INFORMATION_MESSAGE);
		    	return ;
		    }
		    
		    
			String[] line1 = target[0].split(separator);
			
			
			for(int i = 1 ; i < target.length ; i++) {
				node nodeEtudiant = new node();
				nodeEtudiant.setNameNode("student");
				for(int j = 0 ; j < line1.length; j++) {
					nodeEtudiant.getAttributs().put(line1[j], target[i].split(separator)[j]);
				}
				
				if(nodeEtudiant.getAttributs().get(nameemail)!=null 
						&& nodeEtudiant.getAttributs().get(nameid)!=null 
						&& nodeEtudiant.getNbrAttributs()==4) {
									
					node n1 = commandes.nodeCSV.retourneFirstEnfant("student", nameid, nodeEtudiant.getAttributs().get(nameid));
					node n2 = commandes.nodeCSV.retourneFirstEnfant("student", nameemail, nodeEtudiant.getAttributs().get(nameemail));
					
					if(n1==null && n2==null) commandes.nodeCSV.getEnfants().add(nodeEtudiant);
				}
				
			}
			
		}
		
		
	 
	
	/**
	 * Class permettant de générer une<br>
	 * boite de dialogue pour écrire ou ajouter une liste d'étudiants<br>
	 * dans le node csv pour l'écriture.<br><br>
	 * Cette méthode fait appel à la méthode,<br>
	 * ecritureListeEtudiantsBaseFichierCSV(chemin vers fichier CSV, nameListStudent , year)<br>
	 *  <br>
	 *  @return
	 *  1- true lorsque le fichier est écrit.<br>
	 *  2- false lorsque le fichier n'a pas été écrit.<br>
	 */
	 public static boolean showCustomDialogInputStudentBase() {
		 String separateur ="";
	 	 String encodage ="";
		 String email ="inconnu";
		 String name = "inconnu";
		 String firstname = "inconnu";
		 String id = "inconnu";
		 String nameListStudent = "";
		 
		  node csv = commandes.sujet.retourneFirstEnfant("fileCSV");
		  
		 if(csv==null) {
				csv = commandes.nodeCSV;
			}else {
				separateur = csv.getAttributs().get("separator");
				 encodage = csv.getAttributs().get("encoding");
				 email =  csv.getAttributs().get("email");
				 name =  csv.getAttributs().get("name");
				 firstname =  csv.getAttributs().get("firstname");
				 id =  csv.getAttributs().get("id");
				 if(commandes.evaluationChargeEnMemoire.retourneFirstEnfant("fileCSV")!=null) {
					 if(commandes.evaluationChargeEnMemoire.retourneFirstEnfant("fileCSV").getAttributs().get("nameListStudent")!=null) {
						 nameListStudent = commandes.evaluationChargeEnMemoire.retourneFirstEnfant("fileCSV").getAttributs().get("nameListStudent");
					 }
				 }
			}
		 
		 
	 
        JLabel lblTitre = new JLabel("<html><h2>Ajouter une liste d'étudiant à l'évaluation<h2></html>");
        lblTitre.setForeground(new Color(50,50,200));
        
        JLabel lblExpliaction = new JLabel("<html><p>Le fichier au format CSV pour importer une liste d'étudiant doit avoir<br>"
        		+ "les caractéristiques suivantes :</p><br>"
        		+ "<p>Séparateur : <b>" + separateur +"</b><br>"
        		+ "Encodage : <b>" + encodage + "</b><br>"
        		+ "Nom des étudiants, la colonne : <b>" + name + "</b><br>"
        		+ "Prénom des étudiants, la colonne : <b>" + firstname + "</b><br>" 
        		+ "Numéro des étudiants, la colonne : <b>" + id +"</b><br>"
        		+ "Courriel des étudiants, la colonne : <b>" + email + "</b></p><br>"
        		+ "</html>");
        lblExpliaction.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblExpliaction.setForeground(Color.blue);
        
        JTextField textField = new JTextField(String.valueOf(nameListStudent));
        textField.setFont(new Font("Tahoma", Font.BOLD, 14));
        textField.setHorizontalAlignment(SwingConstants.LEFT);
        ImageIcon icon = new ImageIcon(create.class.getResource("/resources/fichierCSV.png"));
        String annee = String.valueOf(LocalDate.now().getYear());
        JTextField textFieldYear = new JTextField(annee);
//        JTextField textFieldYear = new JTextField("2025");
        
        Object[] message = {
        		lblTitre,
        		lblExpliaction,
        		"<html><p><b>Le nom d'une liste d'étudiant doit être unique.</b><br>"
        		+ "Sinon, les étudiants seront ajoutés à la liste existante du même nom.</p><br>"
        		+ "<p>Quel doit être le nom de cette liste ?</p></html>",
        		textField,
        		"<html><p>Quel est l'année ?</p></html>",
        		textFieldYear
        };

        String[] options = {"Importer la liste", "Annuler"};

        int optionSelected = JOptionPane.showOptionDialog(
                null,
                message,
                "Importer une liste d'étudiant.",
                JOptionPane.DEFAULT_OPTION, 
                JOptionPane.INFORMATION_MESSAGE, 
                icon, 
                options,
                options[0]);
        
        if (optionSelected == 0) { // Bouton "Importer la liste" sélectionné
        	JFileChooser chooser = new JFileChooser();
			chooser.setDialogTitle("Choisir un fichier CSV");
			
		    chooser.setCurrentDirectory(new java.io.File(commandes.path));
		    chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
		    FileNameExtensionFilter filter = new FileNameExtensionFilter("Format CSV", "csv");
		    chooser.setFileFilter(filter);
		    chooser.setAcceptAllFileFilterUsed(true);

		    if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
		     
		    	if(Files.isReadable(chooser.getSelectedFile().toPath())) {
		    		 commandes.nameCSV = chooser.getSelectedFile().getAbsolutePath();
				      nameListStudent = textField.getText().toLowerCase().trim();
				      String year = textFieldYear.getText().toLowerCase().trim();
				      return ecritureListeEtudiantsBaseFichierCSV(chooser.getSelectedFile().getAbsolutePath(), nameListStudent , year);  
		    	}else {
		    		JFrame frame = new JFrame();
					JLabel texte = new JLabel("<html><h1>La lecture de la liste n'a pas réussi</h1>"
								+ "<p>"+ chooser.getSelectedFile().getAbsolutePath() +"</p><p>Vous devez avoir des droits pour lire dans ce dossier.</p></html>");
					JOptionPane.showMessageDialog(frame, texte);
		    	}
		    	
		     
		    }
		      
		    return false;
        } else if (optionSelected == 1) { // Bouton "Désactivé" sélectionné
        	return false;
        } else { // Si la boîte de dialogue est annulée ou fermée
        	return false;
        }
        
	 }

	 /**
	 * Ajoute ou cré dans la base, la liste des étudiants.<br>
	 * L'ajout se fait depuis un fichier au format CSV.<br>
	 * Par défaut : 
	 * La liste des étudiants doit contenir les champs <b>prenom</b>, <b>nom</b>, <b>identification</b>, <b>adresse</b><br>
	 * Le séparateur doit être le <b>point-virgule</b> et l'encodage <b>UTF-8</b>.<br>
	 * @param cheminVersLeFichierCSV : le chemin vers le fichier CSV.<br>
	 * @param nameListStudent : le nom de la liste des étudiants.<br>
	 * @param Year : Année sous la forme d'une chaine de caractère.<br>
	 * @return
	 * 1- True lorsque les étudiants ont été ajouté.<br>
	 * 2 - False lorsque les étudiants n'ont pas été ajouté.<br>
	 */
	public static Boolean ecritureListeEtudiantsBaseFichierCSV(String cheminVersLeFichierCSV, String nameListStudent, String Year) {
		
		//Recupère la liste des étudiants nommée : nameListStudent
		//Si la liste existe alors place les étudiants dans le node commandes.nodeCSV ou bien null
		commandes.nodeCSV = null;
		if(commandes.listesEtudiants!=null) {
			commandes.nodeCSV = commandes.listesEtudiants.retourneFirstNodeByNameAndAttributValueExactStrict("fileCSV", "nameListStudent", nameListStudent);
			commandes.nameCSV = cheminVersLeFichierCSV;
		}
		
		// Le node csv contient les paramètres importations et la liste des étudiants.
		commandes.initialiseNodeCSV();
		node csv = null;
		String separator = commandes.defaut_separator;
	    String encoding = commandes.defaut_encoding;
	    String nameid = commandes.defaut_nameid;
	    String nameemail = commandes.defaut_nameemail;
	    String nameStudent = commandes.defaut_nameStudent;
	    String firstnameStudent = commandes.defaut_firstnameStudent;

	    csv = commandes.sujet.retourneFirstEnfantsByName("csv");
	    
	    if(csv==null) {
			csv = commandes.nodeCSV;
			commandes.nodeCSV.getAttributs().put("nameListStudent", nameListStudent);
			csv.getAttributs().put("nameListStudent", nameListStudent);
			csv.getAttributs().put("Year", Year);
		}
	    
		node import_csv = csv.retourneFirstEnfantsByName("import_moodle");
	    if(import_csv.getAttributs().get("id")!=null) nameid = import_csv.getAttributs().get("id");
	    if(import_csv.getAttributs().get("email")!=null) nameemail = import_csv.getAttributs().get("email");
	    if(import_csv.getAttributs().get("name")!=null) nameStudent = import_csv.getAttributs().get("name");
	    if(import_csv.getAttributs().get("firstname")!=null) firstnameStudent = import_csv.getAttributs().get("firstname");
	    csv.getAttributs().put("Year", Year);
	    csv.getAttributs().put("nameListStudent", nameListStudent);
	    csv.getAttributs().put("separator", separator);
	    csv.getAttributs().put("encoding", encoding);
	    csv.getEnfants().remove(import_csv);
	    csv.getAttributs().put("name", nameStudent);
	    csv.getAttributs().put("firstname", firstnameStudent);
	    csv.getAttributs().put("email", nameemail);
	    csv.getAttributs().put("id", nameid);
	    csv.setNameNode("fileCSV");
	    csv.getContenu().clear();
		
		
	    
		// Lecture du fichier CSV
		String targetString = "";
		try {
			 BufferedReader br = new BufferedReader(
		        new InputStreamReader(
		            new FileInputStream(cheminVersLeFichierCSV), encoding)); 
		
			String line;
			while ((line = br.readLine()) != null) {
				targetString = targetString + line + "\n";
			}
			br.close();
		} catch (IOException e) {
			commandes.ErrorFile(cheminVersLeFichierCSV); 
			e.printStackTrace();
			return false;
		}
		
		String[] target = targetString.split("\\n");

		 if(!target[0].contains(separator)||!target[0].contains(nameid)
		    		||!target[0].contains(nameemail)||!target[0].contains(nameStudent)
		    		||!target[0].contains(firstnameStudent)) {
		    	JOptionPane.showMessageDialog(null, "<html><p>Le fichier CSV ne correspond pas à la définition des paramètres d'importation.</p>"
		    			+ "<p>Les paramètres d'importation sont :</p>"
		    			+ "<ol><li>Séparateur : "+separator +"</li>"
		    			+ "<li>Champ nom de l'étudiant : "+nameStudent+"</li>"
		    			+ "<li>Champ prénom de l'étudiant : "+firstnameStudent+"</li>"
		    			+ "<li>Champ identifiant de l'étudiant : " +nameid +"</li>"
		    			+ "<li>Champ email de l'étudiant : "+nameemail +"</li></ol></html>", "Erreur CSV", JOptionPane.INFORMATION_MESSAGE);
		    	return false;
		    }
	    
		String[] line1 = target[0].split(separator);
		for(int j = 0 ; j < line1.length; j++) {
			line1[j] = line1[j].replaceAll("\"", "");
		}
		
		for(int i = 1 ; i < target.length ; i++) {
			node nodeEtudiant = new node();
			nodeEtudiant.setNameNode("student");
			for(int j = 0 ; j < line1.length; j++) {
				String value = String.valueOf(target[i].split(separator)[j]).replaceAll("\"", "");
				nodeEtudiant.getAttributs().put(line1[j], value);
			}
			
			if(nodeEtudiant.getAttributs().get(nameemail)!=null 
					&& nodeEtudiant.getAttributs().get(nameid)!=null 
					&& nodeEtudiant.getNbrAttributs()==4) {
								
				node n1 = csv.retourneFirstNodeByNameAndAttributValueExactStrict("student", nameid, nodeEtudiant.getAttributs().get(nameid));
				node n2 = csv.retourneFirstNodeByNameAndAttributValueExactStrict("student", nameemail, nodeEtudiant.getAttributs().get(nameemail));
				
				if(n1==null && n2==null) csv.getEnfants().add(nodeEtudiant);
			}
		}
		
		new ecritureBaseListesEtudiants(csv);
		return true;

	}
		
		
		
}

