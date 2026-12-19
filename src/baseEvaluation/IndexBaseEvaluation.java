package baseEvaluation;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

import calc.commandes;
import xml.node;
import xml.transformeXLMtoNode;

public final class IndexBaseEvaluation {
	public static final String NOM_FICHIER = "indexBaseEvaluation.xml";
	private static final String BASE_HISTORIQUE = "base_evaluations_analyseCalc.xml";
	private static final String RACINE = "indexBaseEvaluation";
	private static final String ID_CHARGEMENT = "idIndexEvaluation";
	private static final String[] CHAMPS_EVALUATION = {"name", "date", "dateModification", "niveau"};
	private static final String[] CHAMPS_CLASSEUR = {"titre", "metaSujet", "analysis_filename", "dateModification"};
	private static final DateTimeFormatter SUFFIXE_SUPPRESSION = DateTimeFormatter.ofPattern("'DEL'uuuuMMddHHmmss", Locale.ROOT);

	private IndexBaseEvaluation() {}

	public static Path fichierParDefaut() {
		Path dossier = Path.of("").toAbsolutePath();
		Path index = dossier.resolve(NOM_FICHIER);
		return Files.exists(index) ? index : dossier.resolve(BASE_HISTORIQUE);
	}

	public static Path fichierActif() {
		Path dossier = commandes.PathBaseEvaluationDefaut ? Path.of("") : Path.of(commandes.PathBaseEvaluations);
		return dossier.resolve(commandes.NameBaseEvaluations).toAbsolutePath().normalize();
	}

	public static boolean estIndex(Path fichier) {
		return NOM_FICHIER.equalsIgnoreCase(fichier.getFileName().toString());
	}

	static void oublierIdentifiant(node evaluation) {
		evaluation.removeAttribut(ID_CHARGEMENT);
	}

	static boolean memeEvaluation(node premiere, node seconde) {
		String id = premiere.getAttributs().get(ID_CHARGEMENT);
		return id != null && id.equals(seconde.getAttributs().get(ID_CHARGEMENT));
	}

	static synchronized node lire(Path fichier) throws IOException {
		node index = lireRacine(Files.readString(fichier), RACINE);
		if (!"1".equals(index.getAttributs().get("version"))) {
			throw new IOException("Version de l’index des évaluations inconnue.");
		}
		Set<String> identifiants = new HashSet<>();
		Set<Path> fichiers = new HashSet<>();
		for (node entree : index.getEnfants()) {
			String id = entree.getAttributs().get("id");
			if (!"evaluation".equals(entree.getNameNode()) || id == null || id.isBlank()
					|| !identifiants.add(id) || !fichiers.add(cheminEvaluation(fichier, entree))) {
				throw new IOException("L’index contient une entrée d’évaluation invalide ou en double.");
			}
		}
		return index;
	}

	static synchronized node lireCatalogue(Path fichier) throws IOException {
		node index = lire(fichier);
		XMLInputFactory fabrique = XMLInputFactory.newDefaultFactory();
		fabrique.setProperty(XMLInputFactory.SUPPORT_DTD, false);
		fabrique.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
		for (node entree : index.getEnfants()) {
			// Lit la balise d’ouverture sans analyser le sujet.
			try (InputStream contenu = Files.newInputStream(fichierEvaluation(fichier, entree))) {
				XMLStreamReader lecteur = fabrique.createXMLStreamReader(contenu);
				try {
					if (lecteur.nextTag() == XMLStreamConstants.START_ELEMENT && "evaluation".equals(lecteur.getLocalName())) {
						String niveau = lecteur.getAttributeValue(null, "niveau");
						entree.addAttribut("niveau", niveau == null ? "" : niveau.replace("&", "&amp;"));
					}
				} finally {
					lecteur.close();
				}
			} catch (IOException | XMLStreamException e) {
				// Le catalogue reste affichable avec la valeur déjà enregistrée dans l’index.
			}
		}
		return index;
	}

	static synchronized node charger(Path fichier, node selection) throws IOException {
		node entree = entreeAvecId(lire(fichier), selection.getAttributs().get("id"));
		if (entree == null) throw new IOException("L’évaluation sélectionnée n’est plus dans l’index.");
		node evaluation = lireRacine(Files.readString(fichierEvaluation(fichier, entree)), "evaluation");
		if (evaluation.retourneFirstEnfant("classeur") == null) {
			throw new IOException("Le fichier de l’évaluation ne contient aucun classeur.");
		}
		evaluation.addAttribut(ID_CHARGEMENT, entree.getAttributs().get("id"));
		return evaluation;
	}

