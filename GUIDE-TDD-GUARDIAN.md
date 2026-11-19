# Guide - Le plugin TDD Guardian

TDD Guardian est un plugin Claude Code qui **impose** le cycle Red → Green → Refactor à l'agent, au lieu de simplement le lui demander.

- Un **skill** décrit le processus TDD.
- Des **hooks** (scripts Node) l'appliquent : ils **bloquent** toute écriture que la phase en cours interdit.
- Chaque blocage affiche **la règle enfreinte**, **pourquoi elle existe** et **quoi faire à la place**.

Le plugin cible les dérives classiques d'un agent laissé seul avec le TDD :
- un test écrit en même temps que son code, donc tautologique ;
- un test modifié ou affaibli pour obtenir le vert ;
- plusieurs tests écrits d'un coup ;
- le refactor sauté dès que la suite est verte ;
- l'abus de mocks.

---

## 1. Installation (une seule fois)

Prérequis : **Node.js 18 ou plus** dans le `PATH`.

Dans Claude Code :

```text
/plugin marketplace add ythirion/tdd-guardians
/plugin install tdd@tdd-guardians
```

Il faut aussi la toolchain du langage choisi. Pour ce kata, c'était Java (JDK) avec Maven.

---

## 2. Les fichiers créés dans le projet

| Fichier | Rôle |
| --- | --- |
| `.tdd/state.json` | État courant : mode, phase, test en cours. **Ne jamais l'éditer à la main.** |
| `.tdd/config.json` | Commande de test, motifs des fichiers de test, de production et libres, politique de mocks, commits automatiques… |
| `.tdd/test-list.md` | La liste de tests de la feature, cochée au fur et à mesure |

---

## 3. Les phases

```
OFF → LIST → (outside-in : ACCEPTANCE →) RED → GREEN → REFACTOR → RED … → OFF
```

| Phase | Ce qu'on a le droit d'écrire | Condition pour en sortir |
| --- | --- | --- |
| **LIST** | uniquement `.tdd/test-list.md` | l'humain tape `/tdd:approve` |
| **ACCEPTANCE** (outside-in) | un test d'acceptation | ce test existe et il échoue |
| **RED** | **un seul** test unitaire (plus Fakes et builders) | la suite est **rouge**, et pour la bonne raison |
| **GREEN** | **uniquement** le code de production (les tests sont verrouillés par un hash) | la suite est **verte** et les tests n'ont pas bougé |
| **REFACTOR** | tout | suite verte, nombre d'assertions non diminué, élément coché dans la liste |

Le passage d'une phase à l'autre se fait **toujours** par `tdd.js next` (ou `/tdd:next`). Le script vérifie lui-même les conditions de sortie.

### Les deux modes

