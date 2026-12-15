package model;

/** Composition : seul Cours peut creer une Evaluation (constructeur package-private). */
public class Evaluation {
    private final String code, type;
    private final int coefficient;

    Evaluation(String code, String type, int coefficient) {
        this.code = Verif.texte(code, "code");
        this.type = Verif.texte(type, "type");
        this.coefficient = Verif.coefficient(coefficient, "coefficient");
    }

    public String getCode() { return code; }
    public String getType() { return type; }
    public int getCoefficient() { return coefficient; }

    @Override
    public String toString() { return code + " (" + type + ", coef " + coefficient + ")"; }
}
