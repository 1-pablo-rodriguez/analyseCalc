package evaluer;

import javax.swing.JEditorPane;

import xml.EnsembleFichiers;
import xml.node;



public class evaluer {

	public evaluer() {
		
	}
	
	public static node analyse(node nodStudent, node nodSujet, Integer indexStudent,JEditorPane txt, String texteAfficher) {
		
		node ana = new node("evaluation");
		
		// informations
		node nodouverture = new node();
		nodouverture.setNameNode("informations");
		nodouverture.getAttributs().put("dossier",EnsembleFichiers.getListeNomDossier().get(indexStudent));
		if(nodSujet.getAttributs().get("analysis_filename")!=null) nodouverture.getAttributs().put("filenameAnalyse", nodSujet.getAttributs().get("analysis_filename"));
		if(nodStudent.getAttributs().get("producteur")!=null) nodouverture.getAttributs().put("producteur", nodStudent.getAttributs().get("producteur"));
		if(nodStudent.getAttributs().get("dureeEdition")!=null) nodouverture.getAttributs().put("dureeEdition", nodStudent.getAttributs().get("dureeEdition"));
		if(nodStudent.getAttributs().get("dateModification")!=null) nodouverture.getAttributs().put("dateModification", nodStudent.getAttributs().get("dateModification"));
		if(nodSujet.getAttributs().get("historiquePresent")!=null) nodouverture.getAttributs().put("historiquePresent", nodSujet.getAttributs().get("historiquePresent"));
		if(nodSujet.getAttributs().get("controleDateCreation")!=null) nodouverture.getAttributs().put("controleDateCreation", nodSujet.getAttributs().get("controleDateCreation"));
		if(nodSujet.getAttributs().get("presenceMetaSujet")!=null) nodouverture.getAttributs().put("presenceMetaSujet", nodSujet.getAttributs().get("presenceMetaSujet"));
		if(nodSujet.getAttributs().get("baremeABC")!=null) nodouverture.getAttributs().put("baremeABC", nodSujet.getAttributs().get("baremeABC"));
		nodouverture.setNodeClose(true);
		ana.addEnfant(nodouverture);
		
		texteAfficher = texteAfficher + "\n" + nodouverture.getAttributs().get("dossier");
		txt.setText(texteAfficher);
		
		node note = new node("notation");
		note.getAttributs().put("note", "0");
		note.getAttributs().put("pointsWin", "0");
		note.getAttributs().put("pointsTotal", "0");
		note.getAttributs().put("commentaire", "");
		note.getAttributs().put("proportioncorrect", "0");
		note.getAttributs().put("baremeABC", "false");
		if(nodSujet.getAttributs().get("baremeABC")!=null) note.getAttributs().put("baremeABC", nodSujet.getAttributs().get("baremeABC"));
		note.setNodeClose(true);
		ana.addEnfant(note);
		
		node compare = new node("compare");
		compare.setNodeClose(true);
		ana.addEnfant(compare);
		
		
		
		return ana;
	}
	
	
}
