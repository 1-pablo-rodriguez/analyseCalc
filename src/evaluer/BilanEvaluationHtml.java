package evaluer;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import outils.StatistiquesEvaluation.TrancheNotes;

/** Présentation du bilan final dans le panneau HTML de Swing. */
final class BilanEvaluationHtml {
	static final String BLEU = "#234d80";
	static final String VERT = "#326754";
	static final String VIOLET = "#624382";
	static final String ORANGE = "#97511d";
	static final String GRIS = "#526579";

	record Section(String titre, String contenu, String couleur, List<TrancheNotes> distributionNotes) {
		Section(String titre, String contenu, String couleur) {
			this(titre, contenu, couleur, List.of());
		}
	}

	static String creer(String journal, Section... sections) {
		StringBuilder html = new StringBuilder("""
				<html><head><style>
				body { font-family: Tahoma, sans-serif; font-size: 13pt; color: #23384d; background-color: #f5f7fa; margin: 12px; }
				td { font-family: Tahoma, sans-serif; font-size: 14pt; }
				h1 { font-size: 22pt; margin-top: 5px; margin-bottom: 12px; color: #234d80; }
				</style></head><body>
				<h1>Évaluation terminée</h1>
				""");
		for (Section section : sections) {
			if (section.contenu().isBlank()) continue;
			ajouterSection(html, section);
		}
		if (journal != null && !journal.isBlank()) {
			ajouterEntete(html, "Journal de l’évaluation", GRIS);
			html.append("<tr><td colspan=\"2\" bgcolor=\"#ffffff\"><font size=\"4\">")
					.append(echapper(journal).replace("\r\n", "\n").replace("\r", "\n").replace("\n", "<br>"))
					.append("</font></td></tr></table><br>");
		}
		return html.append("</body></html>").toString();
	}

	private static void ajouterSection(StringBuilder html, Section section) {
		ajouterEntete(html, section.titre(), section.couleur());
		String contenu = section.contenu().stripTrailing();
		String[] lignes = contenu.split("\\R");
		int premiereLigne = lignes[0].strip().equals(section.titre()) ? 1 : 0;
		boolean pointsPlus = "Bilan POINTSPLUS".equals(section.titre());
		boolean empreintes = "Empreintes d’erreurs identiques".equals(section.titre());
		int numeroLigne = 0;
		for (int i = premiereLigne; i < lignes.length; i++) {
			String ligne = lignes[i].strip();
			if (ligne.isEmpty()) {
				html.append("<tr><td colspan=\"2\" bgcolor=\"#ffffff\">&nbsp;</td></tr>");
				continue;
			}
			String fond = numeroLigne++ % 2 == 0 ? "#ffffff" : "#edf2f7";
			boolean sousEntree = lignes[i].startsWith("  ");
			String separateur = sousEntree || pointsPlus ? " — " : " = ";
			// Les erreurs groupées doivent rester lisibles au caractère près.
			int separation = empreintes && sousEntree ? -1
					: " = ".equals(separateur) ? ligne.lastIndexOf(separateur) : ligne.indexOf(separateur);
			html.append("<tr bgcolor=\"").append(fond).append("\">");
			if (separation >= 0) {
				html.append("<td width=\"55%\" valign=\"top\">");
				if (sousEntree) html.append("&nbsp;&nbsp;&nbsp;");
				String valeur = ligne.substring(separation + separateur.length());
				html.append(echapper(ligne.substring(0, separation))).append("</td><td width=\"45%\" valign=\"top\"><b>");
				if (valeur.endsWith("(note provisoire)")) {
					html.append("<font color=\"#a33024\">").append(echapper(valeur)).append("</font>");
				} else {
					html.append(echapper(valeur));
				}
				html.append("</b></td>");
			} else {
				html.append("<td colspan=\"2\">");
				if (sousEntree) html.append("&nbsp;&nbsp;&nbsp;");
				html.append(echapper(ligne)).append("</td>");
			}
			html.append("</tr>");
		}
		ajouterHistogrammeNotes(html, section.distributionNotes());
		html.append("</table><br>");
	}

	private static void ajouterHistogrammeNotes(StringBuilder html, List<TrancheNotes> distribution) {
		int effectifMaximal = distribution.stream().mapToInt(TrancheNotes::effectif).max().orElse(0);
		if (effectifMaximal == 0) return;

		NumberFormat format = NumberFormat.getNumberInstance(Locale.FRANCE);
		format.setMaximumFractionDigits(2);
		int largeurTranche = 100 / distribution.size();
		html.append("""
				<tr><td colspan="2" bgcolor="#ffffff">
				<font color="#234d80" size="5"><b>Répartition des notes</b></font><br>
				<font color="#4a6070" size="3">Nombre de classeurs par tranche</font>
				<table width="70%" border="0" cellspacing="3" cellpadding="0"><tr>
				""");
		for (TrancheNotes tranche : distribution) {
			html.append("<td width=\"").append(largeurTranche).append("%\" align=\"center\" valign=\"bottom\">")
					.append("<font color=\"#234d80\"><b>")
					.append(tranche.effectif()).append("</b></font>");
			if (tranche.effectif() > 0) {
				int hauteur = Math.max(1, (int) Math.round(160.0 * tranche.effectif() / effectifMaximal));
				html.append("<table width=\"100%\" border=\"0\" cellspacing=\"0\" cellpadding=\"0\">")
						.append("<tr><td height=\"").append(hauteur)
						.append("\" bgcolor=\"#355f91\" style=\"font-size:1pt\"></td></tr></table>");
			}
			html.append("</td>");
		}
		html.append("</tr><tr>");
		for (int i = 0; i < distribution.size(); i++) {
			TrancheNotes tranche = distribution.get(i);
			String intervalle = format.format(tranche.debut());
			if (tranche.debut() != tranche.fin()) {
				intervalle += "–" + (i == distribution.size() - 1 ? "" : "<") + format.format(tranche.fin());
			}
			html.append("<td align=\"center\"><font color=\"#234d80\" size=\"3\">")
					.append(echapper(intervalle)).append("</font></td>");
		}
		html.append("</tr></table></td></tr>");
	}

	private static void ajouterEntete(StringBuilder html, String titre, String couleur) {
		html.append("<table width=\"100%\" border=\"0\" cellspacing=\"0\" cellpadding=\"7\">")
				.append("<tr><td colspan=\"2\" bgcolor=\"").append(couleur)
				.append("\"><font color=\"#ffffff\" size=\"5\"><b>").append(echapper(titre))
				.append("</b></font></td></tr>");
	}

	private static String echapper(String texte) {
		return texte.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
				.replace("\"", "&quot;");
	}
}
