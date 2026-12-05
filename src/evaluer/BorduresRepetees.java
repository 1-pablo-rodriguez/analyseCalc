package evaluer;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import xml.node;

final class BorduresRepetees {
	private static final List<String> COTES = List.of("fo:border-top", "fo:border-right", "fo:border-bottom", "fo:border-left");

	static boolean detecter(node document) {
		node classeur = document.retourneFirstEnfant("office:spreadsheet");
		if (classeur == null) return false;

		node styleParDefaut = document.retourneFirstEnfant("style:default-style", "style:family", "table-cell");
		boolean defautSignale = quatreCotesIdentiques(proprietesCellule(styleParDefaut));
		Map<String, node> styles = new HashMap<>();
		for (node style : document.retourneAllEnfants("style:style")) {
			if ("table-cell".equals(style.getAttributs().get("style:family"))) {
				styles.putIfAbsent(style.getAttributs().get("style:name"), style);
			}
		}
		Set<String> stylesSignales = new HashSet<>();
		for (String nom : styles.keySet()) {
			if (nom != null && styleSignale(nom, styles, defautSignale)) stylesSignales.add(nom);
		}
		return (defautSignale || !stylesSignales.isEmpty()) && classeur.retourneAllEnfants("table:table").stream()
				.anyMatch(feuille -> feuilleSignalee(feuille, stylesSignales, defautSignale));
	}

	private static boolean feuilleSignalee(node feuille, Set<String> stylesSignales, boolean defautSignale) {
		TreeMap<Long, Long> plagesSignalees = new TreeMap<>();
		long derniereColonneDeclaree = 0;
		for (node colonne : feuille.retourneAllEnfants("table:table-column")) {
			long debut = derniereColonneDeclaree + 1;
			derniereColonneDeclaree += repetitionsColonnes(colonne);
			String styleColonne = colonne.getAttributs().get("table:default-cell-style-name");
			if (styleColonne == null ? defautSignale : stylesSignales.contains(styleColonne)) {
				plagesSignalees.put(debut, derniereColonneDeclaree);
			}
		}

		for (node ligne : feuille.retourneAllEnfants("table:table-row")) {
			String styleLigne = ligne.getAttributs().get("table:default-cell-style-name");
			long fin = 0;
			for (node cellule : ligne.getEnfants()) {
				String type = cellule.getNameNode();
				if (!"table:table-cell".equals(type) && !"table:covered-table-cell".equals(type)) continue;
				long debut = fin + 1;
				fin += repetitionsColonnes(cellule);
				String styleCellule = cellule.getAttributs().getOrDefault("table:style-name", styleLigne);
				if (styleCellule != null) {
					if (stylesSignales.contains(styleCellule)) return true;
				} else {
					Map.Entry<Long, Long> plage = plagesSignalees.floorEntry(fin);
					if ((plage != null && plage.getValue() >= debut) || (defautSignale && fin > derniereColonneDeclaree)) return true;
				}
			}
		}
		return false;
	}

	private static int repetitionsColonnes(node element) {
		try {
			return Math.max(1, Integer.parseInt(element.getAttributs().getOrDefault("table:number-columns-repeated", "1")));
		} catch (NumberFormatException e) {
			return 1;
		}
	}

	private static boolean styleSignale(String nom, Map<String, node> styles, boolean defautSignale) {
		Set<String> parentsVisites = new HashSet<>();
		while (nom != null && parentsVisites.add(nom)) {
			node style = styles.get(nom);
			if (style == null) break;
			Map<String, String> proprietes = proprietesCellule(style);
			if (proprietes.containsKey("fo:border") || COTES.stream().anyMatch(proprietes::containsKey)) {
				return quatreCotesIdentiques(proprietes);
			}
			nom = style.getAttributs().get("style:parent-style-name");
		}
		return defautSignale;
	}

	private static Map<String, String> proprietesCellule(node style) {
		node proprietes = style == null ? null : style.retourneFirstEnfant("style:table-cell-properties");
		return proprietes == null ? Map.of() : proprietes.getAttributs();
	}

	private static boolean quatreCotesIdentiques(Map<String, String> proprietes) {
		String bordure = proprietes.get("fo:border-top");
		return bordure != null && !bordure.isBlank() && !"none".equalsIgnoreCase(bordure)
				&& COTES.stream().allMatch(cote -> bordure.equals(proprietes.get(cote)));
	}
}
