package fr.aseif.eco2mix.batch;

import org.springframework.batch.infrastructure.item.ItemProcessor;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;


public class ConversionProcessor implements ItemProcessor<RawLine, ConsoRegionaleType> {

    // Conversion du texte brut importé en type prédéfini par ConsoRegionaleType
    @Override
    public ConsoRegionaleType process(RawLine ligne) {
        Integer consommation = versEntier(ligne.consommation());
        // TODO : S'occuper d'enregistrer les lignes rejeté avec raison du rejet (plus propre en priorité)
        if (consommation == null) return null;

        LocalDateTime horodatageUtc = OffsetDateTime.parse(ligne.dateHeure())
                .withOffsetSameInstant(ZoneOffset.UTC)
                .toLocalDateTime();

        return new ConsoRegionaleType(
                ligne.codeInsee(),
                horodatageUtc,
                ligne.nature(),
                consommation,
                versEntier(ligne.thermique()),
                versEntier(ligne.nucleaire()),
                versEntier(ligne.eolien()),
                versEntier(ligne.solaire()),
                versEntier(ligne.hydraulique()),
                versEntier(ligne.pompage()),
                versEntier(ligne.bioenergies()),
                versEntier(ligne.echPhysiques())
        );
    }

    // Vide ou "ND" => filière absente ou non mesurée (=/= pas une erreur)
    private static Integer versEntier(String valeur) {
        if (valeur == null || valeur.isBlank() || valeur.equals("ND")) {
            return null;
        }
        return Integer.valueOf(valeur.trim());
    }
}