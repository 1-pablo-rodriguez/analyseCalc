# 6. Contrôles et statistiques

[Sommaire](README.md) · [← Comprendre la note](feedback-et-notation.md) · [Référence technique →](reference-technique.md)

AnalyseCalc fournit un ensemble d'indicateurs associés aux remises. Cette page décrit le comportement de la version 3.0.0 et les conditions des pénalités automatiques.

**Les indicateurs doivent être interprétés dans leur contexte pédagogique.** Les métadonnées dépendent du logiciel et des sauvegardes. Une erreur commune peut également résulter d'une consigne ou d'une méthode enseignée. Un dépassement statistique ou une ressemblance constitue un signal à examiner, dont la portée dépend des éléments disponibles.

## Comparaison des historiques de modifications

L'option **Vérifier les correspondances entre les fichiers remis** active la comparaison collective des historiques. Pour chaque classeur, le logiciel retient les modifications de contenu de cellule (`table:cell-content-change`) disposant d'une adresse et d'une date.

Deux modifications correspondent lorsque leurs éléments XML pris en compte sont identiques, notamment l'adresse de la cellule et les informations de modification (auteur et date). L'identifiant de modification et l'élément `table:previous` sont exclus de la comparaison. Une modification répétée à l'identique ne compte qu'une fois pour un même fichier.

Le paramètre `number_match` définit le nombre minimal de correspondances pour appliquer la règle. Sa valeur par défaut est 2. Il peut être modifié dans les paramètres de l'évaluation.

Lorsqu'une paire atteint ce seuil, les deux classeurs concernés reçoivent une note automatique de zéro et le feedback indique les correspondances retrouvées.

Le rapport `Verif.xml` contient les fichiers comparés, les modifications communes, leur nombre par paire et l'indication de l'atteinte du seuil. Il est enregistré dans le dossier de l'application.

Le suivi de modifications ODF couvre les événements enregistrés par le tableur. Il ne permet pas de reconstituer avec certitude toutes les actions effectuées dans le classeur.

### Vérification des dates de modifications

Le fichier d'analyse peut définir une date et une heure de début d'évaluation. Lorsque le contrôle des dates est activé, une modification horodatée avant cette limite entraîne une note automatique de zéro avec un message correspondant.

Ce contrôle est indépendant de la case de comparaison collective des fichiers. Désactiver le contrôle par date dans les propriétés pour l'ignorer.

## Rapprochement par métadonnées

Lorsque la comparaison collective est activée et qu'au moins un des deux classeurs ne contient pas de suivi de modifications renseigné, le moteur recherche les associations satisfaisant simultanément les conditions suivantes.

- Date de création enregistrée rigoureusement identique.
- Générateur du classeur identique.
- Différence de durée d'édition d'au plus une minute.
- Différence de note automatique de référence d'au plus 0,5 point.

Les métadonnées nécessaires doivent être présentes et exploitables. Lorsque les conditions sont réunies, la note automatique est ramenée à zéro et un message indique l'existence d'un fichier identique parmi les remises.

Les métadonnées permettent de rapprocher des fichiers, sans fournir une comparaison exhaustive de leur contenu.

## Vitesse de gain des points

La vitesse de gain est calculée individuellement avant les pénalités et avant POINTSPLUS.

**Vitesse (pt/s) = points automatiques gagnés / durée d'édition enregistrée en secondes**

Exemple — 480 points en 600 secondes donnent 0,8 pt/s.

Une durée absente, invalide ou égale à zéro ne permet pas de calculer ce ratio. Les statistiques de vitesses portent sur les remises dont le ratio est exploitable.

### Calcul de la borne haute

Le logiciel calcule Q1, la médiane Q2 et Q3 à partir des ratios triés.

La méthode statistique recherche ensuite un saut inhabituel entre des vitesses successives situées au-dessus de Q3. Pour éviter une borne trop proche de Q3, elle prend en compte une vitesse minimale de départ

```text
Q3 + max(Q3 - Q2, Q2 - Q1)
```

Le seuil d'un saut inhabituel est déterminé à partir des écarts positifs déjà rencontrés.

```text
Seuil = Q3 des écarts + coefficient × (Q3 des écarts - Q1 des écarts)
```

Le coefficient vaut 2 si la moyenne des durées d'édition retenues est inférieure ou égale à 60 minutes, et 2,5 si elle la dépasse. Lorsque trois durées ou plus sont disponibles, le calcul de cette moyenne retire la plus courte et la plus longue.

Le premier saut admissible dépassant le seuil fixe la borne sur la vitesse située juste avant ce saut. Il faut avoir déjà rencontré au moins trois écarts positifs pour appliquer ce test. En l'absence de saut admissible, la vitesse maximale observée est retenue.

### Durée minimale d'édition

Le paramètre `dureeEditionMinimale` est exprimé en secondes. Par défaut, il vaut 300 secondes (5 minutes).

Lorsqu'il est positif, une borne complémentaire est calculée

```text
Borne liée à la durée minimale = total des points automatiques / durée minimale en secondes
```

