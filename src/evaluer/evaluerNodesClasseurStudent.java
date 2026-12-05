package evaluer;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Map;

import calc.commandes;
import outils.outils;
import outils.resultatNotationParComparaison;
import xml.creerNodeEvaluationEtudiant;
import xml.node;

public class evaluerNodesClasseurStudent {
	
	private creerNodeEvaluationEtudiant nAna ;
	private node nodeEtudiant = new node();
	private final Map<node, node> sectionsCommentaires = new IdentityHashMap<>();
	
	/**
	 * Evaluer les fichiers des étudiants.<br>
	 * Commence par évaluer les feuilles (nodes colonne, lignes puis cellules).<br>
	 * Puis evalue le node graphic par le nomObjet="nameObject".<br>
	 * @param ana
	 * @param nodStudent
	 */
	public evaluerNodesClasseurStudent(creerNodeEvaluationEtudiant ana, node nodStudent) {
		nodeEtudiant = nodStudent;
		nAna = ana;
		evaluerLesFeuilles();
		evaluerLesFormatsConditionnels();
		evaluerLesGraphics();
		insererCommentaires(commandes.sujet, nAna, new IdentityHashMap<>());
	}

	private void insererCommentaires(node sujet, node section, Map<node, Integer> positions) {
		node destination = sectionsCommentaires.getOrDefault(sujet, section);
		if (node.estNomCommentaire(sujet.getNameNode())) {
			String texte = sujet.lireTexteCommentaire();
			if (!texte.isBlank()) {
				node commentaire = new node("commentaire");
				commentaire.enregistrerTexteCommentaire(texte);
				int position = positions.getOrDefault(destination, 0);
				destination.addEnfant(position, commentaire);
				positions.put(destination, position + 1);
			}
			return;
		}
		for (node enfant : sujet.getEnfants()) {
			if (enfant != null) insererCommentaires(enfant, destination, positions);
		}
	}

	/**
	 * Evaluer les feuilles les unes après les autres.<br>
	 */
	private void evaluerLesFeuilles() {
		for (node feuilleSujet : commandes.sujet.retourneAllEnfants("feuille")) {
			if (!feuilleSujet.isEvaluer()) {
				continue;
			}

			String nomAvecBareme = feuilleSujet.getAttributs().get("nomFeuille");
			int separateurBareme = nomAvecBareme == null ? -1 : nomAvecBareme.indexOf('‽');
			String nomAttendu = separateurBareme < 0 ? nomAvecBareme : nomAvecBareme.substring(0, separateurBareme);
			node feuilleEtudiant = trouveLaFeuilleEtudiant(nomAttendu);

			node anaFeuille = new node("feuille");
			sectionsCommentaires.put(feuilleSujet, anaFeuille);
			anaFeuille.getAttributs().put("nomFeuille", nomAttendu);
			String titre = feuilleSujet.getAttributs().get("titre1");
			if (titre != null && !titre.isBlank()) {
				anaFeuille.addAttribut("titre1", titre);
			}
			evaluerAttributs.copierSousTitres(feuilleSujet, anaFeuille);
			nAna.addEnfant(anaFeuille);
			if (separateurBareme >= 0) {
				evaluerNomFeuille(nomAvecBareme, feuilleEtudiant, anaFeuille);
			}
			evaluerLesColonnes(feuilleSujet, feuilleEtudiant);
			evaluerLesLignes(feuilleSujet, feuilleEtudiant);
			if (feuilleEtudiant == null) {
				for (node resultat : anaFeuille.retourneAllEnfants("resultat")) {
					resultat.addAttribut("correct", "false");
					resultat.addAttribut("point", "0");
				}
			}
			anaFeuille.calculPoints();
		}
	}

	private void evaluerNomFeuille(String nomAvecBareme, node feuilleEtudiant, node anaFeuille) {
		String nomEtudiant = feuilleEtudiant == null ? "Feuille introuvable" : feuilleEtudiant.getAttributs().get("nomFeuille");
		resultatNotationParComparaison resultat = new resultatNotationParComparaison(
			false, false, "feuille", "nomFeuille", nomAvecBareme, nomEtudiant, 0, 0
		);
		new outils().TraitePoint(nomAvecBareme, resultat);
		if (feuilleEtudiant != null && !resultat.isOptionnel()) {
			resultat.setCorrect(true);
			resultat.setPoint(resultat.getTotal());
		}
		anaFeuille.addEnfant(resultat.getResultat());
	}
	
