package outils;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.Duration;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

/** Statistiques agrégées du groupe à partager dans les feedbacks. */
public record StatistiquesEvaluation(Notes notes, PointsParSeconde pointsParSeconde, List<PointGain> pointsNuage,
		PlageDureesEdition dureesEditionPenalisees, long nombreNotesRameneesAZero,
		long nombreNotesDiviseesParDeux, List<GroupeErreurs> groupesErreurs) {
	public record GroupeErreurs(String empreinte, List<String> etudiants, List<ErreurCommune> erreurs, int nombreErreursDistinctes) {
		public int nombreRemises() {
			return etudiants.size();
		}
	}

	public record ErreurCommune(String emplacement, String critere, String valeur) {
		public String critereEtValeur() {
			return critere + "=\"" + valeur + "\"";
		}
	}

	public static String formaterErreursCommunes(int distinctes, int occurrences) {
		String total = distinctes + (distinctes == 1 ? " erreur commune" : " erreurs communes distinctes");
		return occurrences > distinctes ? total + " (" + occurrences + " occurrences)" : total;
	}

	public record Notes(double bareme, double moyenne, double mediane, double minimum, double maximum,
			int sousLeDemiBareme, int auDessusDuDemiBareme, int auDemiBareme, List<TrancheNotes> distribution) {}

	public record TrancheNotes(double debut, double fin, int effectif) {}

	public record PointsParSeconde(double quartile1, double mediane, double quartile3, double borneHaute,
			double moyenne, double ecartType) {}

	public record PointGain(double ratio, boolean noteNulle) {}

	public record PlageDureesEdition(Duration minimum, Duration maximum) {}

	public static Duration lireDureeEdition(String valeur) {
		if (valeur == null || valeur.isBlank()) return null;
		try {
			Duration duree = Duration.parse(valeur.strip());
			return duree.isNegative() ? null : duree;
		} catch (DateTimeParseException | ArithmeticException e) {
			return null;
		}
	}

	public static String formaterDureeEdition(Duration duree) {
		NumberFormat format = NumberFormat.getNumberInstance(Locale.FRANCE);
		format.setMaximumFractionDigits(9);
		long minutes = duree.toMinutes();
		String prefixe = minutes > 0 ? minutes + " min " : "";
		BigDecimal secondes = BigDecimal.valueOf(duree.toSecondsPart()).add(BigDecimal.valueOf(duree.getNano(), 9));
		return prefixe + format.format(secondes) + " s";
	}

	public static double calculerPointsParSeconde(String points, String dureeEdition) {
		Duration duree = lireDureeEdition(dureeEdition);
		if (duree == null || duree.isZero()) return Double.NaN;
		try {
			int pointsGagnes = Integer.parseInt(points);
			if (pointsGagnes < 0) return Double.NaN;
			double secondes = duree.getSeconds() + duree.getNano() / 1_000_000_000.0;
			return pointsGagnes / secondes;
		} catch (NumberFormatException e) {
			return Double.NaN;
		}
	}
}
