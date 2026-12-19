package baseEvaluation;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import calc.*;
import xml.node;



/**
 * Ecriture d'une évaluation.
 * @author pabr6
 *
 */
public class ecritureBaseEvaluation {
	private boolean enregistree;

	boolean isEnregistree() {
		return enregistree;
	}

	private static final Pattern BALISE_XML = Pattern.compile(
			"<!--.*?-->|<!\\[CDATA\\[.*?\\]\\]>|<\\?.*?\\?>|<(/?)([\\p{L}_:][\\p{L}\\p{M}\\p{N}_.:-]*)(?=[\\s/>])(?:[^<>\"']++|\"[^\"]*\"|'[^']*')*+>",
			Pattern.DOTALL);
	private static final Pattern ATTRIBUT_XML = Pattern.compile("\\s+([^\\s=/>]+)\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)')");

	private record EvaluationXml(int debut, int fin, String date, String nom) {
		boolean correspondA(node evaluation) {
			return Objects.equals(date, evaluation.getAttributs().get("date"))
					&& Objects.equals(nom, evaluation.getAttributs().get("name"));
		}
	}

	public static void echangerEvaluations(int ligne, int destination, int nombreAffiche,
			node selection, node voisine) throws IOException {
		if (ligne < 0 || ligne >= nombreAffiche || destination < 0 || destination >= nombreAffiche
				|| Math.abs(ligne - destination) != 1) {
			throw new IOException("Les deux lignes à échanger doivent être voisines dans la base.");
		}
		Path fichier = IndexBaseEvaluation.fichierActif();
		if (IndexBaseEvaluation.estIndex(fichier)) {
			IndexBaseEvaluation.echanger(fichier, ligne, destination, nombreAffiche, selection, voisine);
			return;
		}
		String original = Files.readString(fichier);
		List<EvaluationXml> evaluations = trouverEvaluations(original);
		if (evaluations.size() != nombreAffiche || !evaluations.get(ligne).correspondA(selection)
				|| !evaluations.get(destination).correspondA(voisine)) {
			throw new IOException("La base a changé depuis son affichage. Rechargez-la avant de déplacer une évaluation.");
		}

		EvaluationXml haute = evaluations.get(Math.min(ligne, destination));
		EvaluationXml basse = evaluations.get(Math.max(ligne, destination));
		// Échange les blocs XML complets en conservant les espaces et éventuels commentaires entre les blocs.
		StringBuilder resultat = new StringBuilder(original.length())
				.append(original, 0, haute.debut()).append(original, basse.debut(), basse.fin())
				.append(original, haute.fin(), basse.debut()).append(original, haute.debut(), haute.fin())
				.append(original, basse.fin(), original.length());

		Path temporaire = Files.createTempFile(fichier.getParent(), "evaluations-", ".xml.tmp");
		try {
			Files.writeString(temporaire, resultat);
			if (!original.equals(Files.readString(fichier))) {
				throw new IOException("La base a été modifiée pendant le déplacement. Rechargez-la avant de réessayer.");
			}
			try {
				Files.move(temporaire, fichier, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(temporaire, fichier, StandardCopyOption.REPLACE_EXISTING);
			}
		} finally {
			Files.deleteIfExists(temporaire);
		}
	}

	private static List<EvaluationXml> trouverEvaluations(String xml) throws IOException {
		List<EvaluationXml> evaluations = new ArrayList<>();
		Deque<String> elements = new ArrayDeque<>();
		Matcher balise = BALISE_XML.matcher(xml);
		int debut = -1;
		int finOuverture = -1;
		boolean racineTrouvee = false;
		while (balise.find()) {
			String nom = balise.group(2);
			if (nom == null) continue;

			if ("/".equals(balise.group(1))) {
				if (elements.isEmpty() || !nom.equals(elements.pop())) {
					throw new IOException("La structure du fichier XML des évaluations est invalide.");
				}
				if (elements.size() == 1 && debut >= 0) {
					evaluations.add(lireEvaluation(xml, debut, finOuverture, balise.end()));
					debut = -1;
				}
			} else {
				boolean autoFermante = xml.charAt(balise.end() - 2) == '/';
				if (elements.isEmpty()) {
					if (racineTrouvee || !("evaluationsCalc".equals(nom) || "evaluations".equals(nom))) {
						throw new IOException("Le fichier XML n’est pas une base d’évaluations.");
					}
					racineTrouvee = true;
				}
				if (elements.size() == 1 && "evaluation".equals(nom)) {
					if (autoFermante) evaluations.add(lireEvaluation(xml, balise.start(), balise.end(), balise.end()));
					else {
						debut = balise.start();
						finOuverture = balise.end();
					}
				}
				if (!autoFermante) elements.push(nom);
			}
		}
		if (!racineTrouvee || !elements.isEmpty()) {
			throw new IOException("La structure du fichier XML des évaluations est invalide.");
		}
		return evaluations;
	}

	private static EvaluationXml lireEvaluation(String xml, int debut, int finOuverture, int fin) {
		String date = null;
		String nom = null;
		Matcher attribut = ATTRIBUT_XML.matcher(xml).region(debut, finOuverture);
		while (attribut.find()) {
			String valeur = (attribut.group(2) != null ? attribut.group(2) : attribut.group(3)).replaceAll("[\t\r\n]", "");
			if ("date".equals(attribut.group(1))) date = valeur;
			if ("name".equals(attribut.group(1))) nom = valeur;
		}
		return new EvaluationXml(debut, fin, date, nom);
	}
	
	/**
	 * Ecriture d'une évaluation
	 * @param evaluation
	 */
	public ecritureBaseEvaluation(node evaluation) {
		this(evaluation, false);
	}

	ecritureBaseEvaluation(node evaluation, boolean nouvelle) {
		String directoryName = "";
	
			
		File file = null;
		if(commandes.PathBaseEvaluationDefaut) {
			directoryName = Paths.get("").toAbsolutePath().toString();
		}else {
			directoryName = commandes.PathBaseEvaluations;
		}
		 
		if(commandes.os.contains("Win")) {
			file = new File(directoryName + "\\" + commandes.NameBaseEvaluations);
		}else {
			file = new File(directoryName + "/" + commandes.NameBaseEvaluations);
		}
			
		
		String debut="";
		String fin="";
		String XMLBase="";
		
		if(file!=null) {
			//Lecture de la base de données
			try (BufferedReader br = new BufferedReader(
					new InputStreamReader(new FileInputStream(file.getAbsoluteFile()), "UTF-8"))) {
				String line;
				StringBuilder targetString = new StringBuilder();
				while ((line = br.readLine()) != null) {
					targetString.append(line);
				}
				String baseToString = targetString.toString().replace("\t","").replace("\r", "").replace("\n", "").replaceAll(">/{1,}<","><");
				
				String dateEvaluation = Pattern.quote(String.valueOf(evaluation.getAttributs().get("date")));
				Pattern p = Pattern.compile("<evaluation\\b[^>]*\\sdate=\"" + dateEvaluation + "\"[^>]*>.*?</evaluation>");
				Matcher m = p.matcher(baseToString);
				
				if (!nouvelle && m.find()) {
					//Supprime le node évluation pour le remplacer par le nouveau.
					debut = baseToString.substring(0,m.start());
					fin = baseToString.substring(m.end());
//					String codeXMLEvaluation = Run.ecritureNode(evaluation, 0).toString().replace("\t","").replace("\r", "").replace("\n", "").replaceAll(">/{1,}<","><");
					XMLBase = debut + evaluation.ecritureXML().toString() + fin;
				}else {
					//Ajoute une nouvelle évaluation au début de la base
					p = Pattern.compile("<evaluations(?:Calc)?\\b[^>]*>");
					m = p.matcher(baseToString);
					if(m.find()) {
						debut = baseToString.substring(0,m.end());
						fin = baseToString.substring(m.end());
//						String codeXMLEvaluation = Run.ecritureNode(evaluation, 0).toString().replace("\t","").replace("\r", "").replace("\n", "").replaceAll(">/{1,}<","><");
						XMLBase = debut + evaluation.ecritureXML().toString() + fin;
					}else {
						JFrame frame = new JFrame();
						JLabel texte = new JLabel("<html><h1>Problème avec la base de données des évaluations</h1><p>Il semble que ce n'est pas la base de données des évaluations.</p>"
								+ "<p>"+ file.getAbsolutePath() +"</p></html>");
						JOptionPane.showMessageDialog(frame, texte);
						return;
			        } 
				}
				
				 try {
					 
					// écriture du node
					Path outputFilePath = file.toPath();
					
					if (Files.isWritable(outputFilePath)) {
						BufferedWriter  fichier = Files.newBufferedWriter(outputFilePath, StandardCharsets.UTF_8);
						fichier.write(XMLBase);
						fichier.close();
						enregistree = true;
						
						JFrame frame = new JFrame();
						JLabel texte = new JLabel("<html><h1>Enregistrement réussi</h1><p>L'évaluation <b>"+evaluation.getAttributs().get("name")+ "</b> a été enregistrée dans la base de données.</p>"
								+ "<p>"+ file.getAbsolutePath() +"</p></html>");
						JOptionPane.showMessageDialog(frame, texte);
			        } else {
			        	JFrame frame = new JFrame();
						JLabel texte = new JLabel("<html><h1>L'enregistrement n'a pas réussi</h1><p>L'évaluation <b>"+evaluation.getAttributs().get("name")+ "</b> n'a pas été enregistrée dans la base de données.</p>"
									+ "<p>"+ file.getAbsolutePath() +"</p><p>Vous devez avoir des droits pour écrire dans ce dossier.</p></html>");
						JOptionPane.showMessageDialog(frame, texte);
			        }
				
				 } catch (IOException e) {
					JFrame frame = new JFrame();
					JLabel texte = new JLabel("<html><h1>L'enregistrement n'a pas réussi</h1><p>L'évaluation <b>"+evaluation.getAttributs().get("name")+ "</b> n'a pas été enregistrée dans la base de données.</p>"
								+ "<p>"+ file.getAbsolutePath() +"</p><p>"+e.getMessage()+"</p></html>");
					JOptionPane.showMessageDialog(frame, texte);
					e.printStackTrace();
				}
				
			}catch (Exception e) {
				
			}
		}
		
	}
	
}
