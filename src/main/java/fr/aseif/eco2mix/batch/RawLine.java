package fr.aseif.eco2mix.batch;

public record RawLine (
        int numeroLigne,
        String contenuBrut,
        String codeInsee,
        String nature,
        String dateHeure,
        String consommation,
        String thermique,
        String nucleaire,
        String eolien,
        String solaire,
        String hydraulique,
        String pompage,
        String bioenergies,
        String echPhysiques
) {}
