package app;

import java.util.List;
import model.*;
import service.*;

public class TestsTP {
    interface Check { boolean ok() throws Exception; }

    private static final String A = JeuDonnees.ANNEE;
    private static int reussis = 0, total = 0;

    private static void ligne(String id, String scenario, String attendu, String obtenu, boolean pass) {
        total++;
        if (pass) reussis++;
        System.out.printf("%-4s | %-34s | %-26s | %-22s | %s%n", id, scenario, attendu, obtenu, pass ? "PASS" : "FAIL");
    }

    private static void reussite(String id, String scenario, String attendu, Check c) {
        try {
            boolean ok = c.ok();
            ligne(id, scenario, attendu, ok ? "conforme" : "non conforme", ok);
        } catch (Exception e) {
            ligne(id, scenario, attendu, "exception " + e.getClass().getSimpleName(), false);
        }
    }

    private static void refus(String id, String scenario, String attendu, Class<? extends Exception> ex, Runnable r) {
        try {
            r.run();
            ligne(id, scenario, attendu, "aucune exception", false);
        } catch (Exception e) {
            ligne(id, scenario, attendu, e.getClass().getSimpleName(), ex.isInstance(e));
        }
    }

    private static boolean proche(double a, double b, double eps) { return Math.abs(a - b) < eps; }

    /** Nouvel etudiant E006 (GLBD) inscrit a JAVA01, sans note. */
    private static Inscription neuve(GestionAcademique g) {
        g.ajouterEtudiant("E006", "Test", "", "", "", "L2", "GLBD");
        return g.inscrire("E006", "JAVA01", A);
    }

    private static double moyenneDe(Evaluable ev) { return ev.calculerMoyenne(); }

