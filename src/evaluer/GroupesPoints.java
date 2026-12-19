package evaluer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import outils.BaremeAttribut;
import outils.resultatNotationParComparaison;
import xml.node;

public final class GroupesPoints {
	public static final String MODE = "tout-ou-rien";
	public static final String BILAN = "bilanGroupePoints";
	public static final String BILAN_PARTAGE = "bilanPointsPartages";
	public static final String ATTRIBUT_RESULTAT = "groupePoints";
	public static final String ATTRIBUT_IDENTIFIANT = "idGroupePoints";
	public static final String ATTRIBUT_IDENTIFIANTS_RESULTAT = "idsGroupesPoints";
	static final String CELLULE_ABSENTE = "celluleAbsente";
	private static final Pattern REFERENCE = Pattern.compile("\\$?([A-Z]+)\\$?([1-9][0-9]*)");

	private GroupesPoints() {}

	private record Adresse(int colonne, int ligne) {
		String reference() {
			StringBuilder lettres = new StringBuilder();
			for (int numero = colonne; numero > 0; numero = (numero - 1) / 26) {
				lettres.append((char) ('A' + (numero - 1) % 26));
			}
			return lettres.reverse().append(ligne).toString();
		}
	}

	private record Plage(Adresse debut, Adresse fin) {
		boolean contient(Adresse adresse) {
			return adresse.colonne() >= debut.colonne() && adresse.colonne() <= fin.colonne()
					&& adresse.ligne() >= debut.ligne() && adresse.ligne() <= fin.ligne();
		}

		long taille() {
			return ((long) fin.colonne() - debut.colonne() + 1) * ((long) fin.ligne() - debut.ligne() + 1);
		}

		String reference() {
			return debut.equals(fin) ? debut.reference() : debut.reference() + ":" + fin.reference();
		}
	}

	private record Regle(String nom, List<Plage> plages, List<String> attributs) {
		String reference() {
			return plages.stream().map(Plage::reference).collect(Collectors.joining(";"));
		}
	}
	private record Groupe(String identifiant, Regle regle, List<Adresse> cellules) {}
	private record Appartenance(String identifiant, String libelle) {}
	private record BilanGroupe(node bilan, List<node> resultats) {}
	private record Critere(Adresse adresse, String attribut) {}
	private record Comparaison(node resultat, boolean reussie) {}

	private final Map<node, List<Groupe>> parFeuille = new IdentityHashMap<>();

	public static void verifierSyntaxe(String plage, String attributs, String mode) {
		lireRegle("", plage, attributs, mode);
	}

	static GroupesPoints lire(node sujet) {
		GroupesPoints groupes = new GroupesPoints();
		if (sujet == null) return groupes;
		int numeroGroupe = 0;
		for (node groupe : sujet.retourneAllEnfants(node.NOM_GROUPE_POINTS)) {
			node feuille = groupe.getParent();
			if (feuille == null || !"feuille".equals(feuille.getNameNode())) {
				throw new IllegalArgumentException("Un groupePoints doit être placé directement sous une feuille.");
			}
			if (!feuille.isEvaluer()) continue;
			var attributs = groupe.getAttributs();
			String plage = attributs.get("plage");
			String nom = attributs.getOrDefault("nom", "").strip();
			try {
				Regle regle = lireRegle(nom, plage, attributs.get("attribut"), attributs.get("mode"));
				List<Adresse> cellules = verifierCriteres(feuille, regle);
				Groupe valide = new Groupe(Integer.toString(++numeroGroupe), regle, cellules);
				groupes.parFeuille.computeIfAbsent(feuille, cle -> new ArrayList<>()).add(valide);
			} catch (IllegalArgumentException erreur) {
				String nomFeuille = BaremeAttribut.lire(feuille.getAttributs().get("nomFeuille")).valeur();
				String libelle = nom.isEmpty() ? plage : nom + " · " + plage;
				throw new IllegalArgumentException("Feuille « " + nomFeuille + " », groupe « " + libelle + " »\n" + erreur.getMessage(), erreur);
			}
		}
		return groupes;
	}

	private static Regle lireRegle(String nom, String texte, String attributs, String mode) {
		if (!MODE.equals(mode)) throw new IllegalArgumentException("Le mode du groupe doit être « tout-ou-rien ».");
		Set<String> criteres = new LinkedHashSet<>();
		for (String valeur : (attributs == null ? "" : attributs).split(",", -1)) {
			String attribut = valeur.strip();
			if (attribut.isEmpty()) throw new IllegalArgumentException("Indiquez un ou plusieurs attributs séparés par des virgules.");
			if (!criteres.add(attribut)) throw new IllegalArgumentException("L’attribut « " + attribut + " » est indiqué plusieurs fois.");
		}
		List<Plage> plages = new ArrayList<>();
		for (String segment : (texte == null ? "" : texte).split(";", -1)) {
			plages.add(lirePlage(segment));
		}
		return new Regle(nom, List.copyOf(plages), List.copyOf(criteres));
	}

