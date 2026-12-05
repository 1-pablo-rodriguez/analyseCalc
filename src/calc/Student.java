package calc;

import xml.EnsembleFichiers;
import xml.node;

public class Student {

	
	/**
	 * Lecture du fichier Student pour vérification des historiques.<br>
	 * <br>
	 * @param nod node
	 * @param i
	 * @return
	 */
	public static node LectureFichierEtudiantPourVerification(node nod, node nodHisto, Integer i) {
		
		node fichier = new node();
		fichier.setNameNode("fichier");
		fichier.getAttributs().put("filename", EnsembleFichiers.getListeFichierods().get(i));
		fichier.getAttributs().put("dossier",  EnsembleFichiers.getListeNomDossier().get(i));
		
		node nodmeta = nod.retourneFirstEnfant("office:meta");
		if (nodmeta != null) {
			copierMetadonnee(nodmeta, "meta:generator", fichier, "producteur");
			copierMetadonnee(nodmeta, "dc:date", fichier, "dateModification");
			copierMetadonnee(nodmeta, "meta:editing-duration", fichier, "dureeEdition");
			fichier.addEnfant(nodmeta);
		}
		
		node historique = new node("historique", fichier);
		int nombreModifications = 0;
		for (node suivi : nodHisto.retourneAllEnfants("table:tracked-changes")) {
			nombreModifications += suivi.getEnfants().size();
			historique.addEnfant(suivi);
		}
		historique.addAttribut("nbrModif", String.valueOf(nombreModifications));
		
		return fichier;
	}

	private static void copierMetadonnee(node meta, String nom, node fichier, String attribut) {
		node propriete = meta.retourneFirstEnfant(nom);
		if (propriete != null && !propriete.getContenu().isEmpty()) {
			fichier.addAttribut(attribut, propriete.getContenu(0));
		}
	}
	
}
