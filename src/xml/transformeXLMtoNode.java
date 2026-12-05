package xml;

import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class transformeXLMtoNode {
	
	public static node nodeRoot = new node("root");
	private static String codeXML = "";
	
	private static final Pattern UNWANTED_CHARS = Pattern.compile("[\\t\\r\\n]");
    private static final Pattern XML_DECLARATION = Pattern.compile("<\\?xml\\s.*?\\?>");
    private static final Pattern XML_COMMENTS = Pattern.compile("<!--.*?-->");

    public node parseXML(String xmlContent) {
        try {
            // 1. Créer un Document à partir de la chaîne XML
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new java.io.ByteArrayInputStream(xmlContent.getBytes()));

            // 2. Extraire la racine
            Element rootElement = document.getDocumentElement();

            // 3. Convertir le Document DOM en nœud personnalisé MyNode
            node rootNode = convertToCustomNode(rootElement);
            
            return rootNode;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    private node convertToCustomNode(Element element) {
        // Crée un MyNode personnalisé à partir d'un Element DOM
        node node = new node(element.getTagName());

        // Récupère les attributs
        NamedNodeMap attributes = element.getAttributes();
        for (int i = 0; i < attributes.getLength(); i++) {
            Node attr = attributes.item(i);
            node.getAttributs().put(attr.getNodeName(), attr.getNodeValue());
        }

        // Récupère les nœuds enfants
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child.getNodeType() == Node.ELEMENT_NODE) {
                node.addEnfant(convertToCustomNode((Element) child));
            } else if (child.getNodeType() == Node.TEXT_NODE) {
                String text = child.getTextContent().trim();
                if (!text.isEmpty()) {
                    node.getContenu().set(0, text);
                }
            }
        }
        return node;
    }
    
    public transformeXLMtoNode() {
    	
    }
    
    
    /**
     * Permet de transformer un code XML en node.
     * @param code : Le code XML dans une String.
     * @param testCode : Boolean si vrai alors ignore le code XML fourni.
     * @param nodePrecedent : le node précédent (si tu veux réutiliser un arbre existant, sinon ignoré).
     */
    public transformeXLMtoNode(String code, boolean testCode, node nodePrecedent) {

        // 1) Charge le XML
        if (testCode) {
            codeXML = codeXMLPourTest();
        } else {
            codeXML = code;
        }

        codeXML = nettoyagePreliminaire(codeXML);

        // 2) Root
        nodeRoot = new node("root");
        node lastNode = nodeRoot;

        // 3) Tokenisation (tu peux garder ton pattern, je le rends un peu plus “safe”)
        // On veut extraire: balises <...>, </...> et texte entre balises.
        // NB: ce tokenizer reste “regex-based”, donc pas un parseur XML complet,
        // mais il gère bien les balises self-closing et les attributs.
        Pattern tokenPattern = Pattern.compile("(<[^>]+?>|[^<]+)");
        Matcher tokenMatcher = tokenPattern.matcher(codeXML);

        ArrayList<String> tokens = new ArrayList<>();
        while (tokenMatcher.find()) {
            String t = codeXML.substring(tokenMatcher.start(), tokenMatcher.end());
            if (t != null && !t.isEmpty()) tokens.add(t);
        }

        // 4) Patterns de parsing (ORDRE IMPORTANT)
        // 4.1 fermeture: </tag>
        Pattern closeTag = Pattern.compile("^</(?<nom>[^\\s<>/]+)\\s*>$");

        // 4.2 self-closing AVEC attributs: <tag ... />
        Pattern selfClosingWithAttr = Pattern.compile("^<(?<nom>[^\\s<>/]+)(?<espace>\\s+)(?<attribut>.*?)/\\s*>$");

        // 4.3 self-closing SANS attributs: <tag/>
        Pattern selfClosingNoAttr = Pattern.compile("^<(?<nom>[^\\s<>/]+)\\s*/\\s*>$");

        // 4.4 ouverture AVEC attributs: <tag ...>
        Pattern openWithAttr = Pattern.compile("^<(?<nom>[^\\s<>/]+)(?<espace>\\s+)(?<attribut>.*?)\\s*>$");

        // 4.5 ouverture SANS attributs: <tag>
        Pattern openNoAttr = Pattern.compile("^<(?<nom>[^\\s<>/]+)\\s*>$");

        // 5) Boucle de parsing
        for (int i = 0; i < tokens.size(); i++) {

            String tk = tokens.get(i);

            // Ignore commentaires XML / déclaration / doctype si jamais
            // (optionnel mais pratique)
            if (tk.startsWith("<?") || tk.startsWith("<!")) {
                continue;
            }

            // ---------- (A) Fermeture </tag> ----------
            Matcher mClose = closeTag.matcher(tk);
            if (mClose.find()) {
                String name = mClose.group("nom");

                // Ferme le node courant si c'est le bon
                // sinon remonte jusqu'à trouver le bon ancêtre
                node n = lastNode;
                while (n != null && n.getParent() != null) {
                    if (name.equals(n.getNameNode())) {
                        n.setNodeClose(true);
                        lastNode = n.getParent();
                        break;
                    }
                    n = n.getParent();
                }
                continue;
            }

            // ---------- (B) Self-closing AVEC attributs <tag .../> ----------
            Matcher mSelfAttr = selfClosingWithAttr.matcher(tk);
            if (mSelfAttr.find()) {
                String name = mSelfAttr.group("nom");
                String attrs = mSelfAttr.group("attribut");

                lastNode.addNewEnfant(name);
                node enfant = lastNode.retourneLastEnfant();
                affecteAttribut(enfant, attrs);
                enfant.setNodeClose(true);

                // IMPORTANT: on ne descend PAS dans lastNode (car auto-fermé)
                continue;
            }

            // ---------- (C) Self-closing SANS attributs <tag/> ----------
            Matcher mSelfNo = selfClosingNoAttr.matcher(tk);
            if (mSelfNo.find()) {
                String name = mSelfNo.group("nom");

                lastNode.addNewEnfant(name);
                node enfant = lastNode.retourneLastEnfant();
                enfant.setNodeClose(true);

                continue;
            }

            // ---------- (D) Ouverture AVEC attributs <tag ...> ----------
            Matcher mOpenAttr = openWithAttr.matcher(tk);
            if (mOpenAttr.find()) {
                String name = mOpenAttr.group("nom");
                String attrs = mOpenAttr.group("attribut");

                lastNode.addNewEnfant(name);
                node enfant = lastNode.retourneLastEnfant();
                affecteAttribut(enfant, attrs);

                // Descend dans l'enfant
                lastNode = enfant;
                continue;
            }

            // ---------- (E) Ouverture SANS attributs <tag> ----------
            Matcher mOpenNo = openNoAttr.matcher(tk);
            if (mOpenNo.find()) {
                String name = mOpenNo.group("nom");

                lastNode.addNewEnfant(name);
                lastNode = lastNode.retourneLastEnfant();
                continue;
            }

            // ---------- (F) Texte ----------
            // Ici tk est du texte entre balises.
            // Tu peux choisir d'ignorer les blancs purs si tu veux.
            String text = tk;
            if (text != null) {
                // Option: si tu veux ignorer les textes qui ne sont que des espaces/retours
                // if (text.trim().isEmpty()) continue;

                lastNode.addContenu(text);
            }
        }
    }
	
	/**
	 * Nettoyage préliminaire du code XML
	 * @param codeXML
	 * @return
	 */
	private String nettoyagePreliminaire(String codeXML) {
		 if (codeXML == null || codeXML.isEmpty()) return codeXML; // Si null ou vide, rien à faire

	        // 1. Supprime les tabulations, retours chariot et sauts de ligne
	        codeXML = UNWANTED_CHARS.matcher(codeXML).replaceAll("");

	        // 2. Supprime la déclaration XML
	        codeXML = XML_DECLARATION.matcher(codeXML).replaceAll("");

	        // 3. Supprime les commentaires
	        codeXML = XML_COMMENTS.matcher(codeXML).replaceAll("");

	        return codeXML;

	}
	
	/**
	 * Affecte les attributs à un node.
	 * Cette procédure est très importante pour la lecture du XML en node.
	 * @param lastEnfant
	 * @param attributs
	 */
 	private void affecteAttribut(node lastEnfant, String attributs) {
		// (?<nameAttribut>[^= ]+?)="(?<valueAttribut>.*?)"|(?<attribut>\b[^= ]+?\b)
		Pattern p = Pattern.compile("(?<nameAttribut>[^=\\s]+?)=\\\"(?<valueAttribut>.*?)\\\"|(?<attribut>\\b[^\\s]+?\\b)");
		Matcher m = p.matcher(attributs);
		while(m.find()) {
			if(m.group().contains("=")) {
				String nameAttribut = m.group("nameAttribut");
				String valueAttribut = m.group("valueAttribut");
				lastEnfant.addAttribut(nameAttribut, valueAttribut);
			}else {
				String attribut = m.group("attribut");
				lastEnfant.addAttribut(attribut, "");
			}
		}
	}
	
 	/**
 	 * Ce code XML pour tester l'application
 	 * @return
 	 */
 	private String codeXMLPourTest() {
 		return "<!--Commentaire du test-->"
 				+ "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
 				+ "<Node0 attribut1Node0=\"Je teste avec un texte plus long\" attributSansValeur2 attribut1Node0=\"=Je teste\" attributSansValeur>"
 				+ "<text:p bold=\"true\" upper=\"true\">Mon texte paragraphe 0"
 				+ "<text:tab>Le texte avec tabulation</text:tab> Le texte qui suivant la tabulation"
 				+ "</text:p>"
 				+ "<text:p>Mon texte paragraphe 1"
 				+ "<text:span bold=\"true\">le texte en GRAS</text:span>"
 				+ " Après le texte en GRAS</text:p>Deux de plus"
 				+ "<text:p bold=\"true\" upper=\"false\">Mon texte paragraphe 2</text:p>"
 				+ "</Node0>"
 				+ "<NodeTest attributVide/>"
 				+ "<Node0 attributVideDeNode0>Mon contenu"
 				+ "</Node0>";
 	}

 	/**
 	 * Retourne le node après transformationXMLtoNode. Le nom de la racine est root.
 	 * @return
 	 */
	public static node getNodeRoot() {
		return nodeRoot;
	}



	
	
}