	private static Plage lirePlage(String texte) {
		String[] bornes = texte.split(":", -1);
		if (texte.isBlank() || bornes.length > 2) {
			throw new IllegalArgumentException("Indiquez une plage comme A1:A25 ou plusieurs plages comme A1:A6;A10:A12.");
		}
		Adresse premiere = lireAdresse(bornes[0]);
		Adresse derniere = lireAdresse(bornes[bornes.length - 1]);
		return new Plage(new Adresse(Math.min(premiere.colonne(), derniere.colonne()), Math.min(premiere.ligne(), derniere.ligne())),
				new Adresse(Math.max(premiere.colonne(), derniere.colonne()), Math.max(premiere.ligne(), derniere.ligne())));
	}

	private static Adresse lireAdresse(String texte) {
		var reference = REFERENCE.matcher(texte.strip().toUpperCase(Locale.ROOT));
		if (!reference.matches()) throw new IllegalArgumentException("Référence de cellule invalide « " + texte + " ».");
		try {
			int colonne = 0;
			for (char lettre : reference.group(1).toCharArray()) {
				colonne = Math.addExact(Math.multiplyExact(colonne, 26), lettre - 'A' + 1);
			}
			return new Adresse(colonne, Integer.parseInt(reference.group(2)));
		} catch (ArithmeticException | NumberFormatException erreur) {
			throw new IllegalArgumentException("Référence de cellule hors limites « " + texte + " ».", erreur);
		}
	}

	private static Adresse adresseCellule(node cellule) {
		try {
			int colonne = Integer.parseInt(cellule.getAttributs().get("RefColonne"));
			int ligne = Integer.parseInt(cellule.getAttributs().get("RefLigne"));
			return colonne > 0 && ligne > 0 ? new Adresse(colonne, ligne) : null;
		} catch (NumberFormatException erreur) {
			return null;
		}
	}

	private static List<Adresse> verifierCriteres(node feuille, Regle regle) {
		Set<Adresse> cellules = new LinkedHashSet<>();
		List<Plage> plages = regle.plages();
		int[] cellulesParPlage = new int[plages.size()];
		for (node ligne : feuille.retourneAllEnfants("ligne")) {
			if (!ligne.isEvaluer()) continue;
			for (node cellule : ligne.retourneAllEnfants("cellule")) {
				if (!cellule.isEvaluer()) continue;
				Adresse adresse = adresseCellule(cellule);
				if (adresse == null) continue;
				boolean concernee = false;
				for (int i = 0; i < plages.size(); i++) {
					if (plages.get(i).contient(adresse)) {
						cellulesParPlage[i]++;
						concernee = true;
					}
				}
				if (!concernee) continue;
				if (!cellules.add(adresse)) throw new IllegalArgumentException(adresse.reference() + " figure plusieurs fois dans le fichier d’analyse.");
				node proprietes = cellule.retourneFirstEnfant("propertiesCell");
				node validation = cellule.retourneFirstEnfant("validation");
				if (validation != null && !validation.isEvaluer()) validation = null;
				for (String attribut : regle.attributs()) {
					if (compteCritere(cellule, attribut) + compteCritere(proprietes, attribut)
							+ compteCritere(validation, attribut) != 1) {
						throw new IllegalArgumentException(adresse.reference() + " doit définir une seule évaluation avec des points pour « " + attribut + " ».");
					}
				}
			}
		}
		for (int i = 0; i < plages.size(); i++) {
			Plage plage = plages.get(i);
			if (cellulesParPlage[i] != plage.taille()) {
				throw new IllegalArgumentException("La plage « " + plage.reference() + " » contient " + plage.taille()
						+ " cellules, dont " + cellulesParPlage[i] + " sont évaluées pour « " + String.join(", ", regle.attributs())
						+ " » dans le fichier d’analyse.");
			}
		}
		return List.copyOf(cellules);
	}

	private static int compteCritere(node source, String attribut) {
		return source != null && BaremeAttribut.lire(source.getAttributs().get(attribut)).pointsEvaluables() > 0 ? 1 : 0;
	}

