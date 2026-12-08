package evaluer;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import AnalyseCalc.Classeur2;
import outils.outils;
import xml.creerNodeEvaluationEtudiant;
import xml.node;

public class evaluerAttributs {
	private static final List<String> ATTRIBUTS_SOUS_TITRES = List.of("titre2", "titre3");
	
	private node nEtudiant ; 
	private creerNodeEvaluationEtudiant nAnalyse ;
	private node nSujet ; 
	private final Map<node, node> sectionsCommentaires;

	/**
	 * Evaluer les attributs des nodes.<br>
	 * @param nodeSujet : le node du sujet (colonne, ligne, graphic)
	 * @param nodeEtudiant : le node de l'étudiant.
	 * @param analyse : le node analyse qui contiendra les résultats.
	 */
	public evaluerAttributs(node nodeSujet, node nodeEtudiant, creerNodeEvaluationEtudiant analyse) {
		this(nodeSujet, nodeEtudiant, analyse, new IdentityHashMap<>());
	}

	evaluerAttributs(node nodeSujet, node nodeEtudiant, creerNodeEvaluationEtudiant analyse, Map<node, node> sectionsCommentaires) {
		nEtudiant = nodeEtudiant;
		nAnalyse = analyse;
		nSujet = nodeSujet;
		this.sectionsCommentaires = sectionsCommentaires;
		
//		if(nodeEtudiant==null) return;
		
		if(nodeSujet.getNameNode().equals("colonne")) {
			evaluerAttributColonne();
		}
		if(nodeSujet.getNameNode().equals("ligne")) {
			evaluerAttributLigne();
			evaluerAttributCellule();
		}
		if(nodeSujet.getNameNode().equals("formatsConditionnels")) {
			for (node nFormatConditionnelSujet : nSujet.getEnfants()) {
				if (!"formatConditionnel".equals(nFormatConditionnelSujet.getNameNode())) continue;
				ajouterSousTitres(nFormatConditionnelSujet, nAnalyse.retourneLastEnfant("formatsConditionnels"));
				node nFormatConditionnelEtudiant = trouveLeFormatConditionnelEtudiant(nFormatConditionnelSujet.getAttributs().get("condition"), nodeEtudiant);
				evaluerAttributFormatConditionnel(nFormatConditionnelSujet,nFormatConditionnelEtudiant);
				evaluerAttributStyleFormatConditionnel(nFormatConditionnelSujet,nFormatConditionnelEtudiant);
			}
		}
		if(nodeSujet.getNameNode().equals("graphic")) {
			evaluerAttributGraphic();
			evaluerLesNodesEnfantsGraphic();
		}
	}

	static boolean copierSousTitres(node sujet, node analyse) {
		boolean titreCopie = false;
		for (String nom : ATTRIBUTS_SOUS_TITRES) {
			String texte = sujet.getAttributs().get(nom);
			if (texte != null && !texte.isBlank()) {
				analyse.addAttribut(nom, texte);
				titreCopie = true;
			}
		}
		return titreCopie;
	}

	private static void ajouterSousTitres(node sujet, node analyse) {
		if (sujet.getAttributs().get("titre2") == null && sujet.getAttributs().get("titre3") == null) return;
		node sousTitre = new node("sousTitre");
		if (copierSousTitres(sujet, sousTitre)) analyse.addEnfant(sousTitre);
	}
	
	/**
	 * Evaluer les attributs du node colonne.<br>
	 */
	private void evaluerAttributColonne() {
		node analyseColonne = new node("colonne", null, "RefColonne", nSujet.getAttributs().get("RefColonne"));
		sectionsCommentaires.put(nSujet, analyseColonne);
		copierSousTitres(nSujet, analyseColonne);
		nAnalyse.retourneLastEnfant("feuille").addEnfant(analyseColonne);
		for (Map.Entry<String, String> entry : nSujet.getAttributs().entrySet()){
			if(nSujet.isAttributEvaluer(entry.getKey())) {
				node colonneEtudiant = trouveColonneEtudiant();
				if(colonneEtudiant!=null) {
					nAnalyse.retourneLastEnfant("colonne").addEnfant(new outils().Compare("colonne",entry.getKey(), entry.getValue(), colonneEtudiant.getAttributs().get(entry.getKey())));
				}else {
					nAnalyse.retourneLastEnfant("colonne").addEnfant(new outils().Compare("colonne",entry.getKey(), entry.getValue(), "NaN"));
				}
			}
		}
	}
	
	
	/**
	 * Évalue les attributs de la ligne et de son enfant propertiesRow.
	 */
	private void evaluerAttributLigne() {

	    node analyseLigne = new node("ligne", null, "RefLigne", nSujet.getAttributs().get("RefLigne"));
	    sectionsCommentaires.put(nSujet, analyseLigne);
	    nAnalyse.retourneLastEnfant("feuille").addEnfant(analyseLigne);
			if(nSujet.isEvaluer()) {
				copierSousTitres(nSujet, analyseLigne);
				
				if(nSujet.getAttributs().get("titre1")!=null) {
					nAnalyse.retourneLastEnfant("ligne").addAttribut("titre1", nSujet.getAttributs().get("titre1"));
				}
				
			    node ligneEtudiant = trouveLigneEtudiant();
				if(ligneEtudiant!=null) {
					evaluerAttributPropertiesRow(nSujet.retourneFirstEnfant("propertiesRow"),ligneEtudiant);
				}else {
					evaluerAttributPropertiesRow(nSujet.retourneFirstEnfant("propertiesRow"),null);
				}
			}    
	}
	
	
	
