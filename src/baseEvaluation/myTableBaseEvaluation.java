package baseEvaluation;


import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import xml.node;

/**
 * 
 * @author pabr6
 *
 */
public class myTableBaseEvaluation  extends AbstractTableModel{
	public static final int COLONNE_NIVEAU = 1;
	private static final List<String> NOMS_COLONNES = List.of(
			"Nom de l'évaluation", "Niveau", "Date de création", "Date de modification",
			"Titre de l'exercice", "Propriété personnalisé Sujet", "Nom du fichier d'analyse");
	private List<node> evaluationsAffichees = List.of();
	private String[][] evaluation = new String[0][NOMS_COLONNES.size()];
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public int getRowCount() {
		return evaluation.length;
	}

	@Override
	public int getColumnCount() {
		return NOMS_COLONNES.size();
	}

	@Override
	public String getValueAt(int rowIndex, int columnIndex) {
		return evaluation[rowIndex][columnIndex];
	}
	

	@Override
	public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
		evaluation[rowIndex][columnIndex] = (String) aValue;
		fireTableCellUpdated(rowIndex, columnIndex);
	}

	@Override
	public String getColumnName(int column) {
        return NOMS_COLONNES.get(column);
    }
	
	public String getNameEvaluation(int rowIndex){
		return evaluation[rowIndex][0];
	}

	public node getEvaluationAffichee(int rowIndex) {
		return evaluationsAffichees.get(rowIndex);
	}

	
	public void addOrUpdate() {
		evaluationsAffichees = new ArrayList<>(calc.commandes.evaluationsBase.getEnfants());
		evaluation = new String[evaluationsAffichees.size()][NOMS_COLONNES.size()];
		for(int i = 0 ; i<evaluationsAffichees.size();i++) {
			node evaluationAffichee = evaluationsAffichees.get(i);
			String dateCreation ="";
			evaluation[i][0] = lireAttribut(evaluationAffichee, "name");
			evaluation[i][COLONNE_NIVEAU] = lireAttribut(evaluationAffichee, "niveau");
			if(evaluationAffichee.getAttributs().get("date")!=null) {
				dateCreation = calcul.formatDateWriter.DateEnClairFR( calcul.formatDateWriter.DateLibreOffice(evaluationAffichee.getAttributs().get("date") ));
			}
			evaluation[i][2] = dateCreation;
			if(evaluationAffichee.getAttributs().get("dateModification")!=null) {
				evaluation[i][3] =  calcul.formatDateWriter.DateEnClairFR( calcul.formatDateWriter.DateLibreOffice(evaluationAffichee.getAttributs().get("dateModification") ));
			}else {
				evaluation[i][3] = dateCreation;
			}
			node fichier = evaluationAffichee.retourneFirstEnfant("classeur");
			if(fichier!=null) {
				evaluation[i][4] = lireAttribut(fichier, "titre");
				evaluation[i][5] = fichier.getAttributs().get("metaSujet");
				evaluation[i][6] = lireAttribut(fichier, "analysis_filename");
			}
		}
		fireTableDataChanged();
    }

	private static String lireAttribut(node source, String attribut) {
		String valeur = source.getAttributs().get(attribut);
		return valeur == null ? "" : node.decoderEntitesXML(valeur);
	}

	
}
