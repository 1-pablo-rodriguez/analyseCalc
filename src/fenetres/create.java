package fenetres;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import javax.swing.JTree;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.SplitPaneUI;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import javax.swing.text.JTextComponent;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;
import javax.swing.tree.TreeSelectionModel;

import actions.actAPropos;
import actions.actAbout;
import actions.actAfficheInformationFichierAnalyse;
import actions.actAttribut;
import actions.actCollapseAll;
import actions.actCollapseNode;
import actions.actDocumentation;
import actions.actDeleteNode;
import actions.actDownNode;
import actions.actEvalueFalse;
import actions.actEvalueTrue;
import actions.actEvaluer;
import actions.actEvaluerTousEnfantsFalse;
import actions.actEvaluerTousEnfantsTrue;
import actions.actExit;
import actions.actExpandAll;
import actions.actExpandNode;
import actions.actNewFichierAnalyse;
import actions.actNodeFichier;
import actions.actOpen;
import actions.actOpenBaseEvaluation;
import actions.actSave;
import actions.actSaveAs;
import actions.actSaveEvaluation;
import actions.actSetting;
import actions.actTitre1;
import actions.actTitre2;
import actions.actTitre3;
import actions.actTotalPoint;
import actions.actTotalPointNode;
import actions.actUpNode;
import calc.commandes;
import evaluer.GroupesPoints;
import evaluer.PointsPlus;
import menu.CreatePopupMenu;
import net.miginfocom.swing.MigLayout;
import xml.node;



/**
 * analyseCalc
 * @author pabr6
 *
 */
public final class create extends JFrame {

	private static final long serialVersionUID = 1L;
	// les éléments de create
	 private static JTree tree = new JTree();
	 private static afficheText textNodeSelect = new afficheText();
	 private JToolBar toolBarPrincipal;
	 private JMenuBar menuBar = new JMenuBar();
	 private static JButton buttonEvaluate;
	 private static JToggleButton tglbtnTousLesNodes;
	 private static JScrollPane ScrollPaneTableBouton = new JScrollPane( );
	 private static JScrollBar verticalScrollBar = ScrollPaneTableBouton.getVerticalScrollBar();
	 private static JLabel lblInfo = new JLabel("Fichier d'analyse");
	 private JPanel panelDroiteBoutons= new JPanel();
	 public static boolean isDispose = true;
	 
	 private static create instance;

	 static {
		tree.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
		tree.addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				afficherMenuAuClic(e);
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				afficherMenuAuClic(e);
			}

