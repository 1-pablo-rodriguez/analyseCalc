package fenetres;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.DOMException;

import list.listeAttributCalcValeurPasModifiable;
import list.listeAttributWriterPasEvaluableAvecCodeEvaluateur;
import list.listeAttributsAnalyseCalc;
import net.miginfocom.swing.MigLayout;
import xml.node;


public class attributs extends JFrame {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private final node nod;
	private final afficheText J;
	private JTextField valeurSelectionnee;
	private final Map<String, LigneAttribut> lignes = new LinkedHashMap<>();
	private final Set<String> attributsSupprimes = new HashSet<>();

	private record LigneAttribut(JTextField valeur, JCheckBox evaluer, JTextField points, boolean nouvelAttribut) {}
	
	/**
	 * Create the frame.
	 */
	public attributs(node nod, afficheText J) {
		this.nod=nod;
		this.J=J;
		
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 806, 669);
		int screenWidth = (int) java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().getWidth();
		int screenHeight = (int) java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().getHeight();
		setLocation(( (screenWidth) - getWidth()) / 2, (screenHeight - getHeight()) / 2);
		

		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(new BorderLayout(0, 0));
		
		ImageIcon img = new ImageIcon(mainApp.class.getResource("/resources/evalcalc.png"));
		setIconImage(img.getImage());
		setTitle(calc.commandes.Titre + " - " + calc.commandes.version + " " + calc.commandes.branch + " - Les attributs de Calc");
		
		JPanel panelGauche = new JPanel();
		contentPane.add(panelGauche, BorderLayout.WEST);
		
		JPanel panelHaut = new JPanel();
		contentPane.add(panelHaut, BorderLayout.NORTH);
		
		JLabel lblNomNode = new JLabel(nod.getNameNode());
		lblNomNode.setFont(new Font("Tahoma", Font.BOLD, 16));
		panelHaut.add(lblNomNode);
		
		JPanel panelBas = new JPanel();
		contentPane.add(panelBas, BorderLayout.SOUTH);
		panelBas.setLayout(new FlowLayout(FlowLayout.RIGHT, 5, 5));

		JButton btnAjouter = new JButton("Ajouter un attribut");
		panelBas.add(btnAjouter);
		
		JButton btnNewButton = new JButton("Verifier les codes d'évaluation");
		panelBas.add(btnNewButton);
		
		JButton btnValide = new JButton("Valider les modifications");
		btnValide.setFont(new Font("Tahoma", Font.BOLD, 12));
		btnValide.setForeground(Color.RED);
		panelBas.add(btnValide);
		
		JPanel panelDroite = new JPanel();
		contentPane.add(panelDroite, BorderLayout.EAST);
		JButton btnIntervalle = new JButton("Intervalle");
		btnIntervalle.setToolTipText("Intervalle entre deux valeurs numériques.");
		btnIntervalle.setIcon(new ImageIcon(attributs.class.getResource("/resources/intervallemini.png")));
		btnIntervalle.addActionListener(e -> insererCode("→", false));
		panelDroite.setLayout(new GridLayout(12, 1, 0, 0));
	
		panelDroite.add(btnIntervalle);
		
		JButton btnTextClean = new JButton("¢ Contient");
		btnTextClean.setToolTipText("<html>Texte nettoyé de tous les caractères spéciaux, chiffres et ignore la CASE.<br>Les textes doivent être séparés par ¢.<br>S'il n'y a qu'un seul texte alors placer le ¢ à la fin du texte.</html>");
		btnTextClean.addActionListener(e -> insererCode("¢", true));
		btnTextClean.setIcon(new ImageIcon(attributs.class.getResource("/resources/textcleanmini.png")));
		panelDroite.add(btnTextClean);
		
