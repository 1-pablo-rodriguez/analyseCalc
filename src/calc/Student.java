package calc;

import xml.EnsembleFichiers;
import xml.LecturesDossiers;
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
		System.out.println(i);
		if(nodmeta==null) return null;
		LecturesDossiers.getEC();
		System.out.println(EnsembleFichiers.getListeNomDossier().get(i));
		
		if(!nodmeta.retourneFirstEnfant("meta:generator").getContenu().isEmpty()) {
			fichier.getAttributs().put("producteur", nodmeta.retourneFirstEnfant("meta:generator").getContenu().get(0));
		}else {
			fichier.getAttributs().put("producteur", "nobody");
		}
		if(!nodmeta.retourneFirstEnfant("meta:generator").getContenu().isEmpty()) {
			fichier.getAttributs().put("producteur", nodmeta.retourneFirstEnfant("meta:generator").getContenu().get(0));
		}else {
			fichier.getAttributs().put("producteur", "unknow");
		}
		if(!nodmeta.retourneFirstEnfant("dc:date").getContenu().isEmpty()) {
			fichier.getAttributs().put("dateModification", nodmeta.retourneFirstEnfant("dc:date").getContenu().get(0));
		}else {
			fichier.getAttributs().put("dateModification", "unknow");
		}
		if(!nodmeta.retourneFirstEnfant("meta:editing-duration").getContenu().isEmpty()) {
			fichier.getAttributs().put("dureeEdition", nodmeta.retourneFirstEnfant("meta:editing-duration").getContenu().get(0));
		}else {
			fichier.getAttributs().put("dureeEdition", "unknow");			
		}
		fichier.getEnfants().add(nodmeta);
		
		node nodhistorique = new node();
		nodhistorique.setNameNode("historique");
		int nbrModif =0;
		if(nodHisto.retourneFirstEnfant("table:tracked-changes")!=null) {
			nodHisto = nodHisto.retourneFirstEnfant("table:tracked-changes");
			nodHisto.setParent(null);
			nbrModif = nodHisto.retourneFirstEnfant("table:tracked-changes").getEnfants().size();
			nodhistorique.addEnfant(nodHisto);
		}else {
			node tableTrackedVide= new node("table:tracked-changes");
			nodhistorique.addEnfant(tableTrackedVide);
		}
		nodhistorique.getAttributs().put("nbrModif", String.valueOf(nbrModif));

//		nodhistorique.getEnfants().addAll( nod.retourneAllEnfants("office:spreadsheet")); //a.retourneNames(nod, "office:text"));
		fichier.getEnfants().add(nodhistorique);
		
		return fichier;
	}
	
}
