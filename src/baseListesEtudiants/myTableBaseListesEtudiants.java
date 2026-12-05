package baseListesEtudiants;



import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import calc.commandes;
import xml.node;


/**
 * 
 * @author pabr6
 *
 */
public class myTableBaseListesEtudiants extends AbstractTableModel{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String[][] listes = new String[0][2]; 
	private List<String> columNames = new ArrayList<>(Arrays.asList(new String[] {"Nom de la liste","Année", "Nombre d'étudiant"}));
	@Override
	public int getRowCount() {
		return listes.length;
	}

	@Override
	public int getColumnCount() {
		return columNames.size();
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		return listes[rowIndex][columnIndex];
	}

	@Override
	public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
		listes[rowIndex][columnIndex] = (String) aValue;
		fireTableCellUpdated(rowIndex, columnIndex);
	}
	
	public String getColumnName(int column) {
        return columNames.get(column);
    }
	
	public String getNameListe(int rowIndex){
		return listes[rowIndex][0];
	}
	
	public void addOrUpdate() {
		new recupeNodeBaseListesEtudiants();
		listes = new String[commandes.listesEtudiants.retourneFirstEnfant("ListesEtudiants").getEnfants().size()][columNames.size()];
		node N = commandes.listesEtudiants.retourneFirstEnfant("ListesEtudiants");
		for(int i = 0 ; i<N.getEnfants().size();i++) {
			listes[i][0] = N.getEnfant(i).getAttributs().get("nameListStudent");
			listes[i][1] = N.getEnfant(i).getAttributs().get("Year");
			listes[i][2] = String.valueOf(N.getEnfant(i).getEnfants().size());
		}
		fireTableRowsInserted(0, commandes.listesEtudiants.getEnfants().size()-1);
    }
	
	
}
