package outils;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import xml.node;



public class outils {
	public static final String BORDURE_ABSENTE = "0pt none #000000";
	private static final Pattern ESPACES_CONTIENT = Pattern.compile("(?U)\\s+|&#(?:x([0-9a-f]+)|([0-9]+));");
	private static final String APOSTROPHES = "'\u2018\u2019\u201B\u02BB\u02BC\uFF07";
	private static final Pattern APOSTROPHES_CONTIENT = Pattern.compile(
			"[" + APOSTROPHES + "]|&(?:amp;)*(?:apos|lsquo|rsquo|rsquor|OpenCurlyQuote|CloseCurlyQuote|(#(?:[0-9]+|x[0-9a-f]+)));",
			Pattern.CASE_INSENSITIVE);
	private static final Set<String> ATTRIBUTS_BORDURE = Set.of(
			"Bordures", "BordureHaute", "BordureDroite", "BordureGauche", "BordureBasse");
	private static final Pattern EPAISSEUR_BORDURE = Pattern.compile(
			"\\s*([+-]?(?:\\d+(?:[.,]\\d*)?|[.,]\\d+))([a-zA-Z]*)\\s*(.*?)\\s*");
	
	
	/**
	 * Compare les String ValeurSujet et ValeurEtudiant.<br>
	 * La String ValeurSujet contient la note après le symbole ‽.<br>
	 * 
	 * @param nomNode : nom du node.
	 * @param key : nom de l'attribut.
	 * @param ValeurEtudiant : Valeur de l'attribut du fichier remis.
	 * @param ValeurSujet : Valeur de l'attribut du fichier consigne (sujet) avec  le symbole ‽ pour la notation.
	 * @return le node resultat.
	 */
	public  node Compare(String nomNode, String key , String ValeurSujet , String ValeurEtudiant){
		return Compare(nomNode, key, ValeurSujet, ValeurEtudiant, "");
	}

	public node Compare(String nomNode, String key, String ValeurSujet, String ValeurEtudiant, String valeurSiAbsente) {
		BaremeAttribut bareme = BaremeAttribut.lire(ValeurSujet);
		boolean attributAbsent = ValeurEtudiant == null;
		boolean absenceAttendue = bareme.attendAttributAbsent();
		if (attributAbsent) ValeurEtudiant = absenceAttendue ? "Attribut absent" : valeurSiAbsente;
		resultatNotationParComparaison resultat = new resultatNotationParComparaison(false, false, nomNode, key, ValeurSujet, ValeurEtudiant, 0, 0);
		
		// Recupération des points et suppression de texte ‽point.
		if (bareme.points() != null) {
			appliquerBareme(bareme, resultat);
			ValeurSujet = bareme.valeur();
		}
		
		// Retourne le resultat si optionnel (point = 0 par défaut).
		if(resultat.isOptionnel()) {
			return resultat.getResultat();
		}
		if (absenceAttendue && attributAbsent) {
			resultat.setCorrect(true);
			resultat.setPoint(resultat.getTotal());
			return resultat.getResultat();
		}
		if (absenceAttendue && BaremeAttribut.estMarqueurAbsence(ValeurSujet)) return resultat.getResultat();
		boolean bordure = key != null && ATTRIBUTS_BORDURE.contains(key);
		if (bordure) {
			ValeurSujet = normaliserBordureAbsente(ValeurSujet);
			ValeurEtudiant = normaliserBordureAbsente(ValeurEtudiant);
		}

		
		
		
		// Nettoyer les textes des caractères spéciaux et chiffre.
		// Puis égalité strict entre ValeurSujet et ValeurEtudiant.
		if(ValeurSujet.contains("↑")) {
			ValeurSujet = nettoyerTexte(ValeurSujet);
			ValeurEtudiant = nettoyerTexte(ValeurEtudiant);
			return egaliteStrict(ValeurSujet,ValeurEtudiant,resultat);
		}
		
		// Intervalles de valeurs avec le symbole →
		if(ValeurSujet.contains("→")) {
			if (bordure) return intervalleBordure(ValeurEtudiant, ValeurSujet, resultat);
			return	Intervalle(ValeurEtudiant,ValeurSujet, resultat);
		}
		

//		// Fonction OU Contient (sans traitement) les valeurs identiques.
//		if(ValeurSujet.contains("¦")) {
//			return	containsExact(ValeurSujet, ValeurEtudiant,resultat);
//		}
//		
//		// Fonction ET Contient (Sans traitement) les valeurs identiques.
//		if(ValeurSujet.contains("×")) {
//			return	containsExactET(ValeurSujet, ValeurEtudiant,resultat);
//		}
		
		if (ValeurSujet.contains("¦") || ValeurSujet.contains("‡") || ValeurSujet.contains("×")) {
		    return containsExactOU_ET(ValeurSujet, ValeurEtudiant, resultat);
		}
		
		// Contient un des fragments après normalisation des espaces et de la casse.
		if(ValeurSujet.contains("≡")) {
			return	containsExactSansEspaceSansCase(ValeurSujet, ValeurEtudiant,resultat);
		}
		
		// Contient les valeurs identique en ignorant les caractères spéciaux, chiffres et CASE.
		if(ValeurSujet.contains("¢")) {
			ValeurSujet = nettoyerTexte(ValeurSujet).toLowerCase();
			ValeurEtudiant = nettoyerTexte(ValeurEtudiant).toLowerCase();
			return	containsExact(ValeurSujet, ValeurEtudiant,resultat);
		}
		
		// par défaut
		return egaliteStrict( ValeurSujet, ValeurEtudiant, resultat);
		
	}
	
