package calcul;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.JOptionPane;

import calc.commandes;
import outils.outils;
import xml.node;

public class calculNombrePointEvaluation {

	public record PointsCellule(String reference, int points) {}

	public record PointsFeuille(String nom, int points, List<PointsCellule> cellules) {}

	public record PointsExercice(List<PointsFeuille> feuilles, int pointsHorsFeuilles) {
		public int total() {
			return pointsHorsFeuilles + feuilles.stream().mapToInt(PointsFeuille::points).sum();
		}
	}

	public static PointsExercice calculPointDansToutExercice() {
		node sujet = commandes.sujet;
		if (sujet == null) return new PointsExercice(List.of(), 0);

		List<PointsFeuille> feuilles = new ArrayList<>();
		int pointsHorsFeuilles = pointsGraphiquesEtFormats(sujet);
		for (node feuille : sujet.retourneAllEnfants("feuille")) {
			String nomFeuille = feuille.getAttributs().get("nomFeuille");
			int pointsAssocies = pointsGraphiquesEtFormats(feuille);
			pointsHorsFeuilles -= pointsAssocies;
			String nom = nomFeuille == null ? "" : nomFeuille.split("‽", 2)[0].strip();
			if (nom.isEmpty()) nom = "Feuille " + (feuilles.size() + 1);
			feuilles.add(calculPointsFeuille(feuille, nom, pointsAssocies));
		}
		return new PointsExercice(List.copyOf(feuilles), pointsHorsFeuilles);
	}

	private static PointsFeuille calculPointsFeuille(node feuille, String nom, int pointsAssocies) {
		if (!feuille.isEvaluer()) return new PointsFeuille(nom, pointsAssocies, List.of());

		List<PointsCellule> cellules = new ArrayList<>();
		int points = pointsAssocies + outils.lireBareme(feuille.getAttributs().get("nomFeuille"));
		for (node colonne : feuille.retourneAllEnfants("colonne")) {
			if (colonne.isEvaluer()) points += pointsAttributs(colonne);
		}
		for (node ligne : feuille.retourneAllEnfants("ligne")) {
			if (!ligne.isEvaluer()) continue;

			node proprietesLigne = ligne.retourneFirstEnfant("propertiesRow");
			if (proprietesLigne != null && proprietesLigne.isEvaluer()) {
				points += pointsAttributs(proprietesLigne);
			}
			for (node cellule : ligne.retourneAllEnfants("cellule")) {
				if (!cellule.isEvaluer()) continue;
				int pointsCellule = pointsAttributs(cellule) + pointsAttributs(cellule.retourneFirstEnfant("propertiesCell"));
				node validation = cellule.retourneFirstEnfant("validation");
				if (validation != null && validation.isEvaluer()) pointsCellule += pointsAttributs(validation);
				if (pointsCellule > 0) {
					cellules.add(new PointsCellule(referenceCellule(cellule, ligne), pointsCellule));
					points += pointsCellule;
				}
			}
		}
		return new PointsFeuille(nom, points, List.copyOf(cellules));
	}

	private static String referenceCellule(node cellule, node ligne) {
		var attributs = cellule.getAttributs();
		String colonne = attributs.get("RefColDansClasseur");
		if (colonne == null || !colonne.matches("[A-Za-z]+")) {
			colonne = lettresColonne(attributs.get("RefColonne"));
		}
		String numeroLigne = attributs.get("RefLigDansClasseur");
		if (numeroLigne == null || numeroLigne.isBlank()) numeroLigne = attributs.get("RefLigne");
		if (numeroLigne == null || numeroLigne.isBlank()) numeroLigne = ligne.getAttributs().get("RefLigne");
		if (colonne.isEmpty() || numeroLigne == null || numeroLigne.isBlank()) return "Référence inconnue";
		return colonne + numeroLigne;
	}

