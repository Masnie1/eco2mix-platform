package fr.eco2mix.batch;

import org.springframework.batch.infrastructure.item.file.LineMapper;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;

public class RawLineMapper implements LineMapper<RawLine> {

    // Séparateur des colonnes du CSV ODRÉ
    private final DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer(";");

    @Override
    public RawLine mapLine(String line, int lineNumber) {
        FieldSet fields = tokenizer.tokenize(line);
        if (fields.getFieldCount() < 15) {
            throw new IllegalArgumentException("Incomplete line: " + fields.getFieldCount() + " columns");
        }
        // Ligne lue telle quelle, sans conversion de type
        return new RawLine(
                lineNumber,
                line,
                fields.readString(0),   // Code INSEE région
                fields.readString(2),   // Nature
                fields.readString(5),   // Date - Heure
                fields.readString(6),   // Consommation
                fields.readString(7),   // Thermique
                fields.readString(8),   // Nucléaire
                fields.readString(9),   // Eolien
                fields.readString(10),  // Solaire
                fields.readString(11),  // Hydraulique
                fields.readString(12),  // Pompage
                fields.readString(13),  // Bioénergies
                fields.readString(14)   // Ech. physiques
        );
    }
}