	/**
	 * Évaluer les attributs du node propertiesRow.
	 */
	private void evaluerAttributPropertiesRow(node propertiesRow, node ligneEtudiant) {
	    if (propertiesRow == null || !propertiesRow.isEvaluer()) return;
	    ajouterSousTitres(propertiesRow, nAnalyse.retourneLastEnfant("ligne"));

	    node propertiesRowEtudiant = null;
	    if (ligneEtudiant != null) {
	        propertiesRowEtudiant = ligneEtudiant.retourneFirstEnfant("propertiesRow");
	    }

	    for (Map.Entry<String, String> entry : propertiesRow.getAttributs().entrySet()) {
	        if (propertiesRow.isAttributEvaluer(entry.getKey())) {
	            String ValeurEtudiant = "NaN";

	            if (propertiesRowEtudiant != null) {
	                ValeurEtudiant = propertiesRowEtudiant.getAttributs()
	                    .getOrDefault(entry.getKey(), "NaN");
	            }

	            nAnalyse.retourneLastEnfant("ligne").addEnfant(
	                new outils().Compare(
	                    "propertiesRow",
	                    entry.getKey(),
	                    entry.getValue(),
	                    ValeurEtudiant
	                )
	            );
	            
	           
	            
	        }
	    }
	}
	
	
	
	
	
	/**
	 * Evaluer les attributs du node cellule.<br>
	 */
	private void evaluerAttributCellule() {
		for (node cellule : nSujet.retourneAllEnfants("cellule")) {
			if(cellule.isEvaluer()) {
				node celluleEtudiant = trouveCelluleEtudiant(cellule);
				node analyseCellule = new node("cellule", null, "RefLigne", cellule.getAttributs().get("RefLigne"), "RefColonne", cellule.getAttributs().get("RefColonne"));
				sectionsCommentaires.put(cellule, analyseCellule);
				copierSousTitres(cellule, analyseCellule);
				nAnalyse.retourneLastEnfant("ligne").addEnfant(analyseCellule);
				String titre = cellule.getAttributs().get("titre1");
				if (titre != null && !titre.isBlank()) {
					nAnalyse.retourneLastEnfant("cellule").addAttribut("titre1", titre);
				}
				for (Map.Entry<String, String> entry : cellule.getAttributs().entrySet()){
					if(cellule.isAttributEvaluer(entry.getKey())) {
						String valeurEtudiant = celluleEtudiant == null ? "NaN" : celluleEtudiant.getAttributs().get(entry.getKey());
						nAnalyse.retourneLastEnfant("cellule").addEnfant(new outils().Compare("cellule", entry.getKey(), entry.getValue(), valeurEtudiant));
					}
				}
				evaluerAttributPropertiesCell(cellule.retourneFirstEnfant("propertiesCell"), celluleEtudiant);
			}
		}	
	}
	