Par défaut, le moteur retient la plus grande des deux bornes (statistique et liée à la durée minimale). Par exemple, avec 600 points et une durée minimale de 300 secondes, la borne liée à la durée minimale vaut 2 pt/s. Si la borne statistique vaut 1,4 pt/s, la borne finale vaut 2 pt/s.

Si `prioriteDureeMinimaleEdition="true"` et que la durée minimale est positive, la borne est calculée uniquement avec le total des points et la durée minimale.

Une durée minimale égale à zéro désactive ce calcul complémentaire.

### Condition de pénalisation

La règle de vitesse ramène la note automatique à zéro lorsque les deux conditions suivantes sont réunies.

1. La vitesse de gain est strictement supérieure à la borne haute.
2. La note automatique de référence, calculée avec le coefficient initial avant pénalité, est supérieure ou égale à la moitié du barème automatique.

La durée minimale intervient dans le calcul de la borne. Le nombre de révisions du classeur n'intervient pas dans cette condition.

L'histogramme et le nuage de points permettent de visualiser l'ensemble des résultats. Les points rouges représentent les dépassements de la borne haute ou les notes finales nulles. La moyenne des vitesses affichée est calculée avec les valeurs strictement sous la borne haute, et l'écart-type avec les valeurs inférieures ou égales à celle-ci.

### Limites des durées d'édition

La durée enregistrée dans le classeur (`meta:editing-duration`) est une information fournie par le logiciel bureautique. Elle peut différer du temps écoulé depuis la création du document et être affectée par les opérations de sauvegarde.

Le ratio mesure donc une vitesse calculée à partir des métadonnées disponibles. Examiner le contexte de réalisation et les autres éléments du classeur lorsque cette information est atypique.

## Empreintes des erreurs

L'enseignant choisit les nœuds dont les erreurs doivent être suivies dans la fenêtre des attributs, avec le bouton **Suivre les erreurs**.

```xml
<propertiesCell Bordures="0.5pt solid #000000‽2"
                suivi_erreur="true"/>
```

Pour chaque remise admissible, AnalyseCalc conserve les critères dotés de points qui comportent une erreur et appartiennent aux nœuds suivis. Il encode les emplacements, les critères et les valeurs erronées, trie les entrées de manière stable et calcule une empreinte SHA-256.

Les erreurs peuvent être identiques au caractère près, même lorsque d'autres propriétés des classeurs diffèrent. Par exemple, deux étudiants peuvent tous deux avoir une largeur de colonne incorrecte, mais les valeurs `2.2cm` et `3cm` correspondent à deux erreurs différentes.

Pour l'attribut `Police`, les chiffres sont retirés avant le calcul des empreintes. Cela permet de rapprocher des noms de styles tels que `Arial` et `Arial1`.

### Erreurs distinctes et occurrences

Les occurrences sont conservées dans l'empreinte avec leur emplacement. Le nombre d'erreurs distinctes regroupe les répétitions d'un même couple attribut-valeur dans une même feuille.

Par exemple, une même bordure incorrecte sur dix cellules d'une feuille correspond à dix occurrences et à une erreur distincte.

Les remises avec une note automatique maximale ou une note automatique naturellement nulle sont exclues de ce regroupement. Une remise ramenée à zéro par une pénalité peut être analysée.

### Condition de division de la note par deux

La note automatique est divisée par deux lorsqu'au moins deux étudiants distincts remplissent toutes les conditions suivantes.

- Appartiennent à un même groupe d'empreintes d'erreurs identiques.
- Partagent au moins trois erreurs distinctes.
- Ont exactement la même note automatique avant pénalités.
- Possèdent également une empreinte identique de l'ensemble des comparaisons (`true` et `false`, emplacements et valeurs).

La note manuelle POINTSPLUS, si elle existe, est ajoutée ensuite. Une note automatique déjà ramenée à zéro reste à zéro, et les messages des différentes pénalités peuvent être présents ensemble.

Le panneau **E** du feedback présente les groupes, leurs erreurs communes et le nombre de remises associées. Les noms des membres sont affichés dans le groupe auquel appartient l'étudiant concerné.

## Autres signaux de provenance

Certaines anomalies documentaires peuvent également déclencher le message « Généré par une IA » dans la version actuelle, notamment un fichier `meta.xml` absent, une date de création explicitement nulle, un auteur initial `openpyxl` ou des bordures répétées correspondant au motif analysé par le logiciel.

Ces signaux sont des heuristiques sur la structure et les métadonnées du document. La présence d'un signal mérite un examen du classeur et de ses conditions de création.

## Bilan de la promotion

À la fin de la correction, le panneau de messages présente la moyenne, la médiane, les notes minimale et maximale, la répartition des notes autour de la moitié du barème, les statistiques de réussite par repère, les vitesses de gain, les empreintes communes et les avertissements.

Les règles de calcul sont consultables dans [evaluerLesFichiersEtudiants.java](../src/evaluer/evaluerLesFichiersEtudiants.java), [verificationHistorique.java](../src/evaluer/verificationHistorique.java), [EmpreinteErreurs.java](../src/evaluer/EmpreinteErreurs.java) et [creerNodeEvaluationEtudiant.java](../src/xml/creerNodeEvaluationEtudiant.java).

[Suivant — Référence technique et dépannage →](reference-technique.md)