	/**
	 * Vérifie si une partie de la chaîne `ValeurSujet` est égale de manière exacte à la `ValeurEtudiant` entre des délimiteurs `↑`.<br>
	 * @param ValeurSujet
	 * @param ValeurEtudiant
	 * @param resultat
	 */
	private node egaliteStrict(String ValeurSujet, String ValeurEtudiant, resultatNotationParComparaison resultat) {
		// Vérification si les deux valeurs ne sont pas nulles
       if (ValeurSujet == null || ValeurEtudiant == null) {
    	   resultat.setOptionnel(true);
    	   resultat.setPoint(0);
    	   resultat.setTotal(0);
           throw new IllegalArgumentException("Les deux valeurs ne doivent pas être nulles.");
       }
       
       // Utilisation de split() avec le caractère ↑
       String[] parties = ValeurSujet.split("↑");
	       
       for (int i = 0; i < parties.length; i++) {
	         // Formater la valeur recherchée avec les séparateurs ↑
	 	     String pattern = parties[i] ;
	 	       
	 	    if (ValeurEtudiant.equals(pattern)) {
	 	    	 resultat.setOptionnel(false);
				resultat.setCorrect(true);
				resultat.setPoint(resultat.getTotal());
				return resultat.getResultat();
			}else {
				 resultat.setOptionnel(false);
				resultat.setCorrect(false);
				resultat.setPoint(0);
			}
	 	       
	 	       
       }
       
		return resultat.getResultat();
	}
	
	
		/**
	 	* Vérifie si une partie de la chaîne `ValeurSujet` est égale de manière exacte à la `ValeurEtudiant` entre des délimiteurs `|`.<br>
	    *
	    * @param ValeurSujet La valeur à rechercher.ValeurEtudiant.
	    * @param ValeurEtudiant La chaîne de recherche au format.
	    * @return true si `ValeurSujet` est trouvé entre les `|`, false sinon.
	    */
	   public node containsExact(String ValeurSujet, String ValeurEtudiant, resultatNotationParComparaison resultat) {
	       // Vérification si les deux valeurs ne sont pas nulles
	       if (ValeurSujet == null || ValeurEtudiant == null) {
	    	   resultat.setOptionnel(true);
	    	   resultat.setPoint(0);
	    	   resultat.setTotal(0);
	           throw new IllegalArgumentException("Les deux valeurs ne doivent pas être nulles.");
	       }
   
	       // Utilisation de split() avec le caractère ¦
	        String[] parties = ValeurSujet.split("¦");

	        for (int i = 0; i < parties.length; i++) {
	         // Formater la valeur recherchée avec les séparateurs ¦
	 	       String pattern = parties[i] ;
	 	      // Vérifie si le motif contient exact la chaîne de recherche
		       if( ValeurEtudiant.contains(pattern)) {
		    	   resultat.setOptionnel(false);
		    	   resultat.setCorrect(true);
		    	   resultat.setPoint(resultat.getTotal());
		    	   return resultat.getResultat();
		       }
	        }
	      
	       return resultat.getResultat();
	   }
	   