- **inside-out** (classique) : on part des règles métier du cœur (objets valeur, fonctions pures) et on construit vers l'extérieur. C'est le mode utilisé pour l'EID.
- **outside-in** (double boucle) : on part d'un test d'acceptation au bord du système (cas d'usage, API), puis on descend en découvrant les collaborateurs, avec des **Fakes** plutôt que des mocks.

---

## 4. Les commandes

| Commande | Qui | Effet |
| --- | --- | --- |
| `/tdd:start <feature> [--mode inside-out\|outside-in]` | humain ou agent | Détecte la stack, ou la demande si le dépôt est vide. Crée `.tdd/config.json`, passe en LIST et rédige la liste de tests. |
| `/tdd:approve` | **humain seulement** | Valide la liste : LIST → RED (ou ACCEPTANCE) |
| `/tdd:next` | humain ou agent | Avance d'une phase si les conditions sont remplies, sinon explique pourquoi. Tapé par l'humain, termine aussi une **pause de revue**. |
| `/tdd:status` | tous | Phase, test en cours, progression de la liste, mocks justifiés, checklist de revue |
| `/tdd:mutate` | tous | Mutation testing sur les fichiers touchés. Les mutants survivants deviennent de nouveaux éléments de la liste. |
| `/tdd:off` | **humain seulement** | Désactive le Guardian : tous les fichiers redeviennent modifiables |

---

## 5. Lancer une session depuis le début, étape par étape

### Étape 0 - Préparer le projet

- Créer le dossier et lancer `git init`.
- Si le langage est déjà choisi, créer le fichier de build (`pom.xml`, `package.json`…) **avant** `/tdd:start`. Le plugin détecte alors la stack tout seul, et rien ne sera bloqué en phase RED.

> Leçon de notre session : nous avons lancé `/tdd:start` dans un dossier vide. Le `pom.xml` a ensuite été bloqué en RED, parce que le Guardian l'a pris pour du code de production. Il a fallu l'ajouter à `freeFilePatterns`.

### Étape 1 - Démarrer la feature

```text
/tdd:start validation de l'EID --mode inside-out
```

Si le dépôt est vide, l'agent pose trois questions : le langage, la stack de test, puis une éventuelle stack additionnelle.

### Étape 2 - Vérifier `.tdd/config.json`

Points à contrôler :

- `testCommand` : par exemple `mvn -q test -Dtest="!*AcceptanceTest"`
- `testFilePatterns` / `sourceFilePatterns` : par exemple `src/test/**` et `src/main/**`
- `freeFilePatterns` : y ajouter `pom.xml`, `.gitignore`, etc.
- `assertionMethodPatterns` : la valeur par défaut est `\bexpect\(`, la syntaxe de Jest. **En Java avec AssertJ, il faut `\bassertThat\(`**, sinon le compteur d'assertions du REFACTOR ne voit rien.
- `commitOnGreen` / `commitOnRefactor` : les commits automatiques utilisent le préfixe `feat(...)`. Si la consigne impose `red:` / `green:` / `refactor:`, il vaut mieux les mettre à `false` et commiter à la main.
- `reviewBetweenItems` : `true` par défaut, avec une pause de revue après chaque élément.

### Étape 3 - Relire la liste de tests (phase LIST)

Le fichier `.tdd/test-list.md` contient **un exemple précis par ligne**, sous la forme `entrée → résultat` :

```markdown
- [ ] "" → Optional.empty()
- [ ] "19800173" → EID valide
- [ ] "1980017" → refusé : exactement 8 caractères
```

Règles :
- **Commencer par le cas qui ne passe pas.** C'est lui qui fixe comment un refus est renvoyé (une valeur, pas une exception).
- **Chaque exemple doit forcer un peu plus de code.** Un exemple qui passe déjà ne force rien.

> Leçon de notre session : 9 éléments étaient déjà verts quand leur tour est venu. Le Guardian a refusé de passer en GREEN, puisqu'il n'avait pas vu le test échouer. Il faut ranger ces cas limites à part et les traiter après le `/tdd:off`.

Quand la liste convient, l'humain tape :

```text
/tdd:approve
```

### Étape 4 - Le cycle, pour chaque élément de la liste

1. **RED** : l'agent écrit **un** test et lance la suite, qui doit échouer pour la bonne raison. Puis `tdd.js next`. → commit `red: ...`
2. **GREEN** : le code minimal pour passer au vert (fake it, puis triangulation). Les tests sont en lecture seule. Puis `tdd.js next`. → commit `green: ...`
3. **REFACTOR** : on nomme, on extrait, on supprime la duplication, en restant vert à chaque pas. On coche l'élément dans la liste, puis `tdd.js next`. → commit `refactor: ...`
4. **Pause de revue** : l'agent s'arrête et montre le test, le code, le refactor et la sortie de la suite. L'humain relit, puis tape :

```text
/tdd:next
```

… et on recommence avec l'élément suivant.

### Étape 5 - Terminer

- Quand tous les éléments sont cochés, `tdd.js next` passe tout seul en OFF.
- Sinon, l'humain tape `/tdd:off`, par exemple pour ajouter des cas limites déjà verts.
- En option, `/tdd:mutate` vérifie que les tests détectent bien les mutations du code.

---

## 6. Quand le Guardian bloque

Un blocage n'est **pas** un bug : c'est le TDD qui est appliqué. Le message indique toujours :

```
tdd-guardian: <la règle>
Why: <pourquoi>
Do instead: <quoi faire>
```

Cas fréquents :

| Message | Cause | Solution |
| --- | --- | --- |
| `in RED, no production code` | écriture dans `src/main` (ou dans un fichier non classé) pendant RED | finir le test d'abord, ou ajouter le fichier à `freeFilePatterns` s'il s'agit de configuration |
| `the new test has not been seen failing` | le test passe déjà | revoir l'assertion. Si l'exemple ne force rien, le sortir de la liste. |
| `RED ends with one new failing test` (hook d'arrêt) | l'agent veut s'arrêter en RED sans test rouge | écrire le test, ou que l'humain tape `/tdd:off` |
| test modifié en GREEN | le hash du test a changé | revenir en arrière : en GREEN, on ne touche qu'au code de production |

**Ne jamais contourner** un blocage (redirection Bash, copie de fichier, `git checkout` d'un test…) : ces contournements sont eux aussi détectés. Si une règle paraît inadaptée, c'est à l'humain de trancher.

---

## 7. Les sous-agents (optionnels)

Le plugin fournit trois agents, pour que **celui qui écrit le code ne soit pas celui qui a écrit le test** :

- `tdd-tester` : écrit le test (RED / ACCEPTANCE)
- `tdd-implementer` : rend le test vert (GREEN). Il ne reçoit que le test qui échoue, **jamais la liste**.
- `tdd-refactorer` : refactore (REFACTOR)

---

## 8. Récapitulatif

```text
git init + fichier de build
/tdd:start <feature> --mode inside-out
   → vérifier .tdd/config.json (assertThat, freeFilePatterns, commits)
   → relire .tdd/test-list.md
/tdd:approve
   ┌─ RED (1 test rouge)      → commit red:
   ├─ GREEN (code minimal)    → commit green:
   ├─ REFACTOR (+ cocher)     → commit refactor:
   └─ pause de revue → /tdd:next ─┐
        ↑_________________________┘  (élément suivant)
/tdd:off   (ou automatique quand la liste est terminée)
/tdd:mutate (optionnel)
```
