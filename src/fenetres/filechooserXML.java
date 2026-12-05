package fenetres;

import java.awt.Dimension;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

import calc.commandes;
import outils.verificationFichierAnalyse;
import xml.transformeXLMtoNode;


public class filechooserXML extends JFileChooser {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;


	public filechooserXML() {
		setDialogTitle("Choisir un fichier d'analyse");

		 FileNameExtensionFilter filter = new FileNameExtensionFilter("Fichier d'analyse .XML", "xml");
		 setFileFilter(filter);
		 
		 if(!calc.commandes.PathFilenameAnalysis.isEmpty()) {
			 File file = new File(calc.commandes.PathFilenameAnalysis ); //+ "\\" + utils.filename + ".xml"
	     	setCurrentDirectory(file);
		 }
		 
		 	
		 setPreferredSize(new Dimension(550, 420));
		 
		int response =  showOpenDialog(null);
		if(response == JFileChooser.APPROVE_OPTION) {
			calc.commandes.initialiseParametresSettingsProprietes();;
			
			File file = new File(getSelectedFile().getAbsolutePath());
			System.out.println(file.getPath() +  "\n" + file.getName());
			String ext = file.getName().substring(file.getName().lastIndexOf("."));
			
			if(ext.equals(".xml")){
				openFileXML(file);
			}			
		}
	}
	

	
	
	private void openFileXML(File file) {
		calc.commandes.fichierAnalyseValide=true;
		calc.commandes.path = file.getPath().substring(0,file.getPath().lastIndexOf("\\"));
		calc.commandes.PathFilenameAnalysis =  getCurrentDirectory().getPath();
		calc.commandes.nameSujet = file.getName().toString();
		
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
			new transformeXLMtoNode(targetString.toString(), false, null);
			commandes.sujet = transformeXLMtoNode.getNodeRoot();
					
			new verificationFichierAnalyse();

			
			//Chargement des paramètres du fichier d'analyse
//			meptl.chargementParametresFichierAnalyse();
			
			// Rechercher des erreurs dans le fichier d'analyse
//			new verificationFichierAnalyse();
		
			
		} catch (UnsupportedEncodingException e1) {
			e1.printStackTrace();
		} catch (FileNotFoundException e1) {
			e1.printStackTrace();
		} catch (Exception e) {
		}
		
	}
	
	
	/**
	 * Verification rapide du fichier.
	 * @return
	 */
	public static boolean fichierSujetValide () {
		if(calc.commandes.sujet==null) {System.out.println("Le fichier est null."); return false;}
		if(!calc.commandes.sujet.getNameNode().equals("classeur")) {System.out.println("Ce n'est pas un classeur."); calc.commandes.fichierAnalyseValide=true; return false;}
		calc.commandes.fichierAnalyseValide=false;
		return true;
	}

}
