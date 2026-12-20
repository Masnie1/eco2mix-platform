package fr.eco2mix.batch;

public sealed interface ResultatLigne {

    record Valide(ConsoRegionaleType conso) implements ResultatLigne {}

    record Rejetee(int numeroLigne, String contenuBrut, String motif, String champEnCause)
            implements ResultatLigne {}
}