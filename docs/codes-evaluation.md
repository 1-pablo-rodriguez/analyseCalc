# 3. Codes d'évaluation et groupes de points

[Sommaire](README.md) · [← Créer une évaluation](creer-evaluation.md) · [Corriger les classeurs →](corriger-classeurs.md)

## Attribuer des points

Chaque critère est défini à partir d'une propriété du classeur. Le symbole `‽` sépare la valeur attendue du nombre de points.

```xml
contenuCell="Total‽2"
```

Cette propriété rapporte 2 points si sa valeur correspond à celle attendue. Sans symbole `‽`, l'attribut n'apporte aucun point. Les points doivent être des entiers compris entre 1 et 10 000 pour chaque critère.

La fenêtre des attributs d'AnalyseCalc construit cette syntaxe lorsque vous cochez **Évaluer** et saisissez le nombre de points.

## Choisir une comparaison

Lorsque plusieurs réponses peuvent être admises, un code explicite permet d'adapter la tolérance. Dans les exemples ci-dessous, les fragments figurent avant `‽`.

| Code | Comportement | Exemple |
|---|---|---|
| Aucun | Égalité stricte de la valeur comparée | `Total‽2` |
| `¦` | Contient au moins un fragment, avec casse, espaces et sauts de ligne exacts | `Total¦Somme‽2` |
| `≡` | Contient au moins un fragment après suppression des espaces et des apostrophes, en ignorant la casse | `Chiffre d'affaires≡‽2` |
| `‡` | Contient au moins un fragment en ignorant la casse, les espaces et les signes dollar | `SUM([.A1:.A10])‡‽5` |
| `×` | Tous les fragments doivent être présents | `SUM×A1×A10‽5` |
| `→` | Valeur numérique comprise entre deux bornes incluses | `2.5cm→3cm‽2` |
| `Null` ou `NaN` | L'absence de l'attribut est acceptée | `Null‽1` |

Pour rechercher un seul fragment avec `¦`, `≡` ou `‡`, placer le symbole à la fin de celui-ci.

### Contenu littéral

```xml
contenuCell="Roman bilingue¦‽5"
```

L'expression exacte « Roman bilingue » doit être présente. Une autre casse ou un espace ajouté à l'intérieur du fragment peut provoquer un échec.

### Contenu normalisé

```xml
contenuCell="Coût&#10;restauration (€)≡‽12"
```

Le code `≡` permet ici de tolérer la casse et les différences d'espacement, y compris le retour à la ligne. Pour exiger ce retour à la ligne, utiliser une comparaison stricte ou `¦`.

### Comparer des formules

Les formules sont analysées sous leur représentation ODF. Les noms de fonctions peuvent ainsi différer de ceux affichés dans l'interface française du tableur.

```xml
Formule="of:=SUM([.B2:.B10])‽10-rep:FormuleSomme"
```

Cette règle exige la formule attendue. Pour tolérer des différences d'espacement et des références comportant des signes dollar, utiliser `‡`.

```xml
Formule="of:=MID([.B4];FIND(&quot; &quot;;[.B4])+1;‡‽40-rep:Formule_STXT_TROUVE"
```

La recherche porte uniquement sur le fragment indiqué. Une partie de la formule laissée en dehors du fragment devient libre. Si la consigne exige précisément des références absolues ou mixtes, conserver les signes dollar dans la comparaison en utilisant un code adapté.

### Combiner OU et ET

```xml
Formule="SUM×[.B2:.B10]¦AVERAGE×[.B2:.B10]‽5"
```

Un des groupes séparés par `¦` doit être réussi. Les fragments séparés par `×` à l'intérieur du groupe doivent tous être présents. Avec `¦`, la comparaison reste littérale. Utilisé seul, `×` tolère la casse et certains espaces.

### Tolérer l'absence d'une propriété

```xml
CouleurArrierPlan="Null¦#ffffff‽2"
```

Les points sont accordés à un classeur dont l'attribut est absent ou dont la valeur contient `#ffffff`. Cela permet par exemple de reconnaître les situations où une couleur blanche est enregistrée explicitement ou laissée par défaut.

### Précisions sur les intervalles

