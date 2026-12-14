package evaluer;

import static list.listeAttributsAnalyseCalc.SUIVI_ERREUR;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

import outils.BaremeAttribut;
import outils.StatistiquesEvaluation.ErreurCommune;
import outils.feedback2;
import outils.resultatNotationParComparaison;
import xml.node;

record EmpreinteErreurs(String sha256, List<ErreurCommune> erreurs, int nombreErreursDistinctes) {
	static final String ATTRIBUT_SOUS_OBJET = "refSousObjet";
	private static final String ATTRIBUT_POLICE = "Police";
	private static final Pattern CHIFFRES = Pattern.compile("\\p{Nd}+");
	private static final List<String> ATTRIBUTS_EMPLACEMENT = List.of(
			"nomFeuille", "RefLigne", "RefColonne", "nomObjet", "baseCellAddress", ATTRIBUT_SOUS_OBJET);
	private record ErreurDistincte(String feuille, String cheminHorsFeuille, String critere, String valeur) {}
	private record ErreurEncodee(String contenu, ErreurCommune detail, ErreurDistincte cleDeComptage) {}

	static node reporterSuivi(node sujet, node resultat) {
		if (Boolean.parseBoolean(sujet.getAttributs().get(SUIVI_ERREUR))) {
			resultat.addAttribut(SUIVI_ERREUR, "true");
		}
		return resultat;
	}

	static EmpreinteErreurs calculer(node analyse) {
		List<ErreurEncodee> erreurs = new ArrayList<>();
		for (node resultat : analyse.retourneAllEnfants("resultat")) {
			var attributs = resultat.getAttributs();
			if ("true".equals(attributs.get(SUIVI_ERREUR)) && "false".equals(attributs.get("correct"))
					&& Integer.parseInt(attributs.get("total")) > 0) {
				erreurs.add(encoderErreur(resultat, analyse));
			}
		}
		erreurs.sort(Comparator.comparing(ErreurEncodee::contenu));
		MessageDigest hachage = sha256Disponible();
		var erreursDistinctes = new HashSet<ErreurDistincte>();
		for (ErreurEncodee erreur : erreurs) {
			hachage.update(erreur.contenu().getBytes(StandardCharsets.UTF_8));
			erreursDistinctes.add(erreur.cleDeComptage());
		}
		return new EmpreinteErreurs(HexFormat.of().formatHex(hachage.digest()),
				erreurs.stream().map(ErreurEncodee::detail).toList(), erreursDistinctes.size());
	}

	static String calculerEmpreinteAttributs(node analyse) {
		List<String> comparaisons = new ArrayList<>();
		for (node resultat : analyse.retourneAllEnfants("resultat")) {
			var attributs = resultat.getAttributs();
			String correct = attributs.get("correct");
			if (!"true".equals(correct) && !"false".equals(correct)) continue;
			StringBuilder entree = encoderEmplacement(resultat, analyse);
			String critere = nomCritere(resultat);
			ajouterChamp(entree, critere);
			ajouterChamp(entree, valeurPourEmpreinte(critere, attributs.get("valeurEtudiant")));
			ajouterChamp(entree, correct);
			comparaisons.add(entree.toString());
		}
		comparaisons.sort(null);
		MessageDigest hachage = sha256Disponible();
		for (String comparaison : comparaisons) {
			hachage.update(comparaison.getBytes(StandardCharsets.UTF_8));
		}
		return HexFormat.of().formatHex(hachage.digest());
	}

	private static StringBuilder encoderEmplacement(node resultat, node analyse) {
		StringBuilder entree = new StringBuilder();
		for (node parent = resultat.getParent(); parent != null && parent != analyse; parent = parent.getParent()) {
			ajouterChamp(entree, parent.getNameNode());
			for (String attribut : ATTRIBUTS_EMPLACEMENT) {
				ajouterChamp(entree, parent.getAttributs().get(attribut));
			}
		}
		ajouterChamp(entree, ""); // Fin du chemin dans le classeur.
		ajouterChamp(entree, resultat.getAttributs().get("nomNode"));
		ajouterChamp(entree, resultat.getAttributs().get(ATTRIBUT_SOUS_OBJET));
		return entree;
	}

