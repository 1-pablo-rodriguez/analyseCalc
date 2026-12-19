package fenetres;



import java.awt.Component;
import java.awt.Dimension;
import java.awt.HeadlessException;
import java.awt.Image;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

import baseEvaluation.IndexBaseEvaluation;
import baseEvaluation.creerNouvelleEvaluation;
import baseEvaluation.recupeNodeBaseEvaluations;
import calc.commandes;
import xml.node;
import xml.transformeXLMtoNode;



/**
 * 
 * @author pabr6
 *
 */
public class ChargePathBaseEvaluation extends JFileChooser {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	boolean avecFusion = false;
	public static boolean erreurLecture = false;
	/**
	 * fusionWithDefaut : True avec fusion de la base par défaut.
	 * @param fusionWithDefaut
	 */
	public ChargePathBaseEvaluation(Boolean fusionWithDefaut) {
		erreurLecture = true;
		avecFusion = fusionWithDefaut;
		setDialogTitle("Sélectionner la base de données des évaluations.");
		setFileFilter(new FileNameExtensionFilter("Base de données des évaluations", "xml"));
		setPreferredSize(new Dimension(550, 420));
		if (showOpenDialog(null) != JFileChooser.APPROVE_OPTION) return;
		Path fichier = getSelectedFile().toPath().toAbsolutePath().normalize();
		if (avecFusion) fusionBaseWithDefaut(fichier);
		else openFileXML(fichier);
	}


	@Override
     protected JDialog createDialog( Component parent ) throws HeadlessException {
        JDialog dialog = super.createDialog( parent );
        Image img = new ImageIcon(getClass().getResource("/resources/evalwriter.png") ).getImage();
        dialog.setIconImage(img);
        return dialog;
    }

	
	/**
	 * 
	 * @param file
	 */
	private void openFileXML(Path fichier) {
		var chargement = new recupeNodeBaseEvaluations(fichier.getParent().toString(), fichier.getFileName().toString());
		erreurLecture = !chargement.isChargee();
	}

	private void fusionBaseWithDefaut(Path fichier) {
		try {
			Path destination = IndexBaseEvaluation.fichierParDefaut();
			if (Files.exists(destination) && Files.isSameFile(fichier, destination)) {
				throw new IOException("Sélectionnez une base différente de la base par défaut.");
			}
			String xml = IndexBaseEvaluation.estIndex(fichier)
					? IndexBaseEvaluation.reconstituerBase(fichier).toString() : Files.readString(fichier);
			new transformeXLMtoNode(xml, false, null);
			node racine = transformeXLMtoNode.getNodeRoot();
			if (racine.getEnfants().size() != 1
					|| !List.of("evaluationsCalc", "evaluations").contains(racine.getEnfant(0).getNameNode())) {
				throw new IOException("Le fichier sélectionné ne contient pas une base d’évaluations.");
			}
			List<node> importees = List.copyOf(racine.getEnfant(0).getEnfants());

			node catalogue = recupeNodeBaseEvaluations.lireCatalogue(destination);
			Set<IdentiteEvaluation> presentes = new HashSet<>();
			for (node evaluation : catalogue.getEnfants()) presentes.add(IdentiteEvaluation.de(evaluation));
			commandes.PathBaseEvaluationDefaut = true;
			commandes.PathBaseEvaluations = destination.getParent().toString();
			commandes.NameBaseEvaluations = destination.getFileName().toString();
			commandes.evaluationsBase = catalogue;
			for (node evaluation : importees) {
				if ("evaluation".equals(evaluation.getNameNode()) && evaluation.getAttributs().containsKey("date")
						&& presentes.add(IdentiteEvaluation.de(evaluation))) {
					new creerNouvelleEvaluation(evaluation, evaluation.getAttributs().get("name"), false, true);
				}
			}
			erreurLecture = !new recupeNodeBaseEvaluations().isChargee();
		} catch (IOException e) {
			JOptionPane.showMessageDialog(null, "La fusion des bases n’a pas abouti.\n" + e.getMessage(),
					"Base des évaluations", JOptionPane.ERROR_MESSAGE);
		}
	}

	private record IdentiteEvaluation(String date, String nom) {
		static IdentiteEvaluation de(node evaluation) {
			return new IdentiteEvaluation(evaluation.getAttributs().get("date"), evaluation.getAttributs().get("name"));
		}
	}

	public static boolean isErreurLecture() {
		return erreurLecture;
	}

	
	
	
}
