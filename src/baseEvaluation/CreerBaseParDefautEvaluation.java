package baseEvaluation;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.ParseException;
import java.util.Date;

/**
 * Création de la base de données des évaluations.<br>
 * Et/Ou vérification de la présence de de la base de données.
 * @author pabr6
 *
 */
public class CreerBaseParDefautEvaluation {


	public Boolean isExist() throws IOException {
		File file = null;
		String	directoryName = Paths.get("").toAbsolutePath().toString();
		 
		if(calc.commandes.os.contains("Win")) {
			System.out.println("OS Win");
			file = new File(directoryName + "\\" + "base_evaluations_analyseCalc.xml");
		}else {
			System.out.println("OS Mac");
			file = new File(directoryName + "/" + "base_evaluations_analyseCalc.xml");
		}

		System.out.println("Path vers la base par défaut = " + file.getAbsolutePath());
		
		if(!file.exists()) {
			System.out.println("La base des évaluations n'existe pas.");
			System.out.println("Début de la création de la base.");
			Date aujourdhui = new Date();
			Path outputFilePath = file.toPath();
			BufferedWriter  fichier = Files.newBufferedWriter(outputFilePath, StandardCharsets.UTF_8);
			try {
				fichier.write("<evaluationsCalc date=\""+ calcul.formatDateWriter.DateLibreOffice(aujourdhui) +"\" version=\""+calc.commandes.version +"\"></evaluationsCalc>");
				fichier.close();			
				return false;
			} catch (IOException e) {
				e.printStackTrace();
			} catch (ParseException e) {
				e.printStackTrace();
			}
			
		}
		return new recupeNodeBaseEvaluations().isHasEvaluation();
		
	}
	
}
