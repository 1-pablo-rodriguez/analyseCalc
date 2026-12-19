package fenetres;

import static list.listeAttributsAnalyseCalc.SUIVI_ERREUR;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.HierarchyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;
import javax.swing.border.EmptyBorder;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.DOMException;

import list.listeAttributCalcValeurPasModifiable;
import list.listeAttributWriterPasEvaluableAvecCodeEvaluateur;
import list.listeAttributsAnalyseCalc;
import net.miginfocom.swing.MigLayout;
import outils.BaremeAttribut;
import xml.node;


public class attributs extends JFrame {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static final int DUREE_INFOBULLE_BOUTON = 30_000;
	private static final SurvolBouton SURVOL_BOUTON = new SurvolBouton();
	private JPanel contentPane;
	private final node nod;
	private final afficheText J;
	private JTextField valeurSelectionnee;
	private final Map<String, LigneAttribut> lignes = new LinkedHashMap<>();
	private final Set<String> attributsSupprimes = new HashSet<>();

	private record LigneAttribut(JTextField valeur, JCheckBox evaluer, JTextField points, JTextField repere,
			boolean nouvelAttribut) {}

	private static final class SurvolBouton extends MouseAdapter {
		private JButton boutonSurvole;
		private int dureePrecedente;

		@Override
		public void mouseEntered(MouseEvent evenement) {
			if (boutonSurvole == null) {
				ToolTipManager gestionnaire = ToolTipManager.sharedInstance();
				dureePrecedente = gestionnaire.getDismissDelay();
				gestionnaire.setDismissDelay(Math.max(dureePrecedente, DUREE_INFOBULLE_BOUTON));
			}
			boutonSurvole = (JButton) evenement.getSource();
		}

		@Override
		public void mouseExited(MouseEvent evenement) {
			restaurerDuree((JButton) evenement.getSource());
		}

		private void restaurerDuree(JButton bouton) {
			if (boutonSurvole == bouton) {
				ToolTipManager.sharedInstance().setDismissDelay(dureePrecedente);
				boutonSurvole = null;
			}
		}
	}