	public static synchronized int dupliquer(Path fichier, node selection, String nom) throws IOException {
		String nomCopie = nom.strip();
		if (nomCopie.isEmpty()) throw new IllegalArgumentException("Saisissez un nom pour la copie.");

		node copie = charger(fichier, selection);
		oublierIdentifiant(copie);
		copie.addAttribut("name", nomCopie);
		return enregistrer(fichier, copie);
	}

	static synchronized int enregistrer(Path fichier, node evaluation) throws IOException {
		node index = lire(fichier);
		String id = evaluation.getAttributs().get(ID_CHARGEMENT);
		node ancienne = entreeAvecId(index, id);
		if (id != null && ancienne == null) {
			throw new IOException("L’évaluation chargée est absente de la base sélectionnée.");
		}

		node classeur = evaluation.retourneFirstEnfant("classeur");
		if (classeur == null) throw new IOException("L’évaluation ne contient aucun classeur.");
		node entree = new node("evaluation");
		entree.addAttribut("id", ancienne == null ? UUID.randomUUID().toString() : id);
		for (String champ : CHAMPS_EVALUATION) copierAttribut(evaluation, entree, champ);
		node resume = new node("classeur", entree);
		for (String champ : CHAMPS_CLASSEUR) copierAttribut(classeur, resume, champ);

		int position = 0;
		if (ancienne != null) {
			if (!evaluation.getAttributs().containsKey("niveau")) {
				copierAttribut(ancienne, entree, "niveau");
			}
			copierAttribut(ancienne, entree, "fichier");
			position = index.getEnfants().indexOf(ancienne);
			index.getEnfants().set(position, entree);
			reecrireEvaluation(fichier, index, fichierEvaluation(fichier, ancienne), evaluation.ecritureXML());
		} else {
			Path racine = fichier.toAbsolutePath().getParent().toRealPath();
			Path dossier = Files.createDirectories(racine.resolve("base")).toRealPath();
			if (!dossier.startsWith(racine)) throw new IOException("Le dossier des évaluations est hors de la base.");

			// Publie le nouveau fichier avant de l’ajouter à l’index.
			Path nouveauFichier = Files.createTempFile(dossier, "eval-", ".xml");
			try {
				Files.writeString(nouveauFichier, evaluation.ecritureXML());
				entree.addAttribut("fichier", racine.relativize(nouveauFichier).toString().replace('\\', '/'));
				index.addEnfant(0, entree);
				ecrireIndex(fichier, index);
			} catch (IOException | RuntimeException e) {
				supprimerFichierObsolete(nouveauFichier);
				throw e;
			}
		}
		evaluation.addAttribut(ID_CHARGEMENT, entree.getAttributs().get("id"));
		return position;
	}

	private static void reecrireEvaluation(Path fichierIndex, node index, Path evaluation, CharSequence contenu) throws IOException {
		Path dossier = evaluation.getParent();
		Path sauvegarde = Files.createTempFile(dossier, "evaluation-sauvegarde-", ".tmp");
		boolean garderSauvegarde = false;
		try {
			Files.copy(evaluation, sauvegarde, StandardCopyOption.REPLACE_EXISTING);
			ecrireAtomiquement(evaluation, contenu);
			try {
				ecrireIndex(fichierIndex, index);
			} catch (IOException | RuntimeException e) {
				try {
					remplacerFichier(sauvegarde, evaluation);
				} catch (IOException restauration) {
					garderSauvegarde = true;
					IOException erreur = new IOException(
							"L’index n’a pas pu être mis à jour. La version précédente est conservée dans " + sauvegarde, e);
					erreur.addSuppressed(restauration);
					throw erreur;
				}
				throw e;
			}
		} finally {
			if (!garderSauvegarde) supprimerFichierObsolete(sauvegarde);
		}
	}

	static synchronized Path supprimer(Path fichier, node evaluation) throws IOException {
		node index = lire(fichier);
		node entree = entreeAvecId(index, evaluation.getAttributs().get(ID_CHARGEMENT));
		if (entree == null) throw new IOException("L’évaluation n’est plus dans l’index.");
		Path source = fichierEvaluation(fichier, entree);
		String nom = source.getFileName().toString();
		int extension = nom.lastIndexOf('.');
		String suffixe = SUFFIXE_SUPPRESSION.format(LocalDateTime.now());
		Path archive = source.resolveSibling(nom.substring(0, extension) + suffixe + nom.substring(extension));

		Files.move(source, archive);
		index.getEnfants().remove(entree);
		try {
			ecrireIndex(fichier, index);
		} catch (IOException e) {
			try {
				Files.move(archive, source);
			} catch (IOException restauration) {
				IOException erreur = new IOException(
						"L’index n’a pas pu être mis à jour. Le fichier a été conservé sous " + archive, e);
				erreur.addSuppressed(restauration);
				throw erreur;
			}
			throw e;
		}
		return archive;
	}

