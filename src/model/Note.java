package model;

/** Composition : seule Inscription cree des Note (constructeur package-private). */
public class Note {
    private double valeur;
    private final Evaluation evaluation;

    Note(double valeur, Evaluation evaluation) {
        if (evaluation == null) throw new IllegalArgumentException("evaluation obligatoire");
        this.valeur = verifier(valeur);
        this.evaluation = evaluation;
    }

    private static double verifier(double v) {
        if (!Double.isFinite(v) || v < 0 || v > 20)
            throw new IllegalArgumentException("note invalide (0 a 20) : " + v);
        return v;
    }

    public double getValeur() { return valeur; }
    public void setValeur(double v) { this.valeur = verifier(v); }
    public Evaluation getEvaluation() { return evaluation; }
}
