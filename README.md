# TP UML - ANDRIATSIORY Tahina Josaphat - n°:309 L2 GL

Java 17+ — aucune dépendance. Données en mémoire.

## Compilation et exécution
Linux / macOS :
    javac -encoding UTF-8 -d out $(find src -name "*.java")
Windows (cmd) :
    dir /s /b src\*.java > sources.txt
    javac -encoding UTF-8 -d out @sources.txt

    java -cp out app.Main      # menu console (option 99 = jeu de données du sujet)
    java -cp out app.TestsTP   # plan de tests T01..T18 + relevé de Rakoto

## Structure
    src/model     Personne, Etudiant, Enseignant, Departement, Parcours, Cours,
                  Inscription, Evaluation, Note, ReleveNotes, Evaluable
    src/service   GestionAcademique, RapportService
    src/app       Main (menu), JeuDonnees (jeu du sujet), TestsTP
    docs          diagramme.puml (UML), RAPPORT.md, RAPPORT_TESTS.txt