	/**
	 * Evaluer les attributs du node propertiesCell.<br>
	 * @param celluleSujet
	 * @param celluleEtudiant
	 */
	private void evaluerAttributPropertiesCell(node propertiesCell, node celluleEtudiant) {
		if (propertiesCell == null) return;
		ajouterSousTitres(propertiesCell, nAnalyse.retourneLastEnfant("cellule"));
		node proprietesEtudiant = celluleEtudiant == null ? null : celluleEtudiant.retourneFirstEnfant("propertiesCell");
		outils comparaison = new outils();
		for (Map.Entry<String, String> entry : propertiesCell.getAttributs().entrySet()) {
			String attribut = entry.getKey();
			if (propertiesCell.isAttributEvaluer(attribut)) {
				String valeurEtudiant = "NaN";
				if (celluleEtudiant != null) {
					valeurEtudiant = proprietesEtudiant == null ? null : proprietesEtudiant.getAttributs().get(attribut);
					if (valeurEtudiant == null && "CouleurArrierPlan".equals(attribut)) {
						valeurEtudiant = "#ffffff";
					}
				}
				node resultat = comparaison.Compare("cellule", attribut, entry.getValue(), valeurEtudiant);
				if ("FontTaille".equals(attribut) && proprietesEtudiant != null
						&& Boolean.parseBoolean(proprietesEtudiant.getAttributs().get(Classeur2.ATTRIBUT_TAILLE_POLICE_HERITEE))
						&& !"true".equals(resultat.getAttributs().get("correct"))) {
					// Les sujets existants peuvent accepter l'ancienne valeur « default ».
					node resultatCompatible = comparaison.Compare("cellule", attribut, entry.getValue(), "default");
					if ("true".equals(resultatCompatible.getAttributs().get("correct"))) {
						resultatCompatible.addAttribut("valeurEtudiant", valeurEtudiant);
						resultat = resultatCompatible;
					}
				}
				nAnalyse.retourneLastEnfant("cellule").addEnfant(resultat);
			}
		}
	}
	
	/**
	 * Evaluer les attributs du node formatConditionnel.<br>
	 */
	private void evaluerAttributFormatConditionnel(node nFormatConditionnelSujet, node nFormatConditionnelEtudiant) {
		for (Map.Entry<String, String> entry : nFormatConditionnelSujet.getAttributs().entrySet()){
			if(nFormatConditionnelSujet.isAttributEvaluer(entry.getKey())) {
				String valeurEtudiant = "";
				if(nFormatConditionnelEtudiant!=null) valeurEtudiant=nFormatConditionnelEtudiant.getAttributs().get(entry.getKey());
				if(nFormatConditionnelEtudiant==null) valeurEtudiant="NaN";
				nAnalyse.retourneLastEnfant("formatsConditionnels").addEnfant(new outils().Compare("formatConditionnel",entry.getKey(), entry.getValue(), valeurEtudiant));
			}
		}
	}
	
	/**
	 * Evaluer les attributs du node styleFormatConditionnel.<br>
	 */
	private void evaluerAttributStyleFormatConditionnel(node nFormatConditionnelSujet, node nFormatConditionnelEtudiant) {
		node styleFormatConditionnel = nFormatConditionnelSujet.retourneFirstEnfant("styleFormatConditionnel");
		if(styleFormatConditionnel==null) return;
		if(styleFormatConditionnel.isEvaluer()) {
			ajouterSousTitres(styleFormatConditionnel, nAnalyse.retourneLastEnfant("formatsConditionnels"));
			node styleFormatConditionnelEtudiant = null;
			if(nFormatConditionnelEtudiant!=null) styleFormatConditionnelEtudiant = nFormatConditionnelEtudiant.retourneFirstEnfant("styleFormatConditionnel");
			for (Map.Entry<String, String> entry : styleFormatConditionnel.getAttributs().entrySet()){
				if(styleFormatConditionnel.isAttributEvaluer(entry.getKey())) {
					String valeurEtudiant = "";
					if(styleFormatConditionnelEtudiant!=null) if(styleFormatConditionnelEtudiant.getAttributs().get(entry.getKey())!=null) valeurEtudiant = styleFormatConditionnelEtudiant.getAttributs().get(entry.getKey());
					nAnalyse.retourneLastEnfant("formatsConditionnels").addEnfant(new outils().Compare("formatConditionnel",entry.getKey(), entry.getValue(), valeurEtudiant ));					
				}
			}
		}	
	}
	
	
	/**
	 * Evaluer les attributs du node graphic.<br>
	 */
	private void evaluerAttributGraphic() {
		for (Map.Entry<String, String> entry : nSujet.getAttributs().entrySet()){
			if(nSujet.isAttributEvaluer(entry.getKey())) {
				String valeurEtudiant = "";
				if(nEtudiant!=null) valeurEtudiant=nEtudiant.getAttributs().get(entry.getKey());
				if(nEtudiant!=null) valeurEtudiant="NaN";
				nAnalyse.retourneLastEnfant("graphic").addEnfant(new outils().Compare("graphic",entry.getKey(), entry.getValue(), valeurEtudiant));
			}
		}
	}
	
