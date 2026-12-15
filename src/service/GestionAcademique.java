package service;

import java.util.*;
import model.*;

public class GestionAcademique {
    private final Map<String, Etudiant> etudiants = new LinkedHashMap<>();
    private final Map<String, Enseignant> enseignants = new LinkedHashMap<>();
    private final Map<String, Departement> departements = new LinkedHashMap<>();
    private final Map<String, Parcours> parcours = new LinkedHashMap<>();
    private final Map<String, Cours> cours = new LinkedHashMap<>();
    private final List<Inscription> inscriptions = new ArrayList<>();
    private int compteur = 0;

    private static String cle(String s) { return s == null ? "" : s.trim().toUpperCase(); }

    private static <T> T trouver(Map<String, T> m, String code, String nom) {
        T t = m.get(cle(code));
        if (t == null) throw new IllegalArgumentException(nom + " introuvable : " + code);
        return t;
    }

    private static void unique(Map<String, ?> m, String code, String nom) {
        if (m.containsKey(cle(code))) throw new IllegalArgumentException(nom + " deja existant : " + code);
    }

    // --- recherche par identifiant ---
    public Etudiant etudiant(String matricule) { return trouver(etudiants, matricule, "Etudiant"); }
    public Enseignant enseignant(String id) { return trouver(enseignants, id, "Enseignant"); }
    public Departement departement(String code) { return trouver(departements, code, "Departement"); }
    public Parcours parcours(String code) { return trouver(parcours, code, "Parcours"); }
    public Cours cours(String code) { return trouver(cours, code, "Cours"); }

    // --- creation ---
    public Etudiant ajouterEtudiant(String matricule, String nom, String prenom, String email,
                                    String tel, String niveau, String codeParcours) {
        unique(etudiants, matricule, "Matricule");
        Etudiant e = new Etudiant("P" + (++compteur), nom, prenom, email, tel, cle(matricule), niveau,
                parcours(codeParcours));
        etudiants.put(e.getMatricule(), e);
        return e;
    }

    public Enseignant ajouterEnseignant(String id, String nom, String prenom, String email,
                                        String tel, String specialite, String grade) {
        unique(enseignants, id, "Enseignant");
        Enseignant e = new Enseignant(cle(id), nom, prenom, email, tel, specialite, grade);
        enseignants.put(e.getId(), e);
        return e;
    }

    public Departement creerDepartement(String code, String nom) {
        unique(departements, code, "Departement");
        Departement d = new Departement(cle(code), nom);
        departements.put(d.getCode(), d);
        return d;
    }

    public void affecterEnseignant(String idEnseignant, String codeDepartement) {
        departement(codeDepartement).ajouterEnseignant(enseignant(idEnseignant));
    }

    public Parcours creerParcours(String code, String intitule) {
        unique(parcours, code, "Parcours");
        Parcours p = new Parcours(cle(code), intitule);
        parcours.put(p.getCode(), p);
        return p;
    }

    public Cours creerCours(String code, String intitule, int coefficient, String idEnseignant) {
        unique(cours, code, "Cours");
        Cours c = new Cours(cle(code), intitule, coefficient, enseignant(idEnseignant));
        cours.put(c.getCode(), c);
        return c;
    }

    public void ajouterCoursAParcours(String codeCours, String codeParcours) {
        if (!parcours(codeParcours).ajouterCours(cours(codeCours)))
            throw new IllegalArgumentException("cours deja present dans le parcours");
    }

    public Evaluation creerEvaluation(String codeCours, String code, String type, int coefficient) {
        return cours(codeCours).ajouterEvaluation(cle(code), type, coefficient);
    }

    // --- inscriptions et notes ---
    public Inscription inscrire(String matricule, String codeCours, String annee) {
        Etudiant e = etudiant(matricule);
        Inscription i = new Inscription(e, cours(codeCours), annee); // controle le parcours
        e.ajouterInscription(i);                                      // controle les doublons
        i.valider();
        inscriptions.add(i);                                          // registre global
        return i;
    }

    public Inscription trouverInscription(String matricule, String codeCours, String annee) {
        return etudiant(matricule).trouverInscription(cours(codeCours), annee)
                .orElseThrow(() -> new IllegalArgumentException("inscription introuvable"));
    }

    public void saisirNote(String matricule, String codeCours, String annee, String codeEval, double valeur) {
        Inscription i = trouverInscription(matricule, codeCours, annee);
        i.ajouterNote(i.getCours().getEvaluation(codeEval), valeur);
    }

    public void modifierNote(String matricule, String codeCours, String annee, String codeEval, double valeur) {
        Inscription i = trouverInscription(matricule, codeCours, annee);
        i.modifierNote(i.getCours().getEvaluation(codeEval), valeur);
    }

    public void supprimerInscription(String matricule, String codeCours, String annee) {
        Inscription i = trouverInscription(matricule, codeCours, annee);
        i.getEtudiant().retirerInscription(i);
        inscriptions.remove(i);
        i.libererNotes();
    }

    // --- resultats ---
    public ReleveNotes genererReleve(String matricule, String annee) {
        return new ReleveNotes(etudiant(matricule), annee);
    }

    public List<Etudiant> etudiantsAdmis(String annee) {
        return etudiants.values().stream().filter(e -> new ReleveNotes(e, annee).estAdmis()).toList();
    }

    public double tauxReussite(String annee) {
        return etudiants.isEmpty() ? 0 : 100.0 * etudiantsAdmis(annee).size() / etudiants.size();
    }

    public List<Etudiant> rechercherEtudiants(String motif) {
        String m = motif == null ? "" : motif.trim().toLowerCase();
        return etudiants.values().stream()
                .filter(e -> e.getMatricule().toLowerCase().contains(m)
                        || e.getNomComplet().toLowerCase().contains(m)).toList();
    }

    public List<Etudiant> getEtudiants() { return List.copyOf(etudiants.values()); }
    public List<Enseignant> getEnseignants() { return List.copyOf(enseignants.values()); }
    public List<Departement> getDepartements() { return List.copyOf(departements.values()); }
    public List<Parcours> getParcours() { return List.copyOf(parcours.values()); }
    public List<Cours> getCours() { return List.copyOf(cours.values()); }
    public List<Inscription> getInscriptions() { return List.copyOf(inscriptions); }
}