		JButton btnOuStrict = new JButton("¦ OU CONTIENT");
		btnOuStrict.setToolTipText("<html>Fonction OU CONTIENT. "
				+ "Les textes doivent être séparés ¦.<br>"
				+ "S'il n'y a qu'un seul texte alors placer le ¦ à la fin du texte."
				+ "Peut ête combiné avec la fonction ET CONTIENT ×</html>");
		btnOuStrict.addActionListener(e -> insererCode("¦", false));
		btnOuStrict.setIcon(new ImageIcon(attributs.class.getResource("/resources/oustrictmini.png")));
		panelDroite.add(btnOuStrict);
		
		JButton btnOuStrictSEps = new JButton("OU Strict s.esp");
		btnOuStrictSEps.addActionListener(e -> insererCode("≡", false));
		btnOuStrictSEps.setIcon(new ImageIcon(attributs.class.getResource("/resources/oustrictsepsmini.png")));
		btnOuStrictSEps.setToolTipText("<html>Fonction OU texte exact sans les espaces, ignore la case.<br>Cette fonction ne peut pas être combinée avec les autres fonctions OU.</html>");
		panelDroite.add(btnOuStrictSEps);
		
		JButton btnOUEnviron = new JButton("OU Environ");
		btnOUEnviron.addActionListener(e -> insererCode("↑", false));
		btnOUEnviron.setIcon(new ImageIcon(attributs.class.getResource("/resources/ouenvironmini.png")));
		btnOUEnviron.setToolTipText("<html>Fonction OU, texte nettoyé des caractères spéciaux, chiffres, ignore la CASE MAIS SANS SIMILITUDE de texte. <br>Cette fonction ne peut pas être combinée avec les autres fonctions OU.</html>");
		panelDroite.add(btnOUEnviron);
		
		JButton btnOUEnvironSimilitude = new JButton("OU Env. Sim.");
		btnOUEnvironSimilitude.addActionListener(e -> insererCode("↕", false));
		btnOUEnvironSimilitude.setToolTipText("<html>Fonction OU texte nettoyé des caractères spéciaux, chiffres et similitude de texte. <br>Cette fonction ne peut pas être combinée avec les autres fonctions OU.<br>La tolérance de texte (79% de similitude avec le texte de la consigne) paramètre dans les setting.</html>");
		btnOUEnvironSimilitude.setIcon(new ImageIcon(attributs.class.getResource("/resources/ouenvironsimilitudemini.png")));
		panelDroite.add(btnOUEnvironSimilitude);
		
		JButton btnET = new JButton("ET CONTIENT");
		btnET.addActionListener(e -> insererCode("×", false));
		btnET.setToolTipText("<HTML>ET CONTIENT.<br>Peut être combiné avec la fonction OU CONTIENT ¦</HTML>");
		btnET.setIcon(new ImageIcon(attributs.class.getResource("/resources/etmini.png")));
		panelDroite.add(btnET);
		
		JButton btnTouText = new JButton("Tout text");
		btnTouText.addActionListener(e -> insererCode("†", true));
		btnTouText.setIcon(new ImageIcon(attributs.class.getResource("/resources/toutextmini.png")));
		btnTouText.setToolTipText("<html>N'importe quel texte mais pas null, ou pas la valeur none ou pas vide.<br>Toutes les autres fonctions sont ignorées.</html>");
		panelDroite.add(btnTouText);
		
		JScrollPane scrollPaneCentre = new JScrollPane();
		contentPane.add(scrollPaneCentre, BorderLayout.CENTER);
		
		JPanel panelCentre = new JPanel();
		scrollPaneCentre.setViewportView(panelCentre);
		panelCentre.setLayout(new MigLayout("wrap 5", "[80px:n,grow][80px:n,grow 80][200px:n,grow 80][80px:n][]"));
		
		JLabel lblNewLabel = new JLabel("Supprimer");
		lblNewLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
		panelCentre.add(lblNewLabel, "grow");
		
