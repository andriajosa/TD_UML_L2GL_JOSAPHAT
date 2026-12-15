package service;

import java.util.Locale;
import java.util.Optional;
import model.*;

/** Dependance : le releve n'est utilise que comme parametre, jamais conserve. */
public class RapportService {

    private static String fmt(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.format(Locale.FRANCE, "%.2f", v);
    }

    public void imprimer(ReleveNotes releve) {
        Etudiant e = releve.getEtudiant();
        System.out.println("INSI University - RELEVE DE NOTES");
        System.out.printf("Annee : %s | %s %s | %s %s%n", releve.getAnnee(), e.getMatricule(),
                e.getNom(), e.getNiveau(), e.getParcours().getCode());
        System.out.printf("%-10s %5s %6s %7s%n", "Matiere", "Coef.", "Note", "Points");
        int totalCoef = 0;
        double totalPoints = 0;
        for (Cours c : e.getParcours().getCours()) {
            Optional<Inscription> ins = releve.inscriptionPour(c);
            boolean ok = ins.map(Inscription::estComplete).orElse(false);
            String note = "-", points = "-";
            if (ok) {
                double m = ins.get().calculerMoyenne();
                note = fmt(m);
                points = fmt(m * c.getCoefficient());
                totalCoef += c.getCoefficient();
                totalPoints += m * c.getCoefficient();
            }
            System.out.printf("%-10s %5d %6s %7s%n", c.getIntitule(), c.getCoefficient(), note, points);
        }
        if (releve.estComplete()) {
            System.out.printf("%-10s %5d %6s %7s%n", "Total", totalCoef, "", fmt(totalPoints));
            System.out.printf("Moyenne : %s/20 Decision : %s%n", fmt(releve.calculerMoyenne()),
                    releve.estAdmis() ? "ADMIS" : "AJOURNE");
        } else {
            System.out.println("Resultat INCOMPLET (notes ou inscriptions manquantes) - non admis");
        }
    }
}