	   /**
	    * Vérifie que TOUTES les parties de `ValeurSujet` sont contenues dans `ValeurEtudiant`.<br>
	    * Séparateur utilisé : ×
	    *
	    * @param ValeurSujet Chaîne contenant les valeurs attendues séparées par ×
	    * @param ValeurEtudiant Chaîne de l'étudiant
	    * @param resultat Objet de notation
	    * @return node résultat final
	    */
	   public node containsExactET(String ValeurSujet, String ValeurEtudiant, resultatNotationParComparaison resultat) {

	       // Vérification des valeurs nulles
	       if (ValeurSujet == null || ValeurEtudiant == null) {
	           resultat.setOptionnel(true);
	           resultat.setCorrect(false);
	           resultat.setPoint(0);
	           resultat.setTotal(0);
	           throw new IllegalArgumentException("Les deux valeurs ne doivent pas être nulles.");
	       }

	       // Découpage des valeurs sujet
	       String[] parties = ValeurSujet.split("×");

	       // Cas limite : aucune valeur à tester
	       if (parties.length == 0) {
	           resultat.setOptionnel(true);
	           resultat.setCorrect(false);
	           resultat.setPoint(0);
	           return resultat.getResultat();
	       }

	       // Logique ET : toutes doivent être présentes
	       for (String pattern : parties) {

	           // Optionnel : nettoyage
	           pattern = pattern.trim();

	           if (!ValeurEtudiant.contains(pattern)) {
	               // Une seule valeur manquante → échec immédiat
	               resultat.setOptionnel(false);
	               resultat.setCorrect(false);
	               resultat.setPoint(0);
	               return resultat.getResultat();
	           }
	       }

	       // Si on arrive ici : toutes les valeurs ont été trouvées
	       resultat.setOptionnel(false);
	       resultat.setCorrect(true);
	       resultat.setPoint(resultat.getTotal());

	       return resultat.getResultat();
	   }

	   
	   
	   
	   public node containsExactOU_ET(String ValeurSujet, String ValeurEtudiant, resultatNotationParComparaison resultat) {

		    if (ValeurSujet == null || ValeurEtudiant == null) {
		        resultat.setOptionnel(true);
		        resultat.setCorrect(false);
		        resultat.setPoint(0);
		        resultat.setTotal(0);
		        throw new IllegalArgumentException("Les deux valeurs ne doivent pas être nulles.");
		    }

		    boolean contientLitteral = ValeurSujet.contains("¦");
		    boolean contientSansDollars = ValeurSujet.contains("‡");
		    if (!contientLitteral && !contientSansDollars) {
		        ValeurSujet = ValeurSujet.toLowerCase().replace(" ", "").replace("&#x0a;", "");
		        ValeurEtudiant = ValeurEtudiant.toLowerCase().replace(" ", "").replace("&#x0a;", "");
		    }

		    String valeurSansDollars = contientSansDollars ? normaliserContientSansDollars(ValeurEtudiant) : "";
		    boolean critereTestable = false;
		    boolean absenceEnAlternative = contientLitteral
		            && BaremeAttribut.lire(resultat.getResultat().getAttributs().get("valeurSujet")).attendAttributAbsent();
		    for (String groupe : ValeurSujet.split("¦", -1)) {
		        if (absenceEnAlternative && BaremeAttribut.estMarqueurAbsence(groupe)) {
		            critereTestable = true;
		            continue;
		        }
		        // ‡ normalise uniquement les options du groupe où il apparaît.
		        boolean groupeNormalise = groupe.contains("‡");
		        String valeurComparee = groupeNormalise ? valeurSansDollars : ValeurEtudiant;
		        String texteAttendu = groupeNormalise ? normaliserContientSansDollars(groupe) : groupe;
		        for (String option : texteAttendu.split("‡", -1)) {
		            boolean optionTestable = false;
		            boolean tousPresents = true;
		            for (String fragment : option.split("×", -1)) {
		                if (groupeNormalise || !contientLitteral) fragment = fragment.trim();
		                if (fragment.isEmpty()) continue;
		                optionTestable = true;
		                if (!valeurComparee.contains(fragment)) {
		                    tousPresents = false;
		                    break;
		                }
		            }
		            critereTestable |= optionTestable;
		            if (optionTestable && tousPresents) {
		                resultat.setOptionnel(false);
		                resultat.setCorrect(true);
		                resultat.setPoint(resultat.getTotal());
		                return resultat.getResultat();
		            }
		        }
		    }

		    resultat.setOptionnel(!critereTestable);
		    resultat.setCorrect(false);
		    resultat.setPoint(0);
		    return resultat.getResultat();
		}
	   
	   
	private static String normaliserContientSansDollars(String valeur) {
		String normalisee = ESPACES_CONTIENT.matcher(valeur.toLowerCase(Locale.ROOT)).replaceAll(fragment -> {
			String hexadecimal = fragment.group(1);
			String decimal = fragment.group(2);
			if (hexadecimal == null && decimal == null) return "";
			try {
				int caractere = hexadecimal != null ? Integer.parseInt(hexadecimal, 16) : Integer.parseInt(decimal);
				if (caractere == '$' || Character.isWhitespace(caractere)
						|| Character.isSpaceChar(caractere) || caractere == 0x85) return "";
			} catch (NumberFormatException e) {
				// Conserve les références numériques hors plage.
			}
			return fragment.group();
		});
		return normalisee.replace("$", "");
	}

