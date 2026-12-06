# Gilded Rose — kata de refactoring en Java

Implémentation Java de l'exercice [Gilded Rose](https://github.com/emilybache/GildedRose-Refactoring-Kata),
menée comme un **refactoring à comportement constant** : les règles métier n'ont pas été modifiées
et la classe `Item` est restée intacte, comme l'exige le kata.

## Prérequis

- JDK 8 ou plus récent
- Maven (ou Gradle, les deux builds sont fournis)

## Lancer les tests

```bash
./mvnw test
# ou, avec Maven installé
mvn test
# ou avec Gradle
./gradlew test
```

La suite contient **24 tests** :

- des **tests de caractérisation** qui figent le comportement existant, qu'il soit correct ou non
  (article normal, Aged Brie, Sulfuras, Backstage passes, seuils 10/5 jours, péremption, bornes 0/50,
  article inconnu, Conjured) ;
- un **golden master** de 30 jours (`src/test/resources/golden-master-30-days.txt`) généré depuis
  l'implémentation d'origine, qui garantit qu'aucune sortie observable ne change.

## Déroulé du travail

```
chore: import the Java Gilded Rose kata
test:  characterize legacy Gilded Rose behaviour
refactor: extract per-item update rules
```

1. **Tests d'abord** : le comportement d'origine est figé, y compris ses défauts.
2. **Refactoring** : `GildedRose.updateQuality` délègue maintenant à une petite classe par type
   d'article, sans changer une seule valeur produite.
3. Chaque étape a été validée avec les tests au vert. Les tests ont aussi été vérifiés par mutation :
   casser volontairement une règle fait échouer la suite.

## Organisation du code

```
src/main/java/com/gildedrose/
├── GildedRose.java          point d'entrée, itère sur les articles
├── ItemUpdater.java         interface commune aux règles
├── NormalItemUpdater.java   article normal (et tout nom inconnu)
├── AgedBrieUpdater.java     Aged Brie
├── BackstagePassUpdater.java Backstage passes
├── SulfurasUpdater.java     Sulfuras (légendaire, jamais modifié)
├── ItemUpdaterFactory.java  choisit la règle selon le nom
├── ItemQuality.java         bornes de qualité 0..50
├── ItemNames.java           noms des articles
└── Item.java                fourni par le kata, non modifié
```

## Comportement figé, non corrigé

Le but de l'exercice étant le refactoring, les défauts du code d'origine sont conservés :

- les articles **Conjured** ne sont pas implémentés : ils se dégradent comme un article normal ;
- **Sulfuras** ne voit jamais sa qualité ni sa date de péremption changer, et sa qualité n'est pas
  plafonnée à 50.

## Lancer la fixture TextTest

```bash
./gradlew -q text
./gradlew -q text --args 10
```
