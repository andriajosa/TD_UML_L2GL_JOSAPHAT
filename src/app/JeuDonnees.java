package app;

import service.GestionAcademique;

public final class JeuDonnees {
    public static final String ANNEE = "2026-2027";

    private JeuDonnees() {}

    public static GestionAcademique charger() {
        GestionAcademique g = new GestionAcademique();
        g.ajouterEnseignant("ENS001", "Rakotomalala", "", "", "", "Java", "Docteur");
        g.ajouterEnseignant("ENS002", "Randria", "", "", "", "BDD", "Docteur");
        g.ajouterEnseignant("ENS003", "Ramanantsoa", "", "", "", "UML", "Docteur");

        g.creerDepartement("INFO", "Informatique");
        g.creerDepartement("IA", "IA");
        for (String id : new String[]{"ENS001", "ENS002", "ENS003"}) g.affecterEnseignant(id, "INFO");
        g.affecterEnseignant("ENS001", "IA");

        for (String p : new String[]{"GLBD", "ARSB", "IAD"}) g.creerParcours(p, p);
        g.creerCours("JAVA01", "Java", 3, "ENS001");
        g.creerCours("UML01", "UML", 2, "ENS003");
        g.creerCours("BDD01", "BDD", 2, "ENS002");
        for (String c : new String[]{"JAVA01", "UML01", "BDD01"}) {
            g.creerEvaluation(c, "TP", "TP", 1);
            g.creerEvaluation(c, "EX", "Examen", 2);
        }
        for (String c : new String[]{"JAVA01", "UML01", "BDD01"}) {
            g.ajouterCoursAParcours(c, "GLBD");
            g.ajouterCoursAParcours(c, "IAD");
        }
        g.ajouterCoursAParcours("JAVA01", "ARSB");
        g.ajouterCoursAParcours("BDD01", "ARSB");

        String[][] etu = {{"E001", "Rakoto", "GLBD"}, {"E002", "Rabe", "IAD"}, {"E003", "Rasoa", "ARSB"},
                {"E004", "Rado", "GLBD"}, {"E005", "Fara", "IAD"}};
        Double[][] notes = {{14.0, 15.0, 12.0}, {16.0, 14.0, 17.0}, {8.0, null, 11.0},
                {9.0, 8.0, 10.0}, {18.0, 17.0, 16.0}};
        String[] codes = {"JAVA01", "UML01", "BDD01"};
        for (int i = 0; i < etu.length; i++) {
            g.ajouterEtudiant(etu[i][0], etu[i][1], "", "", "", "L2", etu[i][2]);
            for (int j = 0; j < codes.length; j++) {
                if (notes[i][j] == null) continue;
                g.inscrire(etu[i][0], codes[j], ANNEE);
                g.saisirNote(etu[i][0], codes[j], ANNEE, "TP", notes[i][j]);
                g.saisirNote(etu[i][0], codes[j], ANNEE, "EX", notes[i][j]);
            }
        }
        return g;
    }
}
