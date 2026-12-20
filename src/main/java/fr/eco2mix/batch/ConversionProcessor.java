package fr.eco2mix.batch;

import org.springframework.batch.infrastructure.item.ItemProcessor;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class ConversionProcessor implements ItemProcessor<RawLine, RegionalConsumption> {

    @Override
    public RegionalConsumption process(RawLine line) {
        Integer consumption = toInteger(line.consumption());
        if (consumption == null) {
            return null; // filtrée pour l'instant, deviendra un rejet
        }

        LocalDateTime measuredAtUtc = OffsetDateTime.parse(line.dateTime())
                .withOffsetSameInstant(ZoneOffset.UTC)
                .toLocalDateTime();

        return new RegionalConsumption(
                line.inseeCode(),
                measuredAtUtc,
                line.dataStatus(),
                consumption,
                toInteger(line.thermal()),
                toInteger(line.nuclear()),
                toInteger(line.wind()),
                toInteger(line.solar()),
                toInteger(line.hydro()),
                toInteger(line.pumping()),
                toInteger(line.bioenergy()),
                toInteger(line.physicalExchanges())
        );
    }

    // Vide ou "ND" = filière absente ou non mesurée, pas une erreur
    private static Integer toInteger(String value) {
        if (value == null || value.isBlank() || value.equals("ND")) {
            return null;
        }
        return Integer.valueOf(value.trim());
    }
}