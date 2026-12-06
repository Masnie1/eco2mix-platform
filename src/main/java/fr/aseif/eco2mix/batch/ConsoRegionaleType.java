package fr.aseif.eco2mix.batch;

import java.time.LocalDateTime;

public record ConsoRegionaleType(
        String codeInsee,
        LocalDateTime horodatageUtc,
        String nature,
        Integer consommation,
        Integer thermique,
        Integer nucleaire,
        Integer eolien,
        Integer solaire,
        Integer hydraulique,
        Integer pompage,
        Integer bioenergies,
        Integer echPhysiques
) {}