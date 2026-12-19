package evaluer;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.zip.ZipFile;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import calc.commandes;
import xml.node;

/** Notation manuelle importée depuis les classeurs ODS du dossier POINTSPLUS. */
public final class PointsPlus {
	public static final String NOM = "POINTSPLUS";
	public static final String BAREME = "baremePointsPlus";
	public static final String IMAGE = "image";
	public static final String IMAGE_ANALYSE = "imagePointsPlus";
	public static final String SAUT_ANALYSE = "sautPointsPlus";
	public static final String NOTE = "notePointsPlus";
	public static final String AVERTISSEMENT = "avertissementPointsPlus";
	public static final String ELEMENT = "elementPointsPlus";
	private static final Pattern SUFFIXE = Pattern.compile("(?i)_pointsplus\\s*\\.ods$");
	private static final String FEUILLE_NOTATION = "Feuille1";
	private static final String TABLE = "urn:oasis:names:tc:opendocument:xmlns:table:1.0";
	private static final String OFFICE = "urn:oasis:names:tc:opendocument:xmlns:office:1.0";
	private static final String TEXTE = "urn:oasis:names:tc:opendocument:xmlns:text:1.0";

	private record Critere(String nom, BigDecimal note, BigDecimal bareme) {}

	private final BigDecimal bareme;
	private final String image;
	private final boolean saut;
	private final List<Path> fichiers;
	private final String erreurDossier;

	private PointsPlus(BigDecimal bareme, String image, boolean saut, Path dossier) {
		this.bareme = bareme;
		this.image = image;
		this.saut = saut;
		List<Path> candidats = List.of();
		String erreur = "";
		if (!Files.isDirectory(dossier)) {
			erreur = "Dossier POINTSPLUS introuvable.";
		} else {
			try (var liste = Files.list(dossier)) {
				candidats = liste.filter(Files::isRegularFile)
						.filter(p -> SUFFIXE.matcher(p.getFileName().toString()).find())
						.toList();
			} catch (IOException e) {
				erreur = "Impossible de lire le dossier POINTSPLUS.";
			}
		}
		this.fichiers = candidats;
		this.erreurDossier = erreur;
	}

	public static PointsPlus charger(node sujet, Path dossierRemises) {
		List<node> actifs = sujet.retourneAllEnfants(NOM).stream().filter(node::isEvaluer).toList();
		if (actifs.isEmpty()) return null;
		if (actifs.size() > 1) throw new IllegalArgumentException("Un seul nœud POINTSPLUS actif est autorisé.");
		node configuration = actifs.get(0);
		return new PointsPlus(lireBareme(configuration.getAttributs().get(BAREME)),
				configuration.getAttributs().getOrDefault(IMAGE, ""),
				Boolean.parseBoolean(configuration.getAttributs().get("saut")), dossierRemises.resolve(NOM));
	}

	public static BigDecimal lireBareme(String valeur) {
		try {
			BigDecimal nombre = decimal(valeur);
			if (nombre.signum() < 0 || !Double.isFinite(nombre.doubleValue())) throw new NumberFormatException();
			return nombre;
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("baremePointsPlus doit être un nombre positif ou nul.");
		}
	}

	public String erreurDossier() {
		return erreurDossier;
	}

	/** Enregistre les notes séparément des résultats automatiques. */
	public void appliquer(node analyse, String nomEtudiant, String nomClasseur) {
		analyse.removeAllEnfantWithThisName(ELEMENT);
		analyse.removeAttribut(AVERTISSEMENT);
		analyse.addAttribut(BAREME, bareme.toPlainString());
		analyse.addAttribut(IMAGE_ANALYSE, image);
		analyse.addAttribut(SAUT_ANALYSE, Boolean.toString(saut));
		analyse.addAttribut(NOTE, "0");
		try {
			if (!erreurDossier.isEmpty()) throw new IOException(erreurDossier);
			Path fichier = trouverClasseur(nomEtudiant, nomClasseur);
			List<Critere> criteres = lireCriteres(fichier);
			BigDecimal total = criteres.stream().map(Critere::bareme).reduce(BigDecimal.ZERO, BigDecimal::add);
			if (total.compareTo(bareme) != 0) {
				throw new IOException("Somme de la colonne C (" + total.toPlainString()
						+ ") différente de baremePointsPlus (" + bareme.toPlainString() + ").");
			}
			BigDecimal note = BigDecimal.ZERO;
			for (Critere critere : criteres) {
				new node(ELEMENT, analyse, "nom", critere.nom(), "note", critere.note().toPlainString())
						.addAttribut("bareme", critere.bareme().toPlainString());
				note = note.add(critere.note());
			}
			analyse.addAttribut(NOTE, note.toPlainString());
		} catch (IOException e) {
			analyse.addAttribut(AVERTISSEMENT, e.getMessage());
		}
	}

