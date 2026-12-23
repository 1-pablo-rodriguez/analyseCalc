# 7. Référence technique et dépannage

[Sommaire](README.md) · [← Contrôles et statistiques](controles-et-statistiques.md)

Cette page rassemble les informations utiles aux enseignants qui souhaitent éditer un fichier d'analyse XML et aux développeurs qui consultent les sources.

## Architecture du fichier d'analyse

Le fichier d'analyse contient un nœud `classeur`, ses feuilles, les propriétés des cellules et les paramètres de l'évaluation. Les fichiers stockés dans la base indexée contiennent également les renseignements de l'évaluation, par exemple son nom et son niveau.

L'extrait suivant illustre l'organisation d'une partie d'un fichier généré. Conserver les autres propriétés produites par AnalyseCalc lorsque vous modifiez une analyse.

```xml
<classeur titre="TD — Calculs" bareme="20" progression="1">
  <feuille nomFeuille="Ventes‽2" evaluer="true" titre1="Feuille Ventes">
    <colonne RefColonne="1" RefColDansClasseur="A"
             evaluer="true" LargeurColonne="4cm→5cm‽2"/>
    <ligne RefLigne="2" evaluer="true">
      <cellule RefLigne="2" RefColonne="1" evaluer="true">
        <propertiesCell contenuCell="Produit‽2-rep:Libelles"
                        Bordures="0.5pt solid #000000‽2"
                        suivi_erreur="true"/>
      </cellule>
      <cellule RefLigne="2" RefColonne="2" evaluer="true">
        <propertiesCell contenuCell="Quantité‽2-rep:Libelles"/>
      </cellule>
    </ligne>
    <groupePoints nom="En-tête de la table"
                  plage="A2:B2" attribut="contenuCell"
                  mode="tout-ou-rien"/>
  </feuille>
  <POINTSPLUS evaluer="false" baremePointsPlus="5" image=""/>
</classeur>
```

Les références numériques de ligne et de colonne commencent à 1. La colonne A correspond donc à `RefColonne="1"`.

### Attributs de configuration

| Attribut | Signification |
|---|---|
| `titre` | Titre de l'exercice |
| `bareme` | Note maximale automatique |
| `progression` | Coefficient de progression |
| `dureeEditionMinimale` | Durée minimale en secondes (300 par défaut) |
| `prioriteDureeMinimaleEdition` | Priorité de la borne calculée par la durée minimale (`false` par défaut) |
| `dureeEvaluationMinutes` | Durée prévue de l'évaluation en minutes |
| `controleDureeEvaluation` | Activer l'ajustement du coefficient selon la durée |
| `modificationDateMini` | Date et heure minimale d'une modification, au format ODF |
| `controleDateModificationMini` | Activer la vérification des dates de modifications |
| `evaluer` | Activer un élément évalué |
| `suivi_erreur` | Inclure les erreurs de l'élément dans le calcul d'empreinte |
| `titre1`, `titre2`, `titre3` | Titres de présentation dans les feedbacks |
| `saut` | Séparation dans le feedback |
| `image`, `affichageimage` | Image associée à un nœud communication et activation de son affichage |

Respecter la casse des noms d'attributs et les unités. Une propriété absente du sujet peut avoir un comportement par défaut différent de celui d'une propriété explicitement activée.

### Caractères spéciaux XML

Les caractères utilisés dans une valeur doivent être compatibles avec la syntaxe XML.

| Caractère dans la valeur | Écriture dans l'attribut XML |
|---|---|
| Guillemet double | `&quot;` |
| Esperluette | `&amp;` |
| Inférieur à | `&lt;` |
| Retour à la ligne | `&#10;` ou `&#x0a;` |

Par exemple, une formule avec une chaîne entre guillemets s'écrit ainsi.

```xml
Formule="of:=LEFT([.A4];FIND(&quot;@&quot;;[.A4])-1)‽40-rep:FormuleGauche"
```

Dans la fenêtre des attributs, saisir la valeur et laisser le logiciel sérialiser le XML.

## Organisation des sources

Le projet utilise Java 19 et Swing. La distribution Windows inclut un runtime Java 21.

