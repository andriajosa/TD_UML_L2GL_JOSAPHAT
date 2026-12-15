package model;

import java.util.ArrayList;
import java.util.List;

public class Parcours {
    private final String code;
    private String intitule;
    private final List<Cours> cours = new ArrayList<>();

    public Parcours(String code, String intitule) {
        this.code = Verif.texte(code, "code");
        this.intitule = Verif.texte(intitule, "intitule");
    }

    public String getCode() { return code; }
    public String getIntitule() { return intitule; }
    public List<Cours> getCours() { return List.copyOf(cours); }

    /** Synchronise les deux cotes sans recursion : Cours.lier() ne rappelle pas Parcours. */
    public boolean ajouterCours(Cours c) {
        if (c == null) throw new IllegalArgumentException("cours null");
        if (cours.contains(c)) return false;
        cours.add(c);
        c.lier(this);
        return true;
    }

    public boolean supprimerCours(Cours c) {
        if (c == null || !cours.remove(c)) return false;
        c.delier(this);
        return true;
    }

    public boolean contientCours(Cours c) { return cours.contains(c); }

    public void afficherCours() {
        System.out.println("Parcours " + code + " - " + intitule);
        cours.forEach(c -> System.out.println("  - " + c.getCode() + " " + c.getIntitule()));
    }
}