	public static String supprimerApostrophes(String valeur) {
		return APOSTROPHES_CONTIENT.matcher(valeur).replaceAll(fragment -> {
			String referenceNumerique = fragment.group(1);
			if (referenceNumerique == null) return "";
			String caractere = node.decoderEntitesXML("&" + referenceNumerique.toLowerCase(Locale.ROOT) + ";");
			return APOSTROPHES.contains(caractere) ? "" : Matcher.quoteReplacement(fragment.group());
		});
	}

	   public node containsExactSansEspaceSansCase(String ValeurSujet, String ValeurEtudiant, resultatNotationParComparaison resultat) {
		    // Vérification si les deux valeurs ne sont pas nulles
		    if (ValeurSujet == null || ValeurEtudiant == null) {
		        resultat.setOptionnel(true);
		        resultat.setPoint(0);
		        resultat.setTotal(0);
		        throw new IllegalArgumentException("Les deux valeurs ne doivent pas être nulles.");
		    }

		    String valeurEtudiantNorm = normaliser(supprimerApostrophes(ValeurEtudiant));

		    for (String partie : ValeurSujet.split("≡")) {
		        String pattern = normaliser(supprimerApostrophes(partie));
		        if (!pattern.isEmpty() && valeurEtudiantNorm.contains(pattern)) {
		            resultat.setOptionnel(false);
		            resultat.setCorrect(true);
		            resultat.setPoint(resultat.getTotal());
		            return resultat.getResultat();
		        }
		    }

		    resultat.setOptionnel(false);
            resultat.setCorrect(false);
            resultat.setPoint(0);
		    return resultat.getResultat();
		}

	   /**
	    * Supprime les espaces ordinaires et insécables et ignore la casse.
	    * @param s
	    * @return
	    */
	   private String normaliser(String s) {
		    if (s == null) return null;
		    return s.replaceAll("[\\s\\u00A0]+", "").toLowerCase();
		}

		
	
	/**
	 * Charge le barème du critère dans le résultat de comparaison.
	 */
	public resultatNotationParComparaison TraitePoint(String valeurSujet, resultatNotationParComparaison resultat) {
		appliquerBareme(BaremeAttribut.lire(valeurSujet), resultat);
		return resultat;
	}

	private static void appliquerBareme(BaremeAttribut bareme, resultatNotationParComparaison resultat) {
		int points = bareme.pointsEvaluables();
		resultat.setTotal(points);
		resultat.setOptionnel(points == 0);
		if (points > 0 && bareme.repere() != null) {
			resultat.getResultat().addAttribut(BaremeAttribut.ATTRIBUT_RESULTAT, bareme.repere());
		}
	}

	public static int lireBareme(String valeurSujet) {
		return BaremeAttribut.lire(valeurSujet).pointsEvaluables();
	}

	
	
	private static String normaliserBordureAbsente(String valeur) {
		if (valeur == null) return null;
		String texte = valeur.strip();
		if ("none".equalsIgnoreCase(texte) || "aucune ou bordures différentes".equalsIgnoreCase(texte)) {
			return BORDURE_ABSENTE;
		}
		return valeur;
	}

	private node intervalleBordure(String etudiant, String sujet, resultatNotationParComparaison resultat) {
		String[] bornes = sujet.split("→", -1);
		if (bornes.length != 2) {
			resultat.setDescription(resultat.getDescription() + " - Intervalle de bordure incorrect");
			return resultat.getResultat();
		}
		Matcher minimum = EPAISSEUR_BORDURE.matcher(bornes[0]);
		Matcher maximum = EPAISSEUR_BORDURE.matcher(bornes[1]);
		if (!minimum.matches() || !maximum.matches()) {
			resultat.setDescription(resultat.getDescription() + " - Intervalle de bordure incorrect");
			return resultat.getResultat();
		}
		Matcher bordure = EPAISSEUR_BORDURE.matcher(etudiant);
		if (bordure.matches() && correspondALaBorne(bordure, minimum) && correspondALaBorne(bordure, maximum)) {
			double epaisseur = Double.parseDouble(bordure.group(1).replace(',', '.'));
			double min = Double.parseDouble(minimum.group(1).replace(',', '.'));
			double max = Double.parseDouble(maximum.group(1).replace(',', '.'));
			if (epaisseur >= min && epaisseur <= max) {
				resultat.setCorrect(true);
				resultat.setPoint(resultat.getTotal());
			}
		}
		return resultat.getResultat();
	}

