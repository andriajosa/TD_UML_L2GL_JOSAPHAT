package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReleveNotes implements Evaluable {
    private final Etudiant etudiant;
    private final String annee;

    public ReleveNotes(Etudiant etudiant, String annee) {
        if (etudiant == null) throw new IllegalArgumentException("etudiant obligatoire");
        this.etudiant = etudiant;
        this.annee = Verif.texte(annee, "annee");
    }

    public Etudiant getEtudiant() { return etudiant; }
    public String getAnnee() { return annee; }

    public Optional<Inscription> inscriptionPour(Cours c) {
        return etudiant.trouverInscription(c, annee)
                .filter(i -> !Inscription.ANNULEE.equals(i.getStatut()));
    }

    public List<Inscription> getInscriptions() {
        List<Inscription> res = new ArrayList<>();
        for (Cours c : etudiant.getParcours().getCours()) inscriptionPour(c).ifPresent(res::add);
        return res;
    }

    /** Complet : tous les cours du parcours sont couverts et toutes leurs notes saisies. */
    public boolean estComplete() {
        List<Cours> requis = etudiant.getParcours().getCours();
        return !requis.isEmpty()
                && requis.stream().allMatch(c -> inscriptionPour(c).map(Inscription::estComplete).orElse(false));
    }

    @Override
    public double calculerMoyenne() {
        if (!estComplete()) throw new IllegalStateException("releve incomplet pour " + etudiant.getMatricule());
        double points = 0;
        int coefs = 0;
        for (Inscription i : getInscriptions()) {
            points += i.calculerMoyenne() * i.getCours().getCoefficient();
            coefs += i.getCours().getCoefficient();
        }
        return points / coefs;
    }

    @Override
    public boolean estAdmis() { return estComplete() && calculerMoyenne() >= 10; }
}
