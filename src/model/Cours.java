package model;

import java.util.ArrayList;
import java.util.List;

public class Cours {
    private final String code;
    private String intitule;
    private int coefficient;
    private Enseignant enseignant;
    private final List<Parcours> parcours = new ArrayList<>();
    private final List<Evaluation> evaluations = new ArrayList<>();

    public Cours(String code, String intitule, int coefficient, Enseignant enseignant) {
        this.code = Verif.texte(code, "code");
        setIntitule(intitule);
        setCoefficient(coefficient);
        setEnseignant(enseignant);
    }

    public String getCode() { return code; }
    public String getIntitule() { return intitule; }
    public int getCoefficient() { return coefficient; }
    public Enseignant getEnseignant() { return enseignant; }

    public void setIntitule(String i) { this.intitule = Verif.texte(i, "intitule"); }
    public void setCoefficient(int c) { this.coefficient = Verif.coefficient(c, "coefficient"); }
    public void setEnseignant(Enseignant e) {
        if (e == null) throw new IllegalArgumentException("enseignant obligatoire");
        this.enseignant = e;
    }

    // --- association bidirectionnelle avec Parcours ---
    public List<Parcours> getParcours() { return List.copyOf(parcours); }
    public void ajouterParcours(Parcours p) {
        if (p == null) throw new IllegalArgumentException("parcours null");
        p.ajouterCours(this);
    }
    public void retirerParcours(Parcours p) { if (p != null) p.supprimerCours(this); }
    void lier(Parcours p) { if (!parcours.contains(p)) parcours.add(p); }
    void delier(Parcours p) { parcours.remove(p); }

    // --- composition avec Evaluation ---
    public Evaluation ajouterEvaluation(String code, String type, int coefficient) {
        String c = Verif.texte(code, "code evaluation");
        for (Evaluation e : evaluations)
            if (e.getCode().equalsIgnoreCase(c))
                throw new IllegalArgumentException("code d'evaluation deja utilise : " + c);
        Evaluation ev = new Evaluation(c, type, coefficient);
        evaluations.add(ev);
        return ev;
    }

    public Evaluation getEvaluation(String code) {
        for (Evaluation e : evaluations)
            if (e.getCode().equalsIgnoreCase(code == null ? "" : code.trim())) return e;
        throw new IllegalArgumentException("evaluation introuvable dans " + this.code + " : " + code);
    }

    public List<Evaluation> getEvaluations() { return List.copyOf(evaluations); }
    public int getNombreEvaluations() { return evaluations.size(); }

    public void afficherCours() {
        System.out.printf("%s | %s | coef %d | Enseignant : %s | %d evaluation(s)%n",
                code, intitule, coefficient, enseignant.getNomComplet(), evaluations.size());
    }

    @Override
    public String toString() { return code + " " + intitule; }
}