	private Path trouverClasseur(String nomEtudiant, String nomClasseur) throws IOException {
		String nomAffiche = node.decoderEntitesXML(nomEtudiant).strip();
		String nom = normaliser(nomAffiche.replaceFirst("(?i)\\.ods$", ""));
		String remise = normaliser(nomClasseur.replaceFirst("(?i)\\.ods$", ""));
		boolean depuisFichier = nomAffiche.toLowerCase(Locale.ROOT).endsWith(".ods") || !nomAffiche.matches(".*\\s+.*");
		Set<String> nomsAttendus = nomsDepuisListe(nom, remise, depuisFichier);
		if (nomsAttendus.isEmpty() && !depuisFichier) {
			// Le nom affiché par Moodle est déjà dans l'ordre prénom puis nom.
			nomsAttendus.add(nom);
		}
		List<Path> correspondances = new ArrayList<>();
		for (Path fichier : fichiers) {
			String nomFichier = fichier.getFileName().toString();
			String cle = normaliser(SUFFIXE.matcher(nomFichier).replaceFirst(""));
			// Sans liste nominative ni nom Moodle complet, le préfixe du
			// fichier remis suit lui aussi la convention prenom_nom.
			if (nomsAttendus.contains(cle)
					|| (nomsAttendus.isEmpty() && depuisFichier && cle.contains("_") && correspondPrefixe(remise, cle))) {
				correspondances.add(fichier);
			}
		}
		if (correspondances.isEmpty()) throw new IOException("Classeur prenom_nom_POINTSPLUS.ods de l’étudiant introuvable.");
		if (correspondances.size() > 1) throw new IOException("Plusieurs classeurs POINTSPLUS correspondent à l’étudiant.");
		return correspondances.get(0);
	}

	private static Set<String> nomsDepuisListe(String nom, String remise, boolean depuisFichier) {
		Set<String> exacts = new LinkedHashSet<>();
		Set<String> prefixes = new LinkedHashSet<>();
		node liste = commandes.nodeCSV;
		if (liste == null) return exacts;
		String champNom = liste.getAttributs().getOrDefault("name", "nom");
		String champPrenom = liste.getAttributs().getOrDefault("firstname", "prenom");
		for (node etudiant : liste.retourneAllEnfants("student")) {
			String famille = normaliser(evaluerLesFichiersEtudiants.lireChampEtudiantCsv(etudiant, champNom));
			String prenom = normaliser(evaluerLesFichiersEtudiants.lireChampEtudiantCsv(etudiant, champPrenom));
			if (famille.isEmpty() || prenom.isEmpty()) continue;
			String nomPrenom = famille + "_" + prenom;
			String prenomNom = prenom + "_" + famille;
			if (nom.equals(nomPrenom) || nom.equals(prenomNom)) exacts.add(prenomNom);
			else if (depuisFichier && correspondPrefixe(remise, nom) && (correspondPrefixe(remise, nomPrenom)
					|| correspondPrefixe(remise, prenomNom))) prefixes.add(prenomNom);
		}
		return exacts.isEmpty() ? prefixes : exacts;
	}

	private static boolean correspondPrefixe(String nomFichier, String prefixe) {
		return !prefixe.isEmpty() && (nomFichier.equals(prefixe) || nomFichier.startsWith(prefixe + "_"));
	}