	void appliquer(node sujet, node analyse) {
		List<Groupe> groupes = parFeuille.get(sujet);
		if (groupes == null) return;
		Map<Critere, Comparaison> comparaisons = new HashMap<>();
		for (node cellule : analyse.retourneAllEnfants("cellule")) {
			Adresse adresse = adresseCellule(cellule);
			if (adresse == null) continue;
			boolean presente = !Boolean.parseBoolean(cellule.getAttributs().get(CELLULE_ABSENTE));
			for (node resultat : cellule.retourneAllEnfants("resultat")) {
				var attributs = resultat.getAttributs();
				boolean avecPoints = Integer.parseInt(attributs.get("total")) > 0;
				if (!avecPoints && BaremeAttribut.lire(attributs.get("valeurSujet")).pointsEvaluables() == 0) continue;
				String attribut = attributs.get(resultatNotationParComparaison.ATTRIBUT_CRITERE);
				boolean celluleValide = presente || BaremeAttribut.lire(attributs.get("valeurSujet")).attendAttributAbsent();
				comparaisons.put(new Critere(adresse, attribut), new Comparaison(resultat,
						celluleValide && avecPoints && "true".equals(attributs.get("correct"))));
			}
		}
		Map<node, List<Appartenance>> appartenances = new IdentityHashMap<>();
		Set<node> pointsAccordes = Collections.newSetFromMap(new IdentityHashMap<>());
		List<BilanGroupe> bilans = new ArrayList<>();
		for (Groupe groupe : groupes) {
			Regle regle = groupe.regle();
			List<node> resultats = new ArrayList<>();
			List<String> echecs = new ArrayList<>();
			for (Adresse cellule : groupe.cellules()) {
				boolean validee = true;
				for (String attribut : regle.attributs()) {
					Comparaison comparaison = comparaisons.get(new Critere(cellule, attribut));
					if (comparaison == null) {
						validee = false;
						continue;
					}
					node resultat = comparaison.resultat();
					resultats.add(resultat);
					validee &= comparaison.reussie();
				}
				if (!validee) echecs.add(cellule.reference());
			}
			boolean reussi = echecs.isEmpty();
			String plage = regle.reference();
			String libelle = regle.nom().isEmpty() ? plage : regle.nom();
			Appartenance appartenance = new Appartenance(groupe.identifiant(), libelle);
			for (node resultat : resultats) {
				appartenances.computeIfAbsent(resultat, cle -> new ArrayList<>()).add(appartenance);
			}
			if (reussi) pointsAccordes.addAll(resultats);
			node bilan = new node(BILAN, analyse);
			bilan.addAttribut(ATTRIBUT_IDENTIFIANT, groupe.identifiant());
			bilan.addAttribut("plage", plage);
			bilan.addAttribut("nom", regle.nom());
			bilan.addAttribut("attribut", String.join(", ", regle.attributs()));
			bilan.addAttribut("reussites", String.valueOf(groupe.cellules().size() - echecs.size()));
			bilan.addAttribut("nombreCellules", String.valueOf(groupe.cellules().size()));
			bilan.addAttribut("echecs", String.join(", ", echecs));
			bilans.add(new BilanGroupe(bilan, resultats));
		}
		int totalPartage = 0;
		int pointsPartages = 0;
		for (var entree : appartenances.entrySet()) {
			node resultat = entree.getKey();
			List<Appartenance> groupesDuCritere = entree.getValue();
			int total = Integer.parseInt(resultat.getAttributs().get("total"));
			int points = pointsAccordes.contains(resultat) ? total : 0;
			resultat.addAttribut("point", Integer.toString(points));
			resultat.addAttribut(ATTRIBUT_RESULTAT, groupesDuCritere.stream().map(Appartenance::libelle).collect(Collectors.joining(" · ")));
			resultat.addAttribut(ATTRIBUT_IDENTIFIANTS_RESULTAT,
					groupesDuCritere.stream().map(Appartenance::identifiant).collect(Collectors.joining(" ")));
			if (groupesDuCritere.size() > 1) {
				totalPartage += total;
				pointsPartages += points;
			}
		}
		for (BilanGroupe groupe : bilans) {
			int total = 0;
			int points = 0;
			for (node resultat : groupe.resultats()) {
				if (appartenances.get(resultat).size() > 1) continue;
				total += Integer.parseInt(resultat.getAttributs().get("total"));
				points += Integer.parseInt(resultat.getAttributs().get("point"));
			}
			groupe.bilan().addAttribut("point", Integer.toString(points));
			groupe.bilan().addAttribut("total", Integer.toString(total));
		}
		if (totalPartage > 0) {
			new node(BILAN_PARTAGE, analyse, "point", Integer.toString(pointsPartages), "total", Integer.toString(totalPartage));
		}
	}
}