	private boolean correspondALaBorne(Matcher bordure, Matcher borne) {
		return (borne.group(2).isEmpty() || borne.group(2).equalsIgnoreCase(bordure.group(2)))
				&& (borne.group(3).isEmpty() || normaliser(borne.group(3)).equals(normaliser(bordure.group(3))));
	}

	private node Intervalle(String A, String Sujet, resultatNotationParComparaison resultat) {
        if (A == null || A.isEmpty() || Sujet == null || Sujet.isEmpty()) {
            resultat.setCorrect(false);
            resultat.setPoint(0);
            return resultat.getResultat();
        }

        String key = resultat.getDescription();
        String[] boundaries = Sujet.split("→");
        if (boundaries.length != 2) {
            resultat.setDescription(key + " - Erreur : Intervalle incorrect");
            resultat.setOptionnel(true);
            resultat.setTotal(0);
            return resultat.getResultat();
        }

        Pattern nonDigitPattern = Pattern.compile("[^0-9,.]");
        double lowerBound;
        double upperBound;
        try {
            lowerBound = Double.parseDouble(nonDigitPattern.matcher(boundaries[0]).replaceAll("").replace(',', '.'));
            upperBound = Double.parseDouble(nonDigitPattern.matcher(boundaries[1]).replaceAll("").replace(',', '.'));
        } catch (NumberFormatException e) {
            resultat.setDescription(key + "Erreur : Format de nombre incorrect");
            resultat.setOptionnel(true);
            return resultat.getResultat();
        }

        // Les erreurs dans la valeur de l'étudiant sont des échecs pour ce critère.
        try {
            double valueA = Double.parseDouble(nonDigitPattern.matcher(A).replaceAll("").replace(',', '.'));
            if (valueA >= lowerBound && valueA <= upperBound) {
                resultat.setCorrect(true);
                resultat.setPoint(resultat.getTotal());
            } else {
                resultat.setDescription(key + "Erreur : Hors de l'intervalle");
            }
        } catch (NumberFormatException e) {
            resultat.setDescription(key + "Erreur : Format de nombre incorrect");
        }
        return resultat.getResultat();
    }

	
	
	/**
	 * Traitement des intervalles simple.<br>
	 * @return
	 */

