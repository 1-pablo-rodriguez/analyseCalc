package outils;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.text.Collator;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.DoubleUnaryOperator;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import calc.commandes;
import calcul.calculNotesProgression;
import evaluer.GroupesPoints;
import evaluer.PointsPlus;

import outils.StatistiquesReperes.BilanRepere;
import outils.StatistiquesEvaluation.GroupeErreurs;
import outils.StatistiquesEvaluation.PlageDureesEdition;
import outils.StatistiquesEvaluation.PointGain;
import outils.StatistiquesEvaluation.PointsParSeconde;
import outils.StatistiquesEvaluation.TrancheNotes;
import xml.creerNodeEvaluationEtudiant;
import xml.node;

public class feedback2 {

    public enum TypeAvertissement {
        DUREE_EVALUATION_DEPASSEE("Durée de l’évaluation dépassée = coefficient de progression modifié"),
        MODIFICATION_ANTERIEURE("Une date de modification est antérieure au début de l’évaluation."),
        CORRESPONDANCE_HISTORIQUE("Correspondance retrouvée chez"),
        FICHIER_IDENTIQUE("Existence d'un fichier identique parmi les fichiers remis"),
        VITESSE_GAIN_ELEVEE("Usage du copier-coller massif et/ou d’une IA générative."),
        GENERATION_IA("Généré par une IA."),
        NOTE_DIVISEE_ERREURS_IDENTIQUES("Le classeur est identique à un(e) autre étudiant(e) (votre note est divisé par 2)."),
        POINTSPLUS_INCOMPLET("Notation manuelle POINTSPLUS à compléter.");

        private final String libelle;

        TypeAvertissement(String libelle) {
            this.libelle = libelle;
        }

        public String libelle() {
            return libelle;
        }
    }

    private static final List<NiveauTitre> NIVEAUX_TITRES = List.of(
        new NiveauTitre("titre1", "h2", "section-title"),
        new NiveauTitre("titre2", "h3", "section-subtitle"),
        new NiveauTitre("titre3", "h4", "section-title-level3")
    );

    private record NiveauTitre(String attribut, String balise, String classe) {}