	private static String lettresColonne(String numeroColonne) {
		if (numeroColonne == null) return "";
		try {
			StringBuilder lettres = new StringBuilder();
			for (int numero = Integer.parseInt(numeroColonne); numero > 0; numero = (numero - 1) / 26) {
				lettres.append((char) ('A' + (numero - 1) % 26));
			}
			return lettres.reverse().toString();
		} catch (NumberFormatException e) {
			return "";
		}
	}

	private static int pointsGraphiquesEtFormats(node parent) {
		int points = 0;
		for (node graphique : parent.retourneAllEnfants("graphic")) {
			if (!graphique.isEvaluer()) continue;

			points += pointsAttributs(graphique);
			for (node enfant : graphique.getEnfants()) {
				if (enfant.isEvaluer()) points += pointsAttributs(enfant);
			}
		}
		for (node formats : parent.retourneAllEnfants("formatsConditionnels")) {
			if (!formats.isEvaluer()) continue;

			for (node format : formats.getEnfants()) {
				if ("communication".equals(format.getNameNode())) continue;

				points += pointsAttributs(format);
				node style = format.retourneFirstEnfant("styleFormatConditionnel");
				if (style != null && style.isEvaluer()) points += pointsAttributs(style);
			}
		}
		return points;
	}

	private static int pointsAttributs(node element) {
		if (element == null) return 0;
		return element.getAttributs().values().stream().mapToInt(outils::lireBareme).sum();
	}

	public static int calculNombreDepoint(node nod, int point) {
		
		if(nod.getAttributs().get("evaluer")!=null) if(nod.getAttributs().get("evaluer").equalsIgnoreCase("true")){
			if(nod.getAttributs().get("allContent")!=null) {
				  Pattern pt = Pattern.compile("[0-9]{1,}$");
			      Matcher match= pt.matcher(nod.getAttributs().get("allContent"));
			        if(match.find()) {
			        	String s= match.group();
			        	try {
							point = point + Integer.valueOf(s);
						} catch (Exception e) {
							JOptionPane.showInternalMessageDialog(null, "Erreur dans la valeur de l'attribut allContent");
						}
			        	System.out.println("match point pour allcontent = " + s);
			        } 
			}
		
			if(nod.getAttributs().get("evalNameInitialCreator")!=null) {
				try {
					point = point + Integer.valueOf(nod.getAttributs().get("evalNameInitialCreator"));
				} catch (Exception e) {
					JOptionPane.showInternalMessageDialog(null, "Erreur dans la valeur de l'attribut evalNameInitialCreator");
				}
			}
			
			if(nod.getAttributs().get("evalNameCreator")!=null) {
				try {
					point = point + Integer.valueOf(nod.getAttributs().get("evalNameCreator"));
				} catch (Exception e) {
					JOptionPane.showInternalMessageDialog(null, "Erreur dans la valeur de l'attribut evalNameCreator");
				}
			}
			
			if(nod.getAttributs().get("evalNameNode")!=null) {
				try {
					point = point + Integer.valueOf(nod.getAttributs().get("evalNameNode"));
				} catch (Exception e) {
					JOptionPane.showInternalMessageDialog(null, "Erreur dans la valeur de l'attribut evalNameCreator");
				}
			}
			
			for (var attribut : nod.getAttributs().entrySet()) {
				String valeur = attribut.getValue();
				if (valeur == null) continue;
				if (valeur.contains("‽")) {
					point += outils.lireBareme(valeur);
				} else if (valeur.contains("‼")) {
					Matcher match = Pattern.compile("[0-9]{1,}$").matcher(valeur);
					if (match.find()) {
						try {
							point += Integer.parseInt(match.group());
						} catch (NumberFormatException e) {
							JOptionPane.showInternalMessageDialog(null, "Erreur dans la valeur de l'attribut " + attribut.getKey());
						}
					}
				}
			}
			
			
			for(int i = 0 ; i < nod.getEnfants().size();i++) {
				if(nod.getEnfants().get(i)!=null) {
					point = calculNombreDepoint(nod.getEnfants().get(i), point);
				}
			}
		}
		return point;
		
		
	}
	
	
	
	
}
