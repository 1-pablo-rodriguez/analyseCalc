package actions;

import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.xml.parsers.ParserConfigurationException;

import org.xml.sax.SAXException;

import AnalyseCalc.Classeur2;
import calc.commandes;
import calcul.enumerations;
import calcul.enumerations.LocationFile;
import fenetres.evaluate;
import xml.EnsembleFichiers;
import xml.LecturesDossiers;
import xml.node;
import xml.transformeXLMtoNode;

public class actNewFichierAnalyse extends AbstractAction{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	{
		putValue(Action.LARGE_ICON_KEY, new ImageIcon(evaluate.class.getResource("/resources/fichierODF.png")));
		putValue( Action.NAME, "Génère un nouveau fichier d'analyse" );
        putValue( Action.SMALL_ICON, new ImageIcon(evaluate.class.getResource("/resources/fichierODFmini.png")) );
        putValue( Action.MNEMONIC_KEY, KeyEvent.VK_N );
        putValue( Action.SHORT_DESCRIPTION, "Générer un nouveau fichier d'analyse (CTRL+N)" );
        putValue( Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK) ); 
       }
	@Override
	public void actionPerformed(ActionEvent e) {
		JFileChooser chooser = new JFileChooser();
		chooser.setDialogTitle("Choisir un fichier ODF");
		chooser.setCurrentDirectory(new File(commandes.path));
		chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
		chooser.setFileFilter(new FileNameExtensionFilter("Format ODF", "ods"));
		chooser.setAcceptAllFileFilterUsed(true);

		if (chooser.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) return;

		try {
			File fichier = chooser.getSelectedFile();
			node sujet = importerClasseur(fichier);
			String nomFichier = fichier.getName();
			commandes.nameSujet = nomFichier.substring(0, nomFichier.lastIndexOf('.')) + ".xml";
			commandes.path = chooser.getCurrentDirectory().getAbsolutePath();
			commandes.PathFilenameAnalysis = commandes.path;
			sujet.addAttribut("analysis_filename", commandes.nameSujet);
			commandes.sujetSauvegarde = sujet.clone();
			commandes.sujet = sujet;
			commandes.fichierAnalyseValide = true;
			commandes.evaluationChargeEnMemoire = null;
			commandes.evaluationsBase = null;
			commandes.IndexEvaluationCharger = -1;
			commandes.NameEvaluationCharger = "";
			commandes.analysis_filename = commandes.nameSujet;
			commandes.chargementParametresDepuisNodeSujet();

			fenetres.create.getTree().setVisible(true);
			fenetres.create.constructionTree();
			fenetres.create.getTextNodeSelect().afficheChargementFichierAnalyse();
			sujet.saveNodeEnXMLinNewFile("sujet.xml", commandes.pathApp);
			commandes.ecritCode = true;
		} catch (ParserConfigurationException | SAXException | IOException | CloneNotSupportedException | RuntimeException e1) {
			JOptionPane.showMessageDialog(null, e1.toString(), "Avertissement", JOptionPane.WARNING_MESSAGE);
			e1.printStackTrace();
		}
		
	}

	static node importerClasseur(File fichier) throws ParserConfigurationException, SAXException, IOException, CloneNotSupportedException {
		int indexClasseur = EnsembleFichiers.getListeContentTableur().size();
		new LecturesDossiers(LocationFile.PourUnSeulFichier, fichier.getAbsolutePath());
		if (EnsembleFichiers.getListeContentTableur().size() <= indexClasseur) {
			throw new IOException("Impossible de lire le classeur « " + fichier.getName() + " ».");
		}
		new transformeXLMtoNode(EnsembleFichiers.getListeContentTableur().get(indexClasseur), false, null);
		node odf = transformeXLMtoNode.getNodeRoot();
		node contenu = odf.retourneFirstEnfant("office:document-content");
		if (contenu == null || contenu.retourneFirstEnfant("table:table") == null) {
			throw new IOException("Le classeur « " + fichier.getName() + " » ne contient aucune feuille lisible.");
		}

		commandes.initialiseParametresEvaluation();
		commandes.initialiseParametresSettingsProprietes();
		Classeur2 classeur = new Classeur2(odf, indexClasseur, enumerations.typeFichier.fichier_analyse);
		node sujet = classeur.convertClasseurToNode(enumerations.typeFichier.fichier_analyse).retourneFirstEnfant("classeur");
		if (sujet == null || sujet.retourneAllEnfants("feuille").size() != classeur.getFeuilles().size()) {
			throw new IOException("Impossible de convertir toutes les feuilles du classeur « " + fichier.getName() + " ».");
		}
		node stylesAutomatiques = contenu.retourneFirstEnfant("office:automatic-styles");
		if (stylesAutomatiques != null) {
			stylesAutomatiques.addAllEnfants(odf.retourneAllEnfants("office:document-styles"));
			node styles = stylesAutomatiques.retourneFirstEnfant("office:document-styles");
			if (styles != null) styles.removeAllAttributs();
			sujet.addEnfant(stylesAutomatiques);
		}
		return sujet;
	}
	


}