	private String TraitementIntervalle(String A, String Sujet) {
		
		if(A.length()==0) {
			return "Erreur : ";
		}

		
		String Text[] = Sujet.split("→");
		
		// rechercher un digite une ou plusieur fois en fin.
		Pattern p = Pattern.compile("[^0-9\\.]");
		// création du moteur associé à la regex sur la chaîne A
		// Matcher m0 = p.matcher(Text[0]);
		
		// remplacement de toutes les occurrences par ""
		Text[0]= p.matcher(Text[0]).replaceAll("");
		Text[1] = p.matcher(Text[1]).replaceAll("");
		A = p.matcher(A).replaceAll("");
		
		double b0 = Double.valueOf(Text[0]);
		double b1 = Double.valueOf(Text[1]);
		double v = 0;
		
		try {
			v = Double.valueOf(A);
		}catch(Exception e) {
			return "Erreur : ";
		}
		
		if(v<=b1 && v>=b0 ) return "Correct : ";
		
		return "Erreur : ";
	}
	
	
	
	
	/**
     * Supprime tous les caractères spéciaux et les chiffres d'une chaîne de texte.
     * @param texte Le texte d'entrée à nettoyer.
     * @return Le texte nettoyé ne contenant que des lettres (A-Z, a-z).
     */
    public String nettoyerTexte(String texte) {
        if (texte == null) {
            return "";
        }
        // Remplace tous les caractères qui NE sont PAS des lettres (A-Z, a-z) par une chaîne vide
        return texte.replaceAll("[^a-zA-Z]", "");
    }
	
	
	
	
	
	
	private String TraitementBordure(String Sujet, String B) {
		if(Sujet.isEmpty()) return "Erreur : ";
		
		String TextB[] = B.split(" ");
		String TextA[] = Sujet.split(" ");
		
		if(TextB.length!=3 || TextA.length!=3) return "Erreur : ";
		
		boolean taille = false;
		boolean type = false;
		boolean couleur =false;
		
		// traitement de la taille (epaisseur du trait)
		if(TextA[0].contains("→")) {
			if(TraitementIntervalle(TextB[0], TextA[0]).equals("Correct : ")) taille = true;
			if(TextB[0].equals("thin")) {
				if(TextA[0].equals("0.05pt→0.1pt")) taille = true;
			}
		}else {
			double tailleA = Double.valueOf(TextA[0].replace("pt",""));
			double tailleB = Double.valueOf(TextB[0].replace("pt",""));
			double IT = 0.02;
			if((tailleA<tailleB+IT) && (tailleA>tailleB-IT))taille = true;
		}
		
		
		// traitement du type de trait
		String typeA = TextA[1];
		String typeB = TextB[1];
		
		//trait pointillé
		if(typeA.equals("dash-dot")) typeA="dashed";
		if(typeB.equals("dash-dot")) typeB="dashed";
		if(typeA.equals("dotted")) typeA="dashed";
		if(typeB.equals("dotted")) typeB="dashed";
		if(typeA.equals("fine-dashed")) typeA="dashed";
		if(typeB.equals("fine-dashed")) typeB="dashed";
		if(typeB.equals("dash-dot-dot")) typeB="dashed";
		if(typeA.equals("dash-dot-dot")) typeA="dashed";
		
		if(typeA.equals("double-thin")) typeA="double";
		if(typeB.equals("double-thin")) typeB="double";
		if(typeA.equals("outset")) typeA="double";
		if(typeB.equals("outset")) typeB="double";
		if(typeA.equals("inset")) typeA="double";
		if(typeB.equals("inset")) typeB="double";
		
		
		if(typeA.equals("groove")) typeA="solid";
		if(typeB.equals("groove")) typeB="solid";
		if(typeA.equals("ridge")) typeA="solid";
		if(typeB.equals("ridge")) typeB="solid";
		 
		
		if(typeA.equals(typeB)) type=true;
		
		// traitement de la couleur du trait
		String couleurA = TextA[2].replace("#", "");
		String couleurB = TextB[2].replace("#", "");
		
		if(couleurA.equals(couleurB)) couleur = true;
		
		if(!couleur) {
			if(TraitementCouleur(couleurA, couleurB).equals("Correct : ")) {
				couleur =true;
			}

		}
		
		if(taille && type && couleur) return "Correct : ";
		
		return "Erreur : ";
	}
	
	/**
	 * Traitement de la couleur pour comparaison
	 * @param A
	 * @param B
	 * @return
	 */
	private String TraitementCouleur(String A, String B) {
		if(A.isEmpty()) return "Erreur : ";
		
		// traitement de la couleur du trait
		String couleurA = A.replace("#", "");
		String couleurB = B.replace("#", "");
		
		if(couleurA.equals(couleurB)) return "Correct : ";
		
		if(couleurA.length()==6 && couleurB.length()==6) {
			int  Ared = Integer.parseInt(couleurA.substring(0, 2),16);
			int  Agreen = Integer.parseInt(couleurA.substring(2, 4),16);
			int  Ablue = Integer.parseInt(couleurA.substring(4, 6),16);
			
			int  Bred = Integer.parseInt(couleurB.substring(0, 2),16);
			int  Bgreen = Integer.parseInt(couleurB.substring(2, 4),16);
			int  Bblue = Integer.parseInt(couleurB.substring(4, 6),16);
			
			// couleur dominante avec 10 niveau
			if(Ared>Agreen+10 && Ared>Ablue+10 && Bred>Bgreen+10 && Bred>=Bblue+10) return "Correct : ";//couleur=true; //Couleur dominante rouge
			if(Agreen>Ared+10 && Agreen>Ablue+10 && Bgreen>Bred+10 && Bgreen>Bblue+10) return "Correct : "; //couleur = true; //Couleur dominante vert
			if(Ablue>Ared+10 && Ablue>Agreen+10 && Bblue>Bred+10 && Bblue>Bgreen+10) return "Correct : "; //couleur = true; //Couleur dominante bleu
			if(Ablue==Ared && Ablue==Agreen && Bblue==Bred && Bblue==Bgreen)  return "Correct : "; //couleur = true; //Couleur gris (tous les gris)
			if(procheCouleur(Ared,Bred,Agreen,Bgreen,Ablue,Bblue))  return "Correct : "; //couleur = true; //Couleur gris (tous les gris)
		}
		//if(couleur) return "Correct : ";
		
		return "Erreur : ";
	}
	
