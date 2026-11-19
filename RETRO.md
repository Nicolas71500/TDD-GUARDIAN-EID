# Rétrospective - Kata EID

**Binôme :** Prénom1 NOM1 & Prénom2 NOM2
**Date :** 19/11/2026

## Ce qui a bien fonctionné

- **Écrire la liste de tests avant tout code.** Nous avons calculé les clés de contrôle de chaque exemple à la main (`198001 mod 97 = 24 → clé 73`). Chaque cas invalide a donc une clé correcte, et un seul test peut le rejeter : celui de la règle visée. Sans ça, le test « sexe 4 » aurait été rejeté par la clé et n'aurait rien prouvé sur le sexe.
- **Le refus renvoyé comme une valeur.** Le premier test (`""` → `Optional.empty()`) a fixé le contrat dès le départ : `Eid.parse` ne lève jamais d'exception. Les 17 tests suivants s'écrivent tous avec la même assertion, `isEmpty()` ou `isPresent()`.
- **Une triangulation visible sur le sexe.** Nous avons d'abord écrit le fake `charAt(0) != '1'`. Le test Gagna (sexe 2) l'a fait échouer et nous a obligés à écrire la borne `<= '3'`, puis le sexe 0 a forcé la borne basse. Les trois commits successifs montrent le Canon TDD mieux que n'importe quelle explication.
- **Des refactorings petits, et chacun dans son commit.** Le nombre magique `8` est devenu `LENGTH`. La longueur et le format se sont fusionnés en un seul motif `[0-9]{8}`. Les règles ont été extraites dans `hasKnownSex`, `hasSerialNumber` et `hasValidControlKey`. Aujourd'hui, `parse` se lit comme la spécification : une règle par ligne.
- **La pause de revue après chaque élément**, imposée par le TDD Guardian. Elle nous a forcés à relire le test, le code et la sortie de la suite avant de continuer.

## Ce qu'on a appris ensemble

- **Un exemple qui passe dès son écriture ne force rien.** Après la clé de contrôle, les 9 éléments restants (clé 01, clé 97, années 00 et 99, série 999…) étaient déjà verts. Nous les avions mis dans la liste « pour la couverture », mais ils ne pouvaient pas piloter de code. Le Guardian a refusé d'avancer, et il avait raison. Nous les avons commités honnêtement sous `test:` plutôt que de fabriquer un faux `red:`.
- **Les cas limites révèlent quand même des bugs.** Parmi ces cas, `null` faisait planter `parse` avec une `NullPointerException`, alors que notre contrat promettait `Optional.empty()`. Nous l'avions classé « déjà vert » sans l'exécuter. C'était une supposition, pas un fait.
- **Le fake n'est pas toujours possible.** Pour la clé de contrôle, deux tests valides avaient déjà des clés différentes (73 et 80). Aucune constante ne pouvait les satisfaire tous les deux, et nous avons écrit directement la formule (« obvious implementation »). L'ordre de la liste décide de la taille du pas suivant.
- **`[0-9]` plutôt que `Character.isDigit`.** `isDigit` accepte aussi des chiffres non latins (arabes, devanagari…), qui ne sont pas des EID valides.
- **L'outillage a ses propres conventions.** Les commits automatiques du Guardian utilisaient `feat(...)`, alors que la consigne demandait `red:` / `green:` / `refactor:`. Nous avons dû les désactiver et renommer le premier commit.

## Comment être plus efficace la prochaine fois

- **Action concrète : avant de valider la liste de tests, prendre chaque élément et se demander à voix haute « quel code minimal écrit juste avant le fait passer déjà ? ».** S'il passe déjà, on le sort de la liste pilotante et on le range dans une section « cas limites », traitée à la fin. Cela nous aurait évité de rester bloqués en RED sur la clé 01.
- **Mettre le cas `null` en tête de liste**, juste après `""`. Comme le vide, il fait partie du contrat d'entrée, et c'est un vrai red.
- **Préparer le projet (pom.xml, git init, .gitignore, configuration de l'outil) avant de lancer le cycle.** Nous avons perdu du temps quand le Guardian a bloqué le `pom.xml` en phase RED.
- **Changer de rôle (pilote / copilote) à chaque élément de la liste**, et pas au feeling. La pause de revue est le moment naturel pour passer le clavier.
