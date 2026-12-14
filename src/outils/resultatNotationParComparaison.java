package outils;

import xml.node;

public class resultatNotationParComparaison  {
		public static final String ATTRIBUT_CRITERE = "critere";
	
		private boolean optionnel; // 
        private boolean correct; // 
        private String nomNode;
        private String description; // 
        private String valeurSujet; //
        private String valeurEtudiant; //
        private int point; // 
        private int total; // 
        private node resultat = new node("resultat");
        
        /**
         * Resultat de l'évaluation.
         * @param optionnel : par defaut la valeur est false.
         * @param correct : par défaut la valeur est false.
         * @param nomNode : le nom du node qui contient l'attribut.
         * @param description : le nom de l'attribut.
         * @param valeurSujet :  la valeur de l'attribut dans le sujet.
         * @param valeurEtudiant : la valeur de l'attribut dans le fihcier étudiant.
         * @param point : les points gagngés par l'étudiant.
         * @param total : le nombre de point si correct juste.
         */
        public resultatNotationParComparaison(boolean optionnel ,boolean correct, String nomNode,
        		String description, String valeurSujet, String valeurEtudiant, int point, 
        		int total) {
        	this.optionnel = optionnel;
        	this.correct = correct;
        	this.nomNode = nomNode;
            this.description = description;
            this.valeurSujet = valeurSujet;
            this.valeurEtudiant = valeurEtudiant;
            this.point = point;
            this.total = total;
            this.resultat.getAttributs().put("optionnel",String.valueOf(optionnel));
            this.resultat.getAttributs().put("correct",String.valueOf(correct));
            this.resultat.getAttributs().put("nomNode",nomNode);
            this.resultat.getAttributs().put(ATTRIBUT_CRITERE,description);
            this.resultat.getAttributs().put("description",description);
            this.resultat.getAttributs().put("valeurSujet",valeurSujet);
            this.resultat.getAttributs().put("valeurEtudiant",valeurEtudiant);
            this.resultat.getAttributs().put("point",String.valueOf(point));
            this.resultat.getAttributs().put("total",String.valueOf(total));
        }
        
        public resultatNotationParComparaison(node resultat) {
        	this.resultat = resultat;
        	this.optionnel = Boolean.valueOf(this.resultat.getAttributs().get("optionnel"));
        	this.correct = Boolean.valueOf(this.resultat.getAttributs().get("correct"));
        	this.nomNode = this.resultat.getAttributs().get("nomNode");
        	this.description = this.resultat.getAttributs().get("description");
        	this.valeurSujet = this.resultat.getAttributs().get("valeurSujet");
        	this.valeurEtudiant = this.resultat.getAttributs().get("valeurEtudiant");
        	this.point = Integer.valueOf(this.resultat.getAttributs().get("point"));
        	this.total = Integer.valueOf(this.resultat.getAttributs().get("total"));
        }

        // **Getters et Setters**
        public boolean isOptionnel() {
            return optionnel;
        }

        public void setOptionnel(boolean optionnel) {
            this.optionnel = optionnel;
            this.resultat.getAttributs().put("optionnel",String.valueOf(optionnel));
        }
        
        public boolean isCorrect() {
            return correct;
        }

        public void setCorrect(boolean correct) {
            this.correct = correct;
            this.resultat.getAttributs().put("correct",String.valueOf(correct));
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
            this.resultat.getAttributs().put("description",description);
        }
        
        public String getValeurSujet() {
            return description;
        }

        public void setValeurSujet(String valeurSujet) {
            this.valeurSujet = valeurSujet;
            this.resultat.getAttributs().put("valeurSujet",valeurSujet);
        }
        
        public String getNomNode() {
            return nomNode;
        }
        
        public void setValeurEtudiant(String valeurEtudiant) {
            this.valeurEtudiant = valeurEtudiant;
            this.resultat.getAttributs().put("valeurEtudiant",valeurEtudiant);
        }
        
        public String getValeurEtudiant() {
            return valeurEtudiant;
        }

        public void setNomNode(String nomNode) {
            this.nomNode = nomNode;
            this.resultat.getAttributs().put("nomNode",nomNode);
        }

        public int getPoint() {
            return point;
        }

        public void setPoint(int valeur) {
            this.point = valeur;
            this.resultat.getAttributs().put("point",String.valueOf(point));
        }
        
        public int getTotal() {
            return total;
        }

        public void setTotal(int total) {
            this.total = total;
            this.resultat.getAttributs().put("total",String.valueOf(total));
        }
        
        
        public node getResultat() {
			return resultat;
		}

		public void setResultat(node resultat) {
			this.resultat = resultat;
		}

		// **Affichage des informations de l'objet Constituer**
        @Override
        public String toString() {
            return "resultat { " +
            		"Optionnel =  " + optionnel +
                    ", Correct = " + correct +
                    ", nomNode = '" + nomNode + "'" +
                    ", description = '" + description + "'" +
                    ", valeurSujet = '" + valeurSujet + "'" +
                    ", valeurEtudiant = '" + valeurEtudiant + "'" +
                    ", point = " + point +
                    ", total = " + total +
                    " }";
        }
        

        
    }


