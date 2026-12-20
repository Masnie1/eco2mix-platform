package fr.eco2mix.batch;

public record RawLine(
        int lineNumber,
        String rawContent,
        String inseeCode,
        String dataStatus,
        String dateTime,
        String consumption,
        String thermal,
        String nuclear,
        String wind,
        String solar,
        String hydro,
        String pumping,
        String bioenergy,
        String physicalExchanges
) {}