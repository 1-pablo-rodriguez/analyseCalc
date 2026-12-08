package outils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Collator;
import java.text.DecimalFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import calc.commandes;
import calcul.calculNotesProgression;

import outils.StatistiquesReperes.BilanRepere;
import xml.creerNodeEvaluationEtudiant;
import xml.node;

public class feedback2 {

    public enum TypeAvertissement {
        DUREE_EVALUATION_DEPASSEE("Durée de l’évaluation dépassée = coefficient de progression modifié"),
        MODIFICATION_ANTERIEURE("Une date de modification est antérieure au début de l’évaluation."),
        CORRESPONDANCE_HISTORIQUE("Correspondance retrouvée chez"),
        FICHIER_IDENTIQUE("Existence d'un fichier identique parmi les fichiers remis"),
        DUREE_EDITION_COURTE("Détection : durée d'édition trop faible (copier coller ou IA)"),
        GENERATION_IA("Généré par une IA");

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
    private static final String LOGO_RESULTAT = chargerLogoResultat();

    private record InformationsClasseur(String nomFichier, String generateur, String dureeEdition,
            String nombreRevisions, String dateCreation) {}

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
        if (anaInit == null) throw new IllegalArgumentException("anaInit est null");

        anaInit.saveNodeEnXMLinNewFile("nAnalyse.xml", commandes.pathApp);
        
        
        StringBuilder anaText = anaInit.ecritureXML();
        if (anaText == null || anaText.length() == 0) {
            throw new IllegalStateException("ecritureXML() a renvoyé un XML vide.");
        }

        Element analyse = convertXmlToDomAnalyseElement(anaText);
        return generateFeedbackFromDomAnalyse(analyse);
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

    private static FeedbackHtml generateFeedbackFromDomAnalyse(Element analyse) {
        
	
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
        if (!correspondances.isBlank()) {
            avertissements.add(TypeAvertissement.CORRESPONDANCE_HISTORIQUE);
        } else if (Boolean.parseBoolean(analyse.getAttribute(creerNodeEvaluationEtudiant.ATTRIBUT_FICHIER_IDENTIQUE))) {
            avertissements.add(TypeAvertissement.FICHIER_IDENTIQUE);
        } else if (creerNodeEvaluationEtudiant.dureeEditionCourtePenalisee(
                analyse::getAttribute, bareme, pointGagner, nbrPointTotal, progressionInitiale)) {
            avertissements.add(TypeAvertissement.DUREE_EDITION_COURTE);
        } else if (creerNodeEvaluationEtudiant.signaleGenerationIA(analyse::getAttribute)) {
            avertissements.add(TypeAvertissement.GENERATION_IA);
        }
        List<String> messages = avertissements.stream()
                .map(type -> type == TypeAvertissement.CORRESPONDANCE_HISTORIQUE
                        ? type.libelle() + " : " + correspondances : type.libelle())
                .toList();

        InformationsClasseur informationsClasseur = new InformationsClasseur(
                analyse.getAttribute(creerNodeEvaluationEtudiant.ATTRIBUT_NOM_CLASSEUR_REMIS),
                analyse.getAttribute(creerNodeEvaluationEtudiant.ATTRIBUT_GENERATEUR),
                formaterDureeEdition(analyse.getAttribute(creerNodeEvaluationEtudiant.ATTRIBUT_DUREE_EDITION)),
                analyse.getAttribute(creerNodeEvaluationEtudiant.ATTRIBUT_NOMBRE_REVISIONS),
                formaterDateCreation(analyse.getAttribute(creerNodeEvaluationEtudiant.ATTRIBUT_DATE_CREATION)));

        List<Element> elements = new ArrayList<>();
        collectFeedbackElements(analyse, elements);
        List<ResultatRow> rows = new ArrayList<>();
        StatistiquesReperes statistiques = new StatistiquesReperes();

        for (Element res : elements) {
            for (NiveauTitre niveau : NIVEAUX_TITRES) {
                String titre = res.getAttribute(niveau.attribut()).strip();
                if (!titre.isEmpty()) {
                    rows.add(new ResultatRow(titre, niveau));
                }
            }
            if (node.estNomCommentaire(res.getTagName())) {
                String texte = res.getTextContent();
                if (!texte.isBlank()) {
                    rows.add(new ResultatRow(texte, null));
                }
            }
            if (!"resultat".equals(res.getTagName())) continue;

            statistiques.ajouterResultat(res::getAttribute);
            String correct = res.getAttribute("correct");
            String description = res.getAttribute("description");
            String valeurEtudiant = res.getAttribute("valeurEtudiant");
            String valeurSujet = res.getAttribute("valeurSujet");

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

            rows.add(new ResultatRow(nomFeuille, refColonne + refLigne, correct, description, valeurEtudiant, valeurSujet));
        }

        String html = buildHtml(
                titreEvaluation,
                nomEtudiant,
                dateFeedback,
                df.format(note),
                df.format(bareme),
                df.format(pointGagner),
                df.format(nbrPointTotal),
                commandes.noAfficheProgression ? "" : coefficientAffiche.stripTrailingZeros().toPlainString().replace('.', ','),
                messages,
                informationsClasseur,
                statistiques.bilans(),
                rows
        );

        return new FeedbackHtml(html, avertissements);
    }