```xml
LargeurColonne="6cm→7cm‽2-rep:LargeurColonne"
```

Les bornes sont inclusives. Pour les largeurs et hauteurs, exemple à utiliser avec des valeurs positives exprimées dans une unité comparable.

Pour les bordures, le moteur dispose d'une comparaison spécifique de l'épaisseur et peut tenir compte du type et de la couleur renseignés dans les bornes. Tester une valeur à chaque extrémité de l'intervalle.

### Options historiques

La fenêtre des attributs présente aussi les codes `¢`, `↑`, `↕` et `†`. Dans la version 3.0.0, les comparaisons `¢` et `↑` nettoient le texte en conservant uniquement les lettres ASCII. Le moteur général ne contient pas de branche dédiée pour `↕` et `†`. Pour une évaluation reproductible, privilégier les codes du tableau et vérifier les résultats avec un classeur de test.

Le code des comparaisons est consultable dans [outils.java](../src/outils/outils.java).

## Repères statistiques

Le suffixe `-rep:nom`, placé à la fin d'un attribut doté de points, associe le critère à une compétence.

```xml
Formule="of:=AVERAGE([.B2:.B10])‽10-rep:FormuleMoyenne"
Bordures="0.5pt solid #000000‽2-rep:Bordures"
```

Un nom de repère peut comprendre des lettres, des chiffres, des tirets et des underscores. Il doit commencer par une lettre, un chiffre ou un underscore, sans espace.

Les occurrences d'un même repère sont regroupées dans le feedback et dans le bilan global. Un repère comptant huit critères réussis sur dix indique 80 % de réussite, indépendamment du nombre de points de chaque critère. Les échecs sont inclus dans le total.

Les repères sont affichés par ordre alphabétique.

## Les groupes de points

Une tâche peut être évaluée globalement, par exemple la réussite d'un tri sur une table de données ou la mise en forme d'un ensemble de cellules.

### Créer un groupe

1. Sélectionner la feuille concernée dans l'arborescence.
2. Ouvrir le menu contextuel et choisir **Ajouter un groupe de points…**.
3. Renseigner un nom facultatif, les plages et les attributs à associer.
4. Choisir le mode `tout-ou-rien` et confirmer.

```xml
<groupePoints nom="Réussite du tri"
              plage="A4:A33"
              attribut="contenuCell"
              mode="tout-ou-rien"/>
```

Le nœud `groupePoints` doit être directement rattaché à la feuille. Chaque cellule de la plage doit posséder exactement un critère doté de points pour chaque attribut demandé et être activée dans l'analyse.

Si une plage comporte 30 cellules évaluées à deux points, le groupe représente 60 points. Il rapporte 60 points si toutes les cellules réussissent le critère et zéro point si une seule cellule échoue.

### Plusieurs plages et plusieurs attributs

```xml
<groupePoints nom="Mise en forme de la table"
              plage="A1:A6;A10:A12"
              attribut="Bordures,CouleurArrierPlan"
              mode="tout-ou-rien"/>
```

Le point-virgule sépare les plages et la virgule sépare les attributs. Les deux critères doivent être réussis dans toutes les cellules des plages.

### Groupes et plages qui se chevauchent

Plusieurs groupes peuvent être déclarés sur la même feuille, y compris lorsqu'ils partagent des cellules et des attributs.

Un critère commun rapporte ses points une seule fois dès qu'un de ses groupes est validé. Le feedback présente séparément les points communs afin d'éviter le double comptage.

Le tableau détaillé du feedback conserve le résultat individuel de chaque comparaison et indique `(voir groupe)` dans la colonne Note. Un critère individuel peut être réussi alors que le groupe dont il dépend échoue.

### Erreurs de configuration

Si l'application signale qu'une cellule doit définir une seule évaluation avec des points pour un attribut, vérifier les éléments suivants.

- Les noms d'attributs, en respectant la casse, par exemple `contenuCell`.
- L'activation de la feuille, des lignes et des cellules.
- La présence du symbole `‽` et d'un barème positif.
- L'absence du même attribut évalué deux fois dans les propriétés de la même cellule.

[Suivant — Corriger les classeurs →](corriger-classeurs.md)