		JLabel lblNewLabel_1 = new JLabel("Nom attribut");
		lblNewLabel_1.setFont(new Font("Tahoma", Font.BOLD, 14));
		panelCentre.add(lblNewLabel_1, "grow");
		
		JLabel lblNewLabel_2 = new JLabel("Valeurs");
		lblNewLabel_2.setFont(new Font("Tahoma", Font.BOLD, 14));
		panelCentre.add(lblNewLabel_2, "grow");
		
		JLabel lblNewLabel_3 = new JLabel("Evaluer");
		lblNewLabel_3.setFont(new Font("Tahoma", Font.BOLD, 14));
		panelCentre.add(lblNewLabel_3, "grow");
		
		JLabel lblNewLabel_4 = new JLabel("Point(s)");
		lblNewLabel_4.setFont(new Font("Tahoma", Font.BOLD, 14));
		panelCentre.add(lblNewLabel_4, "grow");
		
		

		nod.getAttributs().forEach((nom, valeur) -> {
			if (!listeAttributsAnalyseCalc.isAttributAnalyseCalc(nom)) {
				ajouterLigne(panelCentre, nom, valeur, false);
			}
		});

		btnAjouter.addActionListener(e -> demanderNouvelAttribut(panelCentre));
		btnValide.addActionListener(e -> validerModifications());
		setVisible(true);
	}

	private void demanderNouvelAttribut(JPanel panneau) {
		String saisie = "";
		while (true) {
			saisie = (String) JOptionPane.showInputDialog(this, "Nom du nouvel attribut",
				"Ajouter un attribut", JOptionPane.PLAIN_MESSAGE, null, null, saisie);
			if (saisie == null) return;

			String nom = saisie.strip();
			String erreur = null;
			if (!estNomAttributXml(nom)) {
				erreur = "Saisis un nom d’attribut XML valide, par exemple couleurPositive.";
			} else if (listeAttributsAnalyseCalc.isAttributAnalyseCalc(nom)) {
				erreur = "Ce nom est réservé aux paramètres de l’analyse.";
			} else if (lignes.containsKey(nom) || (nod.getAttributs().containsKey(nom) && !attributsSupprimes.contains(nom))) {
				erreur = "L’attribut « " + nom + " » existe déjà.";
			}
			if (erreur != null) {
				JOptionPane.showMessageDialog(this, erreur, "Ajouter un attribut", JOptionPane.WARNING_MESSAGE);
				continue;
			}

			boolean nouvelAttribut = !attributsSupprimes.remove(nom);
			JTextField valeur = ajouterLigne(panneau, nom, "", nouvelAttribut).valeur();
			valeurSelectionnee = valeur;
			SwingUtilities.invokeLater(() -> {
				valeur.scrollRectToVisible(new Rectangle(valeur.getSize()));
				valeur.requestFocusInWindow();
			});
			return;
		}
	}

	private static boolean estNomAttributXml(String nom) {
		if (nom.isEmpty() || nom.equals("xmlns") || nom.startsWith("xmlns:")) return false;
		String espaceDeNoms = nom.startsWith("xml:") ? XMLConstants.XML_NS_URI
			: nom.contains(":") ? "urn:analyseCalc:attribut" : null;
		try {
			DocumentBuilderFactory.newDefaultInstance().newDocumentBuilder()
				.newDocument().createAttributeNS(espaceDeNoms, nom);
			return true;
		} catch (DOMException e) {
			return false;
		} catch (ParserConfigurationException e) {
			throw new IllegalStateException("Impossible de vérifier le nom d’attribut XML.", e);
		}
	}

	private LigneAttribut ajouterLigne(JPanel panneau, String nom, String valeurAvecPoints, boolean nouvelAttribut) {
		int separateur = valeurAvecPoints == null ? -1 : valeurAvecPoints.lastIndexOf('‽');
		String valeurInitiale = separateur < 0 ? valeurAvecPoints : valeurAvecPoints.substring(0, separateur);
		JTextField valeur = new JTextField(valeurInitiale, 10);
		JTextField points = new JTextField(separateur < 0 ? "0" : valeurAvecPoints.substring(separateur + 1), 3);
		JCheckBox evaluer = new JCheckBox();
		evaluer.setSelected(separateur >= 0);
		evaluer.addActionListener(e -> {
			if (evaluer.isSelected()) points.setText("1");
		});

		if (!nouvelAttribut) {
			valeur.setEnabled(!listeAttributCalcValeurPasModifiable.isModifiable(nom));
			boolean notationAutorisee = !listeAttributWriterPasEvaluableAvecCodeEvaluateur.isEvaluable(nom);
			evaluer.setEnabled(notationAutorisee);
			points.setEnabled(notationAutorisee);
		}

		valeur.setFont(new Font("Tahoma", Font.BOLD, 14));
		valeur.addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				valeurSelectionnee = valeur;
			}
		});
		if (valeurSelectionnee == null && valeur.isEnabled()) valeurSelectionnee = valeur;

		JLabel etiquette = new JLabel(nom);
		etiquette.setFont(new Font("Tahoma", Font.BOLD, 16));
		etiquette.setLabelFor(valeur);
		JButton supprimer = new JButton("S");
		supprimer.setToolTipText("Supprimer l’attribut " + nom);
		LigneAttribut ligne = new LigneAttribut(valeur, evaluer, points, nouvelAttribut);
		lignes.put(nom, ligne);
		panneau.add(supprimer);
		panneau.add(etiquette);
		panneau.add(valeur, "grow");
		panneau.add(evaluer);
		panneau.add(points, "alignx left,growy");
		supprimer.addActionListener(e -> {
			lignes.remove(nom);
			if (!nouvelAttribut) attributsSupprimes.add(nom);
			panneau.remove(supprimer);
			panneau.remove(etiquette);
			panneau.remove(valeur);
			panneau.remove(evaluer);
			panneau.remove(points);
			if (valeurSelectionnee == valeur) {
				valeurSelectionnee = lignes.values().stream().map(LigneAttribut::valeur)
					.filter(JTextField::isEnabled).findFirst().orElse(null);
			}
			panneau.revalidate();
			panneau.repaint();
		});
		panneau.revalidate();
		panneau.repaint();
		return ligne;
	}

	private void insererCode(String code, boolean enFin) {
		if (valeurSelectionnee == null || !valeurSelectionnee.isEnabled()) return;
		String valeur = valeurSelectionnee.getText();
		int position = enFin ? valeur.length() : valeurSelectionnee.getCaretPosition();
		valeurSelectionnee.setText(valeur.substring(0, position) + code + valeur.substring(position));
	}

	private void validerModifications() {
		Map<String, String> valeurs = new LinkedHashMap<>();
		for (var entree : lignes.entrySet()) {
			String nom = entree.getKey();
			LigneAttribut ligne = entree.getValue();
			if (ligne.nouvelAttribut() && nod.getAttributs().containsKey(nom)) {
				JOptionPane.showMessageDialog(this, "L’attribut « " + nom + " » existe déjà.");
				return;
			}
			String valeur = ligne.valeur().getText();
			int separateur = valeur.lastIndexOf('‽');
			if (separateur >= 0) valeur = valeur.substring(0, separateur);
			if (ligne.evaluer().isSelected()) {
				try {
					valeur += "‽" + Integer.parseInt(ligne.points().getText().strip());
				} catch (NumberFormatException e) {
					JOptionPane.showMessageDialog(this, "Les points de l’attribut « " + nom + " » doivent être un nombre entier.");
					ligne.points().requestFocusInWindow();
					return;
				}
			}
			valeurs.put(nom, valeur);
		}

		attributsSupprimes.forEach(nod::supprimeAttribut);
		nod.getAttributs().putAll(valeurs);
		J.refreshAffichage(nod);
		dispose();
	}
}