    // Parcours dans l'ordre XML : le titre précède les résultats de ses enfants.
    private static void collectFeedbackElements(Element element, List<Element> elements) {
        if (node.estNomCommentaire(element.getTagName())) {
            elements.add(element);
            return;
        }
        if ("resultat".equals(element.getTagName())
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

    private static String buildHtml(
            String titreEvaluation,
            String nomEtudiant,
            String dateFeedback,
            String note,
            String bareme,
            String pointGagner,
            String nbrPointTotal,
            String progression,
            List<String> avertissements,
            InformationsClasseur informationsClasseur,
            List<BilanRepere> reperes,
            List<ResultatRow> rows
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
                body { font-family: system-ui, Arial, sans-serif; margin: 24px; color: #222; }
                .card { border: 1px solid #ddd; border-radius: 10px; padding: 16px; margin-bottom: 18px; }
                .title { font-size: 1.2rem; font-weight: 700; margin: 0 0 10px 0; }
                .titre-evaluation { margin: 0 0 16px; font-size: clamp(1.4rem, 3vw, 2rem); overflow-wrap: anywhere; }
                .resultat {
                  padding: clamp(16px, 3vw, 28px); border-color: #b6cce6; border-top: 4px solid #234d80;
                  background-color: #e3edf9; color: #234d80;
                }
                .resultat-entete { display: flex; flex-wrap: wrap; justify-content: space-between; gap: 10px 24px; }
                .resultat-entete > div { min-width: 0; max-width: 100%; }
                .resultat-marque { display: grid; justify-items: end; gap: 8px; text-align: right; }
                .resultat-logo { display: block; width: clamp(145px, 27vw, 285px); max-width: 100%; height: auto; }
                .resultat .title { margin-bottom: 6px; }
                .resultat-etudiant { margin: 0; font-size: 1.15rem; overflow-wrap: anywhere; }
                .resultat-date { margin: 0; font-size: .9rem; }
                .resultat-libelle {
                  display: block; margin-bottom: 4px; color: #4a6070; font-size: .82rem; font-weight: 650;
                }
                .resultat-scores { display: grid; grid-template-columns: minmax(0, 3fr) minmax(0, 2fr); gap: 12px; margin-top: 18px; }
                .resultat-note, .resultat-points { padding: 14px 16px; border: 1px solid #b6cce6; border-radius: 9px; }
                .resultat-note { background: #f3f7fd; }
                .resultat-points { background: #f8fbff; }
                .resultat-chiffres { margin: 0; font-variant-numeric: tabular-nums; }
                .resultat-bareme { color: #4a6070; font-size: 1rem; }
                .resultat-progression { margin: 4px 0 0; color: #4a6070; font-size: .8rem; overflow-wrap: anywhere; }
                .resultat-points .resultat-chiffres { font-size: 1.15rem; font-weight: 650; }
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
                @media (max-width: 600px) {
                  body { margin: 14px; }
                  .resultat-entete { flex-direction: column; }
                  .resultat-marque { justify-items: start; text-align: left; }
                  .resultat-logo { width: min(64vw, 235px); }
                  .resultat-scores, .classeur-metadonnees { grid-template-columns: minmax(0, 1fr); }
                  .reperes-liste > div { grid-template-columns: minmax(0, 1fr); }
                }
                .table-resultats { overflow-x: auto; }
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
                  font-size: 16pt;
                  color: #000000;
                  font-weight: bold;
                  text-decoration: underline;
                }
                .section-subtitle { margin: 20px 0 10px; font-size: 14pt; font-weight: bold; }
                .section-title-level3 { margin: 16px 0 8px; font-size: 12pt; font-weight: normal; }
                .commentaire { white-space: pre-wrap; overflow-wrap: anywhere; }
              </style>
            </head>
            <body>
            """);

        if (!titreEvaluation.isEmpty()) {
            sb.append("  <h1 class=\"titre-evaluation\">").append(escapeHtml(titreEvaluation)).append("</h1>\n");
        }

        StringBuilder alerteHtml = new StringBuilder();
        for (String avertissement : avertissements) {
            alerteHtml.append("<p class=\"resultat-avertissement\"><strong class=\"ko\">")
                    .append(escapeHtml(avertissement)).append("</strong></p>");
        }
        String coefficientHtml = progression.isEmpty() ? ""
                : "<p class=\"resultat-progression\">Coef. progression = " + escapeHtml(progression) + "</p>";
        String explicationNote = avertissements.isEmpty() && !progression.isEmpty()
                ? "Calcul : note = barème × (points gagnés / total des points)<sup>" + progression + "</sup>"
                : "Les points indiqués correspondent aux critères évalués.";
        sb.append("""
              <section class="card resultat" aria-labelledby="titre-resultat">
                <header class="resultat-entete">
                  <div>
                    <h2 class="title" id="titre-resultat">Résultat</h2>
                    <p class="resultat-etudiant"><span class="resultat-libelle">Étudiant</span><strong>%s</strong></p>
                  </div>
                  <div class="resultat-marque">
                    %s
                    <p class="resultat-date"><span class="resultat-libelle">Date du feedback</span>%s</p>
                  </div>
                </header>
                <div class="resultat-scores">
                  <div class="resultat-note">
                    <span class="resultat-libelle">Note</span>
                    <p class="resultat-chiffres"><span class="note-big">%s</span> <span class="resultat-bareme">/ %s</span></p>
                    %s
                    %s
                  </div>
                  <div class="resultat-points">
                    <span class="resultat-libelle">Points</span>
                    <p class="resultat-chiffres">%s / %s</p>
                  </div>
                </div>
                <p class="muted resultat-explication">%s</p>
                <section class="classeur-informations" aria-labelledby="titre-classeur-remis">
                  <h3 id="titre-classeur-remis">Informations du classeur remis par l’étudiant</h3>
                  <dl class="classeur-metadonnees">
            """.formatted(escapeHtml(nomEtudiant), LOGO_RESULTAT, escapeHtml(dateFeedback), escapeHtml(note), escapeHtml(bareme),
                coefficientHtml, alerteHtml, escapeHtml(pointGagner), escapeHtml(nbrPointTotal), explicationNote));
        ajouterInformationClasseur(sb, "Fichier remis :", informationsClasseur.nomFichier());
        ajouterInformationClasseur(sb, "Généré par :", informationsClasseur.generateur());
        ajouterInformationClasseur(sb, "Durée d'édition :", informationsClasseur.dureeEdition());
        ajouterInformationClasseur(sb, "Nombre de révisions :", informationsClasseur.nombreRevisions());
        ajouterInformationClasseur(sb, "Date de création :", informationsClasseur.dateCreation());
        sb.append("      </dl>\n    </section>\n  </section>\n");
        ajouterBilanDesReperes(sb, reperes);

        sb.append("""
              <div class="card">
                <div class="title">Éléments analysés</div>
            """);

        boolean tableOuverte = false;
        for (ResultatRow r : rows) {
            if (r.texte != null) {
                if (tableOuverte) {
                    sb.append("</tbody></table></div>\n");
                    tableOuverte = false;
                }
                if (r.niveauTitre == null) {
                    sb.append("<p class=\"commentaire\">").append(escapeHtml(r.texte)).append("</p>\n");
                } else {
                    String balise = r.niveauTitre.balise();
                    sb.append('<').append(balise).append(" class=\"").append(r.niveauTitre.classe()).append("\">")
                        .append(escapeHtml(r.texte)).append("</").append(balise).append(">\n");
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
            sb.append("</tr>\n");
        }

        if (tableOuverte) {
            sb.append("</tbody></table></div>\n");
        }
        sb.append("""
              </div>
            </body>
            </html>
            """);

        return sb.toString();
    }

    private static void ajouterBilanDesReperes(StringBuilder sb, List<BilanRepere> reperes) {
        if (reperes.isEmpty()) return;
        Collator ordreAlphabetique = Collator.getInstance(Locale.FRANCE);
        ordreAlphabetique.setStrength(Collator.SECONDARY);
        List<BilanRepere> reperesTries = reperes.stream()
                .sorted(Comparator.comparing(BilanRepere::nom, ordreAlphabetique))
                .toList();
        sb.append("""
              <section class="card reussite-repere" aria-labelledby="titre-reperes">
                <h2 class="title" id="titre-reperes">Réussite par repère</h2>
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
        sb.append("    </dl>\n  </section>\n");
    }

    private static void ajouterInformationClasseur(StringBuilder sb, String libelle, String valeur) {
        sb.append("      <div><dt>").append(libelle).append("</dt><dd>")
                .append(escapeHtml(valeur.isBlank() ? "Non renseigné" : valeur))
                .append("</dd></div>\n");
    }

    private static String chargerLogoResultat() {
        try (InputStream logo = feedback2.class.getResourceAsStream("/accueilanalyseCalcl.svg")) {
            if (logo == null) return "";
            String image = Base64.getEncoder().encodeToString(logo.readAllBytes());
            return "<img class=\"resultat-logo\" src=\"data:image/svg+xml;base64," + image
                    + "\" alt=\"AnalyseCalc\" width=\"514\" height=\"126\">";
        } catch (IOException e) {
            System.err.println("Lecture du logo AnalyseCalc impossible : " + e.getMessage());
            return "";
        }
    }

    private static String formaterDureeEdition(String valeur) {
        if (valeur.isBlank()) return valeur;
        try {
            Duration duree = Duration.parse(valeur);
            if (duree.isNegative()) return valeur;

            List<String> unites = new ArrayList<>();
            if (duree.toDaysPart() > 0) unites.add(duree.toDaysPart() + " j");
            if (duree.toHoursPart() > 0) unites.add(duree.toHoursPart() + " h");
            if (duree.toMinutesPart() > 0) unites.add(duree.toMinutesPart() + " min");
            if (duree.toSecondsPart() > 0 || duree.getNano() > 0 || unites.isEmpty()) {
                BigDecimal secondes = BigDecimal.valueOf(duree.toSecondsPart()).add(BigDecimal.valueOf(duree.getNano(), 9));
                unites.add(secondes.stripTrailingZeros().toPlainString().replace('.', ',') + " s");
            }
            return String.join(" ", unites);
        } catch (DateTimeParseException e) {
            return valeur;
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
        final NiveauTitre niveauTitre;
        final String nomFeuille;
        final String reference;
        final String correct;
        final String description;
        final String valeurEtudiant;
        final String valeurSujet;

        ResultatRow(String nomFeuille, String reference, String correct, String description, String valeurEtudiant, String valeurSujet) {
            this.texte = null;
            this.niveauTitre = null;
            this.nomFeuille = nomFeuille;
            this.reference = reference;
            this.correct = correct;
            this.description = description;
            this.valeurEtudiant = valeurEtudiant;
            this.valeurSujet = valeurSujet;
        }

        ResultatRow(String texte, NiveauTitre niveauTitre) {
            this.texte = texte;
            this.niveauTitre = niveauTitre;
            this.nomFeuille = "";
            this.reference = "";
            this.correct = "";
            this.description = "";
            this.valeurEtudiant = "";
            this.valeurSujet = "";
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
