package outils;

import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

public final class StatistiquesReperes {
	private final Map<String, IntSummaryStatistics> groupes = new TreeMap<>();

	public record BilanRepere(String nom, long reussites, long total) {
		public String taux() {
			NumberFormat format = NumberFormat.getPercentInstance(Locale.FRANCE);
			format.setMaximumFractionDigits(1);
			// Le taux affiché atteint 100 % seulement si tous les critères sont réussis.
			format.setRoundingMode(RoundingMode.DOWN);
			return format.format((double) reussites / total);
		}
	}

	public void ajouterResultat(Function<String, String> lireAttribut) {
		String repere = lireAttribut.apply(BaremeAttribut.ATTRIBUT_RESULTAT);
		if (repere == null || repere.isBlank()) return;
		// Un critère doté de points compte même si son résultat est marqué optionnel.
		try {
			if (Integer.parseInt(lireAttribut.apply("total")) <= 0) return;
		} catch (NumberFormatException e) {
			return;
		}
		boolean correct = Boolean.parseBoolean(lireAttribut.apply("correct"));
		groupes.computeIfAbsent(repere, nom -> new IntSummaryStatistics()).accept(correct ? 1 : 0);
	}

	public List<BilanRepere> bilans() {
		return groupes.entrySet().stream()
				.map(entree -> new BilanRepere(entree.getKey(), entree.getValue().getSum(), entree.getValue().getCount()))
				.toList();
	}
}
