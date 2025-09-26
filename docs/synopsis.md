# Synopsis


## Introduction

Partie avec des slides.

A présenter :
- qui sommes-nous ?
- Shodo Boost
- pourquoi on est là
- pourquoi Gilded Rose ?
- ce que l'auditoire peut attendre
  - exploration poussée du kata

### Présentation rapide du kata

> On est sûrs que vous avez déjà vu du code aussi horrible, voire pire.
> 
> En tout cas pour nous c'est le cas, et plus d'une fois.

 - rappeler la maternité du kata : Emily Bache
   - ce qu'elle a fait d'autre
     - "Coding is like cooking"
     - vidéos régulières sur le craft
     - méthode de coaching Samaan

### Travailler avec du legacy

- définir le legacy
  - code horriblement mal écrit
  - code vieux
  - code pas testé
  - code qui fait tourner le business et qui rapporte de l'argent
    - c'est pour ça qu'on doit y faire attention et marcher sur des oeufs
  - Christophe Thibaut : "C'est un code pas écrit par moi et que de toute façon j'aurais pas fait comme ça"
- on va montrer que ça peut être fun (même si ce n'est pas toujours facile)
- on évite de partir en courant et de paniquer
- en cas d'échec sur le ractoring les conséquences peuvent être dramatiques
  - impression de désamorcer une bombe
  - horde d'utilisateurs furieux (cf. Hotel Transylvania)
  - souffle chaud du chef des traders dans la nuque
- codeur du grenier / David Goodenough ?
- on garde la tête froide
- on rassemble les connaissances qu'on peut trouver
  - personnes ayant participé ?
  - specs ?
  - tests ?
- trouver un point d'ancrage
  - peut-on compiler ? builder ?
  - peut-on exécuter quelque chose ? un main() ? un test ?
    - ce quelque chose produit-il un résultat observable (sortie standard ?)

## Filet de sécurité / harnais de test

Le danger est présent
- si tu veux faire  une via ferrata ou de l'alpinisme, tu ne pars pas sans ton baudrier et tes mousquetons
- legacy c'est pareil donc on va préparer le terrain pour travailler en sécurité

On vérifie l'existence de test et leur robustesse (qualité des assertions). 

Le cas échéant on vérifie la couverture de code, qui doit s'approcher de 100%.

L'idée est de pouvoir :
- refactorer en sécurité et sérénité
- avoir un feedback immédiat si on introduit une régression

On parle aussi de *golden master*
- expliquer ce terme et son lien avec l'industrie musicale (en tant que source de vérité)

### Et pour Gilded Rose ?

Le fait est qu'on a pas grand-chose, à part `TexttestFixture.main()` qui écrit dans la sortie standard.

Avant toute chose on va devoir écrire des tests qui :
- actionnent la méthode `updateQuality()`
- vérifient l'état des items après `updateQuality()`
- et avant ça préparer des items pour avoir un jeu de données suffisamment représentatif

Tant que faire se peut, on évite de toucher au code de production. La moindre modification présente toujours un risque de régression, amplifié par l'absence de tests (et écarté avec un filet de sécurité robuste).

### Jeu de données

Emily Bache nous fournit dans `TexttestFixture` un ensemble d'items pré-configurés qui permet d'avoir une couverture suffisante.
En faisant ça, elle nous aide beaucoup et élimine d'emblée une difficulté majeure du problème.

Seulement, dans la vraie vie, on se retrouve fréquemment confronté à l'absence de jeux de données, et sans la bonne approche, on va patiner au démarrage.

On va vous montrer comment procéder et construire pas-à-pas un [jeu de données efficace](golden-master-baby-steps.md).

Mais avant ça, un mot sur la couverture de tests.

#### Couverture de test

- rappeler ce qu'est la couverture de tests
  - mesure des lignes de code de production exécutées par les tests
  - vérification des branches du code éxécutées, notamment dans les conditions
- elle va nous servir de guide pour
  - construire progressivement le golden master
  - savoir à quel moment s'arrêter
- la code coverage va être notre boussole, notre étoile du nord tout au long du kata

## Approches de testing

Une fois le jeu de données constitué au travers d'un test
- demander au public quelle est la limite 
  - réponse : l'absence d'assertions ; le montrer en introduisant une régression évidente

### Ajout d'assertions à la fin

Approche :
- écrire une assertion avec des valeurs bidons
- lancer le test et le faire échouer
- recopier les valeurs obtenues dans l'assertion pour faire passer le test

Challenger le public : pourquoi on fait comme ça ?
- parce que le code legacy a raison, c'est lui qui fait tourner le business
- les valeurs réelles retournées nous importent peu, ce qui importe c'est qu'il fonctionne toujours à la fin
  - de façon identique, iso-prod
  - mais iso-bug également (les bugs font partie du business, les utilisateurs s'en sont accommodé, les corriger présentes le risque d'introduire des changements cassants)
- c'est l'essence de l'approche golden master : **capturer ce que ça fait pour être capable de le vérifier et de le rejouer**, sans nécessairement comprendre ce que ça fait
  - pour le moment c'est inutile et contre-productif de gaspiller de la charge mentale et cognitive sur la compréhension
    - anecdote sur les gens qui passent des heures en dojo à essayer de modéliser le code sur papier avant de se lancer, en vain (à part gagner un bon mal de crane)

Limites de l'approche :
- cf Mutation Testing

#### Enter mutation testing

Lançons le mutation testing pour montrer que bien que la couverture est complète, le code contient encore des mutations.

Ceci vient montrer la limite de l'approche avec assertions seulement à la fin :
- on ne teste l'état qu'à l'issue des 20 jours
- si lors du refactoring, on entraîne des régressions qui s'annulent au final sur l'ensemble des jours, on ne le verra pas
- est-ce qu'on peut tester l'état à chaque jour ?
    - dans l'absolu, oui, mais ce serait chronophage et archi-pénible
        - pour la blague, lancer un vote "faire en **brute force** ou trouver une autre approche ?"

Ici le mutation testing est venu modifier le code de façon à ce qu'on obtienne le résultat souhaité à la fin.


---

Le mutation testing se base sur l'idée que

> Good tests shall fail

Avec lui, impossible de s'en sortir avec des tests couvrants mais avec des assertions laxistes (ou pire encore, sans assertions).

Principe du mutation testing :
- modifier des lignes dans le code de production
- dans ce cas les tests doivent échouer (au moins 1)
- si ils passent quand même on parle de mutant survivant qui peut traduire
    - un défaut dans les assertions
    - des lignes de code de production dont l'utilité peut être mise en doute

On peut ajouter la configuration suivante pour indiquer :
- la ou les classes qui doivent être couvertes
- les tests pour lesquels on vérifie la couverture adéquate

```xml
            <plugin>
                <groupId>org.pitest</groupId>
                <artifactId>pitest-maven</artifactId>
                <version>${pitest.plugin.version}</version>
                <configuration>
                    <targetClasses>
                        <param>com.gildedrose.GildedRose</param>
                    </targetClasses>
                    <targetTests>
                        <param>com.gildedrose.GildedRoseApprovalTest</param>
                    </targetTests>
                </configuration>
                <dependencies>
                    <dependency>
                        <groupId>org.pitest</groupId>
                        <artifactId>pitest-junit5-plugin</artifactId>
                        <version>${pitest.plugin.junit5.version}</version>
                    </dependency>
                </dependencies>
            </plugin>
```

La partie `<dependencies>` permet d'indiquer à Pitest que le moteur de test est JUnit 5.


#### Exemple de mutation survivante

Dans la configuration on peut activer le mode export:

```xml
                <configuration>
                    ...
                    <features>
                        <feature>+export</feature>
                    </features>
                </configuration>
```

Le lancement de `pitest:mutationCoverage` génère un répertoire `target/pit-reports/export`.

On y trouve le bytecode des classes mutantes générées.

Par exemple si on choisit le mutant 24, on verra que la condition sur la ligne 43 a été inversée.

### Approche parallel-run

Cf [article Gilded Rose partie 1)(https://www.arolla.fr/man-versus-legacy-gilded-rose-premiere-partie/).

### Approche approval-testing

Cf [approval testing](approvals.md).


### Et le mutation testing

Si on relance le mutation testing après le approval testing (ou le parallel run testing), on constate qu'aucune mutation ne survit.

## Refactoring

On va bien sûr montrer les 2 approches :
- approche classique
- approche ludique

Tout est décrit dans [article Gilded Rose partie 2](https://www.arolla.fr/man-versus-legacy-gilded-rose-deuxieme-partie/).

## Aspect documentaire

Le golden master c'est bien, mais l'aspect documentaire des tests automatiques se retrouve mis de côté.

Le golden master peut limiter un redesign, il vaut mieux des tests qui décrivent le comportement métier.

On peut faire mieux que ça sachant que le golden master n'est en réalité qu'un échaffaudage, il a vocation à partir à la poubelle.

L'essentiel du discours est décrit dans [domain-testing](domain-testing.md).

## Conclusion

On en a vu des choses:
- golden master
- code coverage
- construction d'un jeu de données
- parallel run
- approval testing
- mutation testing
- dégradation temporaire du code
- code coverage comme boussole de refactoring, là où on ne l'attend pas
- compréhension métier avec Example mapping
- DSL de tests
- documentation vivante visuelle comme alternative au golden master

// TODO : compléter avec d'autres items si besoin

// TODO : trouver une conclusion qui percute