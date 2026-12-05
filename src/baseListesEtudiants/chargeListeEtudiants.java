package baseListesEtudiants;

import java.nio.file.Files;
import java.nio.file.Path;

import calc.commandes;

public class chargeListeEtudiants {

	public static void chargeDansleNodeCSVListeEtudiants(Integer index) {
		if(commandes.listesEtudiants!=null) {
			if(commandes.listesEtudiants.retourneFirstEnfantsByName("ListesEtudiants").getEnfants().size()>index && index >= 0 ) {
				commandes.nodeCSV = commandes.listesEtudiants.retourneFirstEnfantsByName("ListesEtudiants").getEnfants().get(index);
				commandes.fourniCSV=true;
			}else {
				commandes.nodeCSV = null;
				commandes.fourniCSV=false;
			}
		}
	}
	
	public static void chargeDansLeNodeCSVListeEtudiants(String nameListe) {
		commandes.nodeCSV = null;
		commandes.fourniCSV = false;
		if (nameListe == null || nameListe.isBlank()) {
			return;
		}
		if (commandes.listesEtudiants == null && Files.isReadable(Path.of("base_listes_etudiants.xml"))) {
			new recupeNodeBaseListesEtudiants();
		}
		if (commandes.listesEtudiants != null) {
			commandes.nodeCSV = commandes.listesEtudiants.retourneFirstEnfant("fileCSV", "nameListStudent", nameListe);
			commandes.fourniCSV = commandes.nodeCSV != null;
		}
	}
	
}