			@Override
			public void mouseClicked(MouseEvent e) {
				if (!SwingUtilities.isLeftMouseButton(e) || e.isPopupTrigger()) return;
				TreePath chemin = tree.getPathForLocation(e.getX(), e.getY());
				if (chemin == null || !chemin.equals(tree.getSelectionPath())) return;
				afficherNoeudSelectionne();
				if (chemin.getLastPathComponent() instanceof DefaultMutableTreeNode selection
					&& selection.getUserObject() instanceof node nod && node.NOM_GROUPE_POINTS.equals(nod.getNameNode())) {
					if (e.getClickCount() == 2) editerGroupePoints();
					return;
				}
				if (chemin.getLastPathComponent() instanceof DefaultMutableTreeNode selection
						&& selection.getUserObject() instanceof node nod && PointsPlus.NOM.equals(nod.getNameNode())) {
					if (e.getClickCount() == 2) editerPointsPlus();
					return;
				}
				if (chemin.getLastPathComponent() instanceof DefaultMutableTreeNode selection
						&& selection.getUserObject() instanceof node nod && node.estNomCommentaire(nod.getNameNode())) {
					if (e.getClickCount() == 2) modifierCommentaire(nod);
					return;
				}
				if (tree.isCollapsed(chemin)) tree.expandPath(chemin);
				else tree.collapsePath(chemin);
			}
		});

		String actionMenu = "menuContextuelArbre";
		tree.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_CONTEXT_MENU, 0), actionMenu);
		tree.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_F10, InputEvent.SHIFT_DOWN_MASK), actionMenu);
		tree.getActionMap().put(actionMenu, new AbstractAction() {
			@Override
			public void actionPerformed(ActionEvent e) {
				Rectangle position = tree.getPathBounds(tree.getSelectionPath());
				if (position != null) afficherMenuArbre(position.x, position.y + position.height);
			}
		});

		installerRaccourci(new actTitre1());
		installerRaccourci(new actTitre2());
		installerRaccourci(new actTitre3());
		installerRaccourci(new actUpNode());
		installerRaccourci(new actDownNode());
		installerRaccourci(new actDeleteNode(), JComponent.WHEN_FOCUSED);
	 }

	private static void installerRaccourci(Action action) {
		installerRaccourci(action, JComponent.WHEN_IN_FOCUSED_WINDOW);
	}

	private static void installerRaccourci(Action action, int conditionFocus) {
		KeyStroke raccourci = (KeyStroke) action.getValue(Action.ACCELERATOR_KEY);
		tree.getInputMap(conditionFocus).put(raccourci, raccourci);
		tree.getActionMap().put(raccourci, action);
	}
   
	/**
	 * Create the application.
	 */
	public create() {
		try {
			initialize();
		} catch (UnsupportedLookAndFeelException e) {
			e.printStackTrace();
		}
		setVisible(true);
	}
	
	public static create getInstance() {
        if (isDispose) {
            instance = new create();
        }
        instance.setVisible(true);
        lectureFichierDejaCharger();
        refreshLabelInfo();
        positionScrollDebut();
        isDispose = false;
        return instance;
    }
	
	/**
	 * Ferme la fenêtre et quitte.
	 */
	public static void fermeCreate() {
		if(!isDispose) {
			isDispose=true;
			instance.dispose();
		}
	}
	

	/**
	 * Initialize the contents of the frame.
	 * @throws UnsupportedLookAndFeelException 
	 */
	private void initialize() throws UnsupportedLookAndFeelException {
		
		setBackground(new Color(255, 255, 255));
		setSize(1200,800);
		int screenWidth = (int) java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().getWidth();
		int screenHeight = (int) java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().getHeight();
		setLocation(( (screenWidth) - getWidth()) / 2, (screenHeight - getHeight()) / 2);

		setLocationRelativeTo( null );
		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		
		ImageIcon img = new ImageIcon(mainApp.class.getResource("/resources/evalcalc.png"));
		setTitle(commandes.Titre + " - " + commandes.version + " " + commandes.branch);
		setIconImage(img.getImage());
		
		// Construction et injection de la barre de menu
		setJMenuBar( this.createMenuBar() );
		
		// coloration et nombre de ligne de l'arbre
		tree.setBackground(new Color(255, 255, 255));
		tree.setVisibleRowCount(30);
		
		// Ajoute le menu contextuel de la tree
		tree.setComponentPopupMenu(null);

		this.createToolBar();
		
		FlowLayout layout = new FlowLayout(FlowLayout.LEFT);
        toolBarPrincipal.setLayout(layout);
		getContentPane().add(toolBarPrincipal,BorderLayout.NORTH);
		
       //this.CreatePopupMenu(null);
 
       JPanel panelLeft = new JPanel();
       panelLeft.setLayout(new BorderLayout());
       
       JPanel panelNorth = new JPanel();
       panelNorth.setLayout(new GridLayout(2,1,0,0));
       
       JScrollPane leftScrollPane = new JScrollPane( );
       leftScrollPane.setPreferredSize( new Dimension(400, 0) );
       
       JLabel lblNewLabel = new JLabel("");
       lblNewLabel.setIcon(new ImageIcon(create.class.getResource("/resources/accueil fichier anlyse.png")));
       panelNorth.add(lblNewLabel);
       lblInfo.setFont(new Font("Tahoma", Font.BOLD, 12));
       
       panelNorth.add(lblInfo);
       
       panelLeft.add(panelNorth,BorderLayout.NORTH);
       
       panelLeft.add(leftScrollPane,BorderLayout.CENTER);
       
       JScrollPane rightScrollPane = new JScrollPane();

       textNodeSelect.setBackground(Color.LIGHT_GRAY);
       textNodeSelect.setBackground(Color.LIGHT_GRAY);

	    // Récupère la police actuelle et change juste la taille
	    Font current = textNodeSelect.getFont();
	    textNodeSelect.setFont(current.deriveFont((float) 20)); // 20pt

	    ScrollPaneTableBouton = new JScrollPane( );
	   	panelDroiteBoutons.setBackground(Color.LIGHT_GRAY);
	
	   	panelDroiteBoutons.setBorder(null);
		panelDroiteBoutons.setLayout(new MigLayout("", "[40px:n,fill][40px:n,fill][40px:n,fill][40px:n,fill][40px:n,fill][40px:n,fill]", "[20px][40px][40px][60px][60px][60px][60px][60px][60px][60px][60px][60px][60px]"));
		   
	   	rightScrollPane.setViewportView(panelDroiteBoutons);
	   	ScrollPaneTableBouton.setViewportView(textNodeSelect);
	   	
	   	JSplitPane splitPane2 = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, rightScrollPane, ScrollPaneTableBouton );
	    splitPane2.setBounds(10, 10, 1364, 783);
	    splitPane2.setDividerLocation(0.4);
	    splitPane2.setOneTouchExpandable(true);
	    SplitPaneUI spui = splitPane2.getUI();
	    if (spui instanceof BasicSplitPaneUI) {
	        ((BasicSplitPaneUI) spui).getDivider().addMouseListener(new MouseAdapter() {
	            @Override
	            public void mouseClicked(MouseEvent arg0) {
	                if (arg0.getClickCount() == 2) {
	             	   Dimension size1 = rightScrollPane.getPreferredSize();
	                    int dividerLocation = splitPane2.getOrientation() == JSplitPane.HORIZONTAL_SPLIT ?
	                            size1.width : size1.height;
	                    splitPane2.setDividerLocation(dividerLocation);
	                }
	            }
	        });
	    }
    
	    JSplitPane splitPane1 = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelLeft, splitPane2 );
	    splitPane1.setBounds(10, 10, 1364, 783); //10, 10, 1364, 783
	    splitPane1.setDividerLocation(0.25);
	   
	
	    leftScrollPane.setViewportView(tree);
	    tree.setFont(new Font("Tahoma", Font.PLAIN, 16));
	    
	    getContentPane().add(splitPane1, BorderLayout.CENTER);
	       
	    if(commandes.fichierAnalyseValide) {
	    	tree.setVisible(true);
	    	constructionTree(); 
	    }else {
	    	tree.setVisible(false);
	    }

	   this.setExtendedState(MAXIMIZED_BOTH);
	   rightScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
	   
	   positionScrollDebut();
	   ListenerAction();

       
	}
	
	
	/**
	 * Gestion de la fermeture de la fenêtre.
	 */
	private void ListenerAction() {
		/**
		 * Fermeture de la fenêtre.
		 */
		addWindowListener(new java.awt.event.WindowAdapter() {
		    @Override
		    public void windowClosing(java.awt.event.WindowEvent windowEvent) {
		    	 new actExit().actionPerformed(null);
		    }
		});
		
		
	}
	
	
