package fr.eco2mix.batch;

public class InvalidLineException extends RuntimeException {

    private final String fieldName;

    public InvalidLineException(String reason, String fieldName) {
        super(reason);
        this.fieldName = fieldName;
    }

    public String fieldName() {
        return fieldName;
    }
}