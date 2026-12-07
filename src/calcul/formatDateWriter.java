package calcul;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;

import javax.swing.JOptionPane;

public class formatDateWriter {

	//** exemple de date correct 2016-01-30T16:52:51
	public static boolean isCorrect(String date) {
		if (lireDateHeureODF(date) != null) return true;
		JOptionPane.showMessageDialog(null, "<html>Le format de la date n'est pas correct.<br>"
				+ "Exemple de format 2019-12-25T15:50:45</html>");
		return false;
	}

	public static Instant lireDateHeureODF(String date) {
		if (date == null || date.isBlank()) return null;
		try {
			return DateTimeFormatter.ISO_DATE_TIME.withZone(ZoneId.systemDefault()).parse(date.strip(), Instant::from);
		} catch (DateTimeParseException e) {
			return null;
		}
	}
	
	
	/**
	 * 
	 * @param libreoffice_date
	 * @return
	 */
	public static Date DateLibreOffice(String libreoffice_date){
		if(libreoffice_date==null) return null ;
		if(libreoffice_date.isBlank()) return null ;
		
		boolean contientHeure = false;
		if(libreoffice_date.contains("T")) {
			libreoffice_date=libreoffice_date.replace("T", " ");
			contientHeure=true;
		}
		SimpleDateFormat simpledateformat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
		Date d = null;
		if(!contientHeure) simpledateformat = new SimpleDateFormat("yyyy-MM-dd");
		
		try {
			d = simpledateformat.parse(libreoffice_date);
		}catch(ParseException e) {
			e.printStackTrace();
		}
		return  d;
	}
	
	/**
	 * Retourne une String au format dd/MM/yyy HH:mm:ss à partir d'une date.</br>
	 * @param date
	 * @return
	 */
	public static String DateEnClairFR(Date date) {
		SimpleDateFormat simpledateformat = new SimpleDateFormat("EEEE dd MMM yyy' à 'hh:mm:ss");
		String d1 = simpledateformat.format(date);
		
		return d1;
	}
	
	/**
	 * Retourne une String au format YYYY-MM-JJTHH:MM:SS à partir d'une date.</br>
	 * @param d
	 * @return
	 * @throws ParseException
	 */
	public static String DateLibreOffice(Date date) throws ParseException {
		SimpleDateFormat simpledateformat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
		String d1 = simpledateformat.format(date);
		
		return d1;
	}
	
	/**
	 * Retourne sous la forme d'un string au format LibreOffice la date d'aujourd'hui.<br>
	 * @return
	 * @throws ParseException
	 */
	public static String dateTodayLibreOffice() throws ParseException {
		Date aujourdhui = new Date();
		return DateLibreOffice(aujourdhui);
	}
	
	/**
	 * Retourne la date du fichier du node commandes.sujet<br>
	 * Si ne trouve pas la date alors retourne un null.
	 * @return
	 */
	public static Date dateNodeSujet() {
		if(calc.commandes.sujet.getAttributs().get("date")!=null) {
			String dateString = calc.commandes.sujet.getAttributs().get("date");
			return calcul.formatDateWriter.DateLibreOffice(dateString);
		}
		return null;
	}
	
}