	/**
	 * couleur proche
	 * @param S1
	 * @param S2
	 * @return
	 */
	private Boolean procheCouleur(int R1, int R2, int V1, int V2, int B1, int B2) {
		int ecartR = Math.abs(R1-R2);
		int ecartV = Math.abs(V1-V2);
		int ecartB = Math.abs(B1-B2);
		int sommeEcrat = ecartR+ecartV+ecartB;
		if(sommeEcrat < 135) return true;
		return false;
	}
	
	
	
	
	
	
	/**
	 * Traitement des conditions OU
	 * @param A
	 * @param B
	 * @return
	 * @throws UnsupportedEncodingException 
	 */
	private String TraitementOU(String Student, String Sujet) throws UnsupportedEncodingException {
		if(Student==null) Student="none";
		if(Student.isEmpty()) Student="none";
		if(Sujet.contains("null")) Sujet=Sujet.replace("null", "none");
		
		Student=Student.trim().toLowerCase();
		Sujet=Sujet.trim().toLowerCase();
		
		Student=NetTexte(Student,"");
//		Sujet=NetTexte(Sujet,"↕");
		
		String TextB[] = Sujet.split("↕");
		for(int i=0;i<TextB.length;i++) {
			TextB[i] = NetTexte(TextB[i],"");
			if(Student.equals(TextB[i])) return "Correct : ";
		}
		
		return "Erreur : ";
	}
	
	/**
	 * Traitement des conditions OU exactes
	 * @param A
	 * @param B
	 * @return
	 */
	private String TraitementOUExact(String A, String B) {
		if(A==null) A="none";
		if(A.isEmpty()) A="none";
		
		String TextB[] = B.split("¦");
		for(int i=0;i<TextB.length;i++) {
			if (TextB[i].equals("null")) TextB[i]="none";
			if (TextB[i].isEmpty()) TextB[i]="none";
			
			if(A.equals(TextB[i])) return "Correct : ";
		}
		
		return "Erreur : ";
	}
	
	/**
	 * Traitement des conditions OU en supprimant les chiffres
	 * @param A
	 * @param B
	 * @return
	 */
	private String TraitementOUSupprimeChiffreEtsansCase(String A, String B) {
		if(A==null) { return "Erreur : ";}
		if(A.isEmpty()) { return "Erreur : ";}
		if(A.equals("null")) { return "Erreur : ";}
		
		Pattern p = Pattern.compile("[0-9]");
		Matcher m = p.matcher(A);
		A= m.replaceAll("");
		A=A.toLowerCase();
		
		m = p.matcher(B);
		B= m.replaceAll("");
		B=B.toLowerCase();
		
		String TextB[] = B.split("↑");
		for(int i=0;i<TextB.length;i++) {
			if(A.equals(TextB[i].toLowerCase())) return "Correct : ";
		}
		
		return "Erreur : ";
	}
	
	/**
	 * Supprime les dollars
	 * @param A
	 * @return
	 */
	private String SupprimeDollar(String A) {
		if (A==null) return A;
		if (A.isEmpty()) return A;
		
		A = A.replace("⌂", "");
		A = A.replace("$", "");

	
		return A;
	}
	
	/**
	 * Supprime les espaces
	 * @param A
	 * @return
	 */
	private String SupprimeEpaces(String A) {
		if (A==null) return A;
		if (A.isEmpty()) return A;
		
		A = A.replace("¬", "");
		A = A.replace(" ", "");

	
		return A;
	}
	
	
	
	/**
	 * Sans les point
	 * @param B
	 * @return
	 */
	public static String withoutPoint(String B) {
		if(B!=null) if(B.contains("‽")) {
			B=B.substring(0, B.indexOf("‽"));
		}
		return B;
	}
	
	
	
