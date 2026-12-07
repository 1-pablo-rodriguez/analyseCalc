package evaluer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.JEditorPane;

import calc.commandes;
import xml.node;

public class verificationHistorique {

	private final node verif = new node("verification");
	private final Map<Integer, Set<String>> correspondancesPenalisees = new LinkedHashMap<>();

	// Les attributs sont comparés par nom, indépendamment de leur ordre dans le XML.
	private record ElementXml(String nom, Map<String, String> attributs, List<String> contenu,
			List<ElementXml> enfants) {
		static ElementXml lire(node element) {
			return new ElementXml(element.getNameNode(), Map.copyOf(element.getAttributs()),
					List.copyOf(element.getContenu()), element.getEnfants().stream().map(ElementXml::lire).toList());
		}
	}

	private record Modification(String id, String feuille, String ligne, String colonne, String auteur, String date) {}

	private record Fichier(int index, String nom, String nomFichier, Map<List<ElementXml>, Modification> modifications) {}

	public verificationHistorique(node verification, JEditorPane txt) {
		int seuil = commandes.number_match;
		verif.getAttributs().putAll(verification.getAttributs());
		verif.addAttribut("number_match", Integer.toString(seuil));
		verif.addAttribut("mini_number_modification", Integer.toString(commandes.mini_number_modification));
		verif.addAttribut("nombres_modifications_simultané_maxi", Integer.toString(commandes.nombres_modifications_simultané_maxi));

		List<Fichier> fichiers = new ArrayList<>();
		for (node source : verification.retourneAllEnfants("fichier")) {
			fichiers.add(lireFichier(source, fichiers.size()));
		}

		int nombrePaires = 0;
		int nombrePairesAuSeuil = 0;
		for (int i = 0; i < fichiers.size(); i++) {
			Fichier premier = fichiers.get(i);
			if (premier.modifications().isEmpty()) continue;
			txt.setText("Comparaison des historiques : fichier " + (i + 1) + " / " + fichiers.size());
			for (int j = i + 1; j < fichiers.size(); j++) {
				Fichier second = fichiers.get(j);
				if (second.modifications().isEmpty()) continue;
				node paire = comparer(premier, second);
				int nombre = paire.getNbrEnfants();
				if (nombre == 0) continue;

				boolean seuilAtteint = nombre >= seuil;
				paire.addAttribut("nombreCorrespondance", Integer.toString(nombre));
				paire.addAttribut("seuilAtteint", Boolean.toString(seuilAtteint));
				verif.addEnfant(paire);
				nombrePaires++;
				if (seuilAtteint) {
					ajouterCorrespondance(premier, second);
					ajouterCorrespondance(second, premier);
					nombrePairesAuSeuil++;
				}
			}
		}

		verif.addAttribut("nombre_paires_correspondantes", Integer.toString(nombrePaires));
		verif.addAttribut("nombre_paires_au_seuil", Integer.toString(nombrePairesAuSeuil));
		txt.setText("Historiques comparés : " + nombrePaires + " paire(s) avec des correspondances, "
				+ nombrePairesAuSeuil + " au seuil de " + seuil + ".");
	}

	private Fichier lireFichier(node source, int index) {
		List<node> changements = source.retourneAllEnfants("table:cell-content-change");
		Map<List<ElementXml>, Modification> modifications = new LinkedHashMap<>();
		for (node changement : changements) {
			node adresse = changement.retourneFirstEnfant("table:cell-address");
			node informations = changement.retourneFirstEnfant("office:change-info");
			String date = lireContenu(informations, "dc:date");
			if (adresse == null || date.isBlank()) continue;

			String feuille = adresse.getAttributs().getOrDefault("table:table", "");
			String ligne = adresse.getAttributs().getOrDefault("table:row", "");
			String colonne = adresse.getAttributs().getOrDefault("table:column", "");
			if (feuille.isBlank() || ligne.isBlank() || colonne.isBlank()) continue;

			// Une même modification ne compte qu'une fois par fichier, même si son identifiant diffère.
			List<ElementXml> cle = changement.getEnfants().stream()
					.filter(enfant -> !"table:previous".equals(enfant.getNameNode()))
					.map(ElementXml::lire).toList();
			modifications.putIfAbsent(cle, new Modification(changement.getAttributs().get("table:id"),
					feuille, ligne, colonne, lireContenu(informations, "dc:creator"), date));
		}

		String nomFichier = source.getAttributs().getOrDefault("filename", "")
				.replace("<root>", "").replace("</root>", "");
		String nom = source.getAttributs().getOrDefault("dossier", "");
		if (nom.isBlank()) nom = nomFichier.isBlank() ? "Classeur " + (index + 1) : nomFichier;
		node resume = new node("fichier", verif);
		resume.addAttribut("indexFichier", Integer.toString(index));
		resume.addAttribut("dossier", nom);
		resume.addAttribut("filename", nomFichier);
		resume.addAttribut("historiquePresent", Boolean.toString(source.retourneAllEnfants("table:tracked-changes")
				.stream().anyMatch(node::isHasEnfant)));
		resume.addAttribut("nombre_modification", Integer.toString(changements.size()));
		resume.addAttribut("nombre_modifications_comparables", Integer.toString(modifications.size()));
		return new Fichier(index, nom, nomFichier, modifications);
	}

	private static String lireContenu(node parent, String nom) {
		node enfant = parent == null ? null : parent.retourneFirstEnfant(nom);
		return enfant == null ? "" : enfant.getContenuAvecTousLesContenusDesEnfants();
	}

	private static node comparer(Fichier premier, Fichier second) {
		node paire = new node("correspondance");
		for (var entree : premier.modifications().entrySet()) {
			Modification autre = second.modifications().get(entree.getKey());
			if (autre == null) continue;
			Modification commune = entree.getValue();
			node detail = new node("modification", paire);
			detail.addAttribut("indexFeuille", commune.feuille());
			detail.addAttribut("indexLigne", commune.ligne());
			detail.addAttribut("indexColonne", commune.colonne());
			detail.addAttribut("auteur", commune.auteur());
			detail.addAttribut("date", commune.date());
			detail.addAttribut("id1", commune.id());
			detail.addAttribut("id2", autre.id());
		}
		paire.addAttribut("student1", premier.nom());
		paire.addAttribut("student2", second.nom());
		paire.addAttribut("fichier1", premier.nomFichier());
		paire.addAttribut("fichier2", second.nomFichier());
		paire.addAttribut("indexFichier1", Integer.toString(premier.index()));
		paire.addAttribut("indexFichier2", Integer.toString(second.index()));
		return paire;
	}

	private void ajouterCorrespondance(Fichier fichier, Fichier autre) {
		correspondancesPenalisees.computeIfAbsent(fichier.index(), index -> new LinkedHashSet<>()).add(autre.nom());
	}

	public String nomsDesCorrespondances(int indexFichier) {
		return String.join(", ", correspondancesPenalisees.getOrDefault(indexFichier, Set.of()));
	}

	public node getVerif() {
		return verif;
	}
}