| Package | Responsabilité | Fichiers principaux |
|---|---|---|
| `fenetres` | Interface utilisateur | [mainApp](../src/fenetres/mainApp.java), [create](../src/fenetres/create.java), [evaluate](../src/fenetres/evaluate.java), [attributs](../src/fenetres/attributs.java), [proprieteFichierAnalyse](../src/fenetres/proprieteFichierAnalyse.java) |
| `AnalyseCalc` | Lecture et transformation des classeurs ODS | [Classeur2](../src/AnalyseCalc/Classeur2.java) |
| `evaluer` | Analyse des remises et regroupement des résultats | [evaluerNodesClasseurStudent](../src/evaluer/evaluerNodesClasseurStudent.java), [evaluerLesFichiersEtudiants](../src/evaluer/evaluerLesFichiersEtudiants.java) |
| `outils` | Comparaisons, barèmes, statistiques et génération HTML | [outils](../src/outils/outils.java), [BaremeAttribut](../src/outils/BaremeAttribut.java), [feedback2](../src/outils/feedback2.java) |
| `xml` | Manipulation des nœuds XML et calcul de la note | [node](../src/xml/node.java), [creerNodeEvaluationEtudiant](../src/xml/creerNodeEvaluationEtudiant.java) |
| `baseEvaluation` | Gestion de la base indexée | [IndexBaseEvaluation](../src/baseEvaluation/IndexBaseEvaluation.java) |
| `baseListesEtudiants` | Gestion des listes étudiantes | [Sources](../src/baseListesEtudiants/) |
| `calc` | Paramètres généraux et valeurs par défaut | [commandes](../src/calc/commandes.java) |

Pour compiler le projet ou produire un installateur Windows, consulter le [dossier installation](../installation/README.md).

## Dépannage

### Une feuille n'est pas trouvée

Vérifier le nom de la feuille dans le sujet et dans le classeur remis. Les accents, la casse et les espaces aux extrémités sont normalisés. Un `s` final est toléré lorsque la recherche ne crée pas de conflit avec une autre feuille attendue.

### Une colonne ou une cellule n'est pas évaluée

Vérifier sa référence, l'activation des nœuds correspondants, la présence du barème et la valeur de l'attribut dans le fichier d'analyse. La lecture prend en compte les lignes et colonnes répétées dans l'ODS. Une limite par défaut de 130 lignes est définie dans `calc.commandes`, à travers `NOMBRE_MAXIMAL_LIGNES_PAR_DEFAUT`.

### Une formule renvoie false alors que le résultat est correct

Comparer la valeur de `Formule` dans le feedback avec la formule du sujet. Le résultat calculé peut être correct avec une méthode différente de celle demandée. Utiliser une tolérance seulement si cette autre méthode est admise par les consignes.

### Le groupe de points est invalide

L'erreur « doit définir une seule évaluation avec des points » indique généralement un critère manquant, une erreur de casse dans le nom d'attribut ou un doublon pour une cellule.

Vérifier chaque cellule des plages du groupe. Se reporter au [chapitre des groupes de points](codes-evaluation.md#les-groupes-de-points).

### Une note POINTSPLUS est provisoire

Vérifier le chemin du dossier `POINTSPLUS`, le nom du fichier `prenom_nom_pointsplus.ods`, le nom exact de la feuille `Feuille1`, les valeurs numériques des colonnes B et C et le total du barème manuel.

### Le titre de l'évaluation n'apparaît pas

Vérifier le champ **Titre de l'exercice** puis enregistrer les propriétés et régénérer les feedbacks. Les documents déjà produits correspondent à la correction lors de laquelle ils ont été créés.

### La note est réduite ou ramenée à zéro

Lire les messages sous la note et les panneaux statistiques. Les conditions de pénalisation automatique sont décrites dans [Contrôles et statistiques](controles-et-statistiques.md).

### Le fichier de notes manque des étudiants

Sélectionner la liste nominative correspondant à l'évaluation, vérifier les identifiants et contrôler l'option d'export CSV. Les étudiants identifiés dans la liste mais sans remise sont ajoutés au CSV avec une note de zéro.

## Signaler un problème

Ouvrir une [Issue GitHub](https://github.com/1-pablo-rodriguez/analyseCalc/issues) et indiquer la version d'AnalyseCalc, les étapes de reproduction, le message d'erreur et, si possible, un fichier d'exemple anonymisé permettant de reproduire le comportement.

[Retour au sommaire de la documentation](README.md)
