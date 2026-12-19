package baseEvaluation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.swing.JOptionPane;

import calc.commandes;
import xml.node;

/** Charge les informations nécessaires à la liste des évaluations. */
public class recupeNodeBaseEvaluations {
	private boolean chargee;
	private boolean hasEvaluation;

	public recupeNodeBaseEvaluations() {
		this(IndexBaseEvaluation.fichierActif(), commandes.PathBaseEvaluationDefaut);
	}

	public recupeNodeBaseEvaluations(String dossier, String nomFichier) {
		this(Path.of(dossier, nomFichier).toAbsolutePath(), false);
	}

	public static recupeNodeBaseEvaluations chargerBaseParDefaut() {
		return new recupeNodeBaseEvaluations(IndexBaseEvaluation.fichierParDefaut(), true);
	}

	public static recupeNodeBaseEvaluations chargerIndexParDefaut() {
		return new recupeNodeBaseEvaluations(Path.of(IndexBaseEvaluation.NOM_FICHIER).toAbsolutePath(), true);
	}

	private recupeNodeBaseEvaluations(Path fichier, boolean baseParDefaut) {
		try {
			node evaluations = lireCatalogue(fichier);
			commandes.evaluationsBase = evaluations;
			commandes.PathBaseEvaluations = fichier.getParent().toString();
			commandes.NameBaseEvaluations = fichier.getFileName().toString();
			commandes.PathBaseEvaluationDefaut = baseParDefaut;
			hasEvaluation = !evaluations.getEnfants().isEmpty();
			chargee = true;
		} catch (IOException e) {
			JOptionPane.showMessageDialog(null,
					"Impossible de charger la base des évaluations.\n" + fichier + "\n" + e.getMessage(),
					"Base des évaluations", JOptionPane.ERROR_MESSAGE);
		}
	}

	public static node lireCatalogue(Path fichier) throws IOException {
		if (IndexBaseEvaluation.estIndex(fichier)) return IndexBaseEvaluation.lireCatalogue(fichier);
		String texte = Files.readString(fichier).replace("\t", "").replace("\r", "").replace("\n", "");
		if (!texte.matches("(?s)^\\s*(?:<\\?xml[^?]*\\?>\\s*)?<evaluations(?:Calc)?(?:\\s[^>]*|)>.*</evaluations(?:Calc)?>\\s*$")) {
			throw new IOException("Ce fichier n’est pas une base d’évaluations d’AnalyseCalc.");
		}
		return new node().allFirstNodesEvaluationFichierOnly(texte);
	}

	public boolean isHasEvaluation() {
		return hasEvaluation;
	}

	public boolean isChargee() {
		return chargee;
	}
}
