package app;

import java.util.NoSuchElementException;
import java.util.Scanner;
import model.*;
import service.*;

public class Main {
    private static final Scanner in = new Scanner(System.in);
    private static GestionAcademique g = new GestionAcademique();
    private static final RapportService rapport = new RapportService();

    private static String lire(String label) {
        System.out.print(label + " : ");
        if (!in.hasNextLine()) throw new NoSuchElementException("fin de saisie");
        return in.nextLine().trim();
    }

    private static double lireNombre(String label) { return Double.parseDouble(lire(label).replace(',', '.')); }
    private static int lireEntier(String label) { return Integer.parseInt(lire(label)); }

    private static String annee() {
        String s = lire("Annee (defaut " + JeuDonnees.ANNEE + ")");
        return s.isEmpty() ? JeuDonnees.ANNEE : s;
    }

    private static void menu() {
        System.out.println("""

                ===== INSI University - Gestion academique =====
                 1. Ajouter un etudiant            10. Saisir une note
                 2. Ajouter un enseignant          11. Modifier une note
                 3. Creer un departement           12. Afficher les etudiants
                 4. Affecter un enseignant a un    13. Afficher les enseignants
                    departement                    14. Afficher les cours
                 5. Creer un parcours              15. Generer un releve de notes
                 6. Creer un cours                 16. Afficher les etudiants admis
                 7. Ajouter un cours a un parcours 17. Rechercher un etudiant
                 8. Inscrire un etudiant a un cours 18. Supprimer une inscription
                 9. Creer une evaluation           99. Charger le jeu de donnees
                 0. Quitter""");
    }

    private static boolean executer(String choix) {
        switch (choix) {
            case "1" -> g.ajouterEtudiant(lire("Matricule"), lire("Nom"), lire("Prenom"), lire("Email"),
                    lire("Telephone"), lire("Niveau"), lire("Code parcours"));
            case "2" -> g.ajouterEnseignant(lire("Identifiant"), lire("Nom"), lire("Prenom"), lire("Email"),
                    lire("Telephone"), lire("Specialite"), lire("Grade"));
            case "3" -> g.creerDepartement(lire("Code"), lire("Nom"));
            case "4" -> g.affecterEnseignant(lire("Identifiant enseignant"), lire("Code departement"));
            case "5" -> g.creerParcours(lire("Code"), lire("Intitule"));
            case "6" -> g.creerCours(lire("Code"), lire("Intitule"), lireEntier("Coefficient"),
                    lire("Identifiant enseignant"));
            case "7" -> g.ajouterCoursAParcours(lire("Code cours"), lire("Code parcours"));
            case "8" -> g.inscrire(lire("Matricule"), lire("Code cours"), annee());
            case "9" -> g.creerEvaluation(lire("Code cours"), lire("Code evaluation"), lire("Type"),
                    lireEntier("Coefficient"));
            case "10" -> g.saisirNote(lire("Matricule"), lire("Code cours"), annee(), lire("Code evaluation"),
                    lireNombre("Note"));
            case "11" -> g.modifierNote(lire("Matricule"), lire("Code cours"), annee(), lire("Code evaluation"),
                    lireNombre("Nouvelle note"));
            case "12" -> g.getEtudiants().forEach(Etudiant::afficher);
            case "13" -> g.getEnseignants().forEach(Enseignant::afficher);
            case "14" -> g.getCours().forEach(Cours::afficherCours);
            case "15" -> rapport.imprimer(g.genererReleve(lire("Matricule"), annee()));
            case "16" -> {
                String a = annee();
                g.etudiantsAdmis(a).forEach(Etudiant::afficher);
                System.out.printf("Taux de reussite : %.0f %%%n", g.tauxReussite(a));
            }
            case "17" -> {
                var res = g.rechercherEtudiants(lire("Matricule ou nom"));
                if (res.isEmpty()) System.out.println("Aucun resultat");
                res.forEach(Etudiant::afficher);
            }
            case "18" -> g.supprimerInscription(lire("Matricule"), lire("Code cours"), annee());
            case "99" -> { g = JeuDonnees.charger(); System.out.println("Jeu de donnees charge."); }
            case "0" -> { return false; }
            default -> System.out.println("Choix invalide");
        }
        return true;
    }

    public static void main(String[] args) {
        boolean continuer = true;
        while (continuer) {
            try {
                menu();
                continuer = executer(lire("Choix"));
                if (continuer) System.out.println("-> OK");
            } catch (NumberFormatException e) {
                System.out.println("Erreur : valeur numerique invalide");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Erreur : " + e.getMessage());
            } catch (NoSuchElementException e) {
                continuer = false;
            }
        }
        System.out.println("Au revoir.");
    }
}
