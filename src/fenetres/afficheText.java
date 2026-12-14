package fenetres;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.JEditorPane;

import calcul.calculIntervalleBaremeABCDE;
import calcul.calculNotesProgression;
import calcul.calculNombrePointEvaluation.PointsCellule;
import calcul.calculNombrePointEvaluation.PointsExercice;
import calcul.calculNombrePointEvaluation.PointsFeuille;
import list.listeAttributsAnalyseCalc;
import xml.node;

public class afficheText extends JEditorPane {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	
	/**
	 * Raffraichie l'affichage de la fenête create lorsque selection d'un nodeAC.
	 * @param nod
	 */
	public void refreshAffichage(node nod) {
		
		if(nod!=null) {
			setContentType("text/html");
			node nodeParent = nod.getParent();
	
			String imageAllContent = "<img src="+afficheText.class.getResource("/resources/allcontentmini.png").toString()+">";
			String imageTitre = "<img src="+afficheText.class.getResource("/resources/titremini.png").toString()+">";
			String imageSaut = "<img src="+afficheText.class.getResource("/resources/sautmini.png").toString()+">";
			String imageaddmenu = "<img src="+afficheText.class.getResource("/resources/addmenumini.png").toString()+">";
			String imagerechercheIndex = "<img src="+afficheText.class.getResource("/resources/rechercheindexmini.png").toString()+">";
			String imagerechercheContenuExact = "<img src="+afficheText.class.getResource("/resources/recherchecontenumini.png").toString()+">";
			String imagereanalyseStyle = "<img src="+afficheText.class.getResource("/resources/evaluerstylemini.png").toString()+">";
			String imagereEvaleNode = "<img src="+afficheText.class.getResource("/resources/evalnodemini.png").toString()+">";
			String imagereRechercheAncragePage= "<img src="+afficheText.class.getResource("/resources/rechercheancragepagemini.png").toString()+">";
			String imagereRecherchePlusProcheVoisin= "<img src="+afficheText.class.getResource("/resources/recherchecontenuplusprochevoisinmini.png").toString()+">";
			String imagerePremierAuteur= "<img src="+afficheText.class.getResource("/resources/auteurcreateurmini.png").toString()+">";
			String imagereDernierEditeur= "<img src="+afficheText.class.getResource("/resources/auteurediteurmini.png").toString()+">";
			String imageAtraversAnalyseStyle= "<img src="+afficheText.class.getResource("/resources/atraversanalysestylemini.png").toString()+">";
			String imageEntetePasActive= "<img src="+afficheText.class.getResource("/resources/entetenonmini.png").toString()+">";
			String imagePiedPagePasActive= "<img src="+afficheText.class.getResource("/resources/piedpagenonmini.png").toString()+">";
			String imageEvalNameSequence= "<img src="+afficheText.class.getResource("/resources/evalnamesequencemini.png").toString()+">";
			String imageEvalNamePage= "<img src="+afficheText.class.getResource("/resources/evalnamepagemini.png").toString()+">";
			String imagePoids= "<img src="+afficheText.class.getResource("/resources/poidsmini.png").toString()+">";
			String imageEvalNumeroPage= "<img src="+afficheText.class.getResource("/resources/evalnumeropagemini.png").toString()+">";
			String imageEvalNumeroAbsoluePage= "<img src="+afficheText.class.getResource("/resources/evalnumeroabsoluepagemini.png").toString()+">";
			
			
			StringBuilder sb = new StringBuilder();
			
			sb.append(baliseStyle.balise());

			if(nodeParent!=null) sb.append("<p class=\"p1\">Parent = " + nodeParent.getNameNode() + "</p><br>");
			sb.append("<hr><br><h1>Nom du node : " + nod.toString() + "</h1><br><hr>");
			
			//*********************************************
			//** sous titre pour identifier les éléments **
			//*********************************************
			if(nod.getNameNode().equals("style:style")) {
				sb.append("<h2>Nom du style : " + nod.getAttributs().get("style:name")+ "</h2><br>");
			}
			if(nod.getNameNode().equals("draw:frame")) {
//				sb.append("<h2>Nom du frame : " + evaluation.withoutCodeAndPointPourRechercheContenuExact(nod.getAttributs().get("draw:name"))+ "</h2><br>");
			}
			if(nod.getNameNode().equals("style:master-page")) {
				if(nod.getAttributs().get("style:display-name")!=null) {
					sb.append("<h2>Nom du style de page : " + nod.getAttributs().get("style:display-name")+  "</h2><br>");
				}else {
					sb.append("<h2>Nom du style de page : " + nod.getAttributs().get("style:name")+  "</h2><br>");
				}
			}
			if(nod.getNameNode().equals("page")) {
//				sb.append("<h2>Numero absolue de la page : " + evaluation.withoutCodeAndPointPourRechercheContenuExact(nod.getAttributs().get("numeroabsolue"))
//				+ " - Numerotation de la page : " + evaluation.withoutCodeAndPointPourRechercheContenuExact(nod.getAttributs().get("numero"))+  "</h2><br>");
			}
			
			
			//********************************************************
			//** Le logo d'analyseWriter lorsque le nodeAC est évalué **
			//********************************************************
			if(nod.getAttributs().get("evaluer")!=null) if(nod.getAttributs().get("evaluer").equalsIgnoreCase("true")) {
				sb.append("<p><img src="+afficheText.class.getResource("/resources/evalcalc.png").toString()+"> Ce nodeAC est évalué.</p>");
			}
			
			
			
			
			if(nod.getAttributs().size()>0) {
				if(nod.getAttributs().size()==1) sb.append("<br><h4><u>L'ATTRIBUT DU NODE</u></h4>");
				if(nod.getAttributs().size()>1) sb.append("<br><h4><u>LES ATTRIBUTS DU NODE</u></h4>");
			}
			if(nod.getAttributs().size()<=0) {
				if(nod.getAttributs().size()==1) sb.append("<br><h4><u>PAS D'ATTRIBUT DANS CE NODE</u></h4>");
			}
			
			List<String> Lesattributsdunode = nod.getAttributs().entrySet().stream()
				.filter(attribut -> attribut.getValue() != null)
				.map(Map.Entry::getKey)
				.sorted()
				.toList();
			
			if(nod.getAttributs().get("evaluer")!=null) if(nod.getAttributs().get("evaluer").equalsIgnoreCase("true")) {
				sb.append("<br>");
				sb.append("<ul>");
				sb.append("<li class=\"p4\"><b><u>Les attributs d'analyseCalc</u></b></li>");
				for(int i=0; i < Lesattributsdunode.size();i++) {
					if(listeAttributsAnalyseCalc.isAttributAnalyseCalc(Lesattributsdunode.get(i))) {
						if (listeAttributsAnalyseCalc.SUIVI_ERREUR.equals(Lesattributsdunode.get(i))) {
							sb.append("<li class=\"p4\"><b>").append(listeAttributsAnalyseCalc.SUIVI_ERREUR)
									.append(" = \"").append(texteHtml(nod.getAttributs().get(listeAttributsAnalyseCalc.SUIVI_ERREUR)))
									.append("\"</b></li>");
						}
						if(Lesattributsdunode.get(i).equals("allContent")) {
							Pattern p = Pattern.compile("[1-9]$|[0-9]{2,}$");
							Matcher m = p.matcher(nod.getAttributs().get(Lesattributsdunode.get(i)));
							if(m.find()) {
								sb.append("<li class=\"p4\">"+imageAllContent + " <b>" + Lesattributsdunode.get(i) + "=\"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
							}
						}
						if(Lesattributsdunode.get(i).equals("titre")||Lesattributsdunode.get(i).equals("titre1")||Lesattributsdunode.get(i).equals("titre2")||Lesattributsdunode.get(i).equals("titre3")) {
						if(nod.getAttributs().get(Lesattributsdunode.get(i)).length()>0) {
							sb.append("<li class=\"p4\">"+imageTitre + " <b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
							}
						}
						if(Lesattributsdunode.get(i).equals("saut") && nod.getAttributs().get(Lesattributsdunode.get(i)).equals("true")) {
							sb.append("<li class=\"p4\">"+imageSaut + " <b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
						}
						if(Lesattributsdunode.get(i).equals("addmenu") && nod.getAttributs().get(Lesattributsdunode.get(i)).equals("true")) {
							sb.append("<li class=\"p4\">"+imageaddmenu + " <b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
						}
						if(Lesattributsdunode.get(i).equals("recherche_index") && nod.getAttributs().get(Lesattributsdunode.get(i)).equals("true")) {
							sb.append("<li class=\"p4\">"+imagerechercheIndex + " <b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
						}
						if(Lesattributsdunode.get(i).equals("recherche_contenu_exact") && nod.getAttributs().get(Lesattributsdunode.get(i)).equals("true")) {
							sb.append("<li class=\"p4\">"+imagerechercheContenuExact + " <b>" + Lesattributsdunode.get(i) + "=\"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
						}
						if(Lesattributsdunode.get(i).equals("analyseStyle") && nod.getAttributs().get(Lesattributsdunode.get(i)).equals("true")) {
							sb.append("<li class=\"p4\">"+imagereanalyseStyle + " <b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
						}
						if(Lesattributsdunode.get(i).equals("evalNameNode") && !nod.getAttributs().get(Lesattributsdunode.get(i)).equals("0")) {
							sb.append("<li class=\"p4\">"+imagereEvaleNode + " <b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
						}
						if(Lesattributsdunode.get(i).equals("recherche_anchor-page-number") && nod.getAttributs().get(Lesattributsdunode.get(i)).equals("true")) {
							sb.append("<li class=\"p4\">"+imagereRechercheAncragePage + " <b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
						}
						if(Lesattributsdunode.get(i).equals("recherche_contenu_plus_proche_voisin") && nod.getAttributs().get(Lesattributsdunode.get(i)).equals("true")) {
							sb.append("<li class=\"p4\">"+imagereRecherchePlusProcheVoisin + " <b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
						}
						if(Lesattributsdunode.get(i).equals("evalNameInitialCreator") && !nod.getAttributs().get(Lesattributsdunode.get(i)).equals("0")) {
							sb.append("<li class=\"p4\">"+imagerePremierAuteur + " <b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
						}
						if(Lesattributsdunode.get(i).equals("evalNameCreator") && !nod.getAttributs().get(Lesattributsdunode.get(i)).equals("0")) {
							sb.append("<li class=\"p4\">"+imagereDernierEditeur + " <b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
						}
						if(Lesattributsdunode.get(i).equals("EvaluerATraversAnalyseStyle") && nod.getAttributs().get(Lesattributsdunode.get(i)).equals("true")) {
							sb.append("<li class=\"p4\">"+imageAtraversAnalyseStyle + " <b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
						}
						if(Lesattributsdunode.get(i).equals("evalEntetePasActive") && !nod.getAttributs().get(Lesattributsdunode.get(i)).equals("0")) {
							sb.append("<li class=\"p4\">"+imageEntetePasActive + " <b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
						}
						if(Lesattributsdunode.get(i).equals("evalPiedPagePasActive") && !nod.getAttributs().get(Lesattributsdunode.get(i)).equals("0")) {
							sb.append("<li class=\"p4\">"+imagePiedPagePasActive + " <b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
						}
						if(Lesattributsdunode.get(i).equals("evalNameSequence") && !nod.getAttributs().get(Lesattributsdunode.get(i)).equals("0")) {
							sb.append("<li class=\"p4\">"+imageEvalNameSequence + " <b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
						}
						if(Lesattributsdunode.get(i).equals("evalNamePage") && !nod.getAttributs().get(Lesattributsdunode.get(i)).equals("0")) {
							sb.append("<li class=\"p4\">"+imageEvalNamePage + " <b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
						}
						if(Lesattributsdunode.get(i).equals("evalNumeroPage") && !nod.getAttributs().get(Lesattributsdunode.get(i)).equals("0")) {
							sb.append("<li class=\"p4\">"+imageEvalNumeroPage + " <b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
						}
						if(Lesattributsdunode.get(i).equals("evalNumeroAbsoluePage") && !nod.getAttributs().get(Lesattributsdunode.get(i)).equals("0")) {
							sb.append("<li class=\"p4\">"+imageEvalNumeroAbsoluePage + " <b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
						}					
						if(Lesattributsdunode.get(i).equals("poids") && !nod.getAttributs().get(Lesattributsdunode.get(i)).equals("0")) {
							sb.append("<li class=\"p4\">"+imagePoids + " <b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
						}
						
						
//						sb.append("<li class=\"p4\"><b>" + Lesattributsdunode.get(i) + "=\"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
					}
				}
				sb.append("</ul>");
				sb.append("<br>");
				sb.append("<ul>");
				sb.append("<li class=\"p2\"><b><u>Les attributs de Calc</u></b></li>");
				for(int i=0; i < Lesattributsdunode.size();i++) {
					if(!listeAttributsAnalyseCalc.isAttributAnalyseCalc(Lesattributsdunode.get(i))) {
						sb.append("<li class=\"p2\"><b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
					}
				}
				sb.append("</ul>");
			}
			
			if(nod.getAttributs().get("evaluer")!=null) if(!nod.getAttributs().get("evaluer").equalsIgnoreCase("true")) {
				sb.append("<br>");
				sb.append("<ul>");
				sb.append("<li class=\"p3\"><b><u>Les attributs d'analyseCalc</u></b></li>");
				for(int i=0; i < Lesattributsdunode.size();i++) {
					if(listeAttributsAnalyseCalc.isAttributAnalyseCalc(Lesattributsdunode.get(i))) {
						sb.append("<li class=\"p3\"><b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
					}
				}
				sb.append("</ul>");
				sb.append("<br>");
				sb.append("<ul>");
				sb.append("<li class=\"p3\"><b><u>Les attributs de Calc</u></b></li>");
				for(int i=0; i < Lesattributsdunode.size();i++) {
					if(!listeAttributsAnalyseCalc.isAttributAnalyseCalc(Lesattributsdunode.get(i))) {
						sb.append("<li class=\"p3\"><b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
					}
				}
				sb.append("</ul>");
			}
			
			
			
			if(nod.getAttributs().size()>0) {
				if(nod.getAttributs().get("evaluer")==null) {
					sb.append("<br>");
					sb.append("<ul>");
					sb.append("<li class=\"p3\"><b><u>Les attributs d'analyseCalc</u></b></li>");
					for(int i=0; i < Lesattributsdunode.size();i++) {
						if(listeAttributsAnalyseCalc.isAttributAnalyseCalc(Lesattributsdunode.get(i))) {
							sb.append("<li class=\"p3\"><b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
						}
					}
					sb.append("</ul>");
					sb.append("<br>");
					sb.append("<ul>");
					sb.append("<li class=\"p3\"><b><u>Les attributs de Calc</u></b></li>");
					for(int i=0; i < Lesattributsdunode.size();i++) {
						if(!listeAttributsAnalyseCalc.isAttributAnalyseCalc(Lesattributsdunode.get(i))) {
							sb.append("<li class=\"p3\"><b>" + Lesattributsdunode.get(i) + " = \"" + nod.getAttributs().get(Lesattributsdunode.get(i))+"\"</b></li>");
						}
					}
					sb.append("</ul>");
				}
			}

			
			if(!nod.getNameNode().equals("fichier")&&!nod.getNameNode().equals("setting")&&!nod.getNameNode().equals("structurepage")) {
				if(!nod.getContenuAvecTousLesContenusDesEnfants().isEmpty()) {
					sb.append("<br><br><h4><u>Contenu</u></h4><br>" + nod.getContenuAvecTousLesContenusDesEnfants() );
				}
			}

			
			setText("<html>"+sb.toString()+"</html>");
		}
		if(nod==null) {
			setText("");
		}

			
	}

	/**
	 * Affiche le nombre de point d'un nodeAC.
	 * @param nod
	 * @param pointTotalNode
	 */
	public void AfficheTotalPoint(node nod, int pointTotalNode) {
		
		setContentType("text/html");
		node nodeParent = nod.getParent();

		
		StringBuilder sb = new StringBuilder();
		
		sb.append(baliseStyle.balise());

		if(nodeParent!=null) {
			sb.append("<p class=\"p1\">Parent = " + nodeParent.getNameNode() + "</p><br>");
		}
		sb.append("<hr><br><h1>Total des points dans le nodeAC : " + nod.getNameNode() + "</h1><br><hr>");

		sb.append("<p class=\"p5\">Uniquement les nodes évalués</p>");
		sb.append("<p class=\"p5\">TOTAL POINT = " + String.valueOf(pointTotalNode) + "</p>");

		setText("<html>"+sb.toString()+"</html>");
	}

	public void afficheListeDesPointsDansToutExercice(PointsExercice bilan) {
		StringBuilder text = new StringBuilder("<html>");
		text.append(baliseStyle.balise()).append("<h1>Points par feuille</h1>");
		if (bilan.feuilles().isEmpty()) {
			text.append("<p>Aucune feuille dans l’évaluation chargée.</p>");
		} else {
			text.append("<table cellpadding=\"6\"><tr><th>Feuille</th><th>Points possibles</th></tr>");
			for (PointsFeuille feuille : bilan.feuilles()) {
				text.append("<tr><td>").append(texteHtml(feuille.nom())).append("</td><td align=\"right\">")
						.append(feuille.points()).append("</td></tr>");
			}
			text.append("</table>");
		}
		if (bilan.pointsHorsFeuilles() > 0) {
			text.append("<p>Points hors feuilles&nbsp;: ").append(bilan.pointsHorsFeuilles()).append("</p>");
		}
		text.append("<h3>Total de l’exercice&nbsp;: ").append(bilan.total()).append(" points</h3>");
		if (!bilan.feuilles().isEmpty()) {
			text.append("<h1>Points par cellule</h1>");
			if (bilan.feuilles().stream().allMatch(feuille -> feuille.cellules().isEmpty())) {
				text.append("<p>Aucune cellule ne rapporte de points.</p>");
			}
			for (PointsFeuille feuille : bilan.feuilles()) {
				if (feuille.cellules().isEmpty()) continue;
				text.append("<h2>").append(texteHtml(feuille.nom())).append("</h2>")
						.append("<table cellpadding=\"6\"><tr><th>Cellule</th><th>Points possibles</th></tr>");
				for (PointsCellule cellule : feuille.cellules()) {
					text.append("<tr><td>").append(texteHtml(cellule.reference())).append("</td><td align=\"right\">")
							.append(cellule.points()).append("</td></tr>");
				}
				text.append("</table>");
			}
		}
		text.append("</html>");
		setContentType("text/html");
		setText(text.toString());
		setCaretPosition(0);
	}

	private static String texteHtml(String valeur) {
		return valeur.replaceAll("&(?!(?:amp|lt|gt|quot|apos|#\\d+|#x[0-9a-fA-F]+);)", "&amp;")
				.replace("<", "&lt;").replace(">", "&gt;");
	}
	
	/**
	 * Affiche le chargement du fichier d'analyse
	 */
	public void afficheChargementFichierAnalyse(){
	
		
		StringBuilder text = new StringBuilder();
		text.append(baliseStyle.balise());
		text.append("<hr><h1><u>INFORMATIONS</u><h1><hr><br>");
		text.append("<h3>Le titre de l'exercice est : <u>" + calc.commandes.analyse_titre+"</u></h3>");
		text.append("<p>Le sujet (metaSujet) est : <b>" + calc.commandes.analyse_metaSujet+"</b></p>");
		text.append("<p>L'auteur de l'exercice est : <b>" + calc.commandes.analyse_auteur+"</b></p>");	
		if(calc.commandes.analyse_baremeABC==true) {
			text.append("<br><p>La notation est sous la forme d'une <b><u>note alphabétique ABCDE</u></b>.</p>");
			text.append("<p>La progression est de <b>" + String.valueOf(calc.commandes.analyse_progression)+ "</b></p>");
			calcul.calculIntervalleBaremeABCDE C = new calculIntervalleBaremeABCDE(calc.commandes.analyse_progression);
			text.append("<p>" + C.getMessageLigne() + "</p>");
		}else {
			text.append("<p>La notation est sous la forme d'une <b><u>note numérique</u></b>.</p>");
			text.append("<p>Le barème est sur <b>" + String.valueOf(calc.commandes.analyse_bareme)+ "</b></p>");
			text.append("<p>La progression est de <b>" + String.valueOf(calc.commandes.analyse_progression) + "</b></p>");
			calculNotesProgression C = new calculNotesProgression(calc.commandes.analyse_progression, calc.commandes.analyse_bareme);
			text.append("<p>" + C.getMessageLigne() + "</p>");
		}
		text.append("<br>");
		text.append("<p>Le nom du fichier : <b>" + calc.commandes.analysis_filename + "</b></p>");
		text.append("<p>Le hash de l'évaluation est : <b>" + calc.commandes.hash + "<b></p>");
		text.append("<br>");
		text.append("<p>Historiques des modifications present : <b>" + calc.commandes.setting_historiquePresent + "</b></p>");
		text.append("<br>");
		text.append("<p>Verification de la presence metaSujet : <b>" + calc.commandes.analyse_presenceMetaSujet + "</b></p>");
		text.append("<br>");
		text.append("<p>Contrôle la date de création : <b>" + calc.commandes.analyse_controleDateCreation+ "</b></p>");
		text.append("<br>");
		text.append("<p>Contrôle l'auteur initial du fichier : <b>" + calc.commandes.analyse_controle_Initial_Creator + "</b></p>");
		text.append("<br>");
		text.append("<p>Dossier de l'analyse contenant les fichiers des étudiants :</p>");
		text.append("<p class=\"city\"><b>"+calc.commandes.path+"</b></p>");
		text.append("<br>");
		text.append("<br><p>Fichier d'analyse :</p>");
		text.append("<p class=\"city\"><b>"+calc.commandes.PathFilenameAnalysis+"</b></p>");

			
		setContentType("text/html");
		setText(text.toString());
	}
	
}
	
	

