package outils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import calc.commandes;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import xml.creerNodeEvaluationEtudiant;
import xml.node;

public class feedback2 {

    private static final List<NiveauTitre> NIVEAUX_TITRES = List.of(
        new NiveauTitre("titre1", "h2", "section-title"),
        new NiveauTitre("titre2", "h3", "section-subtitle"),
        new NiveauTitre("titre3", "h4", "section-title-level3")
    );

    private record NiveauTitre(String attribut, String balise, String classe) {}

    public static void generateFeedbackHtml(node anaInit, Path outputHtmlPath) throws IOException {
        if (anaInit == null) throw new IllegalArgumentException("anaInit est null");
        if (outputHtmlPath == null) throw new IllegalArgumentException("outputHtmlPath est null");

        anaInit.saveNodeEnXMLinNewFile("nAnalyse.xml", commandes.pathApp);
        
        
        StringBuilder anaText = anaInit.ecritureXML();
        if (anaText == null || anaText.length() == 0) {
            throw new IllegalStateException("ecritureXML() a renvoyé un XML vide.");
        }

        Element analyse = convertXmlToDomAnalyseElement(anaText);
        generateFeedbackFromDomAnalyse(analyse, outputHtmlPath);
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

    private static void generateFeedbackFromDomAnalyse(Element analyse, Path outputHtmlPath) throws IOException {
        
	
    	String nomEtudiant = analyse.getAttribute("nomEtudiant");
        String dateFeedback = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm"));

        double bareme = parseDoubleSafe(analyse.getAttribute("bareme"), 0.0);
        double pointGagner = parseDoubleSafe(analyse.getAttribute("pointGagner"), 0.0);
        double nbrPointTotal = parseDoubleSafe(analyse.getAttribute("nbrPointTotal"), 0.0);

        boolean noteNulle = creerNodeEvaluationEtudiant.noteForceeAZero(analyse::getAttribute);
        double note = creerNodeEvaluationEtudiant.calculNoteFinale(bareme, pointGagner, nbrPointTotal, noteNulle);
        DecimalFormat df = new DecimalFormat("0.00");
        String avertissement = "";
        if (Boolean.parseBoolean(analyse.getAttribute(creerNodeEvaluationEtudiant.ATTRIBUT_FICHIER_IDENTIQUE))) {
            avertissement = "Existence d'un fichier identique parmi les fichiers remis";
        } else if (Boolean.parseBoolean(analyse.getAttribute(creerNodeEvaluationEtudiant.ATTRIBUT_DUREE_EDITION_COURTE))) {
            avertissement = "Détection : durée d'édition trop faible (copier coller ou IA)";
        } else if (noteNulle) {
            avertissement = "Généré par une IA";
        }

        List<Element> elements = new ArrayList<>();
        collectFeedbackElements(analyse, elements);
        List<ResultatRow> rows = new ArrayList<>();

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
                nomEtudiant,
                dateFeedback,
                df.format(note),
                df.format(bareme),
                df.format(pointGagner),
                df.format(nbrPointTotal),
                avertissement,
                rows
        );

        Files.writeString(outputHtmlPath, html, StandardCharsets.UTF_8);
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
            String nomEtudiant,
            String dateFeedback,
            String note,
            String bareme,
            String pointGagner,
            String nbrPointTotal,
            String avertissement,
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
                .meta { display: grid; grid-template-columns: 1fr 1fr; gap: 8px 16px; }
                .meta div { background: #fafafa; border: 1px solid #eee; border-radius: 8px; padding: 10px; }
                table { width: 100%; border-collapse: collapse; }
                th, td { border: 1px solid #ddd; padding: 10px; vertical-align: top; }
                th { background: #f3f3f3; text-align: left; }
                .ok { color: #1a7f37; font-weight: 700; }
                .ko { color: #b42318; font-weight: 700; }
                .muted { color: #666; font-size: 0.95rem; }
                code { font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace; font-size: 0.92rem; }
                .wrap { white-space: normal; word-break: break-word; }
                .note-big {font-size: 1.8rem;font-weight: 800;line-height: 1.1;letter-spacing: 0.2px;}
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

        sb.append("""
              <div class="card">
                <div class="title">Résultat</div>
                <div class="meta">
            """);

        sb.append("      <div><strong>Étudiant</strong><br><span class=\"wrap\">")
        .append(escapeHtml(nomEtudiant))
        .append("</span></div>\n");

      sb.append("      <div><strong>Date du feedback</strong><br>")
        .append(escapeHtml(dateFeedback))
        .append("</div>\n");

      sb.append("      <div><strong>Note</strong><br><span class=\"note-big\">")
          .append(escapeHtml(note))
          .append("</span>");
      if (!avertissement.isEmpty()) {
          sb.append("<br><strong class=\"ko\">").append(escapeHtml(avertissement)).append("</strong>");
      }
      sb.append("</div>\n");

      sb.append("      <div><strong>Barème</strong><br>")
        .append(escapeHtml(bareme))
        .append("</div>\n");

      sb.append("      <div><strong>Points</strong><br>")
        .append(escapeHtml(pointGagner))
        .append(" / ")
        .append(escapeHtml(nbrPointTotal))
        .append("</div>\n");

        sb.append("        </div>\n        <p class=\"muted\" style=\"margin-top:12px;\">");
        sb.append(avertissement.isEmpty() ? "Calcul : note = barème × (points gagnés / points total)"
                : "Les points indiqués correspondent aux critères évalués.");
        sb.append("</p>\n      </div>\n");

        sb.append("""
              <div class="card">
                <div class="title">Éléments analysés</div>
            """);

        boolean tableOuverte = false;
        for (ResultatRow r : rows) {
            if (r.texte != null) {
                if (tableOuverte) {
                    sb.append("</tbody></table>\n");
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
                <table>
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
            sb.append("</tbody></table>\n");
        }
        sb.append("""
              </div>
            </body>
            </html>
            """);

        return sb.toString();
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