	private static void definirInfobulleBouton(JButton bouton, String texte) {
		bouton.addMouseListener(SURVOL_BOUTON);
		// Un bouton supprimé ou masqué peut ne pas recevoir mouseExited.
		bouton.addHierarchyListener(e -> {
			if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && !bouton.isShowing()) {
				SURVOL_BOUTON.restaurerDuree(bouton);
			}
		});
		bouton.setToolTipText(texte);
	}
	
	/**
	 * Create the frame.
	 */
	public attributs(node nod, afficheText J) {
		this.nod=nod;
		this.J=J;
		
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 980, 669);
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
		ajouterBoutonsSuiviErreurs(panelBas, nod, () -> J.refreshAffichage(nod));

		JButton btnAjouter = new JButton("Ajouter un attribut");
		panelBas.add(btnAjouter);
		
		JButton btnNewButton = new JButton("Verifier les codes d'évaluation");
		panelBas.add(btnNewButton);
		
		JButton btnValide = new JButton("Valider les modifications");
		btnValide.setFont(new Font("Tahoma", Font.BOLD, 12));
		btnValide.setForeground(Color.RED);
		panelBas.add(btnValide);
		
		JPanel panelDroite = new JPanel(new BorderLayout());
		panelDroite.setBorder(new EmptyBorder(0, 6, 0, 0));
		contentPane.add(panelDroite, BorderLayout.EAST);
		JPanel panelCodes = new JPanel(new GridLayout(0, 1, 0, 4));
		panelDroite.add(panelCodes, BorderLayout.NORTH);

		JButton btnIntervalle = new JButton("Intervalle");
		definirInfobulleBouton(btnIntervalle, "Intervalle entre deux valeurs numériques.");
		btnIntervalle.setIcon(new ImageIcon(attributs.class.getResource("/resources/intervallemini.png")));
		btnIntervalle.addActionListener(e -> insererCode("→", false));
		panelCodes.add(btnIntervalle);
		
		JButton btnTextClean = new JButton("¢ Contient");
		definirInfobulleBouton(btnTextClean, "<html>Texte nettoyé de tous les caractères spéciaux, chiffres et ignore la CASE.<br>Les textes doivent être séparés par ¢.<br>S'il n'y a qu'un seul texte alors placer le ¢ à la fin du texte.</html>");
		btnTextClean.addActionListener(e -> insererCode("¢", true));
		btnTextClean.setIcon(new ImageIcon(attributs.class.getResource("/resources/textcleanmini.png")));
		panelCodes.add(btnTextClean);
		
		JButton btnOuStrict = new JButton("¦ OU contient");
		definirInfobulleBouton(btnOuStrict, "<html>Recherche l’un des fragments séparés par ¦, avec la casse, les espaces et les sauts de ligne exacts.<br>"
				+ "Pour un seul texte, placez ¦ à la fin. Compatible avec ×.</html>");
		btnOuStrict.addActionListener(e -> insererCode("¦", false));
		btnOuStrict.setIcon(new ImageIcon(attributs.class.getResource("/resources/oustrictmini.png")));
		panelCodes.add(btnOuStrict);

		JButton btnOuContientSansEspaces = new JButton("‡ Sans espaces ni $");
		definirInfobulleBouton(btnOuContientSansEspaces, "<html>Recherche l’un des textes séparés par ‡ en ignorant les espaces, les signes $ et la casse.<br>Pour un seul texte, placez ‡ à la fin. Compatible avec ×.</html>");
		btnOuContientSansEspaces.setIcon(new ImageIcon(attributs.class.getResource("/resources/ousansdollarsmini.png")));
		btnOuContientSansEspaces.addActionListener(e -> insererCode("‡", false));
		panelCodes.add(btnOuContientSansEspaces);
		
		JButton btnOuStrictSEps = new JButton("≡ OU contient");
		btnOuStrictSEps.addActionListener(e -> insererCode("≡", false));
		btnOuStrictSEps.setIcon(new ImageIcon(attributs.class.getResource("/resources/oustrictsepsmini.png")));
		definirInfobulleBouton(btnOuStrictSEps, "<html>Recherche l’un des fragments séparés par ≡ en ignorant les espaces, la casse et les apostrophes.<br>"
				+ "Pour un seul fragment, placez ≡ à la fin.</html>");
		panelCodes.add(btnOuStrictSEps);
		
		JButton btnOUEnviron = new JButton("OU Environ");
		btnOUEnviron.addActionListener(e -> insererCode("↑", false));
		btnOUEnviron.setIcon(new ImageIcon(attributs.class.getResource("/resources/ouenvironmini.png")));
		definirInfobulleBouton(btnOUEnviron, "<html>Fonction OU, texte nettoyé des caractères spéciaux, chiffres, ignore la CASE MAIS SANS SIMILITUDE de texte. <br>Cette fonction ne peut pas être combinée avec les autres fonctions OU.</html>");
		panelCodes.add(btnOUEnviron);
		
		JButton btnOUEnvironSimilitude = new JButton("OU Env. Sim.");
		btnOUEnvironSimilitude.addActionListener(e -> insererCode("↕", false));
		definirInfobulleBouton(btnOUEnvironSimilitude, "<html>Fonction OU texte nettoyé des caractères spéciaux, chiffres et similitude de texte. <br>Cette fonction ne peut pas être combinée avec les autres fonctions OU.<br>La tolérance de texte (79% de similitude avec le texte de la consigne) paramètre dans les setting.</html>");
		btnOUEnvironSimilitude.setIcon(new ImageIcon(attributs.class.getResource("/resources/ouenvironsimilitudemini.png")));
		panelCodes.add(btnOUEnvironSimilitude);
		
		JButton btnET = new JButton("ET contient");
		btnET.addActionListener(e -> insererCode("×", false));
		definirInfobulleBouton(btnET, "<HTML>ET CONTIENT.<br>Peut être combiné avec la fonction OU CONTIENT ¦</HTML>");
		btnET.setIcon(new ImageIcon(attributs.class.getResource("/resources/etmini.png")));
		panelCodes.add(btnET);
		
		JButton btnTouText = new JButton("Tout texte");
		btnTouText.addActionListener(e -> insererCode("†", true));
		btnTouText.setIcon(new ImageIcon(attributs.class.getResource("/resources/toutextmini.png")));
		definirInfobulleBouton(btnTouText, "<html>N'importe quel texte mais pas null, ou pas la valeur none ou pas vide.<br>Toutes les autres fonctions sont ignorées.</html>");
		panelCodes.add(btnTouText);

		for (Component composant : panelCodes.getComponents()) {
			JButton bouton = (JButton) composant;
			bouton.setMargin(new Insets(3, 6, 3, 6));
			bouton.setHorizontalAlignment(SwingConstants.LEADING);
		}
		
		JScrollPane scrollPaneCentre = new JScrollPane();
		contentPane.add(scrollPaneCentre, BorderLayout.CENTER);
		
		JPanel panelCentre = new JPanel();
		scrollPaneCentre.setViewportView(panelCentre);
		panelCentre.setLayout(new MigLayout("wrap 6", "[pref!]4px[80px:n][200px:n,grow][80px:n][][110px]"));
		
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
		JLabel labelRepere = new JLabel("Repère");
		labelRepere.setFont(new Font("Tahoma", Font.BOLD, 14));
		panelCentre.add(labelRepere, "grow");
		
		

		nod.getAttributs().forEach((nom, valeur) -> {
			if (!listeAttributsAnalyseCalc.isAttributAnalyseCalc(nom)) {
				ajouterLigne(panelCentre, nom, valeur, false);
			}
		});

		btnAjouter.addActionListener(e -> demanderNouvelAttribut(panelCentre));
		btnValide.addActionListener(e -> validerModifications());
		setVisible(true);
	}

	private static void ajouterBoutonsSuiviErreurs(JPanel panneau, node nod, Runnable rafraichirAffichage) {
		JButton activer = new JButton("Suivre les erreurs");
		JButton retirer = new JButton("Retirer le suivi des erreurs");
		definirInfobulleBouton(activer, "Inclure les erreurs de ce nœud dans le calcul de l’empreinte.");
		definirInfobulleBouton(retirer, "Retirer ce nœud du suivi des erreurs pour l’empreinte.");
		Runnable actualiserBoutons = () -> {
			activer.setEnabled(!Boolean.parseBoolean(nod.getAttributs().get(SUIVI_ERREUR)));
			retirer.setEnabled(nod.getAttributs().containsKey(SUIVI_ERREUR));
		};
		activer.addActionListener(e -> {
			nod.addAttribut(SUIVI_ERREUR, "true");
			actualiserBoutons.run();
			rafraichirAffichage.run();
		});
		retirer.addActionListener(e -> {
			nod.removeAttribut(SUIVI_ERREUR);
			actualiserBoutons.run();
			rafraichirAffichage.run();
		});
		actualiserBoutons.run();
		panneau.add(activer);
		panneau.add(retirer);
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
		BaremeAttribut bareme = BaremeAttribut.lire(valeurAvecPoints);
		JTextField valeur = new JTextField(bareme.valeur(), 10);
		JTextField points = new JTextField(bareme.points() == null ? "0" : bareme.points(), 3);
		JTextField repere = new JTextField(bareme.repere(), 10);
		repere.setToolTipText("Repère statistique facultatif, par exemple formuleMoyenne.");
		JCheckBox evaluer = new JCheckBox();
		evaluer.setSelected(bareme.points() != null);
		evaluer.addActionListener(e -> {
			if (evaluer.isSelected()) points.setText("1");
			repere.setEnabled(evaluer.isSelected());
		});

		if (!nouvelAttribut) {
			valeur.setEnabled(!listeAttributCalcValeurPasModifiable.isModifiable(nom));
			boolean notationAutorisee = !listeAttributWriterPasEvaluableAvecCodeEvaluateur.isEvaluable(nom);
			evaluer.setEnabled(notationAutorisee);
			points.setEnabled(notationAutorisee);
		}
		repere.setEnabled(evaluer.isEnabled() && evaluer.isSelected());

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
		definirInfobulleBouton(supprimer, "Supprimer l’attribut " + nom);
		LigneAttribut ligne = new LigneAttribut(valeur, evaluer, points, repere, nouvelAttribut);
		lignes.put(nom, ligne);
		panneau.add(supprimer, "alignx center");
		panneau.add(etiquette);
		panneau.add(valeur, "grow");
		panneau.add(evaluer);
		panneau.add(points, "alignx left,growy");
		panneau.add(repere, "growx");
		supprimer.addActionListener(e -> {
			lignes.remove(nom);
			if (!nouvelAttribut) attributsSupprimes.add(nom);
			panneau.remove(supprimer);
			panneau.remove(etiquette);
			panneau.remove(valeur);
			panneau.remove(evaluer);
			panneau.remove(points);
			panneau.remove(repere);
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
			String valeur = BaremeAttribut.lire(ligne.valeur().getText()).valeur();
			if (ligne.evaluer().isSelected()) {
				int points;
				try {
					points = Integer.parseInt(ligne.points().getText().strip());
				} catch (NumberFormatException e) {
					JOptionPane.showMessageDialog(this, "Les points de l’attribut « " + nom + " » doivent être un nombre entier.");
					ligne.points().requestFocusInWindow();
					return;
				}
				String repere = ligne.repere().getText().strip();
				valeur += "‽" + points;
				if (!repere.isEmpty()) {
					valeur += BaremeAttribut.SEPARATEUR_REPERE + repere;
					if (BaremeAttribut.lire(valeur).repereMalForme()) {
						JOptionPane.showMessageDialog(this, "Repère invalide pour « " + nom
								+ " ». Utilisez un nom sans espace, par exemple formuleMoyenne, et un barème de 1 à 10 000 points.");
						ligne.repere().requestFocusInWindow();
						return;
					}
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
