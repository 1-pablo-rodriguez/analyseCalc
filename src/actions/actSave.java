package actions;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;

import fenetres.create;
import xml.ecritureFileXML;


public class actSave extends AbstractAction{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	{
        putValue( Action.NAME, "Enregister" );
        putValue( Action.SMALL_ICON, new ImageIcon( create.class.getResource("/resources/save.png")) );
        putValue( Action.MNEMONIC_KEY, KeyEvent.VK_S );
        putValue( Action.SHORT_DESCRIPTION, "Enregistrer (CTRL+S)" );
        putValue( Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK ) ); 
    }
	@Override
	public void actionPerformed(ActionEvent e) {
		Pattern p =  Pattern.compile("[.xml]\\b");
       	Matcher m = p.matcher(calc.commandes.nameSujet);
       	
       	String message="";
       	
       	if(m.find()) {
       		message="\"Voulezzz-vous enregistrer le fichier \"" +  calc.commandes.nameSujet + "\"\n"
           			+ "Dans le dossier " + calc.commandes.PathFilenameAnalysis;
       	}else {
       		message="\"Voulezzz-vous enregistrer le fichier \"" +  calc.commandes.nameSujet + ".xml\"\n"
           			+ "Dans le dossier " + calc.commandes.PathFilenameAnalysis;
       		calc.commandes.nameSujet = calc.commandes.nameSujet + ".xml";
       	}
      	
       	int input = JOptionPane.showConfirmDialog(null, message);
       	
       	if(input==0) {
           	//           		verificationFichierAnalyse.MiseAJourHashNomFichierAnalyse(calc.commandes.nameSujet);
							if(calc.commandes.sujet.retourneFirstEnfant("settings")==null) {
								calc.commandes.sujet = ecritureFileXML.addSetting(calc.commandes.sujet);
							}
							calc.commandes.sujet.saveNodeEnXML(calc.commandes.nameSujet , calc.commandes.PathFilenameAnalysis);
			//				ecritureFileXML.ecritureNodeEnXML(calc.commandes.sujet, calc.commandes.nameSujet , calc.commandes.PathFilenameAnalysis, ecritureFileXML.typeFichier.fichier_analyse);
//			   				Run.ecritureNodeEnXML(calc.commandes.sujet, calc.commandes.nameSujet ,calc.commandes.PathFilenameAnalysis,"sujet");
					        	
					        	if(m.find()) {
					        		fenetres.create.getTextNodeSelect().setText("Le fichier \"" +  calc.commandes.nameSujet + " a été réenregistré.\n\n"
				    						+ "Il se trouve dans le dossier " + calc.commandes.PathFilenameAnalysis);
					        	}else {
					        		fenetres.create.getTextNodeSelect().setText("Le fichier \"" + calc.commandes.nameSujet + ".xml\" a été réenregistré.\n\n"
				    						+ "Il se trouve dans le dossier " + calc.commandes.PathFilenameAnalysis);
					        	}
       	}	
	}

}
