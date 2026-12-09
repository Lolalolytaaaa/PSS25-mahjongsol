package it.unibo.mahjongsol.api;

import java.util.List;

/**
 * Gestisce il salvataggio e il caricamento persistente su file dei migliori
 * punteggi ottenuti dal giocatore.
 */
public interface LeaderboardManager {

    /**
     * Aggiunge un nuovo risultato alla classifica e aggiorna il file su disco.
     *
     * @param entry Il risultato da registrare
     */
    void addScore(ScoreEntry entry);

    /**
     * @return La lista ordinata dei migliori risultati salvati.
     */
    List<ScoreEntry> getTopScores();

    /**
     * Cancella tutti i punteggi salvati nella classifica.
     */
    void clear();
}