package it.unibo.mahjongsol.controller;

import it.unibo.mahjongsol.api.LayoutGenerator;
import it.unibo.mahjongsol.api.Position;
import it.unibo.mahjongsol.api.ScoreEntry;
import it.unibo.mahjongsol.api.Tile;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntConsumer;

/**
 * Interfaccia del Controller che media tra la View (JavaFX) e il Model
 * (GameEngine e LeaderboardManager).
 */
public interface GameController {

    /**
     * Avvia una nuova partita con il layout attualmente selezionato.
     */
    void newGame();

    /**
     * Avvia una nuova partita utilizzando una specifica strategia di layout.
     *
     * @param layoutGenerator Il generatore di layout da utilizzare
     */
    void newGame(LayoutGenerator layoutGenerator);

    /**
     * Gestisce il click dell'utente su una tessera.
     *
     * @param pos La posizione della tessera cliccata
     */
    void onTileClicked(Position pos);

    /**
     * @return Mappa immutabile delle tessere attualmente presenti sulla plancia.
     */
    Map<Position, Tile> getVisibleTiles();

    /**
     * @return La posizione della tessera attualmente selezionata, se presente.
     */
    Optional<Position> getSelectedTile();

    /**
     * @return true se la tessera nella posizione indicata è cliccabile.
     */
    boolean isTileFree(Position pos);

    /**
     * @return Il punteggio attuale.
     */
    int getScore();

    /**
     * @return Il contatore di combo attuale.
     */
    int getComboCount();

    /**
     * @return I secondi trascorsi dall'inizio della partita.
     */
    int getElapsedSeconds();

    /**
     * Registra un listener invocato ad ogni aggiornamento del timer.
     *
     * @param listener Consumer che riceve i secondi trascorsi
     */
    void setOnTimerTick(IntConsumer listener);

    /**
     * Registra un observer invocato ogni volta che lo stato della plancia o del
     * punteggio cambia.
     *
     * @param listener Callback da eseguire al cambio di stato
     */
    void setOnStateChanged(Runnable listener);

    /**
     * Arresta il thread concorrente del timer e rilascia le risorse.
     */
    void shutdown();

    /**
     * @return true se il giocatore ha vinto (plancia vuota).
     */
    boolean isVictory();

    /**
     * @return true se non ci sono più mosse disponibili.
     */
    boolean isGameOver();

    /**
     * @return Un Optional contenente una coppia di posizioni suggerite, se
     *         presente.
     */
    Optional<List<Position>> getHint();

    /**
     * Annulla l'ultima mossa effettuata.
     *
     * @return true se una mossa è stata annullata, false altrimenti.
     */
    boolean undo();

    /**
     * Ripete l'ultima mossa annullata tramite undo.
     *
     * @return true se una mossa è stata ripetuta, false altrimenti.
     */
    boolean redo();

    /**
     * Rimescola le tessere rimaste sulla plancia.
     *
     * @return true se il mescolamento è stato effettuato, false altrimenti.
     */
    boolean shuffle();

    /**
     * @return La classifica persistente dei migliori punteggi ordinati.
     */
    List<ScoreEntry> getLeaderboard();

    /**
     * Azzera tutti i record salvati nella classifica.
     */
    void clearLeaderboard();
}