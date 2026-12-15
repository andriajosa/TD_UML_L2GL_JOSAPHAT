package model;

final class Verif {
    private Verif() {}

    static String texte(String s, String champ) {
        if (s == null || s.isBlank()) throw new IllegalArgumentException(champ + " obligatoire");
        return s.trim();
    }

    static int coefficient(int c, String champ) {
        if (c <= 0) throw new IllegalArgumentException(champ + " doit etre strictement positif");
        return c;
    }
}