	/**
	 * Evaluer tous les nodes enfants du node graphic.<br>
	 */
	private void evaluerLesNodesEnfantsGraphic() {
		for (node enfant : nSujet.getEnfants()) {
			if(enfant.isEvaluer()) {
				ajouterSousTitres(enfant, nAnalyse.retourneLastEnfant("graphic"));
				node enfantEtudiant = trouveEnfantGraphicEtudiant(enfant.getNameNode());
				for (Map.Entry<String, String> entry : enfant.getAttributs().entrySet()){
					if(enfant.isAttributEvaluer(entry.getKey())) {
						String valeurEtudiant = "";
						if(enfantEtudiant!=null) valeurEtudiant = enfantEtudiant.getAttributs().get(entry.getKey());
						nAnalyse.retourneLastEnfant("graphic").addEnfant(new outils().Compare("graphic",entry.getKey(), entry.getValue(), valeurEtudiant ));					
					}
				}
			}
		}	
	}
	
	/**
	 * Trouve le node formatConditionnel de l'étudiant parmi les nodes de formatsConditionnelsEtudiant.<br>
	 * Pour trouver le node formatConditionnel de l'étudiant, référence à condition.<br>
	 * Une condition avec ¦ utilise la même comparaison que son évaluation.
	 * @param condition
	 * @param formatsConditionnelsEtudiant
	 * @return
	 */
	private node trouveLeFormatConditionnelEtudiant(String condition, node formatsConditionnelsEtudiant) {
		if (condition == null || formatsConditionnelsEtudiant == null) return null;
		int separateurBareme = condition.indexOf('‽');
		if (separateurBareme >= 0) condition = condition.substring(0, separateurBareme);

		boolean contientLitteral = condition.contains("¦");
		String[] options = contientLitteral ? new String[0] : condition.replaceAll("\\s+", "").toLowerCase().split("[≡↑¢]");
		outils comparaison = new outils();
		for (node enfantEtudiant : formatsConditionnelsEtudiant.retourneAllEnfants("formatConditionnel")) {
			String valeurEtudiant = enfantEtudiant.getAttributs().get("condition");
			if (valeurEtudiant == null) continue;
			if (contientLitteral) {
				node resultat = comparaison.Compare("formatConditionnel", "condition", condition, valeurEtudiant);
				if ("true".equals(resultat.getAttributs().get("correct"))) return enfantEtudiant;
				continue;
			}
			String valeurNormalisee = valeurEtudiant.replaceAll("\\s+", "").toLowerCase();
			for (String option : options) {
				if (valeurNormalisee.equals(option)) return enfantEtudiant;
			}
		}
		return null;
	}
	
	/**
	 * Trouve la colonne de l'étudiant, y compris dans un bloc de colonnes répétées.
	 * @return
	 */
	private node trouveColonneEtudiant() {
		String reference = nSujet.getAttributs().get("RefColonne");
		if (nEtudiant == null || reference == null) return null;
		int numeroColonne;
		try {
			numeroColonne = Integer.parseInt(reference);
		} catch (NumberFormatException e) {
			return null;
		}
		if (numeroColonne <= 0) return null;

		node colonneRepetee = null;
		for (node colonne : nEtudiant.getEnfants()) {
			if (colonne == null || !"colonne".equals(colonne.getNameNode())) continue;
			String debut = colonne.getAttributs().get("RefColonne");
			if (reference.equals(debut)) return colonne;
			String repetition = colonne.getAttributs().get("Repetition");
			if (colonneRepetee != null || repetition == null) continue;
			try {
				int premiereColonne = Integer.parseInt(debut);
				int nombreColonnes = Integer.parseInt(repetition);
				if (premiereColonne > 0 && numeroColonne >= premiereColonne
						&& numeroColonne - premiereColonne < nombreColonnes) {
					colonneRepetee = colonne;
				}
			} catch (NumberFormatException e) {
				// Ignorer les blocs dont la référence ou la répétition est invalide.
			}
		}
		return colonneRepetee;
	}

	/**
	 * Trouve la ligne de l'étudiant.<br>
	 * @return
	 */
	private node trouveLigneEtudiant() {
		if(nEtudiant==null) return null;
		return nEtudiant.retourneFirstEnfant("ligne", "RefLigne", nSujet.getAttributs().get("RefLigne"));
	}
	
	/**
	 * Trouve la cellule de l'étudiant.<br>
	 * 	 * @return
	 */
	private node trouveCelluleEtudiant(node cellule) {
		if(nEtudiant==null) return null;
		node  Tempo = trouveLigneEtudiant();
		if(Tempo==null) return null;
		return Tempo.retourneFirstEnfant("cellule", "RefLigne", cellule.getAttributs().get("RefLigne"), "RefColonne", cellule.getAttributs().get("RefColonne"));
	}
	
	/**
	 * Trouve le node enfant du node graphique.<br>
	 * @param nameNode
	 * @return
	 */
	private node trouveEnfantGraphicEtudiant(String nameNode) {
		if(nEtudiant==null) return null;
		return nEtudiant.retourneFirstEnfant(nameNode);
	}
	

	
	
	
}
