package fenetres;

import java.awt.Color;
import java.awt.Font;
import java.awt.SystemColor;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.nio.file.Paths;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

import actions.actExit;
import baseEvaluation.CreerBaseParDefautEvaluation;
import baseEvaluation.recupeNodeBaseEvaluations;
import baseEvaluation.validatorBaseEvaluation;
import baseListesEtudiants.CreerBaseParDefautListesEtudiants;
import onLine.verificationNewVersion;
import calc.*;

public class mainApp extends JFrame {

	 
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
		public static boolean isDispose = true;
		private static JButton btnCreate;
		private static JButton actCharge;
		private static mainApp instance;
		
		/**
		 * Launch the application.
		 */
		public static void main(String[] args) {
			getInstance();
		}

		/**
		 * Create the application.
		 */
		public static mainApp getInstance() {
	        if (isDispose) {
	            instance = new mainApp();
	        }
	        instance.setVisible(true);
	        isDispose=false;
	        return instance;
	    }
		
		public  static void ferme() {
			if(!isDispose) {
				isDispose=true;
				instance.dispose();
			}
		}

		/**
		 * Initialize the contents of the frame.
		 */
		public mainApp() {

			// Configurer l'arrière-plan et la taille de la police des tooltips globalement
	        UIManager.put("ToolTip.background", Color.YELLOW);
	        UIManager.put("ToolTip.font", new Font("SansSerif", Font.BOLD, 14));
	        UIManager.put("ToolTip.initialDelay", 500);  // Délai avant d'afficher le tooltip (500 ms)
	        UIManager.put("ToolTip.dismissDelay", 9000); // Durée d'affichage du tooltip (8 500 ms)
			
	        try {
				new verificationNewVersion();
			}catch (Exception e) {
				System.out.println("Pas de connexion internet.");
			}
	        
			Boolean LaBaseEvaluationsExiste = false;
			Boolean LabaseListesEtudiantsExiste = false;
			
			try {
				LaBaseEvaluationsExiste = new CreerBaseParDefautEvaluation().isExist();
				LabaseListesEtudiantsExiste = new CreerBaseParDefautListesEtudiants().isExist();
				if(!LaBaseEvaluationsExiste) {
					String message = "";
					if(!LaBaseEvaluationsExiste) message = message + "<html>Une nouvelle base des évaluation a été créée.</p>"
							+ "<p>La base se trouve dans le dossier de l'application.</p></html>";
					if (!message.isEmpty()) {
					    JOptionPane.showMessageDialog(null, message, "Message", JOptionPane.INFORMATION_MESSAGE);
					}
				}
			} catch (IOException e) {
				System.out.println("Problème au moment du charge de la base d'évaluation.");
				e.printStackTrace();
			}

			setResizable(false);
			setTitle(calc.commandes.Titre + " - " +calc.commandes.version + " "+ calc.commandes.branch);
			setBounds(100, 100, 530, 420);
			int screenWidth = (int) java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().getWidth();
			int screenHeight = (int) java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().getHeight();
			setLocation(( (screenWidth) - getWidth()) / 2, (screenHeight - getHeight()) / 2);
			
			setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
			getContentPane().setLayout(null);
			ImageIcon img = new ImageIcon(mainApp.class.getResource("/resources/evalcalc.png"));
			setIconImage(img.getImage());
			
			btnCreate = new JButton("Créer ou modifier un fichier d'analyse");
			btnCreate.setHorizontalAlignment(SwingConstants.LEFT);
			btnCreate.setIcon(new ImageIcon(mainApp.class.getResource("/resources/fichierAnalyseModif.png")));
			btnCreate.setFont(new Font("Arial", Font.BOLD, 16));
				
			btnCreate.setBounds(10, 208, 494, 60);
			getContentPane().add(btnCreate);
			
			actCharge = new JButton("Evaluer les fichiers des étudiants");
			if(!LabaseListesEtudiantsExiste) actCharge.setText("Evaluer les fichiers des étudiants*");
			actCharge.setHorizontalAlignment(SwingConstants.LEFT);
			actCharge.setIcon(new ImageIcon(mainApp.class.getResource("/resources/evaluate.png")));
			actCharge.setBackground(SystemColor.inactiveCaption);
			actCharge.setFont(new Font("Arial", Font.BOLD, 16));
			actCharge.setBounds(10, 137, 494, 60);
			getContentPane().add(actCharge);
			if(LaBaseEvaluationsExiste) {
				actCharge.setEnabled(!validatorBaseEvaluation.isVide());
			}else {
				actCharge.setEnabled(LaBaseEvaluationsExiste);
			}
			
			
			JLabel lblNewLabel = new JLabel();
			lblNewLabel.setIcon(new ImageIcon(mainApp.class.getResource("/resources/accueilanalysecalc.png")));
			if(calc.commandes.newVersion) {
				lblNewLabel.setIcon(new ImageIcon(getClass().getResource("/resources/accueil_new_version.png")));
			}
			lblNewLabel.setHorizontalAlignment(SwingConstants.LEFT);
			lblNewLabel.setFont(new Font("Pacifico", Font.PLAIN, 26));
			lblNewLabel.setBounds(0, 0, 514, 126);
			getContentPane().add(lblNewLabel);
			
			JButton btnNewButton = new JButton("Version & Documentation");
			btnNewButton.setHorizontalAlignment(SwingConstants.LEFT);
			btnNewButton.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					about.getInstance();
				}
			});
			btnNewButton.setFont(new Font("Arial", Font.PLAIN, 14));
			btnNewButton.setIcon(new ImageIcon(mainApp.class.getResource("/resources/apropos.png")));
			btnNewButton.setBounds(10, 279, 241, 60);
			getContentPane().add(btnNewButton);
			
			JButton btnTutoriels = new JButton("Tutoriels");
			btnTutoriels.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					 try { 
				         String url = "https://sites.google.com/view/analyseWriter";
				         java.awt.Desktop.getDesktop().browse(java.net.URI.create(url));
				       }
				       catch (java.io.IOException e1) {
				           System.out.println(e1.getMessage());
				       }
					System.out.println( "Affiche les tutoriels." );
				}
			});
			btnTutoriels.setIcon(new ImageIcon(mainApp.class.getResource("/resources/tutoriel.png")));
			btnTutoriels.setHorizontalAlignment(SwingConstants.LEFT);
			btnTutoriels.setFont(new Font("Arial", Font.PLAIN, 14));
			btnTutoriels.setBounds(261, 279, 243, 60);
			getContentPane().add(btnTutoriels);
			
			JLabel lblpath = new JLabel(Paths.get("").toAbsolutePath().toString());
			lblpath.setFont(new Font("Tahoma", Font.PLAIN, 9));
			lblpath.setBounds(10, 340, 494, 30);
			getContentPane().add(lblpath);
			
			
			System.out.println("Version Java : " 
			+ System.getProperty("java.version"));

			System.out.println("Distribution Java : " 
			    + System.getProperty("java.vendor"));

			System.out.println("Répertoire Java : " 
			    + System.getProperty("java.home"));
			
			actCharge.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					new recupeNodeBaseEvaluations();
					if(commandes.evaluationsBase!=null) {
						new chargeBaseAuDemarrage();
						dispose();
					}else {
						evaluate.getInstance();
						dispose();
					}
				}
			});
			
			btnCreate.addActionListener(new ActionListener(){
				public void actionPerformed(ActionEvent e) {
					create.getInstance();
					dispose();
				}
			});
			
			addWindowListener(new java.awt.event.WindowAdapter() {
			    @Override
			    public void windowClosing(java.awt.event.WindowEvent windowEvent) {
			    	 new actExit().actionPerformed(null);
			    }
			});
			
			
		}




}
