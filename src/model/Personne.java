package model;

public abstract class Personne {
    private final String id;
    private String nom, prenom, email, telephone;

    protected Personne(String id, String nom, String prenom, String email, String telephone) {
        this.id = Verif.texte(id, "id");
        setNom(nom);
        setPrenom(prenom);
        setEmail(email);
        setTelephone(telephone);
    }

    public String getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getEmail() { return email; }
    public String getTelephone() { return telephone; }

    public void setNom(String nom) { this.nom = Verif.texte(nom, "nom"); }
    public void setPrenom(String prenom) { this.prenom = prenom == null ? "" : prenom.trim(); }
    public void setEmail(String email) {
        String e = email == null ? "" : email.trim();
        if (!e.isEmpty() && !e.contains("@")) throw new IllegalArgumentException("email invalide");
        this.email = e;
    }
    public void setTelephone(String telephone) { this.telephone = telephone == null ? "" : telephone.trim(); }

    public String getNomComplet() { return (prenom + " " + nom).trim(); }

    public abstract void afficher();

    @Override
    public String toString() { return id + " " + getNomComplet(); }
}
