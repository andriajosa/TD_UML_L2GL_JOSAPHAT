package model;

import java.util.ArrayList;
import java.util.List;

public class Departement {
    private final String code;
    private String nom;
    private final List<Enseignant> enseignants = new ArrayList<>();

    public Departement(String code, String nom) {
        this.code = Verif.texte(code, "code");
        this.nom = Verif.texte(nom, "nom");
    }

    public String getCode() { return code; }
    public String getNom() { return nom; }

    public void ajouterEnseignant(Enseignant e) {
        if (e == null) throw new IllegalArgumentException("enseignant null");
        if (enseignants.contains(e)) throw new IllegalArgumentException("enseignant deja dans " + nom);
        enseignants.add(e);
    }

    public boolean retirerEnseignant(Enseignant e) { return enseignants.remove(e); }
    public boolean contientEnseignant(Enseignant e) { return enseignants.contains(e); }
    public int getNombreEnseignants() { return enseignants.size(); }
    public List<Enseignant> getEnseignants() { return List.copyOf(enseignants); }

    public void afficherEnseignants() {
        System.out.println("Departement " + nom + " (" + enseignants.size() + " enseignant(s))");
        enseignants.forEach(e -> System.out.println("  - " + e));
    }
}
