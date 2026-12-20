package fr.eco2mix.batch;

public class LigneInvalideException extends RuntimeException {

    private final String champ;

    public LigneInvalideException(String motif, String champ) {
        super(motif);
        this.champ = champ;
    }

    public String champ() {
        return champ;
    }
}