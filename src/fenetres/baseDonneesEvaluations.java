package fenetres;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.SystemColor;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Collections;
import java.util.Locale;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.TableColumnModel;

import baseEvaluation.chargeEvaluation;
import baseEvaluation.IndexBaseEvaluation;
import baseEvaluation.creerNouvelleEvaluation;
import baseEvaluation.ecritureBaseEvaluation;
import baseEvaluation.myTableBaseEvaluation;
import baseEvaluation.recupeNodeBaseEvaluations;
import baseEvaluation.removeEvaluation;
import calc.commandes;
import net.lingala.zip4j.exception.ZipException;
import net.miginfocom.swing.MigLayout;
import xml.Zip;
import xml.node;


/**
 * 
 * @author pabr6
 *
 */
public class baseDonneesEvaluations extends JFrame {    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static baseDonneesEvaluations instance;
	private myTableBaseEvaluation model = new myTableBaseEvaluation();
	static JTable table = new JTable();
	private JPanel panelHaut = new JPanel();
	private JPanel panelBas = new JPanel();
	private JPanel panelGauche = new JPanel();
	private JLabel lblInformationBaseEvluation = new JLabel("");
	private  JButton btnSupprimeEvaluation = new JButton("<html>Supprimer une<br>évaluation</html>");
	private  JButton btnSaveEvaluation = new JButton("<html>Enregistrer ou renommer<br>l'évaluation chargée en mémoire.</html>");
	private  JButton btnRenommeFichierAnalyse = new JButton("<html>Dupliquer l’évaluation<br>sélectionnée</html>");
	private  JButton btnRenommerEvaluation = new JButton("<html>Renommer ou modifier<br>l’évaluation sélectionnée</html>");
	private  JButton btndefautBaseEvaluation = new JButton("<html>Base par défaut</html>");
	public static boolean isDispose = true;
	int indexSelect=0;
	ListSelectionModel lsm = null;
	JScrollPane scrollPaneTable = new JScrollPane();
	JScrollPane scrollPaneBoutons = new JScrollPane();
	private final JButton btnChargerNewBase = new JButton("<html>Utiliser une autre<br>base d'évaluation</html>");
	private final JButton btnFermer = new JButton("<html>Femer</html>");
	private final JTextPane textPane = new JTextPane();
	private final JTextPane textPane_1 = new JTextPane();
	private final JButton btnExtraireFileAnalysis = new JButton("<html>Extraire le fichier d'analyse<br>de l'évaluation sélectionnée</html>");
	private final JButton btnFusionnerBase = new JButton("<html>Importer des évaluations<br>depuis une autre base</html>");
	private final JButton btnChargerFichierAnalyse = new JButton("<html>Créer une évaluation à <br>partir d'un fichier d'analyse</html>");
	private final JButton btnMonterEvaluation = new JButton("Monter");
	private final JButton btnDescendreEvaluation = new JButton("Descendre");
	private final static JLabel lblCheminVersBase = new JLabel(commandes.PathBaseEvaluations);
	private final JButton btnArchiveBase = new JButton("<html>Copie de sauvegarde</html>");

	
public baseDonneesEvaluations() {
    super();
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setLocationRelativeTo( null );
    setSize(1600,900);
    int screenWidth = (int) java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().getWidth();
	int screenHeight = (int) java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().getHeight();
	setLocation(( (screenWidth) - getWidth()) / 2, (screenHeight - getHeight()) / 2);
	
	ImageIcon img = new ImageIcon(getClass().getResource("/resources/evalwriter.png") );
	setIconImage(img.getImage());
	setTitle(commandes.Titre + " - La base de données des évaluations");
	
	getContentPane().setLayout(new BorderLayout(2, 2));
	
	model.addOrUpdate();
	table = new JTable(model);
	table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
	TableColumnModel columnModel = table.getColumnModel();
	for (int colonne = 0; colonne < columnModel.getColumnCount(); colonne++) {
		var definition = columnModel.getColumn(colonne);
		definition.setPreferredWidth(colonne == myTableBaseEvaluation.COLONNE_NIVEAU ? 120 : 300);
		definition.setMaxWidth(400);
	}
	
	table.setFont(new Font("Tahoma", Font.PLAIN, 14));

	scrollPaneTable = new JScrollPane(table);
 
    //Add the scroll pane to this panel.
    getContentPane().add(scrollPaneTable,BorderLayout.CENTER);
    
	 getContentPane().add(panelBas, BorderLayout.SOUTH);
	 FlowLayout fl_panelBas = new FlowLayout(FlowLayout.LEADING, 10, 10);
	 panelBas.setLayout(fl_panelBas);
	 textPane.setBackground(SystemColor.menu);
	 panelBas.add(textPane);
	 textPane_1.setBackground(SystemColor.menu);
	 
	 panelBas.add(textPane_1);
	 lblCheminVersBase.setIcon(new ImageIcon(baseDonneesEvaluations.class.getResource("/resources/BaseEvaluationsmini.png")));
	 
	 panelBas.add(lblCheminVersBase);
	 if(commandes.evaluationChargeEnMemoire!=null) {
		 textPane.setText("Evaluation chargée en mémoire : " + commandes.evaluationChargeEnMemoire.getAttributs().get("name"));
	 }
	 
	 
	 //*Le haut
	getContentPane().add(panelHaut, BorderLayout.NORTH);
	panelHaut.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
	
	
	lblInformationBaseEvluation.setIcon(new ImageIcon(baseDonneesEvaluations.class.getResource("/resources/accueilChargeEvaluation.png")));
	lblInformationBaseEvluation.setFont(new Font("Tahoma", Font.BOLD, 14));
	panelHaut.add(lblInformationBaseEvluation);
	panelGauche.setBorder(null);
	
	
	scrollPaneBoutons = new JScrollPane(panelGauche);
	
	getContentPane().add(scrollPaneBoutons, BorderLayout.WEST);
	panelGauche.setLayout(new MigLayout("", "[:300px:400px,fill]", "[53px][][][][20px:n][][][][][30.00][20px:n][][][]"));
	btndefautBaseEvaluation.setToolTipText("Ouvre " + IndexBaseEvaluation.NOM_FICHIER + ".");
	
	btndefautBaseEvaluation.setHorizontalAlignment(SwingConstants.LEFT);
	btndefautBaseEvaluation.setForeground(new Color(0, 128, 192));
	panelGauche.add(btndefautBaseEvaluation, "cell 0 0,grow");
	btndefautBaseEvaluation.setFont(new Font("Tahoma", Font.BOLD, 18));
	btndefautBaseEvaluation.setIcon(new ImageIcon(baseDonneesEvaluations.class.getResource("/resources/defautBaseEvaluation.png")));
	
	btnChargerNewBase.setToolTipText("Charge les évaluations d'une autre base de données.");
	btnChargerNewBase.setHorizontalAlignment(SwingConstants.LEFT);
	btnChargerNewBase.setForeground(new Color(0, 128, 192));
	panelGauche.add(btnChargerNewBase, "cell 0 1,growx,aligny top");
	btnChargerNewBase.setFont(new Font("Tahoma", Font.BOLD, 15));
	btnChargerNewBase.setIcon(new ImageIcon(baseDonneesEvaluations.class.getResource("/resources/sauvegardehistoriqueevaluation.png")));
	btnArchiveBase.setToolTipText("Archiver la base de données pour la sauvegarder et la réutiliser.");
	
	btnArchiveBase.setForeground(new Color(128, 128, 192));
	btnArchiveBase.setFont(new Font("Tahoma", Font.BOLD, 15));
	btnArchiveBase.setHorizontalAlignment(SwingConstants.LEFT);
	btnArchiveBase.setIcon(new ImageIcon(baseDonneesEvaluations.class.getResource("/resources/saveZipEvaluation.png")));
	
	panelGauche.add(btnArchiveBase, "cell 0 2,growx,aligny top");
	
	btnFusionnerBase.setToolTipText("Importer des évaluations dans la base par défaut depuis une autre base.");
	btnFusionnerBase.setForeground(new Color(56, 184, 149));
	btnFusionnerBase.setHorizontalAlignment(SwingConstants.LEFT);
	btnFusionnerBase.setIcon(new ImageIcon(baseDonneesEvaluations.class.getResource("/resources/fusionneBaseEvaluation.png")));
	btnFusionnerBase.setFont(new Font("Tahoma", Font.BOLD, 15));
	panelGauche.add(btnFusionnerBase, "cell 0 3,growx,aligny top");
	btnSaveEvaluation.setToolTipText("Enregistre l'évaluation chargée en mémoire.");
	
	btnSaveEvaluation.setHorizontalAlignment(SwingConstants.LEFT);
	btnSaveEvaluation.setIcon(new ImageIcon(baseDonneesEvaluations.class.getResource("/resources/saveEvaluation.png")));
	panelGauche.add(btnSaveEvaluation, "flowy,cell 0 5,growx,aligny top");
	
	btnSaveEvaluation.setForeground(new Color(0, 64, 128));
	btnSaveEvaluation.setFont(new Font("Tahoma", Font.BOLD, 14));
	btnRenommerEvaluation.setToolTipText("Modifier le nom, le niveau, le titre et le nom du fichier d’analyse.");
	btnRenommerEvaluation.setHorizontalAlignment(SwingConstants.LEFT);
	btnRenommerEvaluation.setIcon(new ImageIcon(baseDonneesEvaluations.class.getResource("/resources/renommeEvaluaton.png")));
	panelGauche.add(btnRenommerEvaluation, "cell 0 6,growx,aligny top");
	btnRenommerEvaluation.setForeground(new Color(153, 50, 204));
	btnRenommerEvaluation.setFont(new Font("Tahoma", Font.BOLD, 15));

	btnChargerFichierAnalyse.setToolTipText("Création d'une évaluation à partir d'un fichier d'analyse au format XML.");
	btnChargerFichierAnalyse.setForeground(new Color(0, 64, 128));
	btnChargerFichierAnalyse.setHorizontalAlignment(SwingConstants.LEFT);
	btnChargerFichierAnalyse.setIcon(new ImageIcon(baseDonneesEvaluations.class.getResource("/resources/fichierAnalyse.png")));
	btnChargerFichierAnalyse.setFont(new Font("Tahoma", Font.BOLD, 15));
	panelGauche.add(btnChargerFichierAnalyse, "cell 0 7,growx,aligny top");
	btnExtraireFileAnalysis.setToolTipText("Extraire le fichier d'analyse de l'évaluation sélectionnée.");

	
	btnExtraireFileAnalysis.setHorizontalAlignment(SwingConstants.LEFT);
	btnExtraireFileAnalysis.setIcon(new ImageIcon(baseDonneesEvaluations.class.getResource("/resources/extraireFichierAnalyse.png")));
	btnExtraireFileAnalysis.setForeground(new Color(209, 105, 35));
	btnExtraireFileAnalysis.setFont(new Font("Tahoma", Font.BOLD, 15));
	
	panelGauche.add(btnExtraireFileAnalysis, "cell 0 8,growx,aligny top");
	btnRenommeFichierAnalyse.setHorizontalAlignment(SwingConstants.LEFT);
	btnRenommeFichierAnalyse.setIcon(new ImageIcon(baseDonneesEvaluations.class.getResource("/resources/copy.png")));
	btnRenommeFichierAnalyse.setToolTipText("Créer une copie de l’évaluation sélectionnée dans la base.");
	
	panelGauche.add(btnRenommeFichierAnalyse, "cell 0 9,growx,aligny top");
	btnRenommeFichierAnalyse.setForeground(new Color(255, 140, 0));

	JPanel panneauOrdre = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
	btnMonterEvaluation.setIcon(new ImageIcon(baseDonneesEvaluations.class.getResource("/resources/upnodemini.png")));
	btnMonterEvaluation.setToolTipText("Monter l’évaluation sélectionnée d’une ligne dans la base.");
	btnDescendreEvaluation.setIcon(new ImageIcon(baseDonneesEvaluations.class.getResource("/resources/downnodemini.png")));
	btnDescendreEvaluation.setToolTipText("Descendre l’évaluation sélectionnée d’une ligne dans la base.");
	panneauOrdre.add(btnMonterEvaluation);
	panneauOrdre.add(btnDescendreEvaluation);
	panelGauche.add(panneauOrdre, "cell 0 10,growx");
	
	
	btnRenommeFichierAnalyse.setFont(new Font("Tahoma", Font.BOLD, 15));
	btnSupprimeEvaluation.setForeground(new Color(255, 0, 0));
	btnSupprimeEvaluation.setFont(new Font("Tahoma", Font.BOLD, 15));
	btnSupprimeEvaluation.setHorizontalAlignment(SwingConstants.LEFT);
	btnSupprimeEvaluation.setIcon(new ImageIcon(baseDonneesEvaluations.class.getResource("/resources/removeEvaluaton.png")));
	panelGauche.add(btnSupprimeEvaluation, "cell 0 11,growx,aligny top");
	
	
	btnFermer.setIcon(new ImageIcon(baseDonneesEvaluations.class.getResource("/resources/quitteEvaluation.png")));
	btnFermer.setHorizontalAlignment(SwingConstants.LEFT);
	btnFermer.setFont(new Font("Tahoma", Font.BOLD, 15));
	
	panelGauche.add(btnFermer, "cell 0 12,growx,aligny top");

	//*Détection de la ligne sélectionnée
	table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    ListSelectionModel rowSM = table.getSelectionModel();
    rowSM.addListSelectionListener(new ListSelectionListener() {
		@Override
		public void valueChanged(ListSelectionEvent e) {
			//Ignore extra messages.
            if (e.getValueIsAdjusting()) return;
			actualiserBoutonsOrdre();
            	lsm = (ListSelectionModel)e.getSource();
            if (lsm.isSelectionEmpty()) {
                System.out.println("Aucune ligne sélectionnée.");
            } else {
            	indexSelect = lsm.getMinSelectionIndex();
                System.out.println("La ligne " + indexSelect + " est sélectionnée.");
            }
		}
    });
	model.addTableModelListener(e -> actualiserBoutonsOrdre());
	actualiserBoutonsOrdre();
    
	ListenerAction();
    
}




public static baseDonneesEvaluations getInstance() {
	if (isDispose) {
        instance = new baseDonneesEvaluations();
    }
	//	afficheLesBoutonGestionBase();
    instance.setVisible(true);
    if(commandes.IndexEvaluationCharger!=-1) {
    	selectRow(commandes.IndexEvaluationCharger);
    }
    isDispose=false;
    lblCheminVersBase.setText(IndexBaseEvaluation.fichierActif().toString());
    return instance;
}

public static void selectRow(int indexRow) {
	if (indexRow >= 0 && indexRow < table.getRowCount()) {
		table.setRowSelectionInterval(indexRow, indexRow);
	}
}

private void actualiserBoutonsOrdre() {
	int ligne = table.getSelectedRow();
	btnMonterEvaluation.setEnabled(ligne > 0);
	btnDescendreEvaluation.setEnabled(ligne >= 0 && ligne < table.getRowCount() - 1);
}

private void deplacerEvaluationSelectionnee(int sens) {
	int ligneSelectionnee = table.getSelectedRow();
	if (ligneSelectionnee < 0) return;
	int ligne = table.convertRowIndexToModel(ligneSelectionnee);
	int destination = ligne + sens;
	if (destination < 0 || destination >= model.getRowCount()) return;

	try {
		node selection = model.getEvaluationAffichee(ligne);
		node voisine = model.getEvaluationAffichee(destination);
		if (commandes.evaluationsBase == null || commandes.evaluationsBase.getEnfants().size() != model.getRowCount()
				|| commandes.evaluationsBase.getEnfant(ligne) != selection || commandes.evaluationsBase.getEnfant(destination) != voisine) {
			throw new IOException("La base affichée a changé. Rechargez-la avant de déplacer une évaluation.");
		}
		ecritureBaseEvaluation.echangerEvaluations(ligne, destination, model.getRowCount(), selection, voisine);
		Collections.swap(commandes.evaluationsBase.getEnfants(), ligne, destination);
		if (commandes.IndexEvaluationCharger == ligne) commandes.IndexEvaluationCharger = destination;
		else if (commandes.IndexEvaluationCharger == destination) commandes.IndexEvaluationCharger = ligne;
		model.addOrUpdate();
		int nouvelleLigne = table.convertRowIndexToView(destination);
		selectRow(nouvelleLigne);
		table.scrollRectToVisible(table.getCellRect(nouvelleLigne, 0, true));
	} catch (IOException | InvalidPathException e) {
		JOptionPane.showMessageDialog(this, "Impossible de déplacer l’évaluation.\n" + e.getMessage(),
				"Déplacement de l’évaluation", JOptionPane.ERROR_MESSAGE);
	}
}

private void extraireFichierAnalyseSelectionne() {
	JTable tableAffichee = (JTable) scrollPaneTable.getViewport().getView();
	int ligneSelectionnee = tableAffichee.getSelectedRow();
	if (ligneSelectionnee < 0) {
		JOptionPane.showMessageDialog(this, "Sélectionnez une évaluation à extraire.");
		return;
	}

	try {
		int ligneModele = tableAffichee.convertRowIndexToModel(ligneSelectionnee);
		node evaluation = chargeEvaluation.retourneEvaluationAffichee(model.getEvaluationAffichee(ligneModele));
		node analyse = fichierAnalyse(evaluation);
		if (analyse == null) {
			JOptionPane.showMessageDialog(this, "Le fichier d’analyse de l’évaluation sélectionnée est introuvable.",
					"Extraction du fichier d’analyse", JOptionPane.WARNING_MESSAGE);
			return;
		}

		JFileChooser choixFichier = new JFileChooser(commandes.PathBaseEvaluations);
		choixFichier.setDialogTitle("Extraire le fichier d’analyse");
		choixFichier.setFileFilter(new FileNameExtensionFilter("Fichiers d’analyse XML", "xml"));
		choixFichier.setSelectedFile(new File(choixFichier.getCurrentDirectory(), nomFichierAnalyse(evaluation, analyse)));
		if (choixFichier.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

		Path destination = avecExtensionXml(choixFichier.getSelectedFile().toPath());
		boolean remplacer = Files.exists(destination);
		if (remplacer && JOptionPane.showConfirmDialog(this, "Remplacer le fichier existant ?\n" + destination,
				"Extraction du fichier d’analyse", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

		ecrireFichierAnalyse(analyse, destination, remplacer);
		JOptionPane.showMessageDialog(this, "Fichier d’analyse extrait.\n" + destination.toAbsolutePath());
	} catch (IOException | InvalidPathException e) {
		JOptionPane.showMessageDialog(this, "Impossible d’extraire le fichier d’analyse.\n" + e.getMessage(),
				"Erreur d’extraction", JOptionPane.ERROR_MESSAGE);
	}
}

static node fichierAnalyse(node evaluation) {
	if (evaluation == null) return null;
	node classeur = evaluation.retourneFirstEnfant("classeur");
	return classeur != null ? classeur : evaluation.retourneFirstEnfant("fichier");
}

static String nomFichierAnalyse(node evaluation, node analyse) {
	String nom = analyse.getAttributs().get("analysis_filename");
	if (nom == null || nom.isBlank()) nom = analyse.getAttributs().get("filenameAnalyse");
	if (nom == null || nom.isBlank()) nom = evaluation.getAttributs().get("analysis_filename");
	if (nom == null || nom.isBlank()) nom = "fichier analyse.xml";
	return new File(node.decoderEntitesXML(nom).replace('\\', '/')).getName();
}

static Path avecExtensionXml(Path fichier) {
	String nom = fichier.getFileName().toString();
	if (nom.toLowerCase(Locale.ROOT).endsWith(".xml")) return fichier;
	return fichier.resolveSibling(nom + ".xml");
}

static void ecrireFichierAnalyse(node analyse, Path destination, boolean remplacer) throws IOException {
	Files.writeString(destination, analyse.ecritureXML(), StandardOpenOption.WRITE,
			remplacer ? StandardOpenOption.TRUNCATE_EXISTING : StandardOpenOption.CREATE_NEW);
}

private void modifierEvaluationSelectionnee() {
	int ligne = table.getSelectedRow();
	if (ligne < 0) return;
	try {
		node evaluation = chargeEvaluation.retourneEvaluationAffichee(
				model.getEvaluationAffichee(table.convertRowIndexToModel(ligne)));
		node classeur = evaluation == null ? null : evaluation.retourneFirstEnfant("classeur");
		if (classeur == null) throw new IOException("Le classeur de l’évaluation est introuvable.");

		JTextField nom = champAttribut(evaluation, "name");
		JTextField niveau = champAttribut(evaluation, "niveau");
		JTextField titre = champAttribut(classeur, "titre");
		JTextField fichierAnalyse = new JTextField(nomFichierAnalyse(evaluation, classeur), 28);
		JPanel formulaire = new JPanel(new GridLayout(0, 2, 8, 8));
		formulaire.add(new JLabel("Nom de l’évaluation"));
		formulaire.add(nom);
		formulaire.add(new JLabel("Niveau"));
		formulaire.add(niveau);
		formulaire.add(new JLabel("Titre de l’exercice"));
		formulaire.add(titre);
		formulaire.add(new JLabel("Nom du fichier d’analyse (.xml)"));
		formulaire.add(fichierAnalyse);

		String titreDialogue = "Modifier l’évaluation";
		while (JOptionPane.showConfirmDialog(this, formulaire, titreDialogue,
				JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
			try {
				if (creerNouvelleEvaluation.modifierInformations(evaluation, nom.getText(), niveau.getText(),
						titre.getText(), fichierAnalyse.getText()) && new recupeNodeBaseEvaluations().isChargee()) {
					model.addOrUpdate();
					selectRow(ligne);
					if (commandes.evaluationChargeEnMemoire != null) {
						textPane.setText("Evaluation chargée en mémoire : " + commandes.NameEvaluationCharger);
					}
				}
				return;
			} catch (IllegalArgumentException e) {
				JOptionPane.showMessageDialog(this, e.getMessage(), titreDialogue, JOptionPane.WARNING_MESSAGE);
			}
		}
	} catch (IOException e) {
		JOptionPane.showMessageDialog(this, "Impossible de modifier l’évaluation.\n" + e.getMessage(),
				"Modifier l’évaluation", JOptionPane.ERROR_MESSAGE);
	}
}

private static JTextField champAttribut(node source, String attribut) {
	String valeur = source.getAttributs().get(attribut);
	return new JTextField(valeur == null ? "" : node.decoderEntitesXML(valeur), 28);
}

private void dupliquerEvaluationSelectionnee() {
	int ligne = table.getSelectedRow();
	if (ligne < 0) return;
	int ligneModele = table.convertRowIndexToModel(ligne);
	node evaluation = model.getEvaluationAffichee(ligneModele);
	String titreDialogue = "Dupliquer l’évaluation";
	try {
		Path base = IndexBaseEvaluation.fichierActif();
		if (!IndexBaseEvaluation.estIndex(base)) {
			throw new IOException("Sélectionnez une base indexée pour enregistrer la copie dans son propre fichier XML.");
		}
		String nom = model.getNameEvaluation(ligneModele) + " (copie)";
		do {
			nom = (String) JOptionPane.showInputDialog(this, "Nom de la copie", titreDialogue,
					JOptionPane.PLAIN_MESSAGE, null, null, nom);
			if (nom == null) return;
			if (nom.isBlank()) {
				JOptionPane.showMessageDialog(this, "Saisissez un nom pour la copie.", titreDialogue, JOptionPane.WARNING_MESSAGE);
			}
		} while (nom.isBlank());

		int positionCopie = IndexBaseEvaluation.dupliquer(base, evaluation, nom);
		if (commandes.IndexEvaluationCharger >= positionCopie) commandes.IndexEvaluationCharger++;
		if (!new recupeNodeBaseEvaluations().isChargee()) return;
		model.addOrUpdate();
		int ligneCopie = table.convertRowIndexToView(positionCopie);
		selectRow(ligneCopie);
		if (ligneCopie >= 0) table.scrollRectToVisible(table.getCellRect(ligneCopie, 0, true));
	} catch (IOException | InvalidPathException e) {
		JOptionPane.showMessageDialog(this, "Impossible de dupliquer l’évaluation.\n" + e.getMessage(),
				titreDialogue, JOptionPane.ERROR_MESSAGE);
	}
}

private void ajouterEvaluationDepuisFichier() {
	ChargeFichierXML chargement = new ChargeFichierXML(false);
	String nomPropose = chargement.nomPropose();
	if (nomPropose == null) return;

	String nom;
	do {
		nom = JOptionPane.showInputDialog(this, "Donnez un nom à la nouvelle évaluation.", nomPropose);
		if (nom == null) return;
		if (nom.isBlank()) {
			JOptionPane.showMessageDialog(this, "Saisissez un nom pour ajouter l’évaluation.",
					"Nouvelle évaluation", JOptionPane.WARNING_MESSAGE);
		}
	} while (nom.isBlank());

	if (!chargement.chargerEnMemoire()) return;
	var ajout = new creerNouvelleEvaluation(new node(), nom.strip(), false, false);
	if (!ajout.isEnregistree() || !new recupeNodeBaseEvaluations().isChargee()) return;
	model.addOrUpdate();
	selectRow(table.convertRowIndexToView(commandes.IndexEvaluationCharger));
	textPane.setText("Evaluation chargée en mémoire : " + commandes.NameEvaluationCharger);
}

/**
 * Ferme l'instance.
 */
public static void ferme() {
	if(!isDispose) {
		isDispose=true;
		instance.dispose();
	}
}


private void ListenerAction() {
	
	/**
	 * Quitter le fenêtre.</br>
	 */
	addWindowListener(new java.awt.event.WindowAdapter() {
	    @Override
	    public void windowClosing(java.awt.event.WindowEvent windowEvent) {
	    	isDispose=true;
	    	dispose();
	    }
	});
	
	
	/**
	 * Archive la base des évaluations.
	 */
	btnArchiveBase.addActionListener(new ActionListener() {

		@Override
		public void actionPerformed(ActionEvent e) {
			if(Files.isReadable(Paths.get(""))) {
				if(commandes.evaluationsBase!=null) {
					try {
						Path base = IndexBaseEvaluation.fichierActif();
						StringBuilder contenu = IndexBaseEvaluation.estIndex(base)
								? IndexBaseEvaluation.reconstituerBase(base) : new StringBuilder(Files.readString(base));
						String nameFile = Zip.AddBaseToZip(contenu);
						JOptionPane.showMessageDialog(null, "La base des évaluations a été sauvegardée dans \"Archive des bases.zip\"\nSous le nom " + nameFile );
					} catch (IOException | ZipException e1) {
						JOptionPane.showMessageDialog(null, "Impossible d’archiver la base.\n" + e1.getMessage(),
								"Base des évaluations", JOptionPane.ERROR_MESSAGE);
					}
				}
			}else {
				JFrame frame = new JFrame();
				JLabel texte = new JLabel("<html><h1>Problème avec la lecture de la base de données</h1>"
							+ "<p>"+ Paths.get("") +"</p>"
									+ "<p>Vous devez avoir des droits pour lire dans ce dossier.</p></html>");
				JOptionPane.showMessageDialog(frame, texte);
			}
		}
	});
	
	
	
	/**
	 * Extrait le fichier d'analyse de l'évaluation.
	 */
	btnExtraireFileAnalysis.addActionListener(e -> extraireFichierAnalyseSelectionne());
	btnMonterEvaluation.addActionListener(e -> deplacerEvaluationSelectionnee(-1));
	btnDescendreEvaluation.addActionListener(e -> deplacerEvaluationSelectionnee(1));

	/**
	 * Charger un fichier d'analyse
	 */
	btnChargerFichierAnalyse.addActionListener(e -> ajouterEvaluationDepuisFichier());
	
	
	/**
	 * Fusionner deux bases d'évaluations
	 */
	btnFusionnerBase.addActionListener(new ActionListener() {
		@Override
		public void actionPerformed(ActionEvent e) {
			new ChargePathBaseEvaluation(true);
			if(!ChargePathBaseEvaluation.isErreurLecture()) {
				model.addOrUpdate();
				table.setModel(model);
				selectRow(commandes.IndexEvaluationCharger);
			}
		}
	});
    
	
	/**
	 * Femer la fenêtre.
	 */
	btnFermer.addActionListener(new ActionListener() {
		public void actionPerformed(ActionEvent e) {
			isDispose=true;
	    	dispose();
		}
	});
	
	/**
	 * Charger une nouvelle base d'évaluation
	 */
	btnChargerNewBase.addActionListener(new ActionListener() {
		public void actionPerformed(ActionEvent e) {
			new ChargePathBaseEvaluation(false);
			if(!ChargePathBaseEvaluation.isErreurLecture()) {
				if(commandes.evaluationsBase!=null) {
					baseDonneesEvaluations.getInstance();
				}
				lblCheminVersBase.setText(IndexBaseEvaluation.fichierActif().toString());
				model.addOrUpdate();
			}
		}
	});
	
	/**
	 * Charge la base par défaut
	 */
	btndefautBaseEvaluation.addActionListener(e -> {
		if (!recupeNodeBaseEvaluations.chargerIndexParDefaut().isChargee()) return;
		lblCheminVersBase.setText(IndexBaseEvaluation.fichierActif().toString());
		model.addOrUpdate();
	});
	
	/**
	 * Chargement d'une évaluation par double click.
	 */
	table.addMouseListener( new MouseListener() {
		@Override
		public void mouseClicked(MouseEvent e) {
	        if (e.getClickCount() == 2) {
				if (e.getClickCount() == 2 && e.getButton() == MouseEvent.BUTTON1) {
					 System.out.println("un click ou deux click");
					if(lsm!=null) {
						 if (!lsm.isSelectionEmpty()) {
							 indexSelect = table.convertRowIndexToModel(lsm.getMinSelectionIndex());
							 if (!chargeEvaluation.chargeEnMémoireEvaluationSelected(indexSelect)) return;
							 commandes.IndexEvaluationCharger = indexSelect;
							 if(!create.isDispose) {
								 create.getInstance();
							 }else {
								 evaluate.getInstance();
							 }
							 isDispose=true;
							 dispose();
						 }
					}
				}
	        }
		}

		@Override
		public void mousePressed(MouseEvent e) {
		}

		@Override
		public void mouseReleased(MouseEvent e) {
		}

		@Override
		public void mouseEntered(MouseEvent e) {
		}

		@Override
		public void mouseExited(MouseEvent e) {
		}
	  });

	
	 
	 /**
	  * Bouton Sauvegarde de l'évaluation en cours</br>
	  * avec renommage de l'évaluation.</br>
	  */
	 btnSaveEvaluation.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if(commandes.evaluationChargeEnMemoire!=null) {
					String	name = commandes.evaluationChargeEnMemoire.getAttributs().get("name");
					name = JOptionPane.showInputDialog(null,"Voulez-vous renommer l'évaluation ?",name);
					if(name!=null) {
						if(!name.isBlank()) {
							new creerNouvelleEvaluation(commandes.evaluationChargeEnMemoire, name,true,false);
						}
					}
				}else {
					String name = JOptionPane.showInputDialog(null,"Voulez-vous renommer l'évaluation ?","Nouvelle évaluation");
					if(name!=null) {
						if(!name.isBlank()) {
							new creerNouvelleEvaluation(new node(), name,false,false);
						}
					}
				}
				new recupeNodeBaseEvaluations();			
				model.addOrUpdate();
				table.setModel(model);
				selectRow(commandes.IndexEvaluationCharger);
			}
	 });
	 
	 /**
	  * Bouton supprimer une évaluation.</br>
	  */
	 btnSupprimeEvaluation.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if(lsm!=null) {
					 if (!lsm.isSelectionEmpty()) {
						 String message = IndexBaseEvaluation.estIndex(IndexBaseEvaluation.fichierActif())
								 ? "Voulez-vous retirer l’évaluation de l’index ?\nSon fichier XML sera conservé et renommé."
								 : "Voulez-vous supprimer l'évaluation sélectionnée ?";
						 if(JOptionPane.showConfirmDialog(null, message,
								 "Suppression", JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)==JOptionPane.YES_OPTION) {
								indexSelect = table.convertRowIndexToModel(lsm.getMinSelectionIndex());
								
								node evaluation = chargeEvaluation.retourneEvaluationSelected(indexSelect);
								if (evaluation == null) return;
								new removeEvaluation(evaluation);
								
								new recupeNodeBaseEvaluations();
								model.addOrUpdate();
								table.setModel(model);	
						 	}
					 	}
					}
				}
			});
	 
	btnRenommeFichierAnalyse.addActionListener(e -> dupliquerEvaluationSelectionnee());
	 
	/**
	 * Renommer une évaluation sélectionnée.
	 */
	btnRenommerEvaluation.addActionListener(e -> modifierEvaluationSelectionnee());
	
}


}