	/**
	 * Supprime les caractères accentués, les espaces, etc...
	 * @param A
	 * @return
	 * @throws UnsupportedEncodingException 
	 */
	public static String NetTexte(String A, String exception) throws UnsupportedEncodingException {
		
//	boolean zz = false;
		
	if (A!=null) {
		
		
		ArrayList<Integer> table1 = new ArrayList<Integer>();
		byte[] V = A.getBytes();
		if(exception.isEmpty()) {
			
				byte[] W = new byte[V.length];
				int c =0;
				for(int i = 0 ; i < V.length;i++) {
					if(V[i]>0) {
					//if (V[i]!=63 && V[i]!=-128 && V[i]!=-103) {  //63 les accents é ; -128 le symbole € -30,-128,-103 l'apostrophe
						W[c]=V[i];
						table1.add((int) W[c]);
						c++;
					}
				}
				A = new String(W,"UTF-8");
		}
		

		
		A=A.toLowerCase().trim();
		
		A=A.replace("@", "");
		A=A.replace("?", "");
		A=A.replace("!", "");
		A=A.replace("α", "");
		A=A.replace("β", "");
		A=A.replace("γ", "");
		A=A.replace("δ", "");
		A=A.replace("ε", "");
		A=A.replace("σ", "");
		A=A.replace("τ", "");
		A=A.replace("ζ", "");
		A=A.replace("η", "");
		A=A.replace("θ", "");
		A=A.replace("ι", "");
		A=A.replace("’", "'");
		A=A.replace("Þ", "");
		A=A.replace(" ", "");
		A=A.replace("'", ""); 
		A=A.replace("?", "");
		A=A.replace("€", "");
		
		A=A.replace("&apos;",""); 
		A=A.replace("&amp;","");
		A=A.replace("&","");
		
		A=A.replace("’", ""); 
		A=A.replace("é", "");
		A=A.replace("e", "");
		A=A.replace("è", "");
		A=A.replace("ê", "");
		
		A=A.replace("o", "");
		A=A.replace("ô", "");
		
		A=A.replace("a", "");
		A=A.replace("â", "");
		A=A.replace("à", "");
		
		A=A.replace("u", "");
		A=A.replace("ù", "");
		A=A.replace("û", "");
		A=A.replace("ü", "");
		
		A=A.replace("ç", "");
		A=A.replace("î", "");
		A=A.replace(":", "");
		A=A.replace("-", "");
		A=A.replace(".", "");
		A=A.replace(",", "");
		A=A.replace("_", "");
		A=A.replace("_", "");
		A=A.replace("(", "");
		A=A.replace(")", "");
		A=A.replace("\"", "");
		A=A.replace("+", "");
		A=A.replace("Œ", "");
		A=A.replace("œ", "");
		A=A.replace("\r", "");
		A=A.replace("\n", "");
		A=A.replace("'", "");

		
		if(!exception.equals("↕")) A=A.replace("↕", "");
		if(!exception.equals("↑")) A=A.replace("↑", "");
		if(!exception.equals("¦")) A=A.replace("¦", "");
		if(!exception.equals("→")) A=A.replace("→", "");
		
	}
	
	
//	if(zz) {
//		ArrayList<Integer> table = new ArrayList<Integer>();
//		System.out.println("-fin-");
//		System.out.println(A);
//		byte[] V = A.getBytes();
//		for(byte bb:V) {
//			table.add((int) bb);
//		}
//		System.out.println(table.toString());
//		System.out.println();
//
//	}
	

	
	
	return A;
}
	
	

	
	public static String retourneEncodageUTF8(String txt){
		if (txt!=null) {
			try {
				txt = new String(txt.getBytes("UTF-8"));
			} catch (UnsupportedEncodingException e) {
				e.printStackTrace();
				System.out.println(e);
			}
		}
        return txt;
	}
	
	/**
	 * Nettoyage des digites en fin de ligne juste avant le symbol $
	 * Permet de supprimer les numéros de page dans les index
	 * Puis nettoyage de la chaîne avec la fonction NetText
	 * @param A
	 * @return
	 * @throws UnsupportedEncodingException 
	 */
	@SuppressWarnings("unused")
	private String Net2Texte(String A) throws UnsupportedEncodingException {
		// rechercher un digite une ou plusieur fois en fin.
		Pattern p = Pattern.compile("[0-9]+$");
		// création du moteur associé à la regex sur la chaîne A
		Matcher m = p.matcher(A);
		// remplacement de toutes les occurrences par ""
		A= m.replaceAll("");
		
		A = NetTexte(A,"");
		return A;
	}
	
	
	/**
	 * Retourne la chaîne sans le numéro à la fin
	 * @param A
	 * @return
	 */
	public static String RemoveLastNumber(String A) {
		Pattern p = Pattern.compile("[0-9]+$");
		Matcher m = p.matcher(A);
		A= m.replaceAll("");
		return A;	
	}
	
	
	/**
	 * 
	 * @param A
	 * @param B
	 * @return
	 */
	public static ArrayList<node> AjouteDansALesNodesB(ArrayList<node> A,ArrayList<node> B){
		for(int i=0; i<B.size();i++) {
			A.add(B.get(i));
		}
		return A;
	}
	



	
	
	
	
}