//	/**
//	 * Création du menu contextuel du tree
//	 * @return
//	 */
//	private void CreatePopupMenu2(node nod) {
//		
//		if(nod!=null) {
//			
//			boolean nodeSetting = false;
//			boolean nodeFormatageDirectePasDeTitrePasAddMenu = false;
//			
//			
//			node nodStyleParent = nod.retourneParentAyantLAttribut("style:name");
//			if(nodStyleParent!=null) {
//				String nomDuStle = nodStyleParent.getAttributs().get("style:name");
//				Pattern p = Pattern.compile("^P[0-9]{1,}$|^T[0-9]{1,}$");
//				Matcher m = p.matcher(nomDuStle);
//				if(m.find()) {
//					nodeFormatageDirectePasDeTitrePasAddMenu = true;
//				}
//			}
//			
//			
//			
//			//Menu Evaluer
//			JMenu mnEvaluer = new JMenu("Evaluer");
//			mnEvaluer.add(new actEvalueTrue());
//			mnEvaluer.add(new actEvalueFalse());
//			
//			//Menu arbre
//			JMenu mnManageTree = new JMenu("Arbre");
//			mnManageTree.add(new actUpNode());
//			mnManageTree.add(new actDownNode());
//			mnManageTree.addSeparator();
//			mnManageTree.add(new actExpandAll());
//			mnManageTree.add(new actExpandNode());
//			mnManageTree.addSeparator();
//			mnManageTree.add(new actCollapseAll());
//			mnManageTree.add(new actCollapseNode());
//			
//			//Menu Saut niveau >1
//			JMenu mnSaut = new JMenu("Saut de ligne avant");
//			mnSaut.setIcon( new ImageIcon(create.class.getResource("/resources/sautmini.png")));
//			mnSaut.add(new actsauttrue());
//			mnSaut.add(new actsautfalse());
//			
//			//Menu saut niveau = 1
//			//Menu Saut
//			JMenu mnSautNiveau1 = new JMenu("Saut de ligne avant");
//			mnSautNiveau1.setIcon( new ImageIcon(create.class.getResource("/resources/sautmini.png")));
//			mnSautNiveau1.add(new actsauttrue());
//			mnSautNiveau1.add(new actsautfalse());
//			
//			
//			//Menu Titre niveau > 1
//			JMenu mnTitre = new JMenu("Titre");
//			mnTitre.setIcon( new ImageIcon(create.class.getResource("/resources/titremini.png")));
//			mnTitre.add(new actTitrePrincipal());
//			mnTitre.add(new actTitre1());
//			mnTitre.add(new actTitre2());
//			mnTitre.add(new actTitre3());
//			mnTitre.addSeparator();
//			mnTitre.add(new actSupprimeTitre());
//			
//			//Menu Titre niveau = 1
//			JMenu mnTitreNiveau1 = new JMenu("Titre");
//			mnTitreNiveau1.setIcon( new ImageIcon(create.class.getResource("/resources/titremini.png")));
//			mnTitreNiveau1.add(new actTitrePrincipal());
//			mnTitreNiveau1.add(new actTitre1());
//			mnTitreNiveau1.add(new actTitre2());
//			mnTitreNiveau1.add(new actTitre3());
//			mnTitreNiveau1.addSeparator();
//			mnTitreNiveau1.add(new actSupprimeTitre());
//			
//			//Menu ajoute un lien de menu niveau 1 
//			JMenu mnAddMenuNiveau1= new JMenu("Lien"); //addMenu
//			mnAddMenuNiveau1.setIcon( new ImageIcon(create.class.getResource("/resources/addmenumini.png")));
//			mnAddMenuNiveau1.add(new actAddMenuTrue());
//			mnAddMenuNiveau1.add(new actAddMenuFalse());
//			
//			//Menu ajoute un lien de menu niveau sup 1
//			JMenu mnAddMenuNiveauSup1= new JMenu("Lien"); //addMenu
//			mnAddMenuNiveauSup1.setIcon( new ImageIcon(create.class.getResource("/resources/addmenumini.png")));
//			mnAddMenuNiveauSup1.add(new actAddMenuTrue());
//			mnAddMenuNiveauSup1.add(new actAddMenuFalse());
//
//			
//			//Menu Evaluer présence d'un nodeAC pour les nodes de niveau > 1
//			JMenu mnEvalNameNode = new JMenu("Evaluer la présence du nodeAC");
//			mnEvalNameNode.setIcon(new ImageIcon(create.class.getResource("/resources/evalnodemini.png")));
//			mnEvalNameNode.add(new actEvalNameNodeOui());
//			mnEvalNameNode.add(new actEvalNameNodeNon());
//
//			
//			//Menu evalNamePage (pour les nodes page)
//			JMenu mnEvalNamePage = new JMenu("Evaluer le nom de la page");
//			mnEvalNamePage.setIcon(new ImageIcon(create.class.getResource("/resources/evalnamepagemini.png")));
//			mnEvalNamePage.add(new actEvalNamePageOui());
//			mnEvalNamePage.add(new actEvalNamePageNon());
//
//			
//			//Menu Représentation dans le feedback
//			JMenu mnPourFeedback = new JMenu("Pour représentation feedback");
//			mnPourFeedback.add(mnSaut);
//			if(!nodeFormatageDirectePasDeTitrePasAddMenu) {
//				mnPourFeedback.addSeparator();
//				mnPourFeedback.add(mnTitre);
//				mnPourFeedback.addSeparator();
//				mnPourFeedback.add(mnAddMenuNiveauSup1);
//			}
//			
//			
//			//***************************
//			//** Menu nodeAC niveau = 1 ***
//			//***************************
//			JMenu mnNiveau1 = new JMenu("Attributs aW, niveau 1 ");
//			mnNiveau1.setIcon( new ImageIcon(create.class.getResource("/resources/attributanalysewritermini.png")));
//			mnNiveau1.add(new actCoefficient());
//			mnNiveau1.addSeparator();
//			mnNiveau1.add(mnSautNiveau1);
//			mnNiveau1.addSeparator();
//			mnNiveau1.add(mnTitreNiveau1);
//			mnNiveau1.addSeparator();
//			mnNiveau1.add(mnAddMenuNiveau1);
//			
//
//
//			//*********************************************
//			//** La popupMenu qui s'affiche sur le tree ***
//			//*********************************************
//			JPopupMenu mnPopupTree = new JPopupMenu();
//			if(!nodeSetting) {
//				mnPopupTree.add(mnEvaluer);
//			}
//			if(nod.getLevel()==1 ) {
//				mnPopupTree.addSeparator();
//				mnPopupTree.add(mnNiveau1);
//			}
//			
//			//Pour les nodes de niveau supérieur à 1
//			if(nod.getLevel()>1 ) {
//				mnPopupTree.addSeparator();
//				mnPopupTree.add(mnPourFeedback);
//				mnPopupTree.addSeparator();
//				mnPopupTree.add(new actAttribut());
//			}
//			
//			
//			mnPopupTree.addSeparator();
//			mnPopupTree.add(mnManageTree);
//			mnPopupTree.addSeparator();
//			mnPopupTree.add(new actDeleteNode());
//
//			
//			tree.setComponentPopupMenu(mnPopupTree);
//		}		
//	}
	
	

	
	/* Methode de construction de la barre de menu */
	private JMenuBar createMenuBar() {

       // La barre de menu à proprement parler
       menuBar = new JMenuBar();

       // Définition du menu déroulant "File" et de son contenu
       JMenu mnuFile = new JMenu( "Fichier" );
       mnuFile.setMnemonic( 'F' );

       /*JMenuItem mnuNewFile =*/
       mnuFile.add( new actOpen() );
       mnuFile.add( new actNewFichierAnalyse() );
       mnuFile.addSeparator();
       mnuFile.add( new actSave() );
       mnuFile.add( new actSaveAs() );
       mnuFile.addSeparator();
       mnuFile.add( new actExit() );
       
       menuBar.add(mnuFile);
       
       // Définition du menu déroulant "Edit" et de son contenu
       JMenu mnuEdit = new JMenu( "Edition" );
       mnuEdit.setMnemonic( 'E' );
      
       menuBar.add(mnuEdit);
       
       JMenu mnAffiche = new JMenu("Affichage");
       menuBar.add(mnAffiche);
       

       
       // Définition du menu Node
       JMenu mnNode = new JMenu("Modifier");
       mnNode.add( new actNodeFichier() );
       mnNode.addSeparator();
       menuBar.add(mnNode);
		
		//Menu arbre
		JMenu mnManageTree = new JMenu("Arbre");
		mnManageTree.add(new actUpNode());
		mnManageTree.add(new actDownNode());
		mnManageTree.addSeparator();
		mnManageTree.add(new actExpandAll());
		mnManageTree.add(new actExpandNode());
		mnManageTree.addSeparator();
		mnManageTree.add(new actCollapseAll());
		mnManageTree.add(new actCollapseNode());
		mnNode.add(mnManageTree);
		mnNode.addSeparator();
		 
		//Définition Evaluer
	    JMenu mnEvaluer = new JMenu("Evaluer");
	    mnEvaluer.add(new actEvalueTrue());
	    mnEvaluer.add(new actEvalueFalse());
	    mnNode.add(mnEvaluer);
		
	    
       
    // Définition du menu déroulant "Création évaluation" et de son contenu
       JMenu mnuExercice = new JMenu( "Création évaluation" );
       mnuExercice.setMnemonic( 'N' );
       mnuExercice.add(new actEvaluer());
       
       menuBar.add(mnuExercice);

       // Définition du menu déroulant "Help" et de son contenu
       JMenu mnuHelp = new JMenu( "Aide" );
       mnuHelp.setMnemonic( 'H' );
       
       mnuHelp.add( new actAPropos());
       mnuHelp.add( new actDocumentation());
       
       menuBar.add( mnuHelp );
       
       return menuBar;
   }

   /* Methode de construction de la barre d'outils */
   private void createToolBar() {
	   toolBarPrincipal = new JToolBar();
       toolBarPrincipal.setFloatable(true);
       toolBarPrincipal.setRollover(true);

       toolBarPrincipal.setName("outils principaux");
       
       JButton btnChargeEvaluation = toolBarPrincipal.add( new actOpenBaseEvaluation() );
       btnChargeEvaluation.setIcon(new ImageIcon(create.class.getResource("/resources/BaseEvaluations.png")));
       btnChargeEvaluation.setHideActionText(true);
       toolBarPrincipal.add(btnChargeEvaluation);
       
       JButton btnSaveEvaluation = toolBarPrincipal.add( new actSaveEvaluation() );
       btnSaveEvaluation.setIcon(new ImageIcon(create.class.getResource("/resources/saveEvaluation.png")));
       btnSaveEvaluation.setHideActionText(true);
       toolBarPrincipal.add(btnSaveEvaluation);
       
       toolBarPrincipal.addSeparator();
       
       JButton btnNewFichierAnalyse = toolBarPrincipal.add( new actNewFichierAnalyse() );
       btnNewFichierAnalyse.setIcon(new ImageIcon(create.class.getResource("/resources/fichierODF.png")));
       btnNewFichierAnalyse.setHideActionText(true);
       toolBarPrincipal.add(btnNewFichierAnalyse);
       
       toolBarPrincipal.addSeparator();
       
       buttonEvaluate = toolBarPrincipal.add( new actEvaluer() );
       buttonEvaluate.setIcon(new ImageIcon(create.class.getResource("/resources/versevaluate.png")));
       
       toolBarPrincipal.addSeparator();
       
       JButton btnAfficheInformationFichierAnalyse = toolBarPrincipal.add( new actAfficheInformationFichierAnalyse() );

       btnAfficheInformationFichierAnalyse.setIcon(new ImageIcon(create.class.getResource("/resources/fichierAnalyseInfo.png")));
       btnAfficheInformationFichierAnalyse.setHideActionText(true);
       toolBarPrincipal.add(btnAfficheInformationFichierAnalyse);
       
       JButton btnNodeFichier = toolBarPrincipal.add( new actNodeFichier() );

       btnNodeFichier.setIcon(new ImageIcon(create.class.getResource("/resources/nodeFichier.png")));
       btnNodeFichier.setHideActionText(true);
       toolBarPrincipal.add(btnNodeFichier);
       
       JButton btnSetting = toolBarPrincipal.add( new actSetting());
       btnSetting.setIcon(new ImageIcon(create.class.getResource("/resources/setting.png")));
       toolBarPrincipal.add(btnSetting);
       
       toolBarPrincipal.addSeparator();
       
       JButton btnEvaluerTrue = toolBarPrincipal.add( new actEvalueTrue() );

       btnEvaluerTrue.setIcon(new ImageIcon(create.class.getResource("/resources/evaluertrue.png")));
       btnEvaluerTrue.setHideActionText(true);
       toolBarPrincipal.add(btnEvaluerTrue);
       
       JButton btnEvaluerFalse = toolBarPrincipal.add(new actEvalueFalse() );

       btnEvaluerFalse.setIcon(new ImageIcon(create.class.getResource("/resources/evaluerfalse.png")));
       btnEvaluerFalse.setHideActionText(true);
       toolBarPrincipal.add(btnEvaluerFalse);
       
       JButton btnEvaluerTouteLaBrancheEtLesEnfantTrue = toolBarPrincipal.add( new actEvaluerTousEnfantsTrue() );

       btnEvaluerTouteLaBrancheEtLesEnfantTrue.setIcon(new ImageIcon(create.class.getResource("/resources/evaluertouslesenfants.png")));
       btnEvaluerTouteLaBrancheEtLesEnfantTrue.setHideActionText(true);
       toolBarPrincipal.add(btnEvaluerTouteLaBrancheEtLesEnfantTrue);
       
       JButton btnEvaluerTouteLaBrancheEtLesEnfantFalse = toolBarPrincipal.add( new actEvaluerTousEnfantsFalse() );

       btnEvaluerTouteLaBrancheEtLesEnfantFalse.setIcon(new ImageIcon(create.class.getResource("/resources/evaluertouslesenfantsfaux.png")));
       btnEvaluerTouteLaBrancheEtLesEnfantTrue.setHideActionText(true);
       toolBarPrincipal.add(btnEvaluerTouteLaBrancheEtLesEnfantFalse);
       
       toolBarPrincipal.addSeparator();
       
       
       JButton btnAttribut = new JButton(new actAttribut());
       btnAttribut.setText("");
       btnAttribut.setIcon(new ImageIcon(create.class.getResource("/resources/attribut.png")));
       toolBarPrincipal.add(btnAttribut);
       
       toolBarPrincipal.addSeparator();
       
       JButton btnTotalPoint = new JButton(new actTotalPoint());

       btnTotalPoint.setText("");
       btnTotalPoint.setIcon(new ImageIcon(create.class.getResource("/resources/totalpoint.png")));
       toolBarPrincipal.add(btnTotalPoint);
       
       JButton btnTotalPointNode = toolBarPrincipal.add( new actTotalPointNode() );
       btnTotalPointNode.setIcon(new ImageIcon(create.class.getResource("/resources/totalpointnode.png")));
       btnTotalPointNode.setHideActionText(true);
       toolBarPrincipal.add(btnTotalPointNode);
       
       toolBarPrincipal.addSeparator();
	   
       JButton btnAbout =  toolBarPrincipal.add( new actAbout() );
       btnAbout.setIcon(new ImageIcon(create.class.getResource("/resources/apropos.png")));
       if(commandes.newVersion)  btnAbout.setIcon(new ImageIcon(create.class.getResource("/resources/apropos_new.png")));
       btnAbout.setHideActionText( true );
       toolBarPrincipal.add(btnAbout);
       
       
       JButton btnNewButton = toolBarPrincipal.add( new actDocumentation());
       btnNewButton.setIcon(new ImageIcon(create.class.getResource("/resources/documentation.png")));
       btnNewButton.setHideActionText(true);
       toolBarPrincipal.add(btnNewButton);
       
       toolBarPrincipal.addSeparator();
       
       JButton buttonExit = toolBarPrincipal.add( new actExit() );

       buttonExit.setHideActionText( true );


   }



   

  
   public void closeWindows() {
	   if(JOptionPane.showConfirmDialog(null,"Voulez-vous quitter analyseWriter?", "Quitter", JOptionPane.YES_NO_OPTION,JOptionPane.QUESTION_MESSAGE)==JOptionPane.YES_OPTION) {
		   isDispose=true;
		   dispose();
		}
   }
   
   public void closeDirectlyWindows() {
	   isDispose=true;
	   this.dispose();
   }
   

   
   
   /** 
    * Construction du Tree avec le nodeAC sujet.
	*/
	public static void constructionTree() {
		
		
	    DefaultMutableTreeNode root = null;
	    
	    commandes.tree.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
	    commandes.tree.setExpandsSelectedPaths(true);
	    commandes.tree.setInvokesStopCellEditing(true);
	    
	    tree.setExpandsSelectedPaths(true);
	    tree.setInvokesStopCellEditing(true);

	    //Construction si c'est un fichier d'analyse
	    if(commandes.sujet.getNameNode().equals("classeur")) {
	    	root = new DefaultMutableTreeNode(commandes.sujet,true);
	    	root = addNodeMutable(commandes.sujet, root);
    
		    commandes.tree = new JTree(root);
		    
		    DefaultTreeCellRenderer cellRenderer = (DefaultTreeCellRenderer) commandes.tree.getCellRenderer();
	
		    
		    cellRenderer.setOpenIcon(new ImageIcon(create.class.getResource("/resources/treeOpen.png")));
		    cellRenderer.setClosedIcon(new ImageIcon(create.class.getResource("/resources/treeClose.png")));
		    cellRenderer.setLeafIcon(new ImageIcon(create.class.getResource("/resources/treeLeaf.png")));
	
		    cellRenderer.setBackgroundNonSelectionColor(new Color(255, 255, 221));
		    cellRenderer.setBackgroundSelectionColor(new Color(0, 0, 128));
		    cellRenderer.setBorderSelectionColor(Color.black);
		    cellRenderer.setTextSelectionColor(Color.white);
		    cellRenderer.setTextNonSelectionColor(Color.blue);
		    
		    
		    tree.setCellRenderer(cellRenderer);
		    
//		    tree.setCellRenderer(new MyTreeCellRenderer());
		    
		    tree.setModel(commandes.tree.getModel()) ;
	    }

	}
	
	/**
	 * Permet la construction du tree.
	 * @param nod
	 * @param parent
	 * @return
	 */
	private static DefaultMutableTreeNode addNodeMutable(node nod, DefaultMutableTreeNode parent) {
		if(nod!=null) {
			DefaultMutableTreeNode node1 = null;
			for(int i = 0 ; i < nod.getEnfants().size(); i++) {
				if(!nod.getEnfants().get(i).getNameNode().equals("settings")) {
					 node1 = new DefaultMutableTreeNode(nod.getEnfants().get(i));
					 addNodeMutable(nod.getEnfants().get(i), node1);
					 parent.add(node1);
				}
			}
		}
		return parent;
	}
	
	
	public static JTree getTree() {
		return tree;
	}
	
	
	

	public static DefaultMutableTreeNode getSelectNode() {
		return (DefaultMutableTreeNode) tree.getLastSelectedPathComponent();
	}

	public static void supprimerNoeudSelectionne() {
		DefaultMutableTreeNode selection = getSelectNode();
		if (selection == null || !(selection.getParent() instanceof DefaultMutableTreeNode parent)
				|| !(selection.getUserObject() instanceof node noeud)
				|| !(parent.getUserObject() instanceof node noeudParent)
				|| !(tree.getModel() instanceof DefaultTreeModel modele)) return;

		int indexXml = indexEnfant(noeudParent.getEnfants(), noeud);
		if (indexXml < 0) return;

		noeudParent.removeEnfant(indexXml);
		modele.removeNodeFromParent(selection);
		tree.setSelectionPath(new TreePath(parent.getPath()));
		afficherNoeudSelectionne();
	}

	public static void deplacerNoeudSelectionne(int sens) {
		DefaultMutableTreeNode selection = getSelectNode();
		if (selection == null || !(selection.getParent() instanceof DefaultMutableTreeNode parent)
				|| !(selection.getUserObject() instanceof node noeud)
				|| !(parent.getUserObject() instanceof node noeudParent)
				|| !(tree.getModel() instanceof DefaultTreeModel modele)) return;
		int destination = parent.getIndex(selection) + sens;
		if (destination < 0 || destination >= parent.getChildCount()) return;
		if (noeud.getAllNameParents().contains("setting")) {
			JOptionPane.showMessageDialog(tree, "Ce nœud ne peut pas être déplacé.",
					"Déplacement du nœud", JOptionPane.INFORMATION_MESSAGE);
			return;
		}
		DefaultMutableTreeNode voisin = (DefaultMutableTreeNode) parent.getChildAt(destination);
		List<node> enfants = noeudParent.getEnfants();
		int indexXml = indexEnfant(enfants, noeud);
		int destinationXml = indexEnfant(enfants, voisin.getUserObject());
		if (indexXml < 0 || destinationXml < 0 || indexXml == destinationXml) return;

		TreePath chemin = tree.getSelectionPath();
		Enumeration<TreePath> ouverts = tree.getExpandedDescendants(chemin);
		List<TreePath> branchesOuvertes = ouverts == null ? List.of() : Collections.list(ouverts);
		Collections.swap(enfants, indexXml, destinationXml);
		modele.removeNodeFromParent(selection);
		modele.insertNodeInto(selection, parent, destination);
		branchesOuvertes.forEach(tree::expandPath);
		tree.setSelectionPath(chemin);
		tree.scrollPathToVisible(chemin);
	}

	private static int indexEnfant(List<node> enfants, Object enfant) {
		for (int i = 0; i < enfants.size(); i++) {
			if (enfants.get(i) == enfant) return i;
		}
		return -1;
	}

	private static void afficherMenuAuClic(MouseEvent e) {
		if (!e.isPopupTrigger()) return;
		TreePath chemin = tree.getPathForLocation(e.getX(), e.getY());
		if (chemin == null) return;
		tree.setSelectionPath(chemin);
		afficherNoeudSelectionne();
		afficherMenuArbre(e.getX(), e.getY());
	}

	private static void afficherMenuArbre(int x, int y) {
		DefaultMutableTreeNode selection = getSelectNode();
		if (tree.isShowing() && selection != null && selection.getUserObject() instanceof node nod) {
			new CreatePopupMenu(nod).show(tree, x, y);
		}
	}

	private static void afficherNoeudSelectionne() {
		DefaultMutableTreeNode selection = getSelectNode();
		if (selection != null && selection.getUserObject() instanceof node nod) {
			textNodeSelect.setEditable(true);
			textNodeSelect.refreshAffichage(nod);
			textNodeSelect.setEditable(false);
		}
	}

	public static void editerGroupePoints() {
		DefaultMutableTreeNode selection = getSelectNode();
		if (selection == null || !(selection.getUserObject() instanceof node noeud)
				|| !(tree.getModel() instanceof DefaultTreeModel modele)) return;
		boolean ajout = "feuille".equals(noeud.getNameNode());
		if (!ajout && !node.NOM_GROUPE_POINTS.equals(noeud.getNameNode())) return;

		JTextField nom = new JTextField(ajout ? "" : node.decoderEntitesXML(noeud.getAttributs().getOrDefault("nom", "")), 28);
		JTextField plage = new JTextField(ajout ? "A1:A25" : noeud.getAttributs().get("plage"), 28);
		JTextField attributs = new JTextField(ajout ? "contenuCell" : noeud.getAttributs().get("attribut"), 28);
		JComboBox<String> mode = new JComboBox<>(new String[]{GroupesPoints.MODE});
		JPanel panneau = new JPanel(new GridLayout(0, 2, 8, 8));
		panneau.add(new JLabel("Nom du groupe (facultatif)"));
		panneau.add(nom);
		panneau.add(new JLabel("Plages (séparées par des points-virgules)"));
		panneau.add(plage);
		panneau.add(new JLabel("Attributs (séparés par des virgules)"));
		panneau.add(attributs);
		panneau.add(new JLabel("Mode"));
		panneau.add(mode);
		String titre = ajout ? "Ajouter un groupe de points" : "Modifier le groupe de points";
		while (JOptionPane.showConfirmDialog(tree, panneau, titre, JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
			String nouveauNom = nom.getText().strip();
			String nouvellePlage = plage.getText().strip();
			String nouveauxAttributs = attributs.getText().strip();
			String nouveauMode = (String) mode.getSelectedItem();
			try {
				GroupesPoints.verifierSyntaxe(nouvellePlage, nouveauxAttributs, nouveauMode);
			} catch (IllegalArgumentException erreur) {
				JOptionPane.showMessageDialog(tree, erreur.getMessage(), titre, JOptionPane.WARNING_MESSAGE);
				continue;
			}
			node groupe = ajout ? new node(node.NOM_GROUPE_POINTS) : noeud;
			if (nouveauNom.isEmpty()) groupe.removeAttribut("nom");
			else groupe.addAttribut("nom", nouveauNom);
			groupe.addAttribut("plage", nouvellePlage);
			groupe.addAttribut("attribut", nouveauxAttributs);
			groupe.addAttribut("mode", nouveauMode);
			if (ajout) {
				noeud.addEnfant(groupe);
				DefaultMutableTreeNode branche = new DefaultMutableTreeNode(groupe);
				modele.insertNodeInto(branche, selection, selection.getChildCount());
				TreePath chemin = new TreePath(branche.getPath());
				tree.setSelectionPath(chemin);
				tree.scrollPathToVisible(chemin);
			} else {
				modele.nodeChanged(selection);
			}
			afficherNoeudSelectionne();
			return;
		}
	}

	public static void editerPointsPlus() {
		DefaultMutableTreeNode selection = getSelectNode();
		if (selection == null || !(selection.getUserObject() instanceof node noeud)
				|| !(tree.getModel() instanceof DefaultTreeModel modele)) return;
		boolean ajout = "classeur".equals(noeud.getNameNode());
		if (!ajout && !PointsPlus.NOM.equals(noeud.getNameNode())) return;
		if (ajout && !noeud.retourneAllEnfants(PointsPlus.NOM).isEmpty()) {
			JOptionPane.showMessageDialog(tree, "Un nœud POINTSPLUS existe déjà. Sélectionnez-le pour le modifier.");
			return;
		}
		JTextField bareme = new JTextField(noeud.getAttributs().getOrDefault(PointsPlus.BAREME, "5"), 4);
		JComboBox<String> evaluer = new JComboBox<String>(new String[]{"true", "false"});
		evaluer.setSelectedItem(ajout || noeud.isEvaluer() ? "true" : "false");
		JTextArea cheminImage = new JTextArea(ajout ? "" : node.decoderEntitesXML(
				noeud.getAttributs().getOrDefault(PointsPlus.IMAGE, "")), 4, 42);
		JPanel panneau = creerPanneauPointsPlus(bareme, evaluer, cheminImage);
		while (JOptionPane.showConfirmDialog(tree, panneau, "Notation manuelle POINTSPLUS",
				JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
			String valeur;
			try {
				valeur = PointsPlus.lireBareme(bareme.getText()).toPlainString();
			} catch (IllegalArgumentException erreur) {
				JOptionPane.showMessageDialog(tree, erreur.getMessage(), "POINTSPLUS", JOptionPane.WARNING_MESSAGE);
				continue;
			}
			node manuel = ajout ? new node(PointsPlus.NOM) : noeud;
			manuel.addAttribut(PointsPlus.BAREME, valeur);
			manuel.addAttribut("evaluer", (String) evaluer.getSelectedItem());
			manuel.addAttribut(PointsPlus.IMAGE, lireCheminImage(cheminImage));
			if (ajout) {
				noeud.addEnfant(manuel);
				DefaultMutableTreeNode branche = new DefaultMutableTreeNode(manuel);
				modele.insertNodeInto(branche, selection, selection.getChildCount());
				TreePath chemin = new TreePath(branche.getPath());
				tree.setSelectionPath(chemin);
				tree.scrollPathToVisible(chemin);
			} else {
				modele.nodeChanged(selection);
			}
			afficherNoeudSelectionne();
			return;
		}
	}

	private static JPanel creerPanneauPointsPlus(JTextField bareme, JComboBox<String> evaluer, JTextArea cheminImage) {
		cheminImage.setFont(bareme.getFont());
		cheminImage.setLineWrap(true);
		cheminImage.setWrapStyleWord(false);
		cheminImage.setMargin(new Insets(5, 6, 5, 6));
		cheminImage.setCaretPosition(0);
		evaluer.setPrototypeDisplayValue("false");

		JPanel panneau = new JPanel(new MigLayout("insets 10 12 10 12, wrap 2",
				"[left]16[grow, left]", "[]8[]12[]5[]"));
		JLabel labelBareme = new JLabel("Barème POINTSPLUS");
		labelBareme.setLabelFor(bareme);
		panneau.add(labelBareme);
		panneau.add(bareme, "w pref!");
		JLabel labelEvaluer = new JLabel("Évaluer");
		labelEvaluer.setLabelFor(evaluer);
		panneau.add(labelEvaluer);
		panneau.add(evaluer, "w pref!");
		JLabel labelImage = new JLabel("Image PNG (facultative)");
		labelImage.setLabelFor(cheminImage);
		panneau.add(labelImage);
		panneau.add(creerBoutonChoisirImagePng(cheminImage), "alignx right");
		JScrollPane defilementImage = new JScrollPane(cheminImage,
				JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		panneau.add(defilementImage, "span 2, growx");
		return panneau;
	}

	private static JPanel creerPanneauImagePng(JTextField cheminImage) {
		JPanel panneauImage = new JPanel(new BorderLayout(6, 0));
		panneauImage.add(cheminImage, BorderLayout.CENTER);
		panneauImage.add(creerBoutonChoisirImagePng(cheminImage), BorderLayout.EAST);
		return panneauImage;
	}

	private static String lireCheminImage(JTextComponent cheminImage) {
		return cheminImage.getText().replace("\r", "").replace("\n", "").strip();
	}

	private static JButton creerBoutonChoisirImagePng(JTextComponent cheminImage) {
		JButton choisirImage = new JButton("Parcourir…");
		choisirImage.addActionListener(e -> {
			JFileChooser choix = new JFileChooser();
			choix.setDialogTitle("Choisir une image PNG");
			choix.setFileFilter(new FileNameExtensionFilter("Images PNG (*.png)", "png"));
			choix.setAcceptAllFileFilterUsed(false);
			choix.setFileSelectionMode(JFileChooser.FILES_ONLY);
			String chemin = lireCheminImage(cheminImage);
			if (!chemin.isBlank()) choix.setSelectedFile(new File(chemin));
			if (choix.showOpenDialog(cheminImage) == JFileChooser.APPROVE_OPTION) {
				cheminImage.setText(choix.getSelectedFile().getAbsolutePath());
				if (cheminImage instanceof JTextArea) cheminImage.setCaretPosition(0);
			}
		});
		return choisirImage;
	}

	private static void modifierCommentaire(node commentaire) {
		JTextArea champ = new JTextArea(commentaire.lireTexteCommentaire(), 8, 42);
		champ.setLineWrap(true);
		champ.setWrapStyleWord(true);
		boolean communication = "communication".equals(commentaire.getNameNode());
		JComboBox<String> evaluer = new JComboBox<String>(new String[]{"true", "false"});
		evaluer.setSelectedItem(Boolean.toString(commentaire.isEvaluer()));
		JComboBox<String> affichageImage = new JComboBox<String>(new String[]{"true", "false"});
		affichageImage.setSelectedItem(Boolean.toString(Boolean.parseBoolean(commentaire.getAttributs().get("affichageimage"))));
		JTextField cheminImage = new JTextField(node.decoderEntitesXML(
				commentaire.getAttributs().getOrDefault("image", "")), 28);
		JPanel panneau = new JPanel(new BorderLayout(0, 8));
		panneau.add(new JScrollPane(champ), BorderLayout.CENTER);
		if (communication) {
			JPanel options = new JPanel(new GridLayout(0, 2, 8, 8));
			options.add(new JLabel("Évaluer"));
			options.add(evaluer);
			options.add(new JLabel("Affichage de l'image"));
			options.add(affichageImage);
			options.add(new JLabel("Image PNG"));
			options.add(creerPanneauImagePng(cheminImage));
			panneau.add(options, BorderLayout.SOUTH);
		}
		String[] boutons = {"Valider", "Supprimer le texte", "Annuler"};
		int choix = JOptionPane.showOptionDialog(tree, panneau, communication ? "Communication" : "Commentaire",
			JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, boutons, boutons[0]);
		if (choix != 0 && choix != 1) return;

		commentaire.enregistrerTexteCommentaire(choix == 0 ? champ.getText() : "");
		if (choix == 0 && communication) {
			commentaire.addAttribut("evaluer", (String) evaluer.getSelectedItem());
			commentaire.addAttribut("affichageimage", (String) affichageImage.getSelectedItem());
			commentaire.addAttribut("image", cheminImage.getText().strip());
		}
		DefaultMutableTreeNode selection = getSelectNode();
		if (selection != null && selection.getUserObject() == commentaire
				&& tree.getModel() instanceof DefaultTreeModel modele) {
			modele.nodeChanged(selection);
		}
		afficherNoeudSelectionne();
	}

	public static afficheText getTextNodeSelect() {
		return textNodeSelect;
	}

	
	
	public static JToggleButton getTglbtnTousLesNodes() {
		return tglbtnTousLesNodes;
	}
	
	 public static JButton getButtonEvaluate() {
		return buttonEvaluate;
	}

	public static void expandAll() {
		Enumeration<?> topLevelNodes = ((TreeNode) tree.getModel().getRoot()).children();
		while(topLevelNodes.hasMoreElements()) {
			DefaultMutableTreeNode N = (DefaultMutableTreeNode) topLevelNodes.nextElement();
			tree.expandPath(new TreePath(N.getPath()));
			expandNode( N);
		}
	}
	
	public static void collapseAll() {
		Enumeration<?> topLevelNodes = ((TreeNode) tree.getModel().getRoot()).children();
		while(topLevelNodes.hasMoreElements()) {
			DefaultMutableTreeNode N = (DefaultMutableTreeNode) topLevelNodes.nextElement();
			tree.collapsePath(new TreePath(N.getPath()));
			collapseNode(N);
		}
	}
	
	public static void expandNode(DefaultMutableTreeNode N) {
		Enumeration<?> topLevelNodes = ((TreeNode) N).children();
		while(topLevelNodes.hasMoreElements()) {
			DefaultMutableTreeNode N1 = (DefaultMutableTreeNode) topLevelNodes.nextElement();
			tree.expandPath(new TreePath(N1.getPath()));
			expandNode(N1);
		}
	}
	
	public static void collapseNode(DefaultMutableTreeNode N) {
		Enumeration<?> topLevelNodes = ((TreeNode) N).children();
		while(topLevelNodes.hasMoreElements()) {
			DefaultMutableTreeNode N1 = (DefaultMutableTreeNode) topLevelNodes.nextElement();
			tree.collapsePath(new TreePath(N1.getPath()));
			collapseNode( N1 );
		}
		tree.collapsePath(new TreePath(N.getPath()));
	}
	
	
	public static void positionScrollDebut() {
		// Positionne le curseur au début du texte pour que le JScrollPane affiche le haut
        SwingUtilities.invokeLater(() -> {
        	textNodeSelect.setCaretPosition(0);
            verticalScrollBar.setValue(verticalScrollBar.getMinimum());
        });
	}
	
	
	/**
	 * Lecture du fichier déjà chargé.</br>
	 */
	private static void lectureFichierDejaCharger() {
		if(commandes.fichierAnalyseValide) {
			tree.setVisible(true);
       		fenetres.create.constructionTree();
      		fenetres.create.getTextNodeSelect().afficheChargementFichierAnalyse();
      		fenetres.create.getButtonEvaluate().setEnabled(true);
      		fenetres.create.getTextNodeSelect().afficheChargementFichierAnalyse();      		
		}else {
       		fenetres.create.getTextNodeSelect().setContentType("text/plain");
       	}
	}
	
	
	/**
	 * Rafraichi le label info contenant le nm du fichier d'analyse.
	 */
	private static void refreshLabelInfo() {
	    //Mise à jour du label info
        if(commandes.sujet.getAttributs().get("analysis_filename")!=null) {
        	lblInfo.setText(commandes.sujet.getAttributs().get("analysis_filename"));
        }else {
        	 lblInfo.setText("fichier d'analyse");
        }
	}
	

	
}