	/**
	 * Evaluer les graphics les uns après les autres.<br>
	 */
	private void evaluerLesGraphics() {
		for (node graphicSujet : commandes.sujet.retourneAllEnfants("graphic")) {
			if(graphicSujet.isEvaluer()) {
				node graphicEtudiant = trouveLeGraphicEtudiant(graphicSujet.getAttributs().get("nomObjet"),graphicSujet.getAttributs().get("TitreGraphique"), graphicSujet.getAttributs().get("type") );
				node anaGraphic = new node("graphic");
				sectionsCommentaires.put(graphicSujet, anaGraphic);
				anaGraphic.getAttributs().put("nomObjet", graphicSujet.getAttributs().get("nomObjet"));
				evaluerAttributs.copierSousTitres(graphicSujet, anaGraphic);
				nAna.addEnfant(anaGraphic);
				new evaluerAttributs(graphicSujet, graphicEtudiant, nAna, sectionsCommentaires);
				anaGraphic.calculPoints();
			}
		}
	}
	
	/**
	 * evaluer les formats conditionnels.<br>
	 */
	private void evaluerLesFormatsConditionnels() {
		ArrayList<node> List = commandes.sujet.retourneAllEnfants("formatsConditionnels");
		for (node formatsConditionnels : List) {
			if(formatsConditionnels.isEvaluer()) {
				String plage = formatsConditionnels.getAttributs().get("baseCellAddress");
				node anaFormatConditionnel = new node("formatsConditionnels");
				sectionsCommentaires.put(formatsConditionnels, anaFormatConditionnel);
				anaFormatConditionnel.getAttributs().put("baseCellAddress", plage);
				evaluerAttributs.copierSousTitres(formatsConditionnels, anaFormatConditionnel);
				nAna.addEnfant(anaFormatConditionnel);
				if (!formatsConditionnels.retourneAllEnfants("formatConditionnel").isEmpty()) {
					node formatsEtudiant = trouveLesFormatsConditionnelsEtudiant(plage);
					new evaluerAttributs(formatsConditionnels, formatsEtudiant, nAna, sectionsCommentaires);
				}
				evaluerLesBarresDeDonnees(formatsConditionnels, anaFormatConditionnel, plage);
				anaFormatConditionnel.calculPoints();
			}
		}
	}

	private void evaluerLesBarresDeDonnees(node formatsSujet, node analyse, String plageAvecBareme) {
		var barresSujet = formatsSujet.retourneAllEnfants("barreDeDonnees");
		if (barresSujet.isEmpty()) return;

		String plage = outils.withoutPoint(plageAvecBareme);
		var barresEtudiant = new ArrayList<node>();
		if (nodeEtudiant != null && plage != null && !plage.isBlank()) {
			for (node groupe : nodeEtudiant.retourneAllEnfants("formatsConditionnels")) {
				if (plage.equalsIgnoreCase(groupe.getAttributs().get("baseCellAddress"))) {
					barresEtudiant.addAll(groupe.retourneAllEnfants("barreDeDonnees"));
				}
			}
		}

		for (int i = 0; i < barresSujet.size(); i++) {
			node barreSujet = barresSujet.get(i);
			node barreEtudiant = i < barresEtudiant.size() ? barresEtudiant.get(i) : null;
			node analyseBarre = new node("barreDeDonnees");
			outils comparaison = new outils();
			for (var attribut : barreSujet.getAttributs().entrySet()) {
				if (!barreSujet.isAttributEvaluer(attribut.getKey())) continue;
				if (barreEtudiant == null) {
					var resultat = new resultatNotationParComparaison(false, false, "barreDeDonnees",
						attribut.getKey(), attribut.getValue(), "Barre de données absente", 0, 0);
					analyseBarre.addEnfant(comparaison.TraitePoint(attribut.getValue(), resultat).getResultat());
				} else {
					String valeurEtudiant = barreEtudiant.getAttributs().getOrDefault(attribut.getKey(), "Non renseigné");
					analyseBarre.addEnfant(comparaison.Compare("barreDeDonnees", attribut.getKey(), attribut.getValue(), valeurEtudiant));
				}
			}
			if (analyseBarre.isHasEnfant()) {
				sectionsCommentaires.put(barreSujet, analyseBarre);
				if (!evaluerAttributs.copierSousTitres(barreSujet, analyseBarre)) {
					analyseBarre.addAttribut("titre1", "Barre de données — " + plage);
				}
				analyse.addEnfant(analyseBarre);
			}
		}
	}
	
	
	/**
	 * Trouve la feuille de l'étudiant.<br>
	 * @param nomFeuille
	 * @return
	 */
	private node trouveLaFeuilleEtudiant(String nomFeuille) {
	    if (nomFeuille == null) {
	        return null;
	    }

	    node feuilleExacte = nodeEtudiant.retourneFirstEnfant(
	        "feuille", "nomFeuille", nomFeuille
	    );
	    if (feuilleExacte != null) {
	        return feuilleExacte;
	    }

	    String nomRecherche = nomFeuille.strip();
	    for (node feuille : nodeEtudiant.retourneAllEnfants("feuille")) {
	        String nomEtudiant = feuille.getAttributs().get("nomFeuille");
	        if (nomEtudiant != null && nomEtudiant.strip().equalsIgnoreCase(nomRecherche)) {
	            return feuille;
	        }
	    }

	    return null;
	}
	
