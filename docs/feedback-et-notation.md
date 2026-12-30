# 5. Comprendre la note et le feedback

[Sommaire](README.md) · [← Corriger les classeurs](corriger-classeurs.md) · [Contrôles et statistiques →](controles-et-statistiques.md)

## Du point à la note

Chaque critère réussi rapporte les points définis dans le fichier d'analyse. Les points gagnés sont additionnés, après application des règles de groupes de points. Le total de points est constitué par l'ensemble des critères évalués.

La note automatique avant pénalité est calculée selon la formule

**Note = barème × (points gagnés / points totaux)<sup>coefficient de progression</sup>**

Le barème et le coefficient sont définis dans les propriétés du fichier d'analyse. Par défaut, le barème est de 20 et le coefficient vaut 1.

Par exemple, 750 points gagnés sur un total de 1 000, avec un barème de 20 et un coefficient de 2, donnent 11,25 sur 20.

### Coefficient de progression

Un coefficient compris entre 0 et 1 valorise davantage les réussites partielles. Un coefficient de 1 établit une relation linéaire entre les points et la note. Un coefficient supérieur à 1 valorise davantage une réussite proche de la totalité des critères.

![Effet du coefficient de progression sur la note sur 20, pour les coefficients 0,5, 1, 2 et 3](coefficient-progression.png)

La ligne verticale à 50 % permet de comparer les quatre coefficients pour un même résultat. Lorsque tous les points sont obtenus, la note atteint le barème quel que soit le coefficient.

| Pourcentage des points | Coef. 0,5 | Coef. 1 | Coef. 2 | Coef. 3 |
|---:|---:|---:|---:|---:|
| 25 % | 10,00 | 5,00 | 1,25 | 0,31 |
| 50 % | 14,14 | 10,00 | 5,00 | 2,50 |
| 75 % | 17,32 | 15,00 | 11,25 | 8,44 |
| 100 % | 20,00 | 20,00 | 20,00 | 20,00 |

Le coefficient permet à l'enseignant d'adapter la progression de la note à la difficulté des tâches, aux objectifs pédagogiques et aux résultats observés durant les TD précédents.

Lorsque l'option de prise en compte de la durée de l'évaluation est activée, chaque minute supplémentaire de durée d'édition enregistrée augmente le coefficient de 0,1. Les fractions de minute sont prises en compte proportionnellement.

### Expérimenter le coefficient de progression

Le simulateur interactif permet de visualiser la relation
entre les points obtenus et la note automatique.

Pour comprendre le rôle du coefficient :

1. Fixez le barème à 20.
2. Sélectionnez un taux de réussite de 75 %.
3. Positionnez le coefficient de progression à 1.
4. Diminuez progressivement le coefficient jusqu'à 0,5.
5. Augmentez ensuite le coefficient jusqu'à 3.
6. Comparez les notes obtenues avec la note proportionnelle.

<p align="center">
  <a href="https://1-pablo-rodriguez.github.io/analyseCalc/simulateur-progression.html">
    <img src="simulateur-progression.svg"
         alt="Comparaison des courbes de progression"
         width="650">
  </a>
</p>

[![Lancer la simulation](https://img.shields.io/badge/Simulation-Modifier%20le%20coefficient-355F91?style=for-the-badge)](https://1-pablo-rodriguez.github.io/analyseCalc/simulateur-progression.html)

Le coefficient ne modifie pas les points gagnés par
l'étudiant. Il modifie la fonction mathématique qui
transforme ces points en note.

### Notation manuelle

Si POINTSPLUS est activé, la note manuelle s'ajoute à la note automatique après application de ses éventuelles pénalités. Le barème final est la somme des deux barèmes.

**Exemple** — 12,60/15 en automatique et 4/5 en manuel donnent 16,60/20.

## Lire le feedback étudiant

![Résultat fictif avec notes par feuille et notation manuelle](feedback-exemple.png)

Le feedback est un document HTML autonome. Il peut être ouvert dans un navigateur. Son menu fixe permet de revenir à la section Résultat, d'atteindre les titres, de replier ou développer les sections et de modifier la taille du texte.

### Résultat

La première section présente la note finale et le barème, le coefficient de progression, les éventuels messages associés à la note et les points automatiques obtenus. Elle affiche également le nom du fichier remis, le générateur et la date de création figurant dans le classeur.

Pour chaque feuille, une barre colorée représente la proportion des points gagnés. Une note indicative par feuille est affichée au prorata du barème de cette feuille, avec son propre taux de réussite et le coefficient de progression.

Avec un coefficient différent de 1, la somme des notes indicatives des feuilles peut différer de la note automatique globale. La note finale utilise le taux global des points gagnés.

### Réussite par repère

Pour chaque repère défini dans le sujet, une barre indique le pourcentage des critères réussis et le nombre de comparaisons correctes sur le total.

Cette information permet de visualiser la maîtrise de compétences telles que les formules, les références absolues ou la mise en forme.

### Groupes de points · Tout ou rien

La section indique le nom et les plages de chaque groupe, les attributs évalués, le nombre de cellules validées, les cellules en échec et les points accordés.

La note associée à un groupe représente sa contribution au barème automatique au prorata des points de l'évaluation. Elle est affichée séparément de la note globale.

### Détails de tous les éléments analysés

Le tableau détaillé permet de repérer une erreur avec précision.

| Colonne | Signification |
|---|---|
| feuille | Feuille concernée |
| Référence | Adresse de l'élément |
| correct | Résultat individuel de la comparaison (`true` ou `false`) |
| description | Propriété évaluée |
| valeurEtudiant | Valeur lue dans le classeur remis |
| valeurSujet | Valeur attendue et code d'évaluation |
| GroupePoints | Groupe de points associé, le cas échéant |
| Note | Contribution au barème au prorata du total automatique |

Pour un critère appartenant à un groupe, la colonne Note renvoie vers le groupe. Une comparaison individuelle peut réussir alors que les points ne sont pas obtenus si un autre critère du groupe échoue.

Les notes associées aux critères ou aux groupes sont proportionnelles à leurs points et constituent des indications de barème. Le calcul du coefficient de progression et des pénalités intervient dans la note globale.

### Notation manuelle

Si POINTSPLUS est activé, une section dédiée affiche les intitulés des éléments, les notes et les barèmes manuels. Une illustration peut être intégrée par l'enseignant.

## Les panneaux d'information

Les informations complémentaires sont accessibles à proximité de la note.

| Icône | Informations |
|---|---|
| **i** | Moyenne, médiane, notes minimales et maximales, effectifs et histogramme des notes de l'ensemble des remises |
| **v** | Vitesse de gain de points, statistiques de vitesses et nuage de points |
| **E** | Groupes de remises partageant des erreurs identiques, pour les critères suivis |
| **c** | Explication du coefficient de progression appliqué et courbe de calcul de la note |

![Panneau d'information statistique des notes, exemple fictif](statistiques-exemple.png)

Les panneaux sont consultables par survol ou en cliquant sur leur icône. Certaines informations dépendent des paramètres et des résultats disponibles.

[Télécharger le feedback de démonstration](feedback-exemple.html).

[Suivant — Contrôles et statistiques →](controles-et-statistiques.md)
