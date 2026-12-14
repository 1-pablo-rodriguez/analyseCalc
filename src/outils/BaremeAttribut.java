package outils;

import java.util.Arrays;
import java.util.regex.Pattern;

public record BaremeAttribut(String valeur, String points, String repere) {
	public static final String SEPARATEUR_REPERE = "-rep:";
	public static final String ATTRIBUT_RESULTAT = "repereStatistique";
	private static final Pattern NOM_REPERE = Pattern.compile("[\\p{L}\\p{N}_][\\p{L}\\p{M}\\p{N}_-]*");

	public static BaremeAttribut lire(String valeur) {
		int separateur = valeur == null ? -1 : valeur.indexOf('‽');
		if (separateur < 0) return new BaremeAttribut(valeur, null, null);

		String suffixe = valeur.substring(separateur + 1).trim();
		int debutRepere = suffixe.indexOf("-rep");
		String texte = valeur.substring(0, separateur);
		if (debutRepere < 0) return new BaremeAttribut(texte, suffixe, null);

		String repere = suffixe.startsWith(SEPARATEUR_REPERE, debutRepere)
				? suffixe.substring(debutRepere + SEPARATEUR_REPERE.length()) : "";
		return new BaremeAttribut(texte, suffixe.substring(0, debutRepere), repere);
	}

	public int pointsEvaluables() {
		if (points == null || (repere != null && !NOM_REPERE.matcher(repere).matches())) return 0;
		try {
			int nombre = Integer.parseInt(points);
			return nombre > 0 && nombre <= 10000 ? nombre : 0;
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	public boolean attendAttributAbsent() {
		if (points == null || valeur == null) return false;
		if (!valeur.contains("¦")) return estMarqueurAbsence(valeur);
		if (valeur.contains("↑") || valeur.contains("→")) return false;
		return Arrays.stream(valeur.split("¦", -1)).anyMatch(BaremeAttribut::estMarqueurAbsence);
	}

	static boolean estMarqueurAbsence(String option) {
		String texte = option.strip();
		return "nan".equalsIgnoreCase(texte) || "null".equalsIgnoreCase(texte);
	}

	public boolean repereMalForme() {
		return repere != null && pointsEvaluables() == 0;
	}
}