	private static String nomCritere(node resultat) {
		var attributs = resultat.getAttributs();
		return Objects.toString(attributs.getOrDefault(resultatNotationParComparaison.ATTRIBUT_CRITERE,
				attributs.get("description")), "");
	}

	private static String valeurPourEmpreinte(String critere, String valeur) {
		String texte = Objects.toString(valeur, "");
		return ATTRIBUT_POLICE.equals(critere) ? CHIFFRES.matcher(node.decoderEntitesXML(texte)).replaceAll("") : texte;
	}

	private static ErreurEncodee encoderErreur(node resultat, node analyse) {
		StringBuilder entree = encoderEmplacement(resultat, analyse);
		List<String> emplacement = new ArrayList<>();
		String feuille = null;
		for (node parent = resultat.getParent(); parent != null && parent != analyse; parent = parent.getParent()) {
			String repere = decrireEmplacement(parent, parent == resultat.getParent());
			if (!repere.isBlank()) emplacement.add(repere);
			if ("feuille".equals(parent.getNameNode())) feuille = parent.getAttributs().get("nomFeuille");
		}
		var attributs = resultat.getAttributs();
		String sousObjet = attributs.get(ATTRIBUT_SOUS_OBJET);
		String critere = nomCritere(resultat);
		String valeur = valeurPourEmpreinte(critere, attributs.get("valeurEtudiant"));
		ErreurDistincte cleDeComptage = new ErreurDistincte(feuille, feuille == null ? entree.toString() : null, critere, valeur);
		ajouterChamp(entree, critere);
		ajouterChamp(entree, valeur);
		Collections.reverse(emplacement);
		if (sousObjet != null && !sousObjet.isBlank()) emplacement.add(sousObjet);
		String valeurAffichee = ATTRIBUT_POLICE.equals(critere) ? valeur : node.decoderEntitesXML(valeur);
		ErreurCommune detail = new ErreurCommune(node.decoderEntitesXML(String.join(" · ", emplacement)),
				node.decoderEntitesXML(critere), valeurAffichee);
		return new ErreurEncodee(entree.toString(), detail, cleDeComptage);
	}

	private static String decrireEmplacement(node parent, boolean direct) {
		var attributs = parent.getAttributs();
		return switch (parent.getNameNode()) {
			case "feuille" -> Objects.toString(attributs.get("nomFeuille"), "");
			case "cellule" -> lettresColonne(attributs.get("RefColonne")) + Objects.toString(attributs.get("RefLigne"), "");
			case "ligne" -> direct ? "ligne " + Objects.toString(attributs.get("RefLigne"), "") : "";
			case "colonne" -> "colonne " + lettresColonne(attributs.get("RefColonne"));
			case "graphic" -> "diagramme " + Objects.toString(attributs.get("nomObjet"), "");
			case "formatsConditionnels" -> Objects.toString(BaremeAttribut.lire(attributs.get("baseCellAddress")).valeur(), "");
			case "barreDeDonnees" -> "barre de données " + Objects.toString(attributs.get(ATTRIBUT_SOUS_OBJET), "");
			default -> "";
		};
	}

	private static String lettresColonne(String numeroColonne) {
		if (numeroColonne == null) return "";
		try {
			return feedback2.ConvertirNumColonneEnString(Integer.parseInt(numeroColonne));
		} catch (NumberFormatException e) {
			return numeroColonne;
		}
	}

	private static void ajouterChamp(StringBuilder entree, String valeur) {
		String texte = Objects.toString(valeur, "");
		// La longueur sépare les champs même si les valeurs contiennent des séparateurs ou des sauts de ligne.
		entree.append(texte.length()).append(':').append(texte);
	}

	private static MessageDigest sha256Disponible() {
		try {
			return MessageDigest.getInstance("SHA-256");
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-256 indisponible", e);
		}
	}
}