	private static String normaliser(String valeur) {
		return Normalizer.normalize(node.decoderEntitesXML(valeur), Normalizer.Form.NFD)
				.replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT)
				.replaceAll("[^\\p{L}\\p{N}]+", "_").replaceAll("^_+|_+$", "");
	}

	private static List<Critere> lireCriteres(Path fichier) throws IOException {
		try (ZipFile zip = new ZipFile(fichier.toFile())) {
			var contenu = zip.getEntry("content.xml");
			if (contenu == null) throw new IOException("Le classeur POINTSPLUS ne contient pas content.xml.");
			DocumentBuilderFactory fabrique = DocumentBuilderFactory.newInstance();
			fabrique.setNamespaceAware(true);
			fabrique.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
			fabrique.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
			fabrique.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
			fabrique.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
			try (var flux = zip.getInputStream(contenu)) {
				NodeList feuilles = fabrique.newDocumentBuilder().parse(flux).getElementsByTagNameNS(TABLE, "table");
				for (int i = 0; i < feuilles.getLength(); i++) {
					Element feuille = (Element) feuilles.item(i);
					if (FEUILLE_NOTATION.equals(feuille.getAttributeNS(TABLE, "name"))) return lireLignes(feuille);
				}
				throw new IOException("La feuille Feuille1 est introuvable dans le classeur POINTSPLUS.");
			}
		} catch (ParserConfigurationException | SAXException e) {
			throw new IOException("Classeur POINTSPLUS invalide ou illisible.", e);
		} catch (IOException e) {
			throw new IOException("POINTSPLUS : " + e.getMessage(), e);
		}
	}

	private static List<Critere> lireLignes(Element feuille) throws IOException {
		List<Critere> criteres = new ArrayList<>();
		NodeList lignes = feuille.getElementsByTagNameNS(TABLE, "table-row");
		for (int i = 0; i < lignes.getLength(); i++) {
			Element ligne = (Element) lignes.item(i);
			Element[] cellules = cellulesABC(ligne);
			String nom = texte(cellules[0]).strip();
			if (nom.isBlank()) break;
			BigDecimal noteCritere;
			BigDecimal baremeCritere;
			try {
				noteCritere = nombre(cellules[1]);
				baremeCritere = nombre(cellules[2]);
			} catch (NumberFormatException e) {
				throw new IOException("Note ou barème non numérique pour « " + nom + " ».");
			}
			if (noteCritere.signum() < 0 || baremeCritere.signum() < 0 || noteCritere.compareTo(baremeCritere) > 0) {
				throw new IOException("Note hors du barème pour « " + nom + " ».");
			}
			int repetition = repetition(ligne, "number-rows-repeated");
			for (int j = 0; j < repetition; j++) criteres.add(new Critere(nom, noteCritere, baremeCritere));
		}
		return criteres;
	}

	private static Element[] cellulesABC(Element ligne) throws IOException {
		Element[] cellules = new Element[3];
		int colonne = 0;
		for (Node enfant = ligne.getFirstChild(); enfant != null && colonne < cellules.length; enfant = enfant.getNextSibling()) {
			if (!(enfant instanceof Element cellule) || !TABLE.equals(cellule.getNamespaceURI())
					|| !("table-cell".equals(cellule.getLocalName()) || "covered-table-cell".equals(cellule.getLocalName()))) continue;
			int repetitions = Math.min(cellules.length - colonne, repetition(cellule, "number-columns-repeated"));
			for (int i = 0; i < repetitions; i++) cellules[colonne++] = cellule;
		}
		return cellules;
	}

	private static int repetition(Element element, String attribut) throws IOException {
		String valeur = element.getAttributeNS(TABLE, attribut);
		if (valeur.isEmpty()) return 1;
		try {
			int nombre = Integer.parseInt(valeur);
			if (nombre > 0) return nombre;
		} catch (NumberFormatException e) {
			// Rejet du nombre de répétitions invalide.
		}
		throw new IOException("Répétition de cellule ou de ligne invalide.");
	}

	private static String texte(Element cellule) {
		if (cellule == null) return "";
		NodeList paragraphes = cellule.getElementsByTagNameNS(TEXTE, "p");
		if (paragraphes.getLength() == 0) {
			return cellule.hasAttributeNS(OFFICE, "string-value")
					? cellule.getAttributeNS(OFFICE, "string-value") : cellule.getAttributeNS(OFFICE, "value");
		}
		StringBuilder texte = new StringBuilder();
		for (int i = 0; i < paragraphes.getLength(); i++) {
			if (i > 0) texte.append(' ');
			texte.append(paragraphes.item(i).getTextContent());
		}
		return texte.toString();
	}

	private static BigDecimal nombre(Element cellule) {
		String valeur = cellule == null ? "" : cellule.getAttributeNS(OFFICE, "value");
		BigDecimal nombre = decimal(valeur.isBlank() ? texte(cellule) : valeur);
		if (!Double.isFinite(nombre.doubleValue())) throw new NumberFormatException();
		return nombre;
	}

	private static BigDecimal decimal(String valeur) {
		if (valeur == null) throw new NumberFormatException();
		return new BigDecimal(valeur.strip().replace(',', '.'));
	}
}
