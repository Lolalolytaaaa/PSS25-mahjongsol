package it.unibo.mahjongsol.api;

import java.util.List;
import java.util.Optional;

/**
 * Gestisce la logica principale e lo stato della partita.
 */
public interface GameEngine {

  /**
   * Inizializza e avvia una nuova partita, generando la plancia.
   */
  void startNewGame();

  /**
   * Avvia una nuova partita utilizzando una specifica strategia di layout.
   *
   * @param layoutGenerator Il generatore di layout da utilizzare
   */
  void startNewGame(LayoutGenerator layoutGenerator);

  /**
   * @return La plancia di gioco attuale.
   */
  Board getBoard();

  /**
   * Tenta di selezionare o abbinare una tessera cliccata dall'utente.
   *
   * @param x Posizione orizzontale della tessera cliccata
   * @param y Posizione verticale della tessera cliccata
   * @param z Livello di altezza della tessera cliccata
   * @return true se l'azione ha prodotto un abbinamento valido, false altrimenti
   */
  boolean selectTile(int x, int y, int z);

  /**
   * @return Il punteggio attuale del giocatore.
   */
  int getScore();

  /**
   * @return Il moltiplicatore di combo consecutivo attuale (0 se nessuna combo
   *         attiva).
   */
  int getComboCount();

  /**
   * @return I secondi trascorsi dall'inizio della partita corrente.
   */
  int getElapsedSeconds();

  /**
   * Incrementa di un secondo il tempo di gioco trascorso.
   */
  void tickSecond();

  /**
   * @return true se non ci sono più mosse legali disponibili (sconfitta).
   */
  boolean isGameOver();

  /**
   * Cerca una coppia di tessere libere e abbinabili sulla plancia e applica una
   * penalità al punteggio se viene trovato un suggerimento.
   *
   * @return Un Optional contenente la lista delle due posizioni suggerite,
   *         oppure vuoto se non ci sono mosse disponibili.
   */
  Optional<List<Position>> getHint();

  /**
   * Annulla l'ultima mossa effettuata, ripristinando le due tessere rimosse
   * e sottraendo i punti guadagnati.
   *
   * @return true se una mossa è stata annullata, false se non ci sono mosse nello
   *         storico.
   */
  boolean undo();

  /**
   * Ripete l'ultima mossa annullata tramite undo, rimuovendo nuovamente le due
   * tessere e riaccreditando i punti della mossa.
   *
   * @return true se una mossa è stata ripetuta, false se non ci sono mosse
   *         annullate da ripristinare.
   */
  boolean redo();

  /**
   * Rimescola le tessere rimaste sulla plancia mantenendo la disposizione
   * attuale, azzera la selezione e lo storico delle mosse (Undo/Redo),
   * e applica una penalità al punteggio.
   *
   * @return true se il mescolamento è stato effettuato, false se la plancia
   *         ha meno di 2 tessere.
   */
  boolean shuffle();
}