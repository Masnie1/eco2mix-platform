package fr.aseif.eco2mix.batch;

import org.springframework.batch.infrastructure.item.file.LineMapper;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;

public class LigneBruteLineMapper implements LineMapper<RawLine> {

    // caractère de délimitation des colonne
    private final DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer(";");

    @Override
    public RawLine mapLine(String line, int lineNumber) {
        FieldSet f = tokenizer.tokenize(line);
        if (f.getFieldCount() < 15) {
            throw new IllegalArgumentException("Ligne incomplète : " + f.getFieldCount() + " colonnes");
        }
        // Lecture Brute (sans type précis) de chaque ligne des CSV
        return new RawLine(
                lineNumber,
                line,
                f.readString(0),   // Code INSEE - région
                f.readString(2),   // Nature
                f.readString(5),   // Date + Heure
                f.readString(6),   // Consommation
                f.readString(7),   // Thermique
                f.readString(8),   // Nucléaire
                f.readString(9),   // Eolien
                f.readString(10),  // Solaire
                f.readString(11),  // Hydraulique
                f.readString(12),  // Pompage
                f.readString(13),  // Bioénergies
                f.readString(14)   // Ech. physiques
        );
    }
}