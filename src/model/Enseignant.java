package model;

public class Enseignant extends Personne {
    private String specialite, grade;

    public Enseignant(String id, String nom, String prenom, String email, String telephone,
                      String specialite, String grade) {
        super(id, nom, prenom, email, telephone);
        setSpecialite(specialite);
        setGrade(grade);
    }

    public String getSpecialite() { return specialite; }
    public String getGrade() { return grade; }
    public void setSpecialite(String s) { this.specialite = Verif.texte(s, "specialite"); }
    public void setGrade(String g) { this.grade = Verif.texte(g, "grade"); }

    @Override
    public void afficher() {
        System.out.printf("%s | %s | %s | %s%n", getId(), getNomComplet(), specialite, grade);
    }
}
