package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Inscription implements Evaluable {
    public static final String EN_ATTENTE = "EN_ATTENTE", VALIDEE = "VALIDEE", ANNULEE = "ANNULEE";

    private final Etudiant etudiant;
    private final Cours cours;
    private LocalDate dateInscription;
    private String anneeUniversitaire, statut;
    private final List<Note> notes = new ArrayList<>();

    public Inscription(Etudiant etudiant, Cours cours, String anneeUniversitaire) {
        if (etudiant == null || cours == null) throw new IllegalArgumentException("etudiant et cours obligatoires");
        if (!etudiant.getParcours().contientCours(cours))
            throw new IllegalArgumentException("le cours " + cours.getCode() + " n'appartient pas au parcours "
                    + etudiant.getParcours().getCode());
        this.etudiant = etudiant;
        this.cours = cours;
        this.anneeUniversitaire = Verif.texte(anneeUniversitaire, "annee universitaire");
        this.dateInscription = LocalDate.now();
        this.statut = EN_ATTENTE;
    }

    public Etudiant getEtudiant() { return etudiant; }
    public Cours getCours() { return cours; }
    public LocalDate getDateInscription() { return dateInscription; }
    public String getAnneeUniversitaire() { return anneeUniversitaire; }
    public String getStatut() { return statut; }

    public void valider() { statut = VALIDEE; }
    public void annuler() { statut = ANNULEE; }

    public List<Note> getNotes() { return List.copyOf(notes); }

    private Note trouverNote(Evaluation e) {
        for (Note n : notes) if (n.getEvaluation() == e) return n;
        return null;
    }

    private void verifierEvaluation(Evaluation e) {
        if (e == null) throw new IllegalArgumentException("evaluation null");
        if (!cours.getEvaluations().contains(e))
            throw new IllegalArgumentException("evaluation etrangere au cours " + cours.getCode());
    }

    public void ajouterNote(Evaluation e, double valeur) {
        verifierEvaluation(e);
        if (trouverNote(e) != null) throw new IllegalArgumentException("note deja saisie pour " + e.getCode());
        notes.add(new Note(valeur, e));
    }

    public void modifierNote(Evaluation e, double valeur) {
        verifierEvaluation(e);
        Note n = trouverNote(e);
        if (n == null) throw new IllegalArgumentException("aucune note a modifier pour " + e.getCode());
        n.setValeur(valeur);
    }

    public boolean estComplete() {
        return cours.getNombreEvaluations() > 0 && notes.size() == cours.getNombreEvaluations();
    }

    @Override
    public double calculerMoyenne() {
        if (!estComplete()) throw new IllegalStateException("resultat incomplet pour " + cours.getCode());
        double somme = 0;
        int coefs = 0;
        for (Note n : notes) {
            somme += n.getValeur() * n.getEvaluation().getCoefficient();
            coefs += n.getEvaluation().getCoefficient();
        }
        return somme / coefs;
    }

    @Override
    public boolean estAdmis() { return estComplete() && calculerMoyenne() >= 10; }

    /** Fin de vie de la composition : les notes disparaissent avec l'inscription. */
    public void libererNotes() { notes.clear(); }
}