	/**
	 * Trouve le graphic de l'étudiant.<br>
	 * pour trouver le graphic, référence au nom de l'objet, puis titreGraphique, puis type, et enfin n'importe quel graphique.<br>
	 * @param nomObjet
	 * @return
	 */
	private node trouveLeGraphicEtudiant(String nomObjet, String TitreGraphic, String type) {
		if(TitreGraphic.indexOf("‽")!=-1) TitreGraphic = TitreGraphic.substring(0, TitreGraphic.indexOf("‽"));
		if(type.indexOf("‽")!=-1) type = type.substring(0, type.indexOf("‽"));
		
		node graph = nodeEtudiant.retourneFirstEnfant("graphic", "nomObjet", nomObjet);
		if(graph==null) graph = nodeEtudiant.retourneFirstEnfant("graphic", "TitreGraphique", TitreGraphic);
		if(graph==null) graph = nodeEtudiant.retourneFirstEnfant("graphic", "type", type);
		if(graph==null) graph = nodeEtudiant.retourneFirstEnfant("graphic");
		return graph;
	}
	
	/**
	 * Trouve les formats conditionnels de l'étudiant.<br>
	 * Pour trouver les formats conditionnels, référence à baseCellAddress avec + ou - 1 ligne.<br>
	 * @param baseCellAddress
	 * @return
	 */
	private node trouveLesFormatsConditionnelsEtudiant(String baseCellAddress) {
		if(baseCellAddress.indexOf("‽")!=-1) baseCellAddress = baseCellAddress.substring(0, baseCellAddress.indexOf("‽"));
			// 🔥 Regex pour capturer le texte avant et après le 2e nombre
			String regex = "(.*?)(\\d+)(.*?\\d+)";
        	// ⚙️ Supprimer tout ce qui suit le 2e nombre
        	String name = baseCellAddress.replaceAll(regex, "$1");
			String number = baseCellAddress.replaceAll(regex, "$2"); // Supprime tout sauf les chiffres
			int ligneCellSujet =  Integer.parseInt(number);
			String name1 = "^"+name+String.valueOf(ligneCellSujet)+".*";
			String name2 = "^"+name+String.valueOf(ligneCellSujet-1)+".*";
			String name3 = "^"+name+String.valueOf(ligneCellSujet+1)+".*";
			if(nodeEtudiant!=null) {
				for (node enfantEtudiant : nodeEtudiant.retourneAllEnfants("formatsConditionnels")) {
					String A = enfantEtudiant.getAttributs().get("baseCellAddress");
		        	if(A!=null && !enfantEtudiant.retourneAllEnfants("formatConditionnel").isEmpty()) {
		        		if(A.matches(name1) || A.matches(name2) || A.matches(name3)) {
		        			return enfantEtudiant;
		        		}
		        	}
				}
			}
		return null;
	}
	
	
	
	/**
	 * Evaluer les colonnes les unes après les autres.<br>
	 * @param feuilleSujet
	 * @param feuilleEtudiant
	 */
	private void evaluerLesColonnes(node feuilleSujet, node feuilleEtudiant) {
		for (node colonne : feuilleSujet.retourneAllEnfants("colonne")) {
			if(colonne.isEvaluer()) {
				new evaluerAttributs(colonne, feuilleEtudiant, nAna, sectionsCommentaires);
			}
		}
	}
	
	/**
	 * Evaluer les lignes les unes après les autres.<br>
	 * Pour chaque ligne, évaluer les cellules les unes après les autres.<br>
	 * @param feuilleSujet
	 * @param feuilleEtudiant
	 */
	private void evaluerLesLignes(node feuilleSujet, node feuilleEtudiant) {
		for (node ligne : feuilleSujet.retourneAllEnfants("ligne")) {
			if(ligne.isEvaluer()) {
				new evaluerAttributs(ligne, feuilleEtudiant, nAna, sectionsCommentaires);
			}
		}
	}

	
	
	public node getAnalyse() {
		return nAna;
	}

	public node getNodeEtudaint() {
		return nodeEtudiant;
	}
	
	
	
}
