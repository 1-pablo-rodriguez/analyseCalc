package outils;

import java.text.DecimalFormat;
import java.util.ArrayList;

import xml.node;

public class HTML {
        private static String lireSVG(String nom) {
            String chemin = "/resources/html/" + nom;
            try (java.io.InputStream flux = HTML.class.getResourceAsStream(chemin)) {
                if (flux == null) {
                    throw new IllegalStateException("Ressource SVG introuvable : " + chemin);
                }
                return new String(flux.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            } catch (java.io.IOException e) {
                throw new java.io.UncheckedIOException("Lecture impossible : " + chemin, e);
            }
        }


		// Titre principaux des analyses
		public static String H1(String txt, String id) {
			txt = "<h1 id=\"" + id + "\" class=\"western\" align=\"center\" style=\"margin-left: 3cm; margin-right: 3cm; margin-bottom: 0cm; border: 2.00pt solid #FF0000; padding: 0.3cm 0.1cm; line-height: 100%\">\r\n" + 
					"<font size=\"5\" style=\"font-size: 20pt\"><b>"+ txt +"</b></font></h1><br>\r";
			return txt;
		}
		
		public static String H1(String txt) {
			txt = "<h1 class=\"western\" align=\"center\" style=\"margin-left: 3cm; margin-right: 3cm; margin-bottom: 0cm; border: 2.00pt solid #FF0000; padding: 0.3cm 0.1cm; line-height: 100%\">\r\n" + 
					"<font size=\"5\" style=\"font-size: 20pt\"><b>"+ txt +"</b></font></h1><br>\r";
			return txt;
		}
		
		// Titre 2
		public static String H2(String txt) {
			//txt = "<font size=\"5\" style=\"font-size: 18pt\"><u>" + txt + "</u></font><br>\r";
			txt="<H2>"+ txt +"</H2>";
			return txt;
		}
		
		// Titre 3
		public static String H3(String txt) {
			txt="<H3>"+ txt +"</H3>";
			return txt;
		}
		
		// paragraphe class pablo
		public static String Ppablo(String txt) {
			return "<p class=\"pablo\">" + txt +"</p>";
		}
		
		
		

		
		
		// Entête des tables pour les styles de paragraphe, styles de page, etc...
		public static String TableEntete() {
			return "<table width=\"90%\" align=\"center\" cellpadding=\"4\" cellspacing=\"0\" style=\"page-break-after: avoid\">\r\n" + 
					"<col width=\"64*\"/><col width=\"64*\"/><col width=\"64*\"/><col width=\"64*\"/>"+ 
					"<tr valign=\"top\"><td width=\"25%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm\"><p>\r\n" + 
					"<font color=\"#000000\" size=\"5\" style=\"font-size: 14pt\"><b>" + "Correct/Erreur" + "</b></font></p></td>\r\n" + 
					"<td width=\"25%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm\"><p>\r\n" + 
					"<font size=\"5\" style=\"font-size: 14pt\"><b>" + "Propriété" +"</b></font></p></td>\r\n" + 
					"<td width=\"25%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm\"><p>\r\n" + 
					"<font size=\"5\" style=\"font-size: 14pt\"><b>Valeur fichier</p></td>\r\n" + 
					"<td width=\"25%\" style=\"border: 1px solid #000000; padding: 0.1cm\"><p>\r\n" + 
					"<font size=\"5\" style=\"font-size: 14pt\"><b>Consigne" +"</p></td>\r\n" + 
					"	</tr>\r\n" + 
					"</table>";
		}
		
		
		// Entête des tables pour ordre structure
		public static String TableEnteteOrdreStructure() {
			return "<table width=\"90%\" align=\"center\" cellpadding=\"4\" cellspacing=\"0\" style=\"page-break-after: avoid\">\r\n" + 
							"<col width=\"64*\"/><col width=\"64*\"/><col width=\"64*\"/><col width=\"64*\"/>"+ 
							"<tr valign=\"top\"><td width=\"25%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm\"><p>\r\n" + 
							"<font color=\"#000000\" size=\"5\" style=\"font-size: 14pt\"><b>" + "Correct/Erreur" + "</b></font></p></td>\r\n" + 
							"<td width=\"25%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm\"><p>\r\n" + 
							"<font size=\"5\" style=\"font-size: 14pt\"><b>" + "Propriété" +"</b></font></p></td>\r\n" + 
							"<td width=\"25%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm\"><p>\r\n" + 
							"<font size=\"5\" style=\"font-size: 14pt\"><b>Ordre fichier</p></td>\r\n" + 
							"<td width=\"25%\" style=\"border: 1px solid #000000; padding: 0.1cm\"><p>\r\n" + 
							"<font size=\"5\" style=\"font-size: 14pt\"><b>Ordre consigne" +"</p></td>\r\n" + 
							"	</tr>\r\n" + 
							"</table>";
		}
		
		
		// Table pour les corrects dans les styles de paragraphe, styles de page
		public static String Table(String JusteOuPas, String Parametre, String ValueStudent, String ValueSujet,int niveau) {
			String color = "#AAAAAA"; //#
			if(niveau==2) color =" #dc143c";
			if(niveau==1) color = "#32cd32";
			
			return "<table width=\"90%\" align=\"center\" cellpadding=\"4\" cellspacing=\"0\" style=\"page-break-after: avoid\">\r\n" + 
					"	<col width=\"64*\"/><col width=\"64*\"/><col width=\"64*\"/><col width=\"64*\"/>"+ 
					"	<tr valign=\"top\"><td width=\"25%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm\"><p>\r\n" + 
					"<font color=\"#ffffff\"><b><span style=\"background:"+ color +"\">" + JusteOuPas + "</span></p></td>\r\n" + 
					"		<td width=\"25%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm\"><p class=\"p1\">\r\n" + 
					Parametre +"</p></td>\r\n" + 
					"      <td width=\"25%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm\"><p>\r\n" + 
					ValueStudent +"</p></td>\r\n" + 
					"	   <td width=\"25%\" style=\"border: 1px solid #000000; padding: 0.1cm\"><p>\r\n" + 
					ValueSujet +"</p></td>\r\n" + 
					"	</tr>\r\n" + 
					"</table>";
		}
		
				
		
		// table pour tableur
		public static String TableTableur(String JusteOuPas, String Ref, String Parametre, String ValueStudent, String ValueSujet,int niveau) {
			String color = "#AAAAAA"; //#
			if(niveau==2) color =" #dc143c";
			if(niveau==1) color = "#32cd32";
			
			return "<table width=\"90%\" align=\"center\" cellpadding=\"4\" cellspacing=\"0\" style=\"page-break-after: avoid\">\r\n" + 
					"	<col width=\"64*\"/><col width=\"64*\"/><col width=\"64*\"/><col width=\"64*\"/><col width=\"64*\"/>"+ 
					"	<tr valign=\"top\"><td width=\"10%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm\"><p>\r\n" + 
					"<font color=\"#ffffff\"><b><span style=\"background:"+ color +"\">" + JusteOuPas + "</p></td>\r\n" + 
					"		<td width=\"15%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm\"><p class=\"p1\">\r\n" + 
					Ref +"</p></td>\r\n" +  
					"		<td width=\"31%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm\"><p class=\"p1\">\r\n" + 
					Parametre +"</p></td>\r\n" + 
					"      <td width=\"22%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm\"><p>\r\n" + 
					ValueStudent +"</p></td>\r\n" + 
					"	   <td width=\"22%\" style=\"border: 1px solid #000000; padding: 0.1cm\"><p>\r\n" + 
					ValueSujet +"</p></td>\r\n" + 
					"	</tr>\r\n" + 
					"</table>";
		}
		
		
		// Entête des tables pour les styles de paragraphe, styles de page, etc...
		public static String TableEnteteTableur() {
			return "<table width=\"90%\" align=\"center\" cellpadding=\"4\" cellspacing=\"0\" style=\"page-break-after: avoid\">\r\n" + 
					"	<col width=\"20%\"/><col width=\"20%\"/><col width=\"20%\"/><col width=\"20%\"/><col width=\"20%\"/>"+ 
					"	<tr valign=\"top\">"
					+ "<td width=\"20%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm; background:#000000\"><p>\r\n" + 
					"<font color=\"#ffffff\"><b>Correct/Erreur</b></p></td>\r\n" + 
					"		<td width=\"20%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm; background:#000000\">\r\n" + 
					"<font color=\"#ffffff\"><b>Réf.</b></p></td>\r\n" +  
					"		<td width=\"20%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm; background:#000000\">\r\n" + 
					"<font color=\"#ffffff\"><b>Paramètre</b></p></td>\r\n" + 
					"      <td width=\"20%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm; background:#000000\"><p>\r\n" + 
					"<font color=\"#ffffff\"><b>Valeur fichier</b></p></td>\r\n" + 
					"	   <td width=\"20%\" style=\"border: 1px solid #000000; padding: 0.1cm; background:#000000\"><p>\r\n" + 
					"<font color=\"#ffffff\"><b>Consigne</b></p></td>\r\n" + 
					"	</tr>\r\n" + 
					"</table>";
		}

		// Entête des tables pour les styles de paragraphe, styles de page, etc...
		public static String TableEnteteTableurSynthese() {
			return "<table width=\"80%\" align=\"center\" cellpadding=\"4\" cellspacing=\"0\" style=\"page-break-after: avoid\">\r\n" + 
					"	<col width=\"40%\"/><col width=\"20%\"/><col width=\"20%\"/><col width=\"20%\"/>"+ 
					"	<tr valign=\"top\">"
					+ "<td width=\"40%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm; background:#000000\"><p>\r\n" + 
					"<font color=\"#ffffff\"><b>Sous partie</b></p></td>\r\n" + 
					"		<td width=\"20%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm; background:#000000\">\r\n" + 
					"<font color=\"#ffffff\"><b>Proportion (%)</b></p></td>\r\n" +  
					"		<td width=\"20%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm; background:#000000\">\r\n" + 
					"<font color=\"#ffffff\"><b>Points perdus</b></p></td>\r\n" + 
					"      <td width=\"20%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm; background:#000000\"><p>\r\n" + 
					"<font color=\"#ffffff\"><b>Point total fichier</b></p></td>\r\n" + 
					"	</tr>\r\n" + 
					"</table>";
		}

		
		
		// Table pour la synthèse au début du FeedBack : Style de paragraphe, Style de page
				public static String TablePointsSyntheseStyle(String Lien, double prop, String ptperdu, double ptTotal, String id ) {
					String propRed = Integer.toHexString(255 - (int) Math.round(Math.pow(prop,7)*255));
					String propGreen = Integer.toHexString((int) Math.round(Math.pow(prop,8)*255));
					if(propRed.length()==1) propRed= "0"+propRed;
					if(propGreen.length()==1) propGreen= "0"+propGreen;
					
					String color="#" + propRed + propGreen + "40";
					DecimalFormat df = new DecimalFormat("###.##");
					return "<table width=\"80%\" align=\"center\" cellpadding=\"4\" cellspacing=\"0\" style=\"page-break-after: avoid\">\r\n" + 
							"<col width=\"40%\"/>"
							+ "<col width=\"20%\"/>"
							+ "<col width=\"20%\"/>"
							+ "<col width=\"20%\"/>"
							+ "<tr valign=\"top\">"
							+ "<td width=\"40%\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm\"><p>" + 
							"<a href=\"#" + id + "\"><font size=\"4\">" + Lien +"</font></p></td>"
							+ "<td width=\"20%\" align=\"center\" style=\"border-top: 1px solid #000000; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0.1cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm\"><p>" + 
							"<b><span size\"6\" style=\"color: "+ color +"\">█     </span>" + df.format(prop*100) +"%</b></p></td>"
							+ "<td width=\"20%\" align=\"center\" style=\"border: 1px solid #000000; padding: 0.1cm\"><p>"+
							ptperdu + "</p>"
							+ "<td width=\"20%\" align=\"center\" style=\"border: 1px solid #000000; padding: 0.1cm\"><p>"+
							ptTotal + "</p>"
									+ "</td>"
							+ "</tr>\r\n" + 
							"</table>";
				}
		
		
		
		
		// Table correct pour application des styles
		public static String TableApplStyle(String NomStyle,ArrayList<String> T, ArrayList<String> S, boolean erreur) {
			String T1 = "";
			String T2 = "";
			for(int i=0; i<T.size(); i++) {
				T1=T1+T.get(i)+"<br/>\r";
			}
			for(int i=0; i<S.size(); i++) {
				T2=T2+outils.withoutPoint(S.get(i))+"<br/>\r";
			}
			
			String color = "#32cd32"; //vert
			if(erreur) color = "#dc143c"; //rouge
			
			
			// table pour l'application des styles
			return "<table width=\"95%\" cellpadding=\"4\" cellspacing=\"0\" style=\"page-break-after: avoid\">"
					+ "<col width=\"20%\"/>"
					+ "<col width=\"40%\"/>"
					+ "<col width=\"40%\"/>"
					+ "<tr>"
					+ "<td colspan=\"3\" width=\"100%\" valign=\"top\" style=\"border: 1px solid #000000; padding: 0.1cm\"><p align=\"center\"><b>"
					+ "<font size=\"5\">Les paragraphes qui sont dans le style \"" + NomStyle + "\"</font></b></p>"
					+ "</td>"
					+ "</tr>"
					+ "<tr valign=\"top\">"
					+ "<td width=\"20%\" style=\"border-top: none; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm\"><p>\r\n" + 
					"<font size=\"4\"><b>Correct/Erreur</b></font></p>"
					+ "</td>"
					+ "<td width=\"40%\" style=\"border-top: none; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm\"><p>\r\n" + 
					"<font size=\"4\"><b>Dans fichier remis</b></font></p>"
					+ "</td>"
					+ "<td width=\"40%\" style=\"border-top: none; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: 1px solid #000000; padding-top: 0cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0.1cm\"><p>\r\n" + 
					"<font size=\"4\"><b>Consigne</b></font></p>"
					+ "</td>"
					+ "</tr>"
					+ "<tr valign=\"top\">"
					+ "<td width=\"20%\" style=\"border-top: none; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm\"><p>\r\n" + 
					"<font color=\"#ffffff\"><b><span style=\"background: "+ color +"\">Correct</span></b></font><br/></p>"
					+ "</td>"
					+ "<td width=\"40%\" style=\"border-top: none; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: none; padding-top: 0cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0cm\"><p>\r\n" + 
					T1 + "<br/></p>"
					+ "</td>"
					+ "<td width=\"40%\" style=\"border-top: none; border-bottom: 1px solid #000000; border-left: 1px solid #000000; border-right: 1px solid #000000; padding-top: 0cm; padding-bottom: 0.1cm; padding-left: 0.1cm; padding-right: 0.1cm\"><p>\r\n" + 
					T2 + "<br/></p>"
					+ "</td>"
					+ "</tr>\r\n" + 
					"</table>";
		}
		
		
		
		
		public static String Paragraph_classp1(String txt) {
			return("<p class=\"p1\">" + txt + "</p>");
		}
		
		// style de paragraphe pour les commentaires dans le feedback
		public static String Paragraph_classp8(String txt) {
			if(txt.contains("-NewLine-")) {
				String txt2[]=txt.split("-NewLine-");
				String txtreturn = "";
				for(int i=0; i<txt2.length;i++) {
					txtreturn = txtreturn + "<p class=\"p8\">" + txt2[i] + "</p><br/>";
				}
				return txtreturn;
			}
			return("<p class=\"p8\"><b>" + txt + "</b></p>");
		}
		
		// style de paragraphe avec fond ROUGE pour erreur
		public static String Paragraph_classp5(String txt) {
			return("<p class=\"p5\">" + txt + "</p>");
		}
		
		// style de paragraphe avec fond VERT
		public static String Paragraph_classp7(String txt) {
			return("<p class=\"p7\">" + txt + "</p>");
		}
		
		//Saut de page puis tritre
		public static String SautLigneOnduleBleu(String titre) {
			return "<br><p class=\"p9\">" + titre+"</p>\r";
		}
		
		//Saut de page puis tritre
		public static String SautLigneTitreOnduleRouge(String titre) {
			return "<br><p class=\"p10\">" + titre+"</p>\r";
		}
		
		//Saut de page puis tritre
		public static String SautLigneOnduleBleu(String titre, String id) {
			return "<br><p id=#\""+ id +"\"class=\"p9\">" + titre+"</p>\r";
		}
		
		public static String SautPuisLien(String URL,String Texte) {
			return"<a href=\""+URL+"\" target=\"_blank\">"+Texte+"</a>";
		}
		
		// saut de ligne
		public static String SautLigne() {
			return "<br>\r";
		}
		
		//saut de ligne avec ID
		
		public static String SautLigne(String id) {
			return "<br id=\"" + id + "\">\r";
		}
		// Aller en haut
//		public static String GoToTop() {
//			return "<p><a href=\"#top\">" + ImgTop() +"</a></p>";
//		}
		
		// Les points obtenus sous les tables
		public static String Paragraph_SousPartieNote(int ptacquis, int ptotal, double prop ) {
			return "<h4>Total des points acquis = " + ptacquis + "<br/>Total des points analysés = " + ptotal + "<br/>Proportion = " + prop + "</h4>\r";
		}
	
		
		/**
		 * Retourne l'entête et les styles CSS du formulaire
		 * @return
		 */
		public static String getStyleCSS() {
//			Date aujourdhui = new Date();
//			DateFormat mediumDateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM,DateFormat.MEDIUM);
			return "\r<style type=\"text/css\">\r" 
					+ "p.pablo {margin-bottom: 0.25cm; line-height: 100%; background: transparent;  margin-left: 1cm; }"
					+ ".header {background-color: #f1f1f1;padding: 30px;text-align:center;}"
					+ "h1 { margin-bottom: 0.25cm; background: transparent;}"
					+ "h2 {color: blue;font-size:22pt;margin-bottom: 0cm; margin-top: 0cm; line-height: 110%; background: transparent;  margin-left: 20pt;  margin-right: 10px; text-decoration: underline overline;}"
					+ "h3 {font-size:18pt;margin-bottom: 0cm; margin-top: 0cm; line-height: 110%; background: transparent;  margin-left: 20pt;}"
					+ "header.h1.western { font-family: \"Arial\"; font-size: 18pt; font-weight: bold; backgroung: #adff2f;}"
					+ ".header p {color:blue; font-size:30px;}"
					+ ".triche {background: #AA0000;padding-top: 5px;padding-right: 5px;padding-bottom: 5px;padding-left: 5px;width=80%;margin-top:18px; box-shadow: 5px 10px 18px #800000;}"
					+ ".triche p {color:white; font-size:16px;margin-left:10px;margin-bottom:6px;margin-top:6px}"
					+ ".header h4 {text-align:left;font-family: \"Arial\"; font-size: 12pt; font-weight: bold; line-height: 110%;}"
					+ "h4.western { font-family: \"Arial\"; font-size: 14pt; font-style: italic; font-weight: bold; line-height: 40%}"
					+ "a:link { color: #000099; so-language: zxx; text-decoration: underline; margin-left: 10px; }" 
					+ "a:visited { color: #99000; so-language: zxx; text-decoration: underline; margin-left: 10px; }"
					+ "hr { display: block; margin-top: 0.5em; margin-bottom: 8em; margin-left: 2em; margin-right: 2em; border-style: inset; border-width: 4px;}"
					+ "spanpablo { float: right; width: 8em; font-size: 250%; font-family: algerian, courier; line-height: 80%; margin-right: 1%; color: red; text-align: center}"
					+ "p.p1{margin-bottom: 0cm; margin-top: 0cm; line-height: 100%; background: transparent;  margin-left: 0cm; white-space: pre;}"
					+ "p.p8{font-size:14pt;margin-bottom: 0cm; margin-top: 0cm; line-height: 110%; background: transparent;  margin-left: 8pt;  margin-right: 10px;}"
					+ "p.p9{font-size:16pt;margin-bottom: 12px;text-align: left; margin-top: 0cm; line-height: 110%; background: transparent;  margin-left: 40pt;  margin-right: 0cm;text-decoration: underline overline wavy blue;text-shadow: 0px 1px #101010;}"
					+ "p.p10{font-size:12pt;margin-bottom: 12px;text-align: left; margin-top: 0cm; line-height: 110%; background: transparent;  margin-left: 30pt;  margin-right: 0cm;text-decoration: underline overline wavy red;}"
					+ "p.p11{font-size:14pt;margin-bottom: 0cm; margin-top: 0cm; line-height: 105%; background: yellow;  margin-left: 8pt;  margin-right: 10px;}"
					+ ".commentaire{margin-left: 0px; margin-bottom: 24px; margin-top: 24px;font-size:1.4rem}"
					+ "p.p2{margin-left: 0px; margin-bottom: 0cm; margin-top: 4px; line-height: 115%}"
					+ "p.p3{margin-left: 20px; line-height: 100%; border: 1px solid black; background-color: lightcyan; margin-right: 10px;  }"
					+ "p.p4{margin-left: 0px; margin-bottom: 0cm; margin-top: 4px; margin-right: 4px; line-height: 115%; background: darkblue; color:white; font-size: 20px; white-space: pre;}"
					+ "p.p5{margin-left: 80px; margin-bottom: 0cm; margin-top: 4px; margin-right: 80px; line-height: 115%; background: red; color:white; font-size: 20px;}"
					+ "p.p6{margin-left: 80px; margin-bottom: 0cm; margin-top: 4px; margin-right: 80px; line-height: 115%; background: beige; color:darkcyan; font-size: 20px;}"
					+ "p.p7{margin-left: 80px; margin-bottom: 0cm; margin-top: 4px; margin-right: 80px; line-height: 115%; background: #7FFF00; font-size: 20px;}"
					+ "#navbar {overflow: hidden;background-color: #333;width:100%;box-shadow: 5px 10px 8px #888888;}"
					+ "#navbar a {float: left;display: block;color: #f2f2f2;text-align: center;padding: 14px 16px;text-decoration: none;font-size: 17px;}"
					+ "#navbar a:hover {background-color: #ddd;color: black;}" 
					+ "#navbar a.active {background-color: #4CAF50;color: white;margin-left:0px;}"
					+ "#navbar a.active2 {background-color: #FF8050;color: white;margin-left:0px;}"
					+ "#navbar a.active3 {background-color: #5080FF;color: white;margin-left:0px;}"
					+ "div.sticky {position: fixed;top: 0;width: 100%;}"
					+ ".sticky + .content {padding-top: 60px;}"
					+ "#navbar2 {overflow: hidden; background-color: #333;}"
					+ "#navbar2 a {float: left; font-size: 18px; color: white; text-align: center; padding: 16px 18px; text-decoration: none;}"
					+ "#grad1 {height: 40px;background-color: red; background-image: linear-gradient(red, yellow);}"
					+ "#grad2 {height: 40px;width:auto;background-color: white; background-image: linear-gradient(cyan, transparent,transparent,cyan);margin-left: 1cm;margin-right: 1cm;padding: 8px;;}"
					+ ".dropdown {position: relative; display: inline-block;}"
					+ ".dropbtn:hover, .dropbtn:focus { background-color: #3e8e41;}"
					+ ".dropdown-content {display: none; position: absolute; background-color: #f9f9f9; min-width: 160px; box-shadow: 0px 8px 16px 0px rgba(0,0,0,0.2);}"
					+ ".dropdown-content a {color: black; padding: 12px 16px; text-decoration: none; display: block;}"
					+ ".dropdown-content a:hover {background-color: #f1f1f1}"
					+".show {display:block;}"
					+ "#myDropdown {background-color: #508050;color: black;}"
					+ ".menu-box{display: none;}"
					+ ".menuopen{display: block;}"
					+ ".tooltip {position: relative;display: inline-block;border-bottom: 1px dotted black;}"
					+ ".tooltip .tooltiptext {visibility: hidden;background-color: black;color: #fff;text-align: center;border-radius: 6px;padding: 5px 0;position: absolute;z-index: 1;margin-left: -30px; width: 260px;top: 100%;left: 10%;}"
					+ ".tooltip .tooltiptext::after {content: \" \";position: absolute;bottom: 100%;left: 50%;margin-left: -5px;border-width: 5px;border-style: solid;border-color: transparent transparent black transparent;}"
					+ ".tooltip:hover .tooltiptext {visibility: visible;}"
					+ ".tooltip1 {position: relative;display: inline-block;border-bottom: 1px dotted black;}"
					+ ".tooltip1 .tooltiptext1 {visibility: hidden;background-color: #0000CC;color: #fff;text-align: left;border-radius: 4px;padding: 10px;position: absolute;z-index: 1;margin-left: -40px; width: 280px;top: 100%;left: 10%;}"
					+ ".tooltip1 .tooltiptext1::after {content: \" \";position: absolute;bottom: 100%;left: 50%;margin-left: -5px;border-width: 5px;border-style: solid;border-color: transparent transparent #0000CC transparent;}"
					+ ".tooltip1:hover .tooltiptext1 {visibility: visible;}"
					+ ".tooltip2 {position: relative;display: inline-block;border-bottom: 1px dotted black;}"
					+ ".tooltip2 .tooltiptext2 {visibility: hidden;background-color: black;color: #fff;text-align: left;border-radius: 8px;padding: 8px;position: absolute;z-index: 1;margin-left: -40px; width: 340px;top: 100%;left: 10%;}"
					+ ".tooltip2 .tooltiptext2::after {content: \" \";position: absolute;bottom: 100%;left: 50%;margin-left: -5px;border-width: 5px;border-style: solid;border-color: transparent transparent black transparent;}"
					+ ".tooltip2:hover .tooltiptext2 {visibility: visible;}"
					+ ".footer {position: fixed;left: 0;bottom: 0;width: 100%;background-color: white;color: black;text-align: center;}"
					+ "</style>\r";
		}

		/**
		 * Retourne le code HTML du menu
		 * @param items
		 * @return
		 */
		public static String getHTMLmenu(ArrayList<node> items) {

			String codeHTMLMenu = "<div id=\"navbar\"  onclick=\"toggleMenu()\"><a class=\"active\" href=\"#top\">Note</a>";
			
			for(int i =0 ; i < items.size(); i++) {
				codeHTMLMenu = codeHTMLMenu + "<a class=\"active3\" href=\""+  items.get(i).getAttributs().get("id") + "\">" + items.get(i).getAttributs().get("titre") + "</a>";
			}
			codeHTMLMenu = codeHTMLMenu + "</div>";
			
			return 	codeHTMLMenu;
			
		}
		
		/**
		 * Image SVG de la note A.
		 * @return
		 */
		public static String NoteA( ) {
			return lireSVG("NoteA.svg");
		}

		/**
		 * Image SVG de la note B
		 * @return
		 */
		public static String NoteB() {
			return lireSVG("NoteB.svg");
		}
		
		/**
		 * Image SVG de la note C
		 * @return
		 */
		public static String NoteC() {
			return lireSVG("NoteC.svg");
		}

		/**
		 * Image SVG de la note D
		 * @return
		 */
		public static String NoteD() {
			return lireSVG("NoteD.svg");
		}
		
		/**
		 * Image SVG de la note E
		 * @return
		 */
		public static String NoteE() {
			return lireSVG("NoteE.svg");
		}
		
		
		
		// image du logo de la fac
		public static String imgLogos() {
			return lireSVG("imgLogos.svg");
		}
		
		public static String imgProgression() {
			return lireSVG("imgProgression.svg");
		}		
}
