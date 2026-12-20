package fr.eco2mix.batch;

import java.time.LocalDateTime;

public record RegionalConsumption(
        String inseeCode,
        LocalDateTime measuredAtUtc,
        String dataStatus,
        Integer consumption,
        Integer thermal,
        Integer nuclear,
        Integer wind,
        Integer solar,
        Integer hydro,
        Integer pumping,
        Integer bioenergy,
        Integer physicalExchanges
) {}