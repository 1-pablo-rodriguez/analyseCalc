package fenetres;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.HeadlessException;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import calc.chargementParametresFichierAnalyse;
import calc.commandes;
import xml.node;
import xml.transformeXLMtoNode;

/**
 * Chargement d'un fichier d'analyse Calc.
 * @author pabr6
 */
public class ChargeFichierXML extends JFileChooser {

	private static final long serialVersionUID = 1L;
	private boolean chargementReussi;
	private Path fichierAnalyse;
	private node sujetLu;

	public ChargeFichierXML() {
		this(true);
	}

	ChargeFichierXML(boolean chargerImmediatement) {
		setDialogTitle("Sélectionner un fichier d'analyse");
		setFileFilter(new FileNameExtensionFilter("Fichier d'analyse .XML", "xml"));
		if (commandes.PathFilenameAnalysis != null && !commandes.PathFilenameAnalysis.isEmpty()) {
			setCurrentDirectory(new File(commandes.PathFilenameAnalysis));
		}
		setPreferredSize(new Dimension(550, 420));

		if (showOpenDialog(null) != JFileChooser.APPROVE_OPTION || getSelectedFile() == null) return;

		Path fichier = getSelectedFile().toPath().toAbsolutePath();
		if (!fichier.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".xml")) {
			JOptionPane.showMessageDialog(null, "Veuillez sélectionner un fichier au format XML.");
			return;
		}
		lireFichierAnalyse(fichier);
		if (chargerImmediatement) chargerEnMemoire();
	}

	public boolean isChargementReussi() {
		return chargementReussi;
	}

	@Override
	protected JDialog createDialog(Component parent) throws HeadlessException {
		JDialog dialog = super.createDialog(parent);
		Image img = new ImageIcon(getClass().getResource("/resources/evalwriter.png")).getImage();
		dialog.setIconImage(img);
		return dialog;
	}

	String nomPropose() {
		if (sujetLu == null) return null;
		String titre = sujetLu.getAttributs().get("titre");
		if (titre != null && !titre.isBlank()) return node.decoderEntitesXML(titre);
		String nom = fichierAnalyse.getFileName().toString();
		return nom.substring(0, nom.length() - 4);
	}

	private void lireFichierAnalyse(Path fichier) {
		try {
			node sujet = lireSujet(fichier);
			if (!fichierSujetValide(sujet)) {
				JOptionPane.showMessageDialog(null, "Le fichier d'analyse doit commencer par un élément <classeur>.");
				return;
			}

			fichierAnalyse = fichier;
			sujetLu = sujet;
		} catch (SAXException e) {
			JOptionPane.showMessageDialog(null, "Le fichier d'analyse n'est pas un XML valide.\n" + e.getMessage());
		} catch (IOException | ParserConfigurationException e) {
			JOptionPane.showMessageDialog(null, "Impossible de charger le fichier d'analyse.\n" + e.getMessage());
		}
	}

	boolean chargerEnMemoire() {
		if (sujetLu == null) return false;
		try {
			chargerSujet(fichierAnalyse, sujetLu);
			chargementReussi = true;
		} catch (CloneNotSupportedException e) {
			JOptionPane.showMessageDialog(null, "Impossible de préparer le fichier d’analyse.\n" + e.getMessage());
		}
		return chargementReussi;
	}

	static void chargerSujet(Path fichier, node sujet) throws CloneNotSupportedException {
		String nomFichier = fichier.getFileName().toString();
		String nomAnalyse = sujet.getAttributs().get("analysis_filename");
		if (nomAnalyse == null || nomAnalyse.isBlank()) sujet.addAttribut("analysis_filename", nomFichier);
		node sauvegarde = sujet.clone();
		commandes.initialiseParametresSettingsProprietes();
		commandes.evaluationChargeEnMemoire = null;
		commandes.IndexEvaluationCharger = -1;
		commandes.NameEvaluationCharger = "";
		commandes.sujet = sujet;
		commandes.sujetSauvegarde = sauvegarde;
		commandes.path = fichier.toAbsolutePath().getParent().toString();
		commandes.PathFilenameAnalysis = commandes.path;
		commandes.nameSujet = nomFichier;
		new chargementParametresFichierAnalyse();
		commandes.fichierAnalyseValide = true;
	}

	static node lireSujet(Path fichier) throws IOException, ParserConfigurationException, SAXException {
		String code = Files.readString(fichier);
		if (code.startsWith("\uFEFF")) code = code.substring(1);

		// Les fichiers d’analyse peuvent contenir des noms ODF sans déclaration de préfixe.
		SAXParserFactory factory = SAXParserFactory.newDefaultInstance();
		factory.setNamespaceAware(false);
		factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
		factory.newSAXParser().parse(new InputSource(new StringReader(code)), new DefaultHandler());

		new transformeXLMtoNode(code, false, null);
		return transformeXLMtoNode.getNodeRoot().retourneFirstEnfant();
	}

	public static boolean fichierSujetValide(node sujet) {
		return sujet != null && "classeur".equals(sujet.getNameNode());
	}
}
