package evaluer;

import java.text.ParseException;
import java.util.ArrayList;

import javax.swing.JEditorPane;

import calc.commandes;
import xml.node;

public class verificationHistorique {

	node verif = new node();
	
	/**
	 * Vérirication des historiques
	 * @param verification
	 * @param a
	 * @return le node verif
	 * @throws ParseException 
	 * @throws CloneNotSupportedException 
	 */
	public verificationHistorique(node verification, JEditorPane txt) throws ParseException, CloneNotSupportedException {
		
		boolean trouveCorrespondances = false;
		
		verif.setNameNode("verification");
		verif.addAttributs(verification.getAttributs());
		verif.getAttributs().put("number_match", String.valueOf(commandes.number_match));
		verif.getAttributs().put("mini_number_modification", String.valueOf(commandes.mini_number_modification));
		verif.getAttributs().put("nombres_modifications_simultané_maxi", String.valueOf(commandes.nombres_modifications_simultané_maxi));
		
		ArrayList<node> LesFichiers = verification.retourneAllEnfants("fichier");
		
		System.out.println();
		System.out.println("***** DEBUT VERIFICATION DES HISTORIQUES DES MODIFICATION ****");
		System.out.println();
		
		commandes.message.append("\n\n***** DEBUT VERIFICATION DES HISTORIQUES DES MODIFICATION ****\n");
		
		int nbFichier = LesFichiers.size();
		for(int i = 0 ; i < LesFichiers.size() ; i++) {	
			
			node nodStudent = new node();
			nodStudent.setNameNode("fichier");
			nodStudent.addAttributs(LesFichiers.get(i).getAttributs());
			
			ArrayList<node> HitoriqueDuFichier = LesFichiers.get(i).retourneAllEnfants("table:cell-content-change");

			int nombreModifications = HitoriqueDuFichier.size();
			
			nodStudent.getAttributs().put("nombre_modification", String.valueOf(nombreModifications));

			// Affichage message
			String nameStudent1 = LesFichiers.get(i).getAttributs().get("dossier");
			String AffichageMessageEcran = "Analyse du fichier " + i + " / " + nbFichier +"\n" + LesFichiers.get(i).getAttributs().get("dossier") + " -  number of modifications : " + nombreModifications;
			txt.setText(AffichageMessageEcran);
			
			@SuppressWarnings("unchecked")
			ArrayList<node> LesFichiers2 = (ArrayList<node>) LesFichiers.clone();
			LesFichiers2.remove(i);


			// Parcours toutes les modifications dans l'historique du fichier de l'étudiants
			// pour les comparer à tous les autres.
			for(int j = 0 ; j < HitoriqueDuFichier.size(); j++) {
				for(int i2 = 0 ; i2 < LesFichiers2.size(); i2++) {
					String nameStudent2 = LesFichiers2.get(i2).getAttributs().get("dossier");
					String AffichageMessageEcran2 = AffichageMessageEcran + "\n" + "Recherche correspondance avec " + nameStudent2;
					txt.setText(AffichageMessageEcran2);
					int compteurnombreCorrespondance=0;
					boolean correspondance = false;
					node Tempo = new node("liste_comparer");
					ArrayList<node> HitoriqueDuFichier2 = LesFichiers2.get(i2).retourneAllEnfants("table:cell-content-change");
					for(int j2 = 0 ; j2 <HitoriqueDuFichier2.size(); j2++ ) {
						if(HitoriqueDuFichier.get(j).enfantsTousIdentique(HitoriqueDuFichier2.get(j2))) {
							txt.setText(AffichageMessageEcran2 + "\n" + "TROUVE CORRESPONDANCE");
							compteurnombreCorrespondance++;
							correspondance=true;
							node A = new node("C"+String.valueOf(compteurnombreCorrespondance));
							node B = new node("student1");
							B.addAttribut("id", nameStudent1);
							B.addEnfant(HitoriqueDuFichier.get(j));
							node C = new node("student2");
							C.addAttribut("id", nameStudent2);
							C.addEnfant(HitoriqueDuFichier2.get(j2));
							A.addEnfant(B);
							A.addEnfant(C);
							Tempo.addEnfant(A);
						}
					}
					if(correspondance) {
						node NodeCorrespondance = new node("correspondance");
						NodeCorrespondance.addAttribut("student1", nameStudent1);
						NodeCorrespondance.addAttribut("student2", nameStudent2);
						NodeCorrespondance.addAttribut("nombreCorrespondance", String.valueOf(compteurnombreCorrespondance));
						NodeCorrespondance.addEnfant(Tempo);
						verif.addEnfant(NodeCorrespondance);
						trouveCorrespondances=true;
					}
				}
			}
			
		}
		if(trouveCorrespondances) {
			String AffichageMessageEcran = 
					"┌─────────────────────────────────────────────────┐\n"+
					"│            TROUVE DES CORREPONDNACES            │\n"+
					"│                ENTRE DES FICHIERS               │\n"+
					"└─────────────────────────────────────────────────┘\n\n"+
					"Le fichier Verif.xml se trouve dans le dossier de l'application."+
					commandes.pathApp;
			txt.setText(AffichageMessageEcran);
		}
		System.gc();   // Demande de nettoyage du GC
	}	
				
	public node getVerif() {
		return verif;
	}
	
	
	
}
