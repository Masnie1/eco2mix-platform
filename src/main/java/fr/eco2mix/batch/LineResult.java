package fr.eco2mix.batch;

public sealed interface LineResult {

    record Valid(RegionalConsumption consumption) implements LineResult {}

    record Rejected(int lineNumber, String rawContent, String reason, String fieldName)
            implements LineResult {}
}