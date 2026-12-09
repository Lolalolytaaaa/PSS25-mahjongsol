package it.unibo.mahjongsol.api;

import java.util.Objects;

/**
 * Rappresenta un risultato registrato nella classifica dei punteggi migliori.
 *
 * @param score          Punteggio ottenuto alla vittoria
 * @param elapsedSeconds Tempo impiegato in secondi
 * @param layoutName     Nome della disposizione di gioco (es. Tartaruga, Piramide)
 */
public record ScoreEntry(int score, int elapsedSeconds, String layoutName) implements Comparable<ScoreEntry> {

    public ScoreEntry {
        Objects.requireNonNull(layoutName, "Il nome del layout non può essere nullo");
        if (score < 0 || elapsedSeconds < 0) {
            throw new IllegalArgumentException("Punteggio e tempo non possono essere negativi");
        }
    }

    @Override
    public int compareTo(final ScoreEntry other) {
        final int scoreComparison = Integer.compare(other.score, this.score);
        if (scoreComparison != 0) {
            return scoreComparison;
        }
        return Integer.compare(this.elapsedSeconds, other.elapsedSeconds);
    }
}