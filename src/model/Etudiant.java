package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Etudiant extends Personne {
    private final String matricule;
    private String niveau;
    private Parcours parcours;
    private final List<Inscription> inscriptions = new ArrayList<>();

    public Etudiant(String id, String nom, String prenom, String email, String telephone,
                    String matricule, String niveau, Parcours parcours) {
        super(id, nom, prenom, email, telephone);
        this.matricule = Verif.texte(matricule, "matricule");
        setNiveau(niveau);
        setParcours(parcours);
    }

    public String getMatricule() { return matricule; }
    public String getNiveau() { return niveau; }
    public Parcours getParcours() { return parcours; }
    public void setNiveau(String n) { this.niveau = Verif.texte(n, "niveau"); }
    public void setParcours(Parcours p) {
        if (p == null) throw new IllegalArgumentException("parcours obligatoire");
        this.parcours = p;
    }

    public List<Inscription> getInscriptions() { return List.copyOf(inscriptions); }

    public Optional<Inscription> trouverInscription(Cours c, String annee) {
        return inscriptions.stream()
                .filter(i -> i.getCours() == c && i.getAnneeUniversitaire().equalsIgnoreCase(annee))
                .findFirst();
    }

    public void ajouterInscription(Inscription i) {
        if (i == null) throw new IllegalArgumentException("inscription null");
        if (i.getEtudiant() != this) throw new IllegalArgumentException("inscription d'un autre etudiant");
        if (trouverInscription(i.getCours(), i.getAnneeUniversitaire()).isPresent())
            throw new IllegalArgumentException("inscription deja existante (etudiant, cours, annee)");
        inscriptions.add(i);
    }

    public boolean retirerInscription(Inscription i) { return inscriptions.remove(i); }

    @Override
    public void afficher() {
        System.out.printf("%s | %s | %s %s | %d inscription(s)%n",
                matricule, getNomComplet(), niveau, parcours.getCode(), inscriptions.size());
    }
}