    private static final DateTimeFormatter DATE_CREATION = DateTimeFormatter.ofPattern("dd/MM/uuuu 'à' HH:mm:ss[ XXX]");
    private static final String MESSAGE_AUCUNE_NOTE_RAMENEE_A_ZERO =
            "<p class=\"durees-edition-penalisees\">Aucune note n’a été ramenée à zéro.</p>\n";
    private static final String LOGO_RESULTAT = chargerLogoResultat();
    private static final byte[] SIGNATURE_PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1a, '\n'};

    private record InformationsClasseur(String nomFichier, String generateur, String dateCreation) {}

    private record ProgressionEvaluation(double coefficient, String coefficientAffiche, double bareme) {}

    public record FeedbackHtml(String html, Set<TypeAvertissement> avertissements) {}

    public static void generateFeedbackHtml(node anaInit, Path outputHtmlPath) throws IOException {
        genererFeedbackAvecAvertissements(anaInit, outputHtmlPath);
    }

    public static Set<TypeAvertissement> genererFeedbackAvecAvertissements(node anaInit, Path outputHtmlPath) throws IOException {
        if (outputHtmlPath == null) throw new IllegalArgumentException("outputHtmlPath est null");
        FeedbackHtml feedback = preparerFeedback(anaInit);
        Files.writeString(outputHtmlPath, feedback.html(), StandardCharsets.UTF_8);
        return feedback.avertissements();
    }

    public static FeedbackHtml preparerFeedback(node anaInit) {
        return preparerFeedback(anaInit, null);
    }

    public static FeedbackHtml preparerFeedback(node anaInit, StatistiquesEvaluation statistiquesEvaluation) {
        if (anaInit == null) throw new IllegalArgumentException("anaInit est null");

        anaInit.saveNodeEnXMLinNewFile("nAnalyse.xml", commandes.pathApp);
        
        
        StringBuilder anaText = anaInit.ecritureXML();
        if (anaText == null || anaText.length() == 0) {
            throw new IllegalStateException("ecritureXML() a renvoyé un XML vide.");
        }

        Element analyse = convertXmlToDomAnalyseElement(anaText);
        return generateFeedbackFromDomAnalyse(analyse, statistiquesEvaluation);
    }

    private static Element convertXmlToDomAnalyseElement(StringBuilder xmlBuilder) {
        try {
            byte[] bytes = xmlBuilder.toString().getBytes(StandardCharsets.UTF_8);
            try (InputStream is = new ByteArrayInputStream(bytes)) {

                DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
                dbf.setNamespaceAware(false);
                trySetSecureParsing(dbf);

                DocumentBuilder db = dbf.newDocumentBuilder();
                Document doc = db.parse(is);
                doc.getDocumentElement().normalize();

                NodeList list = doc.getElementsByTagName("analyse");
                if (list.getLength() == 0) {
                    throw new IllegalStateException("Aucun node <analyse> trouvé dans le XML produit.");
                }

                Node n = list.item(0);
                if (n.getNodeType() != Node.ELEMENT_NODE) {
                    throw new IllegalStateException("Le node <analyse> trouvé n'est pas un Element.");
                }

                return (Element) n;
            }
        } catch (Exception e) {
            String xmlPreview = xmlBuilder.substring(0, Math.min(600, xmlBuilder.length()));
            throw new RuntimeException("Erreur XML->DOM. Début XML:\n" + xmlPreview, e);
        }
    }

    private static FeedbackHtml generateFeedbackFromDomAnalyse(Element analyse, StatistiquesEvaluation statistiquesEvaluation) {
        
	
    	String nomEtudiant = analyse.getAttribute("nomEtudiant");
        String titreEvaluation = analyse.getAttribute(creerNodeEvaluationEtudiant.ATTRIBUT_TITRE_EVALUATION).strip();
        String dateFeedback = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm"));

        double bareme = parseDoubleSafe(analyse.getAttribute("bareme"), 0.0);
        double pointGagner = parseDoubleSafe(analyse.getAttribute("pointGagner"), 0.0);
        double nbrPointTotal = parseDoubleSafe(analyse.getAttribute("nbrPointTotal"), 0.0);
        double progressionInitiale = calculNotesProgression.lireCoefficient(
                analyse.getAttribute(creerNodeEvaluationEtudiant.ATTRIBUT_PROGRESSION));
        String progressionAjustee = analyse.getAttribute(creerNodeEvaluationEtudiant.ATTRIBUT_PROGRESSION_AJUSTEE);
        double progression = creerNodeEvaluationEtudiant.progressionAppliquee(progressionAjustee, progressionInitiale);

        double note = creerNodeEvaluationEtudiant.calculNoteFinale(
                analyse::getAttribute, bareme, pointGagner, nbrPointTotal, progressionInitiale);
        DecimalFormat df = new DecimalFormat("0.00");
        NumberFormat formatPoints = new DecimalFormat("0");
        NumberFormat formatNoteCritere = new DecimalFormat("0.###", DecimalFormatSymbols.getInstance(Locale.FRANCE));
        Set<TypeAvertissement> avertissements = EnumSet.noneOf(TypeAvertissement.class);
        BigDecimal coefficientAffiche = BigDecimal.valueOf(progression);
        if (!progressionAjustee.isBlank()) {
            avertissements.add(TypeAvertissement.DUREE_EVALUATION_DEPASSEE);
            coefficientAffiche = coefficientAffiche.setScale(6, RoundingMode.HALF_UP);
        }
        if (!analyse.getAttribute(creerNodeEvaluationEtudiant.ATTRIBUT_DATE_MODIFICATION_ANTERIEURE).isBlank()) {
            avertissements.add(TypeAvertissement.MODIFICATION_ANTERIEURE);
        }
        String correspondances = analyse.getAttribute(creerNodeEvaluationEtudiant.ATTRIBUT_CORRESPONDANCES_HISTORIQUE);
        boolean vitessePenalisee = creerNodeEvaluationEtudiant.gainParSecondePenalise(
                analyse::getAttribute, bareme, pointGagner, nbrPointTotal, progressionInitiale);
        if (vitessePenalisee) {
            avertissements.add(TypeAvertissement.VITESSE_GAIN_ELEVEE);
        }
        if (!correspondances.isBlank()) {
            avertissements.add(TypeAvertissement.CORRESPONDANCE_HISTORIQUE);
        } else if (Boolean.parseBoolean(analyse.getAttribute(creerNodeEvaluationEtudiant.ATTRIBUT_FICHIER_IDENTIQUE))) {
            avertissements.add(TypeAvertissement.FICHIER_IDENTIQUE);
        } else if (!vitessePenalisee && creerNodeEvaluationEtudiant.signaleGenerationIA(analyse::getAttribute)) {
            avertissements.add(TypeAvertissement.GENERATION_IA);
        }
        if (Boolean.parseBoolean(analyse.getAttribute(creerNodeEvaluationEtudiant.ATTRIBUT_NOTE_DIVISEE_ERREURS_IDENTIQUES))) {
            avertissements.add(TypeAvertissement.NOTE_DIVISEE_ERREURS_IDENTIQUES);
        }
        String erreurPointsPlus = analyse.getAttribute(PointsPlus.AVERTISSEMENT);
        if (!erreurPointsPlus.isBlank()) avertissements.add(TypeAvertissement.POINTSPLUS_INCOMPLET);
        double vitesseEtudiant = StatistiquesEvaluation.calculerPointsParSeconde(analyse.getAttribute("pointGagner"),
                analyse.getAttribute(creerNodeEvaluationEtudiant.ATTRIBUT_DUREE_EDITION));
        List<String> messages = avertissements.stream()
                .map(type -> switch (type) {
                    case CORRESPONDANCE_HISTORIQUE -> type.libelle() + " : " + correspondances;
                    case VITESSE_GAIN_ELEVEE -> messageVitesseGainElevee(vitesseEtudiant);
                    case POINTSPLUS_INCOMPLET -> type.libelle() + " " + erreurPointsPlus + " Note provisoire.";
                    case NOTE_DIVISEE_ERREURS_IDENTIQUES -> analyse.hasAttribute(PointsPlus.BAREME)
                            ? "Le classeur est identique à un(e) autre étudiant(e) (la note automatique est divisée par 2)."
                            : type.libelle();
                    default -> type.libelle();
                })
                .toList();

        InformationsClasseur informationsClasseur = new InformationsClasseur(
                analyse.getAttribute(creerNodeEvaluationEtudiant.ATTRIBUT_NOM_CLASSEUR_REMIS),
                analyse.getAttribute(creerNodeEvaluationEtudiant.ATTRIBUT_GENERATEUR),
                formaterDateCreation(analyse.getAttribute(creerNodeEvaluationEtudiant.ATTRIBUT_DATE_CREATION)));

        List<Element> elements = new ArrayList<>();
        collectFeedbackElements(analyse, elements);
        List<ResultatRow> rows = new ArrayList<>();
        StatistiquesReperes statistiques = new StatistiquesReperes();
        NodeList groupes = analyse.getElementsByTagName(GroupesPoints.BILAN);
        Map<String, String> etiquettesGroupes = indexerEtiquettesGroupes(groupes);

        for (Element res : elements) {
            boolean saut = Boolean.parseBoolean(res.getAttribute("saut"));
            for (NiveauTitre niveau : NIVEAUX_TITRES) {
                String titre = res.getAttribute(niveau.attribut()).strip();
                if (!titre.isEmpty()) {
                    rows.add(new ResultatRow(titre, niveau, "titre-feedback-" + (rows.size() + 1), "", saut));
                    saut = false;
                }
            }
            if (saut) rows.add(new ResultatRow("", null, null, "", true));
            if (node.estNomCommentaire(res.getTagName())) {
                String texte = res.getTextContent();
                String image = chargerImageCommentaire(res);
                if (!texte.isBlank() || !image.isEmpty()) {
                    rows.add(new ResultatRow(texte, null, null, image, false));
                }
            }
            if (!"resultat".equals(res.getTagName())) continue;

            statistiques.ajouterResultat(res::getAttribute);
            String correct = res.getAttribute("correct");
            String description = res.getAttribute("description");
            String valeurEtudiant = res.getAttribute("valeurEtudiant");
            String valeurSujet = res.getAttribute("valeurSujet");
            String groupesPointsHtml = groupesPointsPourResultat(res, etiquettesGroupes);
            String noteCritere = formaterNoteCritere(res, bareme, nbrPointTotal, formatNoteCritere);

            // Retrouver les coordonnées et la feuille dans les ancêtres du résultat.
            String nomFeuille = "";
            String refLigne = "";
            String refColonne = "";

            Node parent = res.getParentNode();
            while (parent instanceof Element element) {
                if ("feuille".equals(element.getTagName())) {
                    nomFeuille = element.getAttribute("nomFeuille");
                    break;
                }

                if (refLigne.isEmpty() && element.hasAttribute("RefLigne")) {
                    refLigne = element.getAttribute("RefLigne").strip();
                }

                if (refColonne.isEmpty() && element.hasAttribute("RefColonne")) {
                    String numeroColonne = element.getAttribute("RefColonne").trim();
                    if (!numeroColonne.isEmpty()) {
                        refColonne = ConvertirNumColonneEnString(
                            Integer.parseInt(numeroColonne)
                        );
                    }
                }

                parent = parent.getParentNode();
            }

            rows.add(new ResultatRow(nomFeuille, refColonne + refLigne, correct, description, valeurEtudiant,
                    valeurSujet, groupesPointsHtml, noteCritere));
        }

        String html = buildHtml(
                titreEvaluation,
                nomEtudiant,
                dateFeedback,
                note,
                bareme,
                df,
                formatPoints,
                statistiquesEvaluation,
                analyse.getAttribute(creerNodeEvaluationEtudiant.ATTRIBUT_EMPREINTE_ERREURS),
                vitesseEtudiant,
                pointGagner,
                nbrPointTotal,
                construireRepartitionPointsEtNotes(analyse, formatPoints, df, bareme, nbrPointTotal, progression),
                commandes.noAfficheProgression ? null : new ProgressionEvaluation(progression,
                        coefficientAffiche.stripTrailingZeros().toPlainString().replace('.', ','), bareme),
                messages,
                informationsClasseur,
                groupes,
                statistiques.bilans(),
                rows,
                analyse
        );

        return new FeedbackHtml(html, avertissements);
    }

    private static String messageVitesseGainElevee(double ratio) {
        String message = TypeAvertissement.VITESSE_GAIN_ELEVEE.libelle();
        return Double.isFinite(ratio)
                ? message + " — Vitesse de gain des points (" + formatPointsParSeconde().format(ratio) + " pt/s)"
                : message;
    }

    private static NumberFormat formatPointsParSeconde() {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRANCE);
        format.setMinimumFractionDigits(3);
        format.setMaximumFractionDigits(3);
        return format;
    }

    // Parcours dans l'ordre XML : le titre précède les résultats de ses enfants.
    private static void collectFeedbackElements(Element element, List<Element> elements) {
        if (node.estNomCommentaire(element.getTagName())) {
            elements.add(element);
            return;
        }
        if ("resultat".equals(element.getTagName())
                || Boolean.parseBoolean(element.getAttribute("saut"))
                || NIVEAUX_TITRES.stream().anyMatch(niveau -> !element.getAttribute(niveau.attribut()).isBlank())) {
            elements.add(element);
        }
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            if (children.item(i) instanceof Element child) {
                collectFeedbackElements(child, elements);
            }
        }
    }

    private static String construireRepartitionPointsEtNotes(Element analyse, NumberFormat formatPoints, NumberFormat formatNote,
            double bareme, double totalEvaluation, double progression) {
        NumberFormat formatPourcentage = NumberFormat.getPercentInstance(Locale.FRANCE);
        formatPourcentage.setMaximumFractionDigits(2);
        StringBuilder lignes = new StringBuilder();
        NodeList feuilles = analyse.getElementsByTagName("feuille");
        for (int i = 0; i < feuilles.getLength(); i++) {
            Element feuille = (Element) feuilles.item(i);
            double total = parseDoubleSafe(feuille.getAttribute("nbrPointTotal"), Double.NaN);
            double gagnes = parseDoubleSafe(feuille.getAttribute("pointGagner"), Double.NaN);
            if (!Double.isFinite(total) || !Double.isFinite(gagnes)) {
                total = 0;
                gagnes = 0;
                NodeList resultats = feuille.getElementsByTagName("resultat");
                for (int j = 0; j < resultats.getLength(); j++) {
                    Element resultat = (Element) resultats.item(j);
                    total += parseDoubleSafe(resultat.getAttribute("total"), 0);
                    gagnes += parseDoubleSafe(resultat.getAttribute("point"), 0);
                }
            }
            if (total <= 0 || !Double.isFinite(total) || !Double.isFinite(gagnes)) continue;

            String nom = feuille.getAttribute("nomFeuille");
            if (nom.isBlank()) nom = String.valueOf(i + 1);
            double proportion = gagnes / total;
            double taux = Math.max(0, Math.min(1, proportion));
            double largeur = 100 * taux;
            double baremeFeuille = totalEvaluation > 0 ? bareme * (total / totalEvaluation) : 0;
            double noteFeuille = calculNotesProgression.calculerNote(taux, progression, baremeFeuille);
            lignes.append("""
                    <div>
                      <dt>Feuille : %s</dt>
                      <dd>
                        <span class="points-feuille-jauge" style="--points-feuille-progression: %s%%">
                          <strong>%s</strong>
                        </span>
                        <span class="points-feuille-total">%s / %s</span>
                        <span class="points-feuille-note" title="Note de la feuille avant pénalité">Note %s / %s</span>
                      </dd>
                    </div>
                    """.formatted(escapeHtml(nom), BigDecimal.valueOf(largeur).stripTrailingZeros().toPlainString(),
                            formatPourcentage.format(proportion), formatPoints.format(gagnes), formatPoints.format(total),
                            formatNote.format(noteFeuille), formatNote.format(baremeFeuille)));
        }
        boolean avecPointsPlus = analyse.hasAttribute(PointsPlus.BAREME);
        if (avecPointsPlus) {
            double noteManuelle = parseDoubleSafe(analyse.getAttribute(PointsPlus.NOTE), 0);
            double baremeManuel = parseDoubleSafe(analyse.getAttribute(PointsPlus.BAREME), 0);
            double proportion = baremeManuel > 0 ? noteManuelle / baremeManuel : 0;
            double largeur = 100 * Math.max(0, Math.min(1, proportion));
            lignes.append("""
                    <div class="points-notation-manuelle">
                      <dt>Notation manuelle</dt>
                      <dd>
                        <span class="points-feuille-jauge" style="--points-feuille-progression: %s%%">
                          <strong>%s</strong>
                        </span>
                        <span class="points-feuille-note">Note %s / %s</span>
                      </dd>
                    </div>
                    """.formatted(BigDecimal.valueOf(largeur).stripTrailingZeros().toPlainString(),
                            baremeManuel > 0 ? formatPourcentage.format(proportion) : "—",
                            formatNote.format(noteManuelle), formatNote.format(baremeManuel)));
        }
        String libelle = avecPointsPlus ? "Points par feuille et notation manuelle" : "Points par feuille";
        return lignes.isEmpty() ? "" : "<dl class=\"points-par-feuille\" aria-label=\"" + libelle + "\">\n" + lignes + "</dl>";
    }

    private static String ancreGroupePoints(int indice) {
        return "groupe-points-" + (indice + 1);
    }

    private static String carreGroupePoints(int indice) {
        double teinte = (212 + 137.507764 * indice) % 360;
        return "<span class=\"groupe-points-couleur\" aria-hidden=\"true\" style=\"--couleur-groupe: hsl("
                + teinte + " 66% 38%)\"></span>";
    }

    private static Map<String, String> indexerEtiquettesGroupes(NodeList groupes) {
        Map<String, String> etiquettes = new HashMap<>();
        for (int i = 0; i < groupes.getLength(); i++) {
            Element groupe = (Element) groupes.item(i);
            String identifiant = groupe.getAttribute(GroupesPoints.ATTRIBUT_IDENTIFIANT);
            if (identifiant.isEmpty()) continue;
            String nom = groupe.getAttribute("nom");
            String libelle = nom.isBlank() ? groupe.getAttribute("plage") : nom;
            etiquettes.put(identifiant, "<span class=\"groupe-points-etiquette\">"
                    + carreGroupePoints(i) + escapeHtml(libelle) + "</span>");
        }
        return etiquettes;
    }

    private static String groupesPointsPourResultat(Element resultat, Map<String, String> etiquettes) {
        String identifiants = resultat.getAttribute(GroupesPoints.ATTRIBUT_IDENTIFIANTS_RESULTAT);
        String libelle = resultat.getAttribute(GroupesPoints.ATTRIBUT_RESULTAT);
        if (identifiants.isBlank()) return escapeHtml(libelle);

        StringBuilder html = new StringBuilder();
        for (String identifiant : identifiants.split(" ")) {
            String etiquette = etiquettes.get(identifiant);
            if (etiquette == null) return escapeHtml(libelle);
            html.append(etiquette);
        }
        return html.toString();
    }

    private static void ajouterBilanDesGroupes(StringBuilder html, NodeList groupes, double bareme,
            double totalEvaluation, NumberFormat formatNote) {
        if (groupes.getLength() == 0) return;

        html.append("""
              <details class="card groupes-points section-repliable" aria-labelledby="titre-groupes-points">
                <summary><h2 class="title" id="titre-groupes-points" tabindex="-1">Groupes de points · Tout ou rien</h2></summary>
                <p class="groupes-points-consigne"><strong>Toutes les cellules d’un groupe doivent réussir chaque critère indiqué pour obtenir les points du groupe.</strong></p>
            """);
        NodeList partages = groupes.item(0).getOwnerDocument().getElementsByTagName(GroupesPoints.BILAN_PARTAGE);
        if (partages.getLength() > 0) {
            long pointsPartages = 0;
            long totalPartage = 0;
            for (int i = 0; i < partages.getLength(); i++) {
                Element bilan = (Element) partages.item(i);
                pointsPartages += Integer.parseInt(bilan.getAttribute("point"));
                totalPartage += Integer.parseInt(bilan.getAttribute("total"));
            }
            html.append("<p><strong>Points communs aux groupes</strong> — ").append(pointsPartages)
                    .append(" / ").append(totalPartage).append(" points</p>\n");
            html.append("<p>Un critère commun rapporte ses points une seule fois dès qu’un de ses groupes est validé.</p>\n");
        }
        html.append("<ul class=\"groupes-points-liste\" role=\"list\">\n");
        for (int i = 0; i < groupes.getLength(); i++) {
            Element groupe = (Element) groupes.item(i);
            Element feuille = (Element) groupe.getParentNode();
            String reussites = groupe.getAttribute("reussites");
            String nombreCellules = groupe.getAttribute("nombreCellules");
            String attributs = groupe.getAttribute("attribut");
            String nom = groupe.getAttribute("nom");
            String emplacement = "<strong class=\"groupe-points-feuille\">Feuille " + escapeHtml(feuille.getAttribute("nomFeuille"))
                    + "</strong> · <code>" + escapeHtml(groupe.getAttribute("plage")) + "</code>";
            String total = groupe.getAttribute("total");
            String points = groupe.getAttribute("point");
            boolean reussi = reussites.equals(nombreCellules);
            html.append("<li>\n<div class=\"groupe-points-entete\">\n<h3 id=\"")
                    .append(ancreGroupePoints(i)).append("\" tabindex=\"-1\">")
                    .append(carreGroupePoints(i)).append(nom.isBlank() ? emplacement : escapeHtml(nom)).append("</h3>\n");
            double totalGroupe = parseDoubleSafe(total, 0);
            if (totalGroupe > 0 && totalEvaluation > 0) {
                double noteGroupe = bareme * (parseDoubleSafe(points, 0) / totalEvaluation);
                double baremeGroupe = bareme * (totalGroupe / totalEvaluation);
                html.append("<strong class=\"ok groupe-points-note\">Note %s / %s</strong>\n".formatted(
                        escapeHtml(formatNote.format(noteGroupe)), escapeHtml(formatNote.format(baremeGroupe))));
            }
            html.append("</div>\n");
            if (!nom.isBlank()) html.append("<p>").append(emplacement).append("</p>\n");
            html.append("<p>");
            if (!"0".equals(total)) {
                html.append("<strong class=\"").append(reussi ? "ok" : "ko").append("\">")
                        .append(escapeHtml(points)).append(" / ").append(escapeHtml(total))
                        .append(" points</strong> · ");
            }
            html.append("%s / %s cellules validées</p>\n".formatted(escapeHtml(reussites), escapeHtml(nombreCellules)));
            html.append("<p>%s <code>%s</code></p>\n".formatted(
                    attributs.contains(",") ? "Attributs évalués" : "Attribut évalué", escapeHtml(attributs)));
            String echecs = groupe.getAttribute("echecs");
            if (!echecs.isBlank()) {
                html.append("<p>Cellules en échec — <code>").append(escapeHtml(echecs)).append("</code></p>\n");
            }
            html.append("</li>\n");
        }
        html.append("</ul>\n</details>\n");
    }

    private static String formaterNoteCritere(Element resultat, double bareme, double totalEvaluation, NumberFormat format) {
        if (!resultat.getAttribute(GroupesPoints.ATTRIBUT_IDENTIFIANTS_RESULTAT).isBlank()
                || !resultat.getAttribute(GroupesPoints.ATTRIBUT_RESULTAT).isBlank()) {
            return "(voir groupe)";
        }

        double totalCritere = parseDoubleSafe(resultat.getAttribute("total"), 0);
        if (totalCritere <= 0 || totalEvaluation <= 0) return "—";

        double points = parseDoubleSafe(resultat.getAttribute("point"), 0);
        return format.format(bareme * (points / totalEvaluation)) + " / "
                + format.format(bareme * (totalCritere / totalEvaluation));
    }

    private static String buildHtml(
            String titreEvaluation,
            String nomEtudiant,
            String dateFeedback,
            double note,
            double bareme,
            NumberFormat formatNote,
            NumberFormat formatPoints,
            StatistiquesEvaluation statistiquesEvaluation,
            String empreinteErreurs,
            double vitesseEtudiant,
            double pointGagner,
            double nbrPointTotal,
            String pointsParFeuille,
            ProgressionEvaluation progressionEvaluation,
            List<String> avertissements,
            InformationsClasseur informationsClasseur,
            NodeList groupes,
            List<BilanRepere> reperes,
            List<ResultatRow> rows,
            Element analyse
    ) {
        StringBuilder sb = new StringBuilder();

        sb.append("""
            <!doctype html>
            <html lang="fr">
            <head>
              <meta charset="utf-8">
              <meta name="viewport" content="width=device-width, initial-scale=1">
              <title>Feedback évaluation</title>
              <style>
                html { scroll-padding-block-start: var(--hauteur-navigation, 7rem); }
                body { font-family: system-ui, Arial, sans-serif; margin: 24px; color: #222; }
                .navigation-feedback {
                  position: sticky; inset-block-start: 0; z-index: 4; margin-block-end: 16px;
                  display: flex; flex-wrap: wrap; align-items: center; gap: .35rem .75rem;
                  padding: .5rem .65rem; background: #a6d9fc; color: #234d80;
                  border: 1px solid #70b1e6; border-radius: 9px;
                }
                .commandes-feedback { display: flex; flex-wrap: wrap; align-items: center; gap: .35rem; }
                .commandes-feedback .retour-resultat, .commandes-feedback summary, .commandes-feedback button {
                  padding: .4rem .55rem; border: 1px solid #b6cce6; border-radius: 6px; background: #fff;
                  color: inherit; font: inherit; font-weight: 700; cursor: pointer;
                }
                .taille-texte:not([hidden]), .commandes-sections:not([hidden]) { display: flex; flex-wrap: wrap; gap: .25rem; }
                .taille-texte button:disabled { opacity: .5; cursor: default; }
                .menu-titres { position: relative; }
                .commandes-feedback .menu-titres summary {
                  display: flex; align-items: center; gap: .55rem; padding-inline: .75rem;
                  list-style: none; background: #234d80; border-color: #234d80; color: #fff;
                }
                .menu-titres summary::-webkit-details-marker { display: none; }
                .menu-titres summary::after {
                  content: ""; inline-size: .45em; block-size: .45em; border: solid currentColor;
                  border-width: 0 2px 2px 0; transform: translateY(-.1em) rotate(45deg);
                }
                .menu-titres[open] summary::after { transform: translateY(.1em) rotate(225deg); }
                .commandes-feedback .menu-titres summary:hover,
                .commandes-feedback .menu-titres[open] summary { background: #18395f; text-decoration: none; }
                .menu-titres ul {
                  position: absolute; inset-block-start: calc(100% + .4rem); inset-inline-end: 0;
                  transform: translateX(var(--decalage-menu-titres, 0px));
                  box-sizing: border-box; inline-size: min(26rem, var(--largeur-navigation, calc(100vw - 2rem)));
                  max-block-size: min(24rem, 55vh); overflow: auto; overscroll-behavior: contain;
                  margin: 0; padding: .35rem; list-style: none;
                  background: #fff; border: 1px solid #b6cce6; border-block-start: 3px solid #234d80;
                  border-radius: 8px; box-shadow: 0 8px 24px #234d8040;
                }
                .navigation-feedback a {
                  display: block; padding: .5rem .65rem; border-radius: 5px;
                  color: inherit; text-decoration: none; overflow-wrap: anywhere;
                }
                .menu-titres li + .titre1 { margin-block-start: .25rem; padding-block-start: .25rem; border-block-start: 1px solid #d6e1ef; }
                .menu-titres a { min-block-size: 1.35em; }
                .menu-titres .titre1 a { font-weight: 700; }
                .menu-titres .titre2 a { padding-inline-start: 1.4rem; }
                .menu-titres .titre3 a { padding-inline-start: 2.2rem; }
                .navigation-feedback a:hover, .navigation-feedback a:focus-visible,
                .commandes-feedback button:hover:not(:disabled) {
                  background: #f3f7fd; text-decoration: underline;
                }
                @media print {
                  .navigation-feedback { position: static; padding: 0; border: 0; background: none; color: inherit; }
                  .commandes-feedback { display: none; }
                }
                .card { border: 1px solid #ddd; border-radius: 10px; padding: 16px; margin-bottom: 18px; }
                .title { font-size: 1.2rem; font-weight: 700; margin: 0 0 10px 0; }
                .titre-evaluation { flex: 1 1 16rem; min-width: 0; margin: 0; font-size: 1.4rem; overflow-wrap: anywhere; }
                .resultat {
                  padding: clamp(16px, 3vw, 28px); border-color: #b6cce6; border-top: 4px solid #234d80;
                  background-color: #e3edf9; color: #234d80;
                }
                .resultat-entete { display: flex; flex-wrap: wrap; justify-content: space-between; gap: 10px 24px; }
                .resultat-entete > div { min-width: 0; max-width: 100%; }
                .resultat-marque { display: grid; justify-items: end; gap: 8px; text-align: right; }
                .resultat-logo { display: block; width: clamp(145px, 27vw, 285px); max-width: 100%; height: auto; }
                .resultat-metadonnees {
                  display: flex; flex-wrap: wrap; justify-content: space-between; gap: 8px 24px; width: 100%;
                }
                .resultat .title { margin-bottom: 6px; }
                .resultat-etudiant { margin: 0; font-size: 1.15rem; overflow-wrap: anywhere; }
                .resultat-version, .resultat-date { margin: 0; font-size: .9rem; }
                .resultat-version { text-align: left; }
                .resultat-libelle {
                  display: block; margin-bottom: 4px; color: #4a6070; font-size: .82rem; font-weight: 650;
                }
                .resultat-scores { display: grid; grid-template-columns: minmax(0, 3fr) minmax(0, 2fr); gap: 12px; margin-top: 18px; }
                .resultat-note, .resultat-points { padding: 14px 16px; border: 1px solid #b6cce6; border-radius: 9px; }
                .resultat-note { background: #f3f7fd; }
                .resultat-points { background: #f8fbff; }
                .resultat-chiffres { margin: 0; font-variant-numeric: tabular-nums; }
                .resultat-note-ligne { position: relative; display: flex; flex-wrap: wrap; align-items: center; gap: 8px; }
                .note-information { align-self: stretch; }
                .note-information summary { display: grid; align-items: center; height: 100%; list-style: none; cursor: pointer; }
                .note-information summary::-webkit-details-marker { display: none; }
                .note-information summary span {
                  display: grid; place-items: center; width: 1.5rem; height: 1.5rem; border-radius: 50%;
                  border: 1px solid currentColor; font-weight: 700;
                }
                .note-panneau {
                  position: absolute; z-index: 2; inset-inline-start: 0; inset-block-start: 100%;
                  box-sizing: border-box; width: min(100%, 32rem); max-height: 60vh; overflow: auto;
                  padding: 12px 14px; border: 1px solid #b6cce6; border-radius: 9px;
                  background: #fff; box-shadow: 0 6px 20px #234d8033; font-size: .9rem;
                }
                .note-panneau h3 { margin: 0 0 8px; font-size: 1rem; }
                .statistiques-panneau dl { margin: 0 0 12px; }
                .statistiques-panneau dl:last-child { margin-bottom: 0; }
                .statistiques-panneau dl div { display: flex; justify-content: space-between; gap: 10px; padding: 3px 0; }
                .statistiques-panneau dd { margin: 0; text-align: right; white-space: nowrap; }
                .relations-erreurs p { margin: 0 0 .75rem; }
                .groupes-erreurs { display: grid; gap: .55rem; }
                .groupe-erreurs {
                  margin: 0; padding: .6rem .75rem; border: 1px solid #dcd1e9;
                  border-radius: .5rem; background: #faf8fd;
                }
                .groupe-erreurs-personnel { border-color: #297367; background: #f0faf7; }
                .groupe-erreurs figcaption { display: flex; flex-wrap: wrap; align-items: baseline; gap: .2rem .65rem; }
                .groupe-erreurs figcaption strong { color: #493360; }
                .groupe-erreurs figcaption .groupe-erreurs-etudiant { color: #176557; }
                .groupe-erreurs svg { display: block; width: 100%; max-width: 24rem; height: auto; margin: .2rem auto 0; }
                .groupe-erreurs-membres {
                  margin: .25rem 0 .65rem; padding: .5rem .65rem; border-inline-start: 2px solid #297367;
                  background: #fff; overflow-wrap: anywhere;
                }
                .groupe-erreurs-membres ul { margin: .2rem 0 0; padding-inline-start: 1.15rem; }
                .groupe-erreurs-details { margin: .25rem 0 0; padding-inline-start: 1.15rem; overflow-wrap: anywhere; }
                .groupe-erreurs-details li + li { margin-top: .25rem; }
                .groupe-erreurs-details code { white-space: pre-wrap; }
                .groupe-erreurs-emplacement { color: #4a6070; }
                .erreurs-liens { fill: none; stroke: #8b75a5; stroke-width: 1.3; }
                .erreurs-centre { fill: #fff; stroke: #624382; stroke-width: 2; }
                .erreurs-remise { fill: #624382; stroke: #fff; stroke-width: 1.5; }
                .erreurs-remise-personnelle { fill: #176557; stroke: #fff; stroke-width: 2; }
                .vitesse-etudiant, .durees-edition-penalisees { margin: 0 0 10px; }
                .histogramme-notes { margin: 12px 0; }
                .histogramme-notes figcaption { margin-bottom: 6px; font-size: 1rem; font-weight: 700; }
                .histogramme-notes figcaption span { display: block; color: #4a6070; font-size: .78rem; font-weight: 400; }
                .histogramme-tranches {
                  display: grid; grid-template-columns: repeat(var(--tranches), minmax(0, 1fr));
                  gap: .15rem; list-style: none; margin: 0; padding: 1rem 0 0;
                }
                .histogramme-piste { position: relative; height: 7.5rem; border-bottom: 1px solid #7691ad; }
                .histogramme-barre {
                  position: absolute; inset: auto 0 0; height: var(--hauteur-barre); background: #355f91;
                  border-radius: 3px 3px 0 0;
                }
                .histogramme-effectif {
                  position: absolute; inset: auto 0 var(--hauteur-barre); text-align: center;
                  font-size: .78rem; font-weight: 700; font-variant-numeric: tabular-nums;
                }
                .histogramme-intervalle {
                  display: block; margin-top: .2rem; text-align: center; font-size: .78rem; overflow-wrap: anywhere;
                }
                .gains-distribution { margin: 8px 0 12px; }
                .gains-distribution h4 { margin: 0 0 6px; font-size: .9rem; }
                .gains-distribution figcaption { margin-top: 6px; color: #4a6070; font-size: .8rem; }
                .gains-distribution figcaption span { display: block; }
                .gains-point { fill: #234d80; stroke: #fff; stroke-width: .8; }
                .gains-point:hover { fill: #1a406d; stroke: #123457; }
                .gains-point-rouge { fill: #b42318; }
                .gains-point-rouge:hover { fill: #8e1c14; stroke: #8e1c14; }
                .gains-borne { stroke: #624382; stroke-width: 1.5; stroke-dasharray: 5 4; }
                .gains-graphique .gains-borne-valeur {
                  fill: #624382; font-size: 11px; font-weight: 700;
                  paint-order: stroke; stroke: #fff; stroke-width: 3px; stroke-linejoin: round;
                }
                .progression-panneau p { margin: 0 0 8px; }
                .progression-panneau figure { margin: 8px 0; }
                .progression-graphique, .gains-graphique { display: block; width: 100%; height: auto; }
                .progression-graphique text, .gains-graphique text { fill: currentColor; font-size: 12px; }
                .progression-grille, .gains-grille { fill: none; stroke: #b6cce6; }
                .progression-axes, .gains-axes { fill: none; stroke: #4a6070; }
                .progression-courbe { fill: none; stroke: #624382; stroke-width: 2.5; }
                .progression-reference { fill: none; stroke: #4a6070; stroke-width: 1.5; stroke-dasharray: 4 4; }
                .progression-legende { display: flex; flex-wrap: wrap; gap: 6px 16px; font-size: .82rem; }
                .progression-legende span::before {
                  display: inline-block; width: 1.1rem; margin-right: 5px; vertical-align: middle;
                  border-top: 2px solid #624382; content: "";
                }
                .progression-legende .legende-reference::before { border-top: 2px dashed #4a6070; }
                @media (hover: hover) {
                  .note-information:hover::details-content { content-visibility: visible; }
                  .note-information:hover .note-panneau { z-index: 3; }
                }
                .resultat-bareme { color: #4a6070; font-size: 1rem; }
                .resultat-progression { margin: 4px 0 0; color: #4a6070; font-size: .8rem; overflow-wrap: anywhere; }
                .resultat-points .resultat-chiffres { font-size: 1.15rem; font-weight: 650; }
                .points-par-feuille { margin: .65rem 0 0; padding-top: .35rem; border-top: 1px solid #b6cce6; }
                .points-par-feuille > div {
                  display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 3fr);
                  align-items: center; gap: .2rem .65rem; padding: .2rem 0;
                }
                .points-par-feuille dt { overflow-wrap: anywhere; }
                .points-par-feuille dd {
                  display: grid; grid-template-columns: minmax(0, 1fr) max-content max-content;
                  align-items: center; gap: .65rem; margin: 0; font-variant-numeric: tabular-nums;
                }
                .points-notation-manuelle dd { grid-template-columns: minmax(0, 1fr) max-content; }
                .points-notation-manuelle .points-feuille-note { grid-column: 2; }
                .points-feuille-jauge {
                  position: relative; display: grid; place-items: center; min-height: 1.4em; overflow: hidden;
                  border: 1px solid #879eb4; border-radius: .3rem; background: #f7a5a5; color: #172a43;
                }
                .points-feuille-jauge::before {
                  position: absolute; inset: 0 auto 0 0; width: var(--points-feuille-progression);
                  background: #55b977; content: "";
                }
                .points-feuille-jauge strong { position: relative; font-size: .9em; white-space: nowrap; }
                .points-feuille-total { text-align: right; white-space: nowrap; }
                .points-feuille-note {
                  border-inline-start: 1px solid #b6cce6; padding-inline-start: .65rem;
                  text-align: right; white-space: nowrap; font-weight: 650;
                }
                .resultat-avertissement { margin: 8px 0 0; border-left: 2px solid #b42318; padding-left: 9px; }
                .resultat-explication { margin: 12px 0 0; }
                .classeur-informations { margin-top: 16px; padding-top: 14px; border-top: 1px solid #b6cce6; }
                .classeur-informations h3 { margin: 0 0 12px; font-size: 1rem; }
                .classeur-metadonnees {
                  display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 12px 24px; margin: 0;
                  font-size: .9rem;
                }
                .classeur-metadonnees > div:nth-child(-n+2) { grid-column: 1 / -1; }
                .classeur-metadonnees dt { color: #4a6070; font-weight: 650; }
                .classeur-metadonnees dd { margin: 3px 0 0; overflow-wrap: anywhere; }
                .groupes-points {
                  background: #ffe8ad; border-color: #bf8730; border-top: 4px solid #a56312; color: #452b11;
                }
                .groupes-points p { margin: .35rem 0 0; }
                .groupes-points-consigne { color: #9c2018; }
                .groupes-points-liste { display: grid; gap: .65rem; list-style: none; padding: 0; margin: .8rem 0 0; }
                .groupes-points-liste li {
                  background: #fffaf0; border: 1px solid #d6aa59; border-radius: 8px; padding: .65rem .85rem;
                  overflow-wrap: anywhere;
                }
                .groupes-points-liste h3 { margin: 0; font-size: 1rem; font-weight: 700; }
                .groupe-points-entete { display: flex; align-items: baseline; gap: .75rem; }
                .groupe-points-entete h3 { min-width: 0; overflow-wrap: anywhere; }
                .groupe-points-note { margin-inline-start: auto; white-space: nowrap; }
                .groupe-points-feuille {
                  display: inline-block; padding: .08em .4em; border-radius: 4px; background: #dceaf9; color: #173c65;
                }
                .groupe-points-couleur {
                  display: inline-block; box-sizing: border-box; inline-size: .73em; block-size: .73em;
                  margin-inline-end: .38em; border: 1px solid #0006; background: var(--couleur-groupe);
                }
                .groupe-points-etiquette { display: block; }
                .groupe-points-etiquette + .groupe-points-etiquette { margin-block-start: .2em; }
                .groupes-points :target { outline: 2px solid #925818; outline-offset: 3px; border-radius: 3px; }
                .reussite-repere { background-color: #eae2f5; border-color: #cdbce2; color: #493360; }
                .reussite-repere h2 { color: #624382; }
                .reperes-liste { margin: 0; }
                .reperes-liste > div {
                  display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 2fr);
                  align-items: center; gap: 8px 20px; padding: 10px 0;
                }
                .reperes-liste > div + div { border-top: 1px solid #cdbce2; }
                .reperes-liste dt { overflow-wrap: anywhere; }
                .reperes-liste dd {
                  display: grid; grid-template-columns: minmax(0, 1fr) 5.5rem; align-items: center;
                  gap: 12px; margin: 0; text-align: right; white-space: nowrap; font-variant-numeric: tabular-nums;
                }
                .reperes-detail { display: block; font-size: .82rem; color: #624382; }
                .reperes-barre { appearance: none; width: 100%; height: 12px; border-radius: 999px; background: #d9c9eb; }
                .reperes-barre::-webkit-meter-bar { border: 0; border-radius: 999px; background: #d9c9eb; }
                .reperes-barre::-webkit-meter-optimum-value { border-radius: 999px; background: #624382; }
                .reperes-barre::-moz-meter-bar { border-radius: 999px; background: #624382; }
                @media (max-width: 1050px) {
                  .points-par-feuille > div { grid-template-columns: minmax(0, 1fr); }
                  .points-par-feuille dd { grid-template-columns: minmax(0, 1fr) max-content; }
                  .points-feuille-jauge { grid-column: 1 / -1; }
                  .points-feuille-total { text-align: left; white-space: normal; }
                }
                @media (max-width: 800px) {
                  .resultat-scores { grid-template-columns: minmax(0, 1fr); }
                }
                @media (max-width: 600px) {
                  body { margin: 14px; }
                  .resultat-entete { flex-direction: column; }
                  .resultat-marque { justify-items: start; text-align: left; }
                  .resultat-logo { width: min(64vw, 235px); }
                  .classeur-metadonnees { grid-template-columns: minmax(0, 1fr); }
                  .reperes-liste > div { grid-template-columns: minmax(0, 1fr); }
                }
                .table-resultats { overflow-x: auto; }
                .note-critere { text-align: right; white-space: nowrap; font-variant-numeric: tabular-nums; }
                table { width: 100%; border-collapse: collapse; }
                th, td { border: 1px solid #ddd; padding: 10px; vertical-align: top; }
                th { background: #f3f3f3; text-align: left; }
                .ok { color: #1a7f37; font-weight: 700; }
                .ko { color: #b42318; font-weight: 700; }
                .muted { color: #666; font-size: 0.95rem; }
                code { font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace; font-size: 0.92rem; }
                .wrap { white-space: normal; word-break: break-word; }
                .note-big { font-size: 2.2rem; font-weight: 800; line-height: 1.1; }
                .section-title {
                  margin: 28px 0 12px;
                  font-size: calc(4rem / 3);
                  color: #000000;
                  font-weight: bold;
                  text-decoration: underline;
                }
                .section-subtitle { margin: 20px 0 10px; font-size: calc(7rem / 6); font-weight: bold; }
                .section-title-level3 { margin: 16px 0 8px; font-size: 1rem; font-weight: normal; }
                .section-titre1 { margin-block-start: 1.5rem; }
                .section-repliable > summary {
                  display: flex; align-items: first baseline; gap: .6rem; list-style: none; cursor: pointer;
                }
                .section-repliable > summary::-webkit-details-marker { display: none; }
                .section-repliable > summary::before {
                  content: ""; flex: none; width: .43em; height: .43em;
                  border: solid currentColor; border-width: 0 2px 2px 0; transform: rotate(-45deg);
                }
                .section-repliable[open] > summary::before { transform: translateY(-.1em) rotate(45deg); }
                .section-repliable[open] > summary { margin-block-end: .65rem; }
                .section-repliable > summary > h2 { margin: 0; overflow-wrap: anywhere; }
                .section-repliable > summary:focus-visible { outline: 2px solid currentColor; outline-offset: 3px; }
                .commentaire { white-space: pre-wrap; overflow-wrap: anywhere; }
                .commentaire-image { display: block; max-width: 100%; height: auto; margin: .6rem 0 1rem; }
                .commentaire-image-seule { margin-block-end: 2rem; }
                .pied-feedback {
                  margin-block-start: 18px; padding: 14px 16px; text-align: center;
                  background: #e3edf9; color: #234d80; border: 1px solid #b6cce6;
                  border-radius: 9px; font-size: .9rem; overflow-wrap: anywhere;
                }
                .pied-feedback p { margin: .35rem 0; }
                .pied-feedback a { color: inherit; font-weight: 700; }
              </style>
            </head>
            <body>
            """);

        boolean avecPointsPlus = analyse.hasAttribute(PointsPlus.BAREME);
        ajouterNavigation(sb, titreEvaluation, rows, groupes, avecPointsPlus);

        StringBuilder alerteHtml = new StringBuilder();
        for (String avertissement : avertissements) {
            alerteHtml.append("<p class=\"resultat-avertissement\"><strong class=\"ko\">")
                    .append(escapeHtml(avertissement)).append("</strong></p>");
        }
        String progression = progressionEvaluation == null ? "" : progressionEvaluation.coefficientAffiche();
        String coefficientHtml = progression.isEmpty() ? ""
                : "<p class=\"resultat-progression\">Coef. progression = " + escapeHtml(progression) + "</p>";
        String explicationNote = avertissements.isEmpty() && !progression.isEmpty()
                ? "Calcul : note = barème × (points gagnés / total des points)<sup>" + progression + "</sup>"
                : "Les points indiqués correspondent aux critères évalués.";
        double baremeFinal = creerNodeEvaluationEtudiant.baremeFinal(analyse::getAttribute, bareme);
        if (avecPointsPlus) {
            double noteManuelle = parseDoubleSafe(analyse.getAttribute(PointsPlus.NOTE), 0);
            coefficientHtml += "<p class=\"resultat-progression\">Note automatique " + escapeHtml(formatNote.format(note - noteManuelle))
                    + " / " + escapeHtml(formatNote.format(bareme)) + "<br>Notation manuelle "
                    + escapeHtml(formatNote.format(noteManuelle)) + " / "
                    + escapeHtml(formatNote.format(parseDoubleSafe(analyse.getAttribute(PointsPlus.BAREME), 0))) + "</p>";
            explicationNote = "Note finale = note automatique + note manuelle. "
                    + "Le coefficient de progression s’applique à la partie automatique.";
        }
        sb.append("""
              <section class="card resultat" aria-labelledby="titre-resultat">
                <header class="resultat-entete">
                  <div>
                    <h2 class="title" id="titre-resultat" tabindex="-1">Résultat</h2>
                    <p class="resultat-etudiant"><span class="resultat-libelle">Étudiant</span><strong>%s</strong></p>
                  </div>
                  <div class="resultat-marque">
                    %s
                    <div class="resultat-metadonnees">
                      <p class="resultat-version"><span class="resultat-libelle">Version d’AnalyseCalc</span>%s</p>
                      <p class="resultat-date"><span class="resultat-libelle">Date du feedback</span>%s</p>
                    </div>
                  </div>
                </header>
                <div class="resultat-scores">
                  <div class="resultat-note">
                    <span class="resultat-libelle">Note</span>
                    <div class="resultat-note-ligne">
                      <p class="resultat-chiffres"><span class="note-big">%s</span> <span class="resultat-bareme">/ %s</span></p>
                      %s
                      %s
                      %s
                      %s
                    </div>
                    %s
                    %s
                  </div>
                  <div class="resultat-points">
                    <span class="resultat-libelle">Points</span>
                    <p class="resultat-chiffres">%s / %s</p>
                    %s
                  </div>
                </div>
                <p class="muted resultat-explication">%s</p>
                <section class="classeur-informations" aria-labelledby="titre-classeur-remis">
                  <h3 id="titre-classeur-remis">Informations du classeur remis par l’étudiant</h3>
                  <dl class="classeur-metadonnees">
            """.formatted(escapeHtml(nomEtudiant), LOGO_RESULTAT, escapeHtml(commandes.version), escapeHtml(dateFeedback),
                escapeHtml(formatNote.format(note)), escapeHtml(formatNote.format(baremeFinal)),
                construireStatistiquesEvaluation(statistiquesEvaluation),
                construireStatistiquesGains(statistiquesEvaluation, vitesseEtudiant, note == 0),
                construireRelationsErreurs(statistiquesEvaluation, empreinteErreurs, avecPointsPlus),
                construireAideProgression(progressionEvaluation),
                coefficientHtml, alerteHtml,
                escapeHtml(formatPoints.format(pointGagner)), escapeHtml(formatPoints.format(nbrPointTotal)),
                pointsParFeuille, explicationNote));
        ajouterInformation(sb, "Fichier remis :", informationsClasseur.nomFichier());
        ajouterInformation(sb, "Généré par :", informationsClasseur.generateur());
        ajouterInformation(sb, "Date de création :", informationsClasseur.dateCreation());
        sb.append("      </dl>\n    </section>\n  </section>\n");
        ajouterBilanDesGroupes(sb, groupes, bareme, nbrPointTotal, formatNote);
        ajouterBilanDesReperes(sb, reperes);

        sb.append("""
              <div class="card">
                <div class="title">Détails de tous les éléments analysés</div>
            """);

        boolean tableOuverte = false;
        boolean sectionTitre1Ouverte = false;
        boolean afficherGroupes = groupes.getLength() > 0;
        for (ResultatRow r : rows) {
            if (r.texte != null) {
                if (tableOuverte) {
                    sb.append("</tbody></table></div>\n");
                    tableOuverte = false;
                }
                boolean titre1 = r.niveauTitre != null && "titre1".equals(r.niveauTitre.attribut());
                if (titre1 && sectionTitre1Ouverte) {
                    sb.append("</details>\n");
                    sectionTitre1Ouverte = false;
                }
                if (r.sautAvant) sb.append("<br/>\n");
                if (r.niveauTitre == null) {
                    if (!r.imageCommentaire.isEmpty()) {
                        sb.append("<img class=\"commentaire-image");
                        if (r.texte.isBlank()) sb.append(" commentaire-image-seule");
                        sb.append("\" alt=\"Illustration du commentaire\" src=\"data:image/png;base64,")
                            .append(r.imageCommentaire).append("\">\n");
                    }
                    if (!r.texte.isBlank()) {
                        sb.append("<p class=\"commentaire\">").append(escapeHtml(r.texte)).append("</p>\n");
                    }
                } else {
                    if (titre1) {
                        sb.append("<details class=\"section-repliable section-titre1\">\n<summary>");
                        sectionTitre1Ouverte = true;
                    }
                    String balise = r.niveauTitre.balise();
                    sb.append('<').append(balise).append(" class=\"").append(r.niveauTitre.classe()).append('"')
                        .append(" id=\"").append(r.ancreTitre).append("\" tabindex=\"-1\">")
                        .append(escapeHtml(r.texte)).append("</").append(balise).append('>');
                    if (titre1) sb.append("</summary>");
                    sb.append('\n');
                }
                continue;
            }

            if (!tableOuverte) {
                sb.append("""
                <div class="table-resultats"><table>
                  <thead>
                    <tr>
					  <th>feuille</th>
					  <th>Référence</th>
					  <th>correct</th>
					  <th>description</th>
					  <th>valeurEtudiant</th>
					  <th>valeurSujet</th>
            """);
                if (afficherGroupes) sb.append("<th>GroupePoints</th>\n");
                sb.append("""
					  <th scope="col">Note</th>
					</tr>
                  </thead>
                  <tbody>
            """);
                tableOuverte = true;
            }
            boolean isOk = "true".equalsIgnoreCase(r.correct);

            sb.append("<tr>\n");
            sb.append("  <td>").append(escapeHtml(r.nomFeuille)).append("</td>\n");
            sb.append("  <td>").append(escapeHtml(r.reference)).append("</td>\n");
            sb.append("  <td>").append(isOk ? "<span class=\"ok\">true</span>" : "<span class=\"ko\">false</span>").append("</td>\n");
            sb.append("  <td class=\"wrap\">").append(escapeHtml(r.description)).append("</td>\n");
            sb.append("  <td class=\"wrap\"><code>").append(escapeHtml(r.valeurEtudiant)).append("</code></td>\n");
            sb.append("  <td class=\"wrap\"><code>").append(escapeHtml(r.valeurSujet)).append("</code></td>\n");
            if (afficherGroupes) sb.append("  <td class=\"wrap\">").append(r.groupesPointsHtml).append("</td>\n");
            sb.append("  <td class=\"note-critere\">").append(escapeHtml(r.noteCritere)).append("</td>\n");
            sb.append("</tr>\n");
        }

        if (tableOuverte) {
            sb.append("</tbody></table></div>\n");
        }
        if (sectionTitre1Ouverte) sb.append("</details>\n");
        if (avecPointsPlus) {
            if (Boolean.parseBoolean(analyse.getAttribute(PointsPlus.SAUT_ANALYSE))) sb.append("<br/>\n");
            ajouterBilanPointsPlus(sb, analyse);
        }
        sb.append("""
              </div>
              <footer class="pied-feedback">
                <p>Feedback généré par <strong>AnalyseCalc</strong></p>
                <p><a href="https://github.com/1-pablo-rodriguez/analyseCalc" target="_blank" rel="noopener noreferrer">Découvrir AnalyseCalc sur GitHub</a></p>
                <p>Présentation du projet, code source et informations sur son fonctionnement.</p>
              </footer>
            </body>
            </html>
            """);

        return sb.toString();
    }

    private static void ajouterBilanPointsPlus(StringBuilder html, Element analyse) {
        NumberFormat format = new DecimalFormat("0.###", DecimalFormatSymbols.getInstance(Locale.FRANCE));
        html.append("""
                <details class="section-repliable section-titre1">
                  <summary><h2 class="section-title" id="titre-pointsplus" tabindex="-1">Notation manuelle · POINTSPLUS</h2></summary>
                """);
        String image = chargerImagePng(analyse.getAttribute(PointsPlus.IMAGE_ANALYSE));
        if (!image.isEmpty()) {
            html.append("<img class=\"commentaire-image\" alt=\"Illustration de la notation manuelle\" src=\"data:image/png;base64,")
                    .append(image).append("\">\n");
        }
        html.append("""
                  <div class="table-resultats"><table>
                    <thead><tr><th>Élément</th><th>Note</th><th>Barème</th></tr></thead>
                    <tbody>
                """);
        NodeList elements = analyse.getElementsByTagName(PointsPlus.ELEMENT);
        for (int i = 0; i < elements.getLength(); i++) {
            Element element = (Element) elements.item(i);
            html.append("<tr><td>").append(escapeHtml(element.getAttribute("nom")))
                    .append("</td><td>").append(format.format(parseDoubleSafe(element.getAttribute("note"), 0)))
                    .append("</td><td>").append(format.format(parseDoubleSafe(element.getAttribute("bareme"), 0)))
                    .append("</td></tr>\n");
        }
        html.append("</tbody><tfoot><tr><th>Total</th><td><strong>")
                .append(format.format(parseDoubleSafe(analyse.getAttribute(PointsPlus.NOTE), 0)))
                .append("</strong></td><td><strong>")
                .append(format.format(parseDoubleSafe(analyse.getAttribute(PointsPlus.BAREME), 0)))
                .append("</strong></td></tr></tfoot></table></div></details>\n");
    }

    private static void ajouterNavigation(StringBuilder sb, String titreEvaluation, List<ResultatRow> rows, NodeList groupes,
            boolean avecPointsPlus) {
        List<ResultatRow> titres = rows.stream().filter(ligne -> ligne.niveauTitre != null).toList();
        sb.append("  <header class=\"navigation-feedback\" id=\"navigation-feedback\">\n");
        if (!titreEvaluation.isEmpty()) {
            sb.append("    <h1 class=\"titre-evaluation\">").append(escapeHtml(titreEvaluation)).append("</h1>\n");
        }
        sb.append("""
                <nav class="commandes-feedback" aria-label="Navigation du feedback">
                  <a class="retour-resultat" href="#titre-resultat">Sommaire</a>
            """);
        if (!titres.isEmpty() || groupes.getLength() > 0 || avecPointsPlus) {
            sb.append("""
                      <details id="sommaire-feedback" class="menu-titres">
                        <summary>Titres</summary>
                        <ul role="list">
                """);
            if (groupes.getLength() > 0) {
                sb.append("          <li class=\"titre1\"><a href=\"#titre-groupes-points\">Groupes de points</a></li>\n");
                for (int i = 0; i < groupes.getLength(); i++) {
                    Element groupe = (Element) groupes.item(i);
                    Element feuille = (Element) groupe.getParentNode();
                    String nom = groupe.getAttribute("nom");
                    sb.append("          <li class=\"titre2\"><a href=\"#").append(ancreGroupePoints(i)).append("\">");
                    if (!nom.isBlank()) sb.append(escapeHtml(nom)).append(" · ");
                    sb.append(escapeHtml(feuille.getAttribute("nomFeuille"))).append(" · ")
                        .append(escapeHtml(groupe.getAttribute("plage")));
                    if (nom.isBlank()) sb.append(" · ").append(escapeHtml(groupe.getAttribute("attribut")));
                    sb.append("</a></li>\n");
                }
            }
            for (ResultatRow titre : titres) {
                sb.append("          <li class=\"").append(titre.niveauTitre.attribut()).append("\"><a href=\"#")
                    .append(titre.ancreTitre).append("\">").append(escapeHtml(titre.texte)).append("</a></li>\n");
            }
            if (avecPointsPlus) {
                sb.append("          <li class=\"titre1\"><a href=\"#titre-pointsplus\">Notation manuelle · POINTSPLUS</a></li>\n");
            }
            sb.append("        </ul>\n      </details>\n");
        }
        sb.append("""
                  <div class="commandes-sections" id="commandes-sections" role="group" aria-label="Affichage des sections" hidden>
                    <button type="button" id="replier-sections">Tout replier</button>
                    <button type="button" id="developper-sections">Tout développer</button>
                  </div>
                  <div class="taille-texte" role="group" aria-label="Taille du texte" hidden>
                    <button type="button" id="texte-plus-petit" aria-label="Diminuer la taille du texte" title="Diminuer la taille du texte">A−</button>
                    <button type="button" id="texte-plus-grand" aria-label="Augmenter la taille du texte" title="Augmenter la taille du texte">A+</button>
                  </div>
                </nav>
              </header>
            <script>
              const sommaire = document.getElementById('sommaire-feedback');
              if (sommaire) {
                sommaire.addEventListener('toggle', ajusterDecalage);
                sommaire.addEventListener('click', event => {
                  const lien = event.target.closest('a[href^="#"]');
                  if (!lien) return;
                  ouvrirSection(lien.hash);
                  sommaire.open = false;
                });
                sommaire.addEventListener('keydown', event => {
                  if (event.key === 'Escape' && sommaire.open) {
                    sommaire.open = false;
                    sommaire.querySelector('summary').focus();
                  }
                });
                document.addEventListener('click', event => {
                  if (sommaire.open && !sommaire.contains(event.target)) sommaire.open = false;
                });
              }
              window.addEventListener('hashchange', () => ouvrirSection(location.hash));
              document.addEventListener('DOMContentLoaded', () => {
                const sections = document.querySelectorAll('details.section-repliable');
                if (sections.length) {
                  document.getElementById('replier-sections').addEventListener('click', () => {
                    sections.forEach(section => { section.open = false; });
                  });
                  document.getElementById('developper-sections').addEventListener('click', () => {
                    sections.forEach(section => { section.open = true; });
                  });
                  document.getElementById('commandes-sections').hidden = false;
                  ajusterDecalage();
                }
                ouvrirSection(location.hash)?.scrollIntoView();
              });

              function ouvrirSection(fragment) {
                const cible = document.getElementById(fragment.slice(1));
                const section = cible?.closest('details.section-repliable');
                if (!section) return;
                section.open = true;
                return cible;
              }

              const racine = document.documentElement;
              const barre = document.getElementById('navigation-feedback');
              const plusPetit = document.getElementById('texte-plus-petit');
              const plusGrand = document.getElementById('texte-plus-grand');
              let tailleTexte = 100;
              function ajusterDecalage() {
                const limites = barre.getBoundingClientRect();
                racine.style.setProperty('--hauteur-navigation', Math.ceil(limites.height + 8) + 'px');
                if (!sommaire?.open) return;
                const liste = sommaire.querySelector('ul');
                liste.style.setProperty('--largeur-navigation', Math.floor(limites.width - 2) + 'px');
                const bordDroit = sommaire.getBoundingClientRect().right;
                const bordGauche = bordDroit - liste.getBoundingClientRect().width;
                const decalage = Math.max(0, limites.left + 1 - bordGauche);
                liste.style.setProperty('--decalage-menu-titres', decalage + 'px');
              }
              function changerTaille(pas) {
                tailleTexte = Math.max(80, Math.min(160, tailleTexte + pas));
                racine.style.fontSize = tailleTexte + '%';
                plusPetit.disabled = tailleTexte === 80;
                plusGrand.disabled = tailleTexte === 160;
                ajusterDecalage();
              }
              plusPetit.addEventListener('click', () => changerTaille(-10));
              plusGrand.addEventListener('click', () => changerTaille(10));
              plusPetit.parentElement.hidden = false;
              new ResizeObserver(ajusterDecalage).observe(barre);
              ajusterDecalage();
            </script>
            """);
    }

    private static void ajouterBilanDesReperes(StringBuilder sb, List<BilanRepere> reperes) {
        if (reperes.isEmpty()) return;
        Collator ordreAlphabetique = Collator.getInstance(Locale.FRANCE);
        ordreAlphabetique.setStrength(Collator.SECONDARY);
        List<BilanRepere> reperesTries = reperes.stream()
                .sorted(Comparator.comparing(BilanRepere::nom, ordreAlphabetique))
                .toList();
        sb.append("""
              <details class="card reussite-repere section-repliable" aria-labelledby="titre-reperes">
                <summary><h2 class="title" id="titre-reperes" tabindex="-1">Réussite par repère</h2></summary>
                <dl class="reperes-liste">
            """);
        for (BilanRepere repere : reperesTries) {
            sb.append("      <div><dt>").append(escapeHtml(repere.nom())).append("</dt><dd>")
                    .append("<meter class=\"reperes-barre\" min=\"0\" max=\"").append(repere.total())
                    .append("\" value=\"").append(repere.reussites()).append("\" aria-hidden=\"true\"></meter>")
                    .append("<span><strong>").append(escapeHtml(repere.taux())).append("</strong><span class=\"reperes-detail\">")
                    .append(repere.reussites()).append(" / ").append(repere.total())
                    .append("</span></span></dd></div>\n");
        }
        sb.append("    </dl>\n  </details>\n");
    }

    private static String construireStatistiquesEvaluation(StatistiquesEvaluation statistiques) {
        if (statistiques == null) return "";
        StringBuilder panneau = new StringBuilder("""
                <details class="note-information statistiques-evaluation" name="informations-note">
                  <summary aria-label="Statistiques de l’ensemble des classeurs remis"><span aria-hidden="true">i</span></summary>
                  <div class="note-panneau statistiques-panneau" tabindex="0" role="region" aria-labelledby="titre-statistiques-classeurs">
                    <h3 id="titre-statistiques-classeurs">Statistique sur l’ensemble des classeurs remis par les étudiants</h3>
                """);
        panneau.append(statistiques.nombreNotesRameneesAZero() == 0 ? MESSAGE_AUCUNE_NOTE_RAMENEE_A_ZERO
                : construirePlageDureesPenalisees(statistiques.dureesEditionPenalisees()));
        var notes = statistiques.notes();
        if (notes == null) {
            panneau.append("<p>Aucune note calculée.</p>\n");
        } else {
            NumberFormat format = NumberFormat.getNumberInstance(Locale.FRANCE);
            format.setMinimumFractionDigits(2);
            format.setMaximumFractionDigits(2);
            String surBareme = " / " + format.format(notes.bareme());
            String demiBareme = NumberFormat.getNumberInstance(Locale.FRANCE).format(notes.bareme() / 2);
            panneau.append("<dl>\n");
            ajouterInformation(panneau, "Moyenne", format.format(notes.moyenne()) + surBareme);
            ajouterInformation(panneau, "Médiane", format.format(notes.mediane()) + surBareme);
            ajouterInformation(panneau, "Notes sous " + demiBareme, Integer.toString(notes.sousLeDemiBareme()));
            ajouterInformation(panneau, "Notes au-dessus de " + demiBareme, Integer.toString(notes.auDessusDuDemiBareme()));
            ajouterInformation(panneau, "Note maximale", format.format(notes.maximum()) + surBareme);
            ajouterInformation(panneau, "Note minimale", format.format(notes.minimum()) + surBareme);
            panneau.append("</dl>\n");
            ajouterHistogrammeNotes(panneau, notes.distribution());
        }
        return panneau.append("</div>\n</details>").toString();
    }

    private static String construireStatistiquesGains(StatistiquesEvaluation statistiques, double vitesseEtudiant, boolean noteNulle) {
        if (statistiques == null) return "";
        StringBuilder panneau = new StringBuilder("""
                <details class="note-information statistiques-gains" name="informations-note">
                  <summary aria-label="Statistiques des points gagnés par seconde d’édition"><span aria-hidden="true">v</span></summary>
                  <div class="note-panneau statistiques-panneau" tabindex="0" role="region" aria-labelledby="titre-statistiques-gains">
                    <h3 id="titre-statistiques-gains">Statistique sur l’ensemble des classeurs remis par les étudiants sur le nombre de points gagnés par seconde d’édition</h3>
                """);
        var durees = statistiques.dureesEditionPenalisees();
        long nombreNotesRameneesAZero = statistiques.nombreNotesRameneesAZero();
        if (nombreNotesRameneesAZero == 0) {
            panneau.append(MESSAGE_AUCUNE_NOTE_RAMENEE_A_ZERO);
        } else if (durees != null) {
            Duration maximum = durees.maximum();
            boolean borneStricte = maximum.getSeconds() < Long.MAX_VALUE;
            Duration borne = borneStricte ? Duration.ofSeconds(maximum.getSeconds() + 1) : maximum;
            String comparaison = borneStricte ? "inférieure à " : "inférieure ou égale à ";
            panneau.append(construireMessageDureesPenalisees(comparaison + "<u>"
                    + StatistiquesEvaluation.formaterDureeEdition(borne) + "</u>"));
        }
        var points = statistiques.pointsParSeconde();
        NumberFormat format = formatPointsParSeconde();
        panneau.append("<p class=\"vitesse-etudiant\">Votre vitesse de gain — ");
        if (Double.isFinite(vitesseEtudiant)) {
            boolean depasse = points != null && vitesseEtudiant > points.borneHaute();
            panneau.append("<strong");
            if (depasse || noteNulle) panneau.append(" class=\"ko\"");
            else if (points != null) panneau.append(" class=\"ok\"");
            panneau.append('>').append(format.format(vitesseEtudiant)).append(" pt/s</strong>");
            if (depasse) panneau.append(" (au-dessus de la borne haute)");
        } else {
            panneau.append("Non calculable");
        }
        panneau.append("</p>\n");
        String bilanNotesZero = nombreNotesRameneesAZero == 0 ? ""
                : "Classeurs dont la note a été ramenée à zéro — <strong>" + nombreNotesRameneesAZero + "</strong>";
        if (points == null) {
            panneau.append("<p>Aucune durée d’édition exploitable.</p>\n");
            if (!bilanNotesZero.isEmpty()) panneau.append("<p>").append(bilanNotesZero).append("</p>\n");
        } else {
            panneau.append("<dl>\n");
            ajouterInformation(panneau, "Q1", format.format(points.quartile1()) + " pt/s");
            ajouterInformation(panneau, "Q2 (médiane)", format.format(points.mediane()) + " pt/s");
            ajouterInformation(panneau, "Q3", format.format(points.quartile3()) + " pt/s");
            ajouterInformation(panneau, "Moyenne",
                    Double.isFinite(points.moyenne()) ? format.format(points.moyenne()) + " pt/s" : "Non calculable");
            ajouterInformation(panneau, "Écart-type",
                    Double.isFinite(points.ecartType()) ? format.format(points.ecartType()) + " pt/s" : "Non calculable");
            ajouterInformation(panneau, "Borne haute", format.format(points.borneHaute()) + " pt/s");
            panneau.append("</dl>\n");
            ajouterNuageLogarithmiqueDesGains(panneau, points.borneHaute(), statistiques.pointsNuage(), bilanNotesZero);
        }
        return panneau.append("</div>\n</details>").toString();
    }

    private static String construireRelationsErreurs(StatistiquesEvaluation statistiques, String empreinteEtudiant,
            boolean avecPointsPlus) {
        if (statistiques == null) return "";
        StringBuilder panneau = new StringBuilder("""
                <details class="note-information statistiques-erreurs" name="informations-note">
                  <summary aria-label="Classeurs qui présentent les mêmes erreurs au caractère près sur les critères suivis"><span aria-hidden="true">E</span></summary>
                  <div class="note-panneau relations-erreurs" tabindex="0" role="region" aria-labelledby="titre-relations-erreurs">
                    <h3 id="titre-relations-erreurs">Classeurs qui présentent les mêmes erreurs au caractère près sur les critères suivis</h3>
                    <p>Pour appartenir au même groupe, deux classeurs doivent avoir les mêmes critères suivis en échec, aux mêmes emplacements, avec des valeurs erronées identiques caractère par caractère.</p>
                    <p>Sur une même feuille, un attribut avec la même valeur erronée compte pour une seule erreur. Le détail indique tous les emplacements concernés.</p>
                """);
        List<GroupeErreurs> groupes = statistiques.groupesErreurs();
        String bilanDivision = "<p>Nombre de notes" + (avecPointsPlus ? " automatiques" : "") + " divisées par deux dans cette évaluation — <strong>"
                + statistiques.nombreNotesDiviseesParDeux() + "</strong></p>\n";
        if (groupes.isEmpty()) {
            panneau.append("<p>Aucun groupe de remises présentant les mêmes erreurs.</p>\n").append(bilanDivision);
        } else {
            panneau.append("<p><strong>").append(groupes.size()).append(groupes.size() == 1 ? " groupe" : " groupes")
                    .append(".</strong> Chaque point plein représente une remise. Les remises d’un même groupe sont reliées aux mêmes erreurs.</p>\n");
            int numeroGroupeEtudiant = 0;
            for (int i = 0; i < groupes.size(); i++) {
                if (groupes.get(i).empreinte().equals(empreinteEtudiant)) {
                    numeroGroupeEtudiant = i + 1;
                    break;
                }
            }
            String messageRemise = numeroGroupeEtudiant == 0
                    ? "Votre remise ne fait partie d’aucun de ces groupes."
                    : "Votre remise fait partie du groupe " + numeroGroupeEtudiant + ".";
            panneau.append("<p><strong class=\"ko\">").append(messageRemise).append("</strong></p>\n");
            panneau.append(bilanDivision);
            panneau.append("<div class=\"groupes-erreurs\">\n");
            for (int i = 0; i < groupes.size(); i++) {
                int numero = i + 1;
                ajouterGrapheErreurs(panneau, numero, groupes.get(i), numero == numeroGroupeEtudiant);
            }
            panneau.append("</div>\n");
        }
        return panneau.append("</div>\n</details>").toString();
    }

    private static void ajouterGrapheErreurs(StringBuilder panneau, int numero, GroupeErreurs groupe, boolean personnel) {
        int remises = groupe.nombreRemises();
        String bilanErreurs = StatistiquesEvaluation.formaterErreursCommunes(groupe.nombreErreursDistinctes(), groupe.erreurs().size());
        int remisesParLigne = 12;
        int centreX = 160;
        int centreY = 16;
        StringBuilder liens = new StringBuilder();
        StringBuilder points = new StringBuilder();
        for (int i = 0; i < remises; i++) {
            int rang = i % remisesParLigne;
            int tailleLigne = Math.min(remisesParLigne, remises - (i - rang));
            int x = centreX + (2 * rang - tailleLigne + 1) * 12;
            int y = 52 + 24 * (i / remisesParLigne);
            liens.append("M").append(centreX).append(' ').append(centreY)
                    .append('L').append(x).append(' ').append(y).append(' ');
            boolean remisePersonnelle = personnel && i == (tailleLigne - 1) / 2;
            points.append("""
                    <circle class="%s" cx="%d" cy="%d" r="%d"><title>%s</title></circle>
                    """.formatted(remisePersonnelle ? "erreurs-remise erreurs-remise-personnelle" : "erreurs-remise",
                            x, y, remisePersonnelle ? 8 : 6, remisePersonnelle ? "Votre remise" : "Remise du groupe"));
        }
        panneau.append("""
                <figure class="groupe-erreurs%s">
                  <figcaption><strong>Groupe %d</strong><span>%d remises · %s</span>%s</figcaption>
                  <svg viewBox="0 0 320 %d" aria-hidden="true">
                    <path class="erreurs-liens" d="%s"/>
                    <circle class="erreurs-centre" cx="%d" cy="%d" r="8"/>
                    %s
                  </svg>
                """.formatted(personnel ? " groupe-erreurs-personnel" : "", numero, remises, bilanErreurs,
                        personnel ? "<strong class=\"groupe-erreurs-etudiant\">Votre remise</strong>" : "",
                        68 + 24 * ((remises - 1) / remisesParLigne), liens, centreX, centreY, points));
        if (personnel) {
            panneau.append("<div class=\"groupe-erreurs-membres\"><strong>Membres du groupe</strong><ul>\n");
            for (String nom : groupe.etudiants()) {
                panneau.append("<li>").append(escapeHtml(nom)).append("</li>\n");
            }
            panneau.append("</ul></div>\n");
        }
        panneau.append("<ul class=\"groupe-erreurs-details\">\n");
        for (var erreur : groupe.erreurs()) {
            panneau.append("<li><code>").append(escapeHtml(erreur.critereEtValeur())).append("</code>");
            if (!erreur.emplacement().isBlank()) {
                panneau.append(" <span class=\"groupe-erreurs-emplacement\">— ")
                        .append(escapeHtml(erreur.emplacement())).append("</span>");
            }
            panneau.append("</li>\n");
        }
        panneau.append("</ul>\n</figure>\n");
    }

    private static void ajouterHistogrammeNotes(StringBuilder panneau, List<TrancheNotes> distribution) {
        int effectifMaximal = distribution.stream().mapToInt(TrancheNotes::effectif).max().orElse(0);
        if (effectifMaximal == 0) return;

        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRANCE);
        format.setMaximumFractionDigits(2);
        panneau.append("""
            <figure class="histogramme-notes">
              <figcaption>Répartition des notes<span>Nombre de classeurs par tranche</span></figcaption>
            """);
        panneau.append("<ul class=\"histogramme-tranches\" role=\"list\" style=\"--tranches:")
            .append(distribution.size()).append("\">\n");
        for (int i = 0; i < distribution.size(); i++) {
            TrancheNotes tranche = distribution.get(i);
            String debut = format.format(tranche.debut());
            String fin = format.format(tranche.fin());
            boolean derniereTranche = i == distribution.size() - 1;
            boolean noteUnique = tranche.debut() == tranche.fin();
            String intervalle = noteUnique ? debut : debut + "–<wbr>" + (derniereTranche ? "" : "&lt;") + fin;
            String description = noteUnique ? "Note " + debut
                    : "De " + debut + " inclus à " + fin + (derniereTranche ? " inclus" : " exclu");
            String libelleTranche = description + " · " + tranche.effectif()
                    + (tranche.effectif() == 1 ? " classeur" : " classeurs");
            panneau.append("""
                <li aria-label="%s" title="%s">
                  <div class="histogramme-piste" aria-hidden="true" style="--hauteur-barre:%s%%">
                    <span class="histogramme-barre"></span><span class="histogramme-effectif">%d</span>
                  </div>
                  <span class="histogramme-intervalle" aria-hidden="true">%s</span>
                </li>
                """.formatted(libelleTranche, libelleTranche,
                        100.0 * tranche.effectif() / effectifMaximal, tranche.effectif(), intervalle));
        }
        panneau.append("</ul>\n</figure>\n");
    }

    private static void ajouterNuageLogarithmiqueDesGains(StringBuilder panneau, double borneHaute, List<PointGain> gains,
            String bilanNotesZero) {
        if (gains.isEmpty()) return;

        var gainsPositifs = gains.stream().mapToDouble(PointGain::ratio).filter(gain -> gain > 0).summaryStatistics();
        boolean borneDisponible = Double.isFinite(borneHaute) && borneHaute >= 0;
        boolean bornePositive = borneDisponible && borneHaute > 0;
        boolean afficheEchelleLogarithmique = gainsPositifs.getCount() > 0 || bornePositive;
        boolean afficheZeros = gainsPositifs.getCount() < gains.size();
        double minimumGraphique = bornePositive ? Math.min(gainsPositifs.getMin(), borneHaute) : gainsPositifs.getMin();
        double maximumGraphique = bornePositive ? Math.max(gainsPositifs.getMax(), borneHaute) : gainsPositifs.getMax();
        int exposantMinimum = afficheEchelleLogarithmique ? (int) Math.floor(Math.log10(minimumGraphique)) : 0;
        int exposantMaximum = afficheEchelleLogarithmique ? (int) Math.ceil(Math.log10(maximumGraphique)) : 0;
        int premierExposant = exposantMinimum == exposantMaximum ? exposantMinimum - 1 : exposantMinimum;
        int dernierExposant = exposantMinimum == exposantMaximum ? exposantMaximum + 1 : exposantMaximum;
        int amplitude = dernierExposant - premierExposant;
        int hautGraphique = 16;
        int basGraphique = 182;
        int milieuGraphique = (hautGraphique + basGraphique) / 2;
        int basGainsPositifs = afficheZeros ? basGraphique - 19 : basGraphique;
        DoubleUnaryOperator ordonnee = gain -> gain == 0 ? basGraphique
                : basGainsPositifs - (basGainsPositifs - hautGraphique) * ((Math.log10(gain) - premierExposant) / amplitude);

        StringBuilder grille = new StringBuilder();
        StringBuilder graduations = new StringBuilder();
        if (afficheEchelleLogarithmique) {
            int intervalles = Math.min(4, amplitude);
            for (int i = 0; i <= intervalles; i++) {
                int exposant = premierExposant + (int) Math.round((double) i * amplitude / intervalles);
                double y = ordonnee.applyAsDouble(Math.pow(10, exposant));
                grille.append("M57 ").append(y).append("H322 ");
                String valeur = exposant >= -3 && exposant <= 3
                        ? BigDecimal.ONE.scaleByPowerOfTen(exposant).toPlainString().replace('.', ',')
                        : "10<tspan baseline-shift=\"super\" font-size=\"9\">" + exposant + "</tspan>";
                graduations.append("<text x=\"51\" y=\"").append(y).append("\">").append(valeur).append("</text>\n");
            }
        }
        if (afficheZeros) graduations.append("<text x=\"51\" y=\"").append(basGraphique).append("\">0</text>\n");

        String ligneBorne = "";
        String valeurBorne = "";
        if (borneDisponible) {
            double y = ordonnee.applyAsDouble(borneHaute);
            ligneBorne = "<line class=\"gains-borne\" x1=\"57\" x2=\"322\" y1=\"" + y + "\" y2=\"" + y + "\"/>";
            valeurBorne = "<text class=\"gains-borne-valeur\" x=\"318\" y=\"" + (y - 5) + "\" text-anchor=\"end\">"
                    + formatPointsParSeconde().format(borneHaute) + " pt/s</text>";
        }
        panneau.append("""
            <figure class="gains-distribution">
              <h4>Échelle logarithmique</h4>
              <svg class="gains-graphique" viewBox="0 0 340 %d" role="img"
                   aria-label="Points gagnés par seconde d’édition pour %d classeurs sur une échelle logarithmique">
                <path class="gains-grille" d="%s"/>
                <path class="gains-axes" d="M57 %dV%dH322"/>
                %s
                %s
                %s
                <text x="12" y="%d" transform="rotate(-90 12 %d)" text-anchor="middle">pt/s</text>
                <g text-anchor="end" dominant-baseline="middle">%s</g>
                <text x="190" y="%d" text-anchor="middle">Classeurs</text>
              </svg>
              %s
            </figure>
            """.formatted(basGraphique + 29, gains.size(), grille, hautGraphique, basGraphique,
                ligneBorne, tracerPointsDesGains(gains, borneHaute, ordonnee), valeurBorne,
                milieuGraphique, milieuGraphique, graduations, basGraphique + 23,
                bilanNotesZero.isEmpty() ? "" : "<figcaption><span>" + bilanNotesZero + "</span></figcaption>"));
    }

    private static String tracerPointsDesGains(List<PointGain> gains, double borneHaute, DoubleUnaryOperator ordonnee) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRANCE);
        NumberFormat formatPetitGain = new DecimalFormat("0.###E0", DecimalFormatSymbols.getInstance(Locale.FRANCE));
        StringBuilder points = new StringBuilder();
        for (int i = 0; i < gains.size(); i++) {
            PointGain gain = gains.get(i);
            double proportion = gains.size() == 1 ? 0.5 : (double) i / (gains.size() - 1);
            double x = 57 + 265 * proportion;
            double y = ordonnee.applyAsDouble(gain.ratio());
            boolean depasse = gain.ratio() > borneHaute;
            NumberFormat formatGain = gain.ratio() > 0 && gain.ratio() <= 0.0005 ? formatPetitGain : format;
            points.append("<circle class=\"gains-point");
            if (depasse || gain.noteNulle()) points.append(" gains-point-rouge");
            points.append("\" cx=\"").append(x).append("\" cy=\"").append(y)
                .append("\" r=\"2.7\"><title>").append(formatGain.format(gain.ratio())).append(" pt/s</title></circle>\n");
        }
        return points.toString();
    }

    private static String construirePlageDureesPenalisees(PlageDureesEdition durees) {
        if (durees == null) return "";
        String minimum = StatistiquesEvaluation.formaterDureeEdition(durees.minimum());
        String plage = durees.minimum().equals(durees.maximum()) ? "de <u>" + minimum + "</u>"
                : "comprise <u>entre " + minimum + " à " + StatistiquesEvaluation.formaterDureeEdition(durees.maximum()) + "</u>";
        return construireMessageDureesPenalisees(plage);
    }

    private static String construireMessageDureesPenalisees(String plage) {
        return "<p class=\"durees-edition-penalisees ko\">Les étudiants dont la note a été ramenée à zéro ont une durée d’édition "
                + plage + ".</p>\n";
    }

    private static String construireAideProgression(ProgressionEvaluation progression) {
        if (progression == null) return "";
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRANCE);
        format.setMaximumFractionDigits(2);
        double bareme = progression.bareme();
        String exemple = format.format(calculNotesProgression.calculerNote(0.5, progression.coefficient(), bareme));
        boolean coeffLineaire = progression.coefficient() == 1.0;
        StringBuilder courbe = new StringBuilder();
        for (int pourcentage = 0; pourcentage <= 100; pourcentage++) {
            double taux = pourcentage / 100.0;
            double hauteur = calculNotesProgression.calculerNote(taux, progression.coefficient(), 1.0);
            courbe.append(46 + taux * 270).append(',').append(112 - hauteur * 100).append(' ');
        }
        return """
                <details class="note-information progression-evaluation" name="informations-note">
                  <summary aria-label="Coefficient de progression"><span aria-hidden="true">c</span></summary>
                  <div class="note-panneau progression-panneau" tabindex="0" role="region" aria-label="Coefficient de progression">
                    <h3>Coefficient de progression</h3>
                    <p>Le coefficient de progression est déterminé en fonction du temps nécessaire à la réalisation des travaux, de leur degré de complexité ainsi que du niveau de connaissances et de compétences techniques ou culturelles mobilisées.</p>
                    <p>Pour ce travail, le coefficient appliqué est <strong>%s</strong>.</p>
                    <figure>
                      <svg class="progression-graphique" viewBox="0 0 340 152" role="img"
                           aria-label="Note avant pénalité en fonction du pourcentage de points gagnés">
                        <path class="progression-grille" d="M46 12H316 M46 62H316 M181 12V112 M316 12V112"/>
                        <path class="progression-axes" d="M46 12V112H316"/>
                        %s
                        <polyline class="progression-courbe" points="%s"/>
                        <text x="12" y="62" transform="rotate(-90 12 62)" text-anchor="middle">Note</text>
                        <g text-anchor="end" dominant-baseline="middle">
                          <text x="40" y="12">%s</text><text x="40" y="62">%s</text><text x="40" y="112">0</text>
                        </g>
                        <g text-anchor="middle">
                          <text x="46" y="128">0 %%</text><text x="181" y="128">50 %%</text><text x="316" y="128">100 %%</text>
                          <text x="181" y="147">Points gagnés</text>
                        </g>
                      </svg>
                      <figcaption class="progression-legende"><span>Coefficient appliqué</span>%s</figcaption>
                    </figure>
                    <p>À 50 %% des points, la note vaut <strong>%s / %s</strong>.</p>
                    <p><strong>De 1 à 3 :</strong> ce coefficient est utilisé pour les travaux dirigés (en salle ou à la maison) et les évaluations portant sur des exercices déjà pratiqués. Plus le coefficient est élevé, plus il est important de réaliser l'ensemble du travail demandé pour obtenir une bonne note.</p>
                    <p><strong>De 0 à 1 :</strong> ce coefficient est utilisé lorsque les exercices sont plus difficiles ou que le temps de réalisation est limité. Un coefficient inférieur à 1 valorise davantage le travail réalisé, même si celui-ci est incomplet.</p>
                  </div>
                </details>
                """.formatted(escapeHtml(progression.coefficientAffiche()),
                coeffLineaire ? "" : "<path class=\"progression-reference\" d=\"M46 112L316 12\"/>", courbe,
                format.format(bareme), format.format(bareme / 2),
                coeffLineaire ? "" : "<span class=\"legende-reference\">Coefficient 1</span>", exemple, format.format(bareme));
    }

    private static void ajouterInformation(StringBuilder sb, String libelle, String valeur) {
        sb.append("      <div><dt>").append(libelle).append("</dt><dd>")
                .append(escapeHtml(valeur.isBlank() ? "Non renseigné" : valeur))
                .append("</dd></div>\n");
    }

    private static String chargerLogoResultat() {
    	try (InputStream logo = feedback2.class.getResourceAsStream("/resources/accueilanalyseCalcl.svg")) {
            if (logo == null) return "";
            String image = Base64.getEncoder().encodeToString(logo.readAllBytes());
            return "<img class=\"resultat-logo\" src=\"data:image/svg+xml;base64," + image
                    + "\" alt=\"AnalyseCalc\" width=\"514\" height=\"126\">";
        } catch (IOException e) {
            System.err.println("Lecture du logo AnalyseCalc impossible : " + e.getMessage());
            return "";
        }
    }

    private static String chargerImageCommentaire(Element commentaire) {
        if (!Boolean.parseBoolean(commentaire.getAttribute("affichageimage"))) return "";
        return chargerImagePng(commentaire.getAttribute("image"));
    }

    private static String chargerImagePng(String chemin) {
        if (chemin.isBlank()) return "";

        try {
            Path fichier = Path.of(chemin);
            if (!fichier.isAbsolute()) {
                String dossierAnalyse = commandes.PathFilenameAnalysis;
                Path dossier = Path.of(dossierAnalyse == null || dossierAnalyse.isBlank() ? commandes.pathApp : dossierAnalyse);
                fichier = dossier.resolve(fichier);
            }
            try (BufferedInputStream flux = new BufferedInputStream(Files.newInputStream(fichier))) {
                flux.mark(SIGNATURE_PNG.length);
                if (!Arrays.equals(flux.readNBytes(SIGNATURE_PNG.length), SIGNATURE_PNG)) {
                    return "";
                }
                flux.reset();
                return Base64.getEncoder().encodeToString(flux.readAllBytes());
            }
        } catch (IOException | InvalidPathException | SecurityException ignoree) {
            return "";
        }
    }

    private static String formaterDateCreation(String valeur) {
        if (valeur.isBlank()) return valeur;
        try {
            return DateTimeFormatter.ISO_DATE_TIME.parse(valeur, DATE_CREATION::format);
        } catch (DateTimeParseException e) {
            return valeur;
        }
    }

    private static double parseDoubleSafe(String s, double fallback) {
        if (s == null) return fallback;
        s = s.trim();
        if (s.isEmpty()) return fallback;
        s = s.replace(',', '.');
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private static void trySetSecureParsing(DocumentBuilderFactory dbf) {
        try { dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true); } catch (Exception ignored) {}
        try { dbf.setFeature("http://xml.org/sax/features/external-general-entities", false); } catch (Exception ignored) {}
        try { dbf.setFeature("http://xml.org/sax/features/external-parameter-entities", false); } catch (Exception ignored) {}
        try { dbf.setXIncludeAware(false); } catch (Exception ignored) {}
        try { dbf.setExpandEntityReferences(false); } catch (Exception ignored) {}
    }

    private static class ResultatRow {
        final String texte;
        final boolean sautAvant;
        final NiveauTitre niveauTitre;
        final String ancreTitre;
        final String imageCommentaire;
        final String nomFeuille;
        final String reference;
        final String correct;
        final String description;
        final String valeurEtudiant;
        final String valeurSujet;
        final String groupesPointsHtml;
        final String noteCritere;

        ResultatRow(String nomFeuille, String reference, String correct, String description, String valeurEtudiant,
                String valeurSujet, String groupesPointsHtml, String noteCritere) {
            this.texte = null;
            this.sautAvant = false;
            this.niveauTitre = null;
            this.ancreTitre = null;
            this.imageCommentaire = "";
            this.nomFeuille = nomFeuille;
            this.reference = reference;
            this.correct = correct;
            this.description = description;
            this.valeurEtudiant = valeurEtudiant;
            this.valeurSujet = valeurSujet;
            this.groupesPointsHtml = groupesPointsHtml;
            this.noteCritere = noteCritere;
        }

        ResultatRow(String texte, NiveauTitre niveauTitre, String ancreTitre, String imageCommentaire, boolean sautAvant) {
            this.texte = texte;
            this.sautAvant = sautAvant;
            this.niveauTitre = niveauTitre;
            this.ancreTitre = ancreTitre;
            this.imageCommentaire = imageCommentaire;
            this.nomFeuille = "";
            this.reference = "";
            this.correct = "";
            this.description = "";
            this.valeurEtudiant = "";
            this.valeurSujet = "";
            this.groupesPointsHtml = "";
            this.noteCritere = "";
        }
    }
    
    public static String ConvertirNumColonneEnString(Integer numCol) {
        if (numCol == null || numCol < 1) return "";

        StringBuilder colonne = new StringBuilder();
        for (int numero = numCol; numero > 0; numero /= 26) {
            numero--;
            colonne.append((char) ('A' + numero % 26));
        }
        return colonne.reverse().toString();
    }
  
}