    public static void main(String[] args) {
        System.out.println("PLAN DE TESTS - TP UML et Java");
        System.out.printf("%-4s | %-34s | %-26s | %-22s | %s%n", "ID", "Scenario", "Attendu", "Obtenu", "Statut");
        System.out.println("-".repeat(103));

        reussite("T01", "Creation etudiant valide", "Reussite", () -> {
            var g = JeuDonnees.charger();
            g.ajouterEtudiant("E006", "Soa", "", "", "", "L2", "GLBD");
            return g.getEtudiants().size() == 6;
        });
        refus("T02", "Matricule duplique", "Refus", IllegalArgumentException.class,
                () -> JeuDonnees.charger().ajouterEtudiant("E001", "X", "", "", "", "L2", "IAD"));
        reussite("T03", "Enseignant dans deux departements", "Reussite", () -> {
            var e = JeuDonnees.charger().enseignant("ENS002");
            var a = new Departement("D1", "Informatique");
            var b = new Departement("D2", "IA");
            a.ajouterEnseignant(e);
            b.ajouterEnseignant(e);
            return a.contientEnseignant(e) && b.contientEnseignant(e);
        });
        reussite("T04", "Retrait d'un departement", "Enseignant conserve", () -> {
            var g = JeuDonnees.charger();
            var e = g.enseignant("ENS002");
            var a = new Departement("D1", "Informatique");
            var b = new Departement("D2", "IA");
            a.ajouterEnseignant(e);
            b.ajouterEnseignant(e);
            a.retirerEnseignant(e);
            return !a.contientEnseignant(e) && b.contientEnseignant(e) && g.enseignant("ENS002") == e;
        });
        reussite("T05", "Cours partage", "Meme objet", () -> {
            var g = JeuDonnees.charger();
            var c = g.cours("JAVA01");
            return g.parcours("GLBD").getCours().contains(c) && g.parcours("ARSB").getCours().contains(c)
                    && g.parcours("IAD").getCours().contains(c) && c.getParcours().size() == 3;
        });
        reussite("T06", "Retrait cours d'un parcours", "Deux cotes synchronises", () -> {
            var g = JeuDonnees.charger();
            var uml = g.cours("UML01");
            var glbd = g.parcours("GLBD");
            glbd.supprimerCours(uml);
            return !glbd.contientCours(uml) && !uml.getParcours().contains(glbd)
                    && uml.getParcours().contains(g.parcours("IAD"));
        });
        refus("T07", "Coefficient nul", "Exception", IllegalArgumentException.class,
                () -> JeuDonnees.charger().creerCours("X01", "X", 0, "ENS001"));
        refus("T08", "Inscription hors parcours", "Refus", IllegalArgumentException.class,
                () -> JeuDonnees.charger().inscrire("E003", "UML01", A));
        refus("T09", "Inscription dupliquee", "Refus", IllegalArgumentException.class,
                () -> JeuDonnees.charger().inscrire("E001", "JAVA01", A));
        refus("T10", "Note 25", "Exception", IllegalArgumentException.class, () -> {
            var g = JeuDonnees.charger();
            neuve(g).ajouterNote(g.cours("JAVA01").getEvaluation("TP"), 25);
        });
        refus("T11", "Note negative", "Exception", IllegalArgumentException.class, () -> {
            var g = JeuDonnees.charger();
            neuve(g).ajouterNote(g.cours("JAVA01").getEvaluation("TP"), -1);
        });
        refus("T12", "Note dupliquee", "Refus", IllegalArgumentException.class, () -> {
            var g = JeuDonnees.charger();
            var i = neuve(g);
            var tp = g.cours("JAVA01").getEvaluation("TP");
            i.ajouterNote(tp, 10);
            i.ajouterNote(tp, 12);
        });
        refus("T13", "Evaluation etrangere", "Refus", IllegalArgumentException.class, () -> {
            var g = JeuDonnees.charger();
            neuve(g).ajouterNote(g.cours("UML01").getEvaluation("TP"), 10);
        });
        reussite("T14", "Notes manquantes", "Resultat incomplet", () -> {
            var g = JeuDonnees.charger();
            var i = neuve(g);
            i.ajouterNote(g.cours("JAVA01").getEvaluation("TP"), 10);
            try {
                i.calculerMoyenne();
                return false;
            } catch (IllegalStateException e) {
                return !i.estComplete() && !i.estAdmis();
            }
        });
        reussite("T15", "Modification note", "Moyenne recalculee", () -> {
            var g = JeuDonnees.charger();
            var i = neuve(g);
            var c = g.cours("JAVA01");
            i.ajouterNote(c.getEvaluation("TP"), 16);
            i.ajouterNote(c.getEvaluation("EX"), 13);
            double m1 = i.calculerMoyenne();                 // (16*1 + 13*2) / 3 = 14
            i.modifierNote(c.getEvaluation("EX"), 16);
            return proche(m1, 14, 1e-9) && proche(i.calculerMoyenne(), 16, 1e-9);
        });
        reussite("T16", "Releve complet", "Resultat exact", () -> {
            var g = JeuDonnees.charger();
            var r = g.genererReleve("E001", A);
            return proche(r.calculerMoyenne(), 96.0 / 7, 0.005) && r.estAdmis()
                    && proche(g.genererReleve("E002", A).calculerMoyenne(), 15.71, 0.005)
                    && proche(g.genererReleve("E003", A).calculerMoyenne(), 9.20, 0.005)
                    && proche(g.genererReleve("E004", A).calculerMoyenne(), 9.00, 0.005)
                    && proche(g.genererReleve("E005", A).calculerMoyenne(), 17.14, 0.005)
                    && g.etudiantsAdmis(A).size() == 3 && proche(g.tauxReussite(A), 60, 1e-9);
        });
        reussite("T17", "Polymorphisme Evaluable", "Bonne methode executee", () -> {
            var g = JeuDonnees.charger();
            List<Evaluable> l = List.of(g.trouverInscription("E001", "JAVA01", A), g.genererReleve("E001", A));
            return proche(moyenneDe(l.get(0)), 14, 1e-9) && proche(moyenneDe(l.get(1)), 13.71, 0.005);
        });
        reussite("T18", "Suppression inscription", "Notes retirees du modele", () -> {
            var g = JeuDonnees.charger();
            var i = g.trouverInscription("E001", "JAVA01", A);
            boolean avant = i.getNotes().size() == 2;
            g.supprimerInscription("E001", "JAVA01", A);
            return avant && i.getNotes().isEmpty() && !g.getInscriptions().contains(i)
                    && !g.etudiant("E001").getInscriptions().contains(i);
        });

        System.out.println("-".repeat(103));
        System.out.printf("Resultat : %d/%d tests reussis%n%n", reussis, total);
        new RapportService().imprimer(JeuDonnees.charger().genererReleve("E001", A));
    }
}