	static synchronized void echanger(Path fichier, int ligne, int destination, int nombreAffiche,
			node selection, node voisine) throws IOException {
		node index = lire(fichier);
		if (index.getEnfants().size() != nombreAffiche
				|| !Objects.equals(index.getEnfant(ligne).getAttributs().get("id"), selection.getAttributs().get("id"))
				|| !Objects.equals(index.getEnfant(destination).getAttributs().get("id"), voisine.getAttributs().get("id"))) {
			throw new IOException("La base a changé depuis son affichage. Rechargez-la avant de déplacer une évaluation.");
		}
		Collections.swap(index.getEnfants(), ligne, destination);
		ecrireIndex(fichier, index);
	}

	public static synchronized StringBuilder reconstituerBase(Path fichier) throws IOException {
		StringBuilder base = new StringBuilder("<evaluationsCalc>\n");
		for (node entree : lire(fichier).getEnfants()) {
			base.append(Files.readString(fichierEvaluation(fichier, entree))).append('\n');
		}
		return base.append("</evaluationsCalc>");
	}

	private static node lireRacine(String texte, String nom) throws IOException {
		new transformeXLMtoNode(texte, false, null);
		node racine = transformeXLMtoNode.getNodeRoot();
		if (racine.getEnfants().size() != 1 || !nom.equals(racine.getEnfant(0).getNameNode())) {
			throw new IOException("Balise <" + nom + "> introuvable.");
		}
		return racine.getEnfant(0);
	}

	private static node entreeAvecId(node index, String id) {
		return id == null ? null : index.retourneFirstEnfant("evaluation", "id", id);
	}

	private static Path cheminEvaluation(Path index, node entree) throws IOException {
		String chemin = entree.getAttributs().get("fichier");
		if (chemin == null || chemin.isBlank()) throw new IOException("Chemin de l’évaluation manquant.");
		try {
			Path relatif = Path.of(node.decoderEntitesXML(chemin));
			Path dossier = index.toAbsolutePath().getParent();
			Path cible = dossier.resolve(relatif).normalize();
			if (relatif.isAbsolute() || !cible.startsWith(dossier) || cible.equals(index.toAbsolutePath())
					|| !cible.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".xml")) {
				throw new IOException("Le chemin de l’évaluation est invalide.");
			}
			return cible;
		} catch (InvalidPathException e) {
			throw new IOException("Le chemin de l’évaluation est invalide.", e);
		}
	}

	private static Path fichierEvaluation(Path index, node entree) throws IOException {
		Path dossier = index.toAbsolutePath().getParent().toRealPath();
		Path fichier = cheminEvaluation(index, entree).toRealPath();
		if (!fichier.startsWith(dossier) || fichier.equals(index.toRealPath()) || !Files.isRegularFile(fichier)) {
			throw new IOException("Fichier d’évaluation invalide : " + fichier.getFileName());
		}
		return fichier;
	}

	private static void copierAttribut(node source, node destination, String champ) {
		destination.addAttribut(champ, source.getAttributs().getOrDefault(champ, ""));
	}

	private static void ecrireIndex(Path fichier, node index) throws IOException {
		StringBuilder xml = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		xml.append("<indexBaseEvaluation version=\"1\">\n");
		for (node entree : index.getEnfants()) xml.append("    ").append(entree.ecritureXML()).append('\n');
		xml.append("</indexBaseEvaluation>\n");
		ecrireAtomiquement(fichier, xml);
	}

	private static void ecrireAtomiquement(Path fichier, CharSequence contenu) throws IOException {
		Path temporaire = Files.createTempFile(fichier.toAbsolutePath().getParent(), "evaluation-", ".tmp");
		try {
			Files.writeString(temporaire, contenu);
			remplacerFichier(temporaire, fichier);
		} finally {
			supprimerFichierObsolete(temporaire);
		}
	}

	private static void remplacerFichier(Path source, Path destination) throws IOException {
		try {
			Files.move(source, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
		} catch (AtomicMoveNotSupportedException e) {
			Files.move(source, destination, StandardCopyOption.REPLACE_EXISTING);
		}
	}

	private static void supprimerFichierObsolete(Path fichier) {
		try {
			Files.deleteIfExists(fichier);
		} catch (IOException e) {
			System.err.println("Ancien fichier d’évaluation conservé : " + fichier + " (" + e.getMessage() + ")");
		}
	}
}
