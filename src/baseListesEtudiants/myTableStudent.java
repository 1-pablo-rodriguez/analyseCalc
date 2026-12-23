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
public class myTableStudent extends AbstractTableModel{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String[][] listes = new String[0][3]; 
	private List<String> columNames = new ArrayList<>(Arrays.asList(new String[] {"Nom","prénom", "identifiant","email"}));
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
		if(commandes.nodeCSV==null) {
			listes = new String[0][columNames.size()];
			fireTableDataChanged();
			return;
		}
		if(!commandes.nodeCSV.isVide()) {
		String name = commandes.nodeCSV.getAttributs().get("name");
		String firstname = commandes.nodeCSV.getAttributs().get("firstname");
		String id = commandes.nodeCSV.getAttributs().get("id");
		String email = commandes.nodeCSV.getAttributs().get("email");
		
		node nodeImport = commandes.sujet.retourneFirstEnfantsByName("import_moodle");
		
		if(!nodeImport.isVide()) {
			if(name==null) name = nodeImport.getAttributs().get("name");
			if(firstname==null) firstname = nodeImport.getAttributs().get("firstname");
			if(id==null) id = nodeImport.getAttributs().get("id");
			if(email==null) email = nodeImport.getAttributs().get("email");
		}else {
			if (name == null) name = commandes.defaut_nameStudent;
			if (firstname == null) firstname = commandes.defaut_firstnameStudent;
			if (id == null) id = commandes.defaut_nameid;
			if (email == null) email = commandes.defaut_nameemail;
		}
		
		
		listes = new String[commandes.nodeCSV.getEnfants().size()][columNames.size()];
			for(int i = 0 ; i<commandes.nodeCSV.getEnfants().size();i++) {
				if(commandes.nodeCSV.getEnfants().get(i).getAttributs().get(name)!=null &&
						 commandes.nodeCSV.getEnfants().get(i).getAttributs().get(firstname)!=null &&
						 commandes.nodeCSV.getEnfants().get(i).getAttributs().get(id)!=null &&
						 commandes.nodeCSV.getEnfants().get(i).getAttributs().get(email)!=null) {
					listes[i][0] = node.decoderEntitesXML(commandes.nodeCSV.getEnfants().get(i).getAttributs().get(name));
					listes[i][1] = node.decoderEntitesXML(commandes.nodeCSV.getEnfants().get(i).getAttributs().get(firstname));
					listes[i][2] = node.decoderEntitesXML(commandes.nodeCSV.getEnfants().get(i).getAttributs().get(id));
					listes[i][3] = node.decoderEntitesXML(commandes.nodeCSV.getEnfants().get(i).getAttributs().get(email));
				}
			}
			fireTableDataChanged();
		}else {
			listes = new String[0][columNames.size()];
			fireTableDataChanged();
		}
	}

	public void removeRow(int row) {
		if (commandes.nodeCSV != null && row >= 0 && row < commandes.nodeCSV.getEnfants().size()) {
			node liste = commandes.nodeCSV;
			node retire = liste.getEnfants().remove(row);
			new ecritureBaseListesEtudiants(liste);
			if (ecritureBaseListesEtudiants.isErreur()) liste.addEnfant(row, retire);
			addOrUpdate();
		}
	}
	
	public void addStudent(node newStudent) {
		if(commandes.nodeCSV!=null) {
			commandes.nodeCSV.addEnfant(newStudent);
		}
	}
	
	
}
