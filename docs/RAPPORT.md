# Rapport technique — relations UML → Java

## Justification des relations
| Relation | UML | Traduction Java | Justification |
|---|---|---|---|
| Cours → Enseignant | association unidirectionnelle 0..*→1 | champ `Enseignant enseignant` non null dans `Cours` | le cours connaît son enseignant, l'inverse n'est pas nécessaire |
| Departement ◇ Enseignant | agrégation 0..*–0..* | `List<Enseignant>` dans `Departement` | l'enseignant existe indépendamment (retrait ≠ destruction, T04) |
| Parcours – Cours | association bidirectionnelle 0..*–0..* | `List<Cours>` / `List<Parcours>` + `lier()/delier()` package-private | deux côtés synchronisés sans récursion (T05, T06) |
| Cours ◆ Evaluation | composition 1–0..* | constructeur `Evaluation` package-private, créée par `Cours.ajouterEvaluation` | cycle de vie dépendant du cours |
| Inscription ◆ Note | composition 1–0..* | constructeur `Note` package-private, créée par `Inscription.ajouterNote` | les notes disparaissent avec l'inscription (T18) |
| Etudiant/Enseignant → Personne | généralisation | `extends`, `super()`, `@Override afficher()` | attributs communs, `Personne` abstraite |
| Inscription, ReleveNotes ⇢ Evaluable | réalisation | `implements Evaluable` | contrat commun `calculerMoyenne()/estAdmis()` (polymorphisme, T17) |
| RapportService ⇢ ReleveNotes | dépendance | paramètre de `imprimer()` | usage temporaire, aucun champ conservé |
| Etudiant – Inscription – Cours | classe intermédiaire | `Inscription` (étudiant, cours, année, statut, notes) | permet plusieurs années et porte les notes |

Le losange plein se place du côté du **tout** (Cours, Inscription) ; une note ou évaluation ne peut pas exister sans lui.

## Réponses aux questions théoriques
1. **Association / dépendance** : l'association est durable (attribut) ; la dépendance est temporaire (paramètre, variable locale).
2. **Agrégation / composition** : agrégation = parties indépendantes du tout ; composition = parties détenues exclusivement, cycle de vie lié.
3. **Personne abstraite** : on n'instancie jamais une « personne » générique ; elle factorise les attributs et impose `afficher()`.
4. **Pourquoi Inscription** : relation étudiant–cours porteuse d'attributs (année, statut, notes) et répétable sur plusieurs années.
5. **extends / implements** : `extends` = hériter d'une classe (état + comportement, un seul parent) ; `implements` = respecter un contrat (plusieurs possibles).
6. **ArrayList** : accès indexé rapide, taille dynamique, conserve l'ordre d'insertion.
7. **Losange plein** : côté du composite (Cours ◆— Evaluation, Inscription ◆— Note).
8. **Protéger les collections** : `List.copyOf` empêche toute modification externe qui contournerait les règles métier.
9. **Synchroniser une bidirectionnelle** : une seule méthode publique met à jour les deux côtés ; l'autre côté utilise une méthode interne qui ne rappelle pas la première (pas de récursion).
10. **Cycle de vie UML / GC** : la composition est une règle de modèle ; en Java, retirer les références rend l'objet éligible au Garbage Collector, sans destruction immédiate garantie.
11. **Polymorphisme** : `moyenneDe(Evaluable)` exécute la bonne `calculerMoyenne()` selon `Inscription` ou `ReleveNotes`.
12. **Rôle d'Evaluable** : contrat commun de calcul de moyenne et de décision, indépendant de la hiérarchie de classes.

## Règles métier clés
- Moyenne d'une inscription : Σ(note × coef évaluation) / Σ coef ; moyenne du relevé pondérée par les coefficients de cours.
- Admis = relevé complet (tous les cours du parcours inscrits et notés) **et** moyenne ≥ 10.
- Incomplet → `IllegalStateException` sur `calculerMoyenne()`, `estAdmis()` = false.
