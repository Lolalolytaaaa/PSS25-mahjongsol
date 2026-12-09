package it.unibo.mahjongsol.model;

import it.unibo.mahjongsol.api.GameEngine;
import it.unibo.mahjongsol.api.Position;
import it.unibo.mahjongsol.api.Tile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Suite di test unitari per {@link GameEngineImpl}.
 */
class GameEngineTest {

  private GameEngine engine;

  @BeforeEach
  void setUp() {
    this.engine = new GameEngineImpl(new BoardFactory(new Random(42L)), new ClassicTurtleLayout());
  }

  @Test
  void testInitialState() {
    assertEquals(0, this.engine.getScore());
    assertEquals(0, this.engine.getElapsedSeconds());
    assertEquals(0, this.engine.getComboCount());
    assertEquals(144, this.engine.getBoard().getRemainingTilesCount());
    assertFalse(this.engine.isGameOver());
  }

  @Test
  void testGetHintReturnsValidMatchingFreePair() {
    final Optional<List<Position>> hintOpt = this.engine.getHint();
    assertTrue(hintOpt.isPresent(), "A inizio partita deve esserci almeno un suggerimento valido");

    final List<Position> pair = hintOpt.get();
    assertEquals(2, pair.size());

    final Position p1 = pair.get(0);
    final Position p2 = pair.get(1);

    assertTrue(this.engine.getBoard().isTileFree(p1));
    assertTrue(this.engine.getBoard().isTileFree(p2));

    final Tile t1 = this.engine.getBoard().getTileAt(p1.x(), p1.y(), p1.z()).orElseThrow();
    final Tile t2 = this.engine.getBoard().getTileAt(p2.x(), p2.y(), p2.z()).orElseThrow();
    assertEquals(t1.getSuit(), t2.getSuit());
  }

  @Test
  void testMatchAndUndo() {
    assertFalse(this.engine.undo());

    final List<Position> pair = this.engine.getHint().orElseThrow();
    final Position p1 = pair.get(0);
    final Position p2 = pair.get(1);

    assertFalse(this.engine.selectTile(p1.x(), p1.y(), p1.z()), "La prima selezione non completa la coppia");
    assertTrue(this.engine.selectTile(p2.x(), p2.y(), p2.z()), "La seconda selezione deve produrre un match");

    assertEquals(100, this.engine.getScore());
    assertEquals(1, this.engine.getComboCount());
    assertEquals(142, this.engine.getBoard().getRemainingTilesCount());
    assertTrue(this.engine.getBoard().getTileAt(p1.x(), p1.y(), p1.z()).isEmpty());
    assertTrue(this.engine.getBoard().getTileAt(p2.x(), p2.y(), p2.z()).isEmpty());

    assertTrue(this.engine.undo());
    assertEquals(0, this.engine.getScore());
    assertEquals(0, this.engine.getComboCount());
    assertEquals(144, this.engine.getBoard().getRemainingTilesCount());
    assertTrue(this.engine.getBoard().getTileAt(p1.x(), p1.y(), p1.z()).isPresent());
    assertTrue(this.engine.getBoard().getTileAt(p2.x(), p2.y(), p2.z()).isPresent());

    assertFalse(this.engine.undo());
  }

  @Test
  void testRedoAndHintPenalty() {
    assertFalse(this.engine.redo());

    // 1. Hint a 0 punti: il punteggio resta 0 (non scende in negativo)
    final List<Position> firstPair = this.engine.getHint().orElseThrow();
    assertEquals(0, this.engine.getScore());

    // 2. Abbina la coppia -> +100 punti
    this.engine.selectTile(firstPair.get(0).x(), firstPair.get(0).y(), firstPair.get(0).z());
    assertTrue(this.engine.selectTile(firstPair.get(1).x(), firstPair.get(1).y(), firstPair.get(1).z()));
    assertEquals(100, this.engine.getScore());

    // 3. Chiede un secondo hint con 100 punti -> penalità di 30 punti -> 70 punti
    assertTrue(this.engine.getHint().isPresent());
    assertEquals(70, this.engine.getScore());

    // 4. Undo rimuove i 100 punti del match (scende a 0) e ripristina le tessere
    assertTrue(this.engine.undo());
    assertEquals(0, this.engine.getScore());
    assertEquals(144, this.engine.getBoard().getRemainingTilesCount());

    // 5. Redo ripete la mossa annullata, rimuove di nuovo le tessere e riaccredita
    // i 100 punti
    assertTrue(this.engine.redo());
    assertEquals(100, this.engine.getScore());
    assertEquals(142, this.engine.getBoard().getRemainingTilesCount());
    assertFalse(this.engine.redo(), "Dopo aver ripetuto l'unica mossa, lo stack Redo deve essere vuoto");

    // 6. Undo seguito da una nuova mossa manuale valida deve svuotare lo stack Redo
    assertTrue(this.engine.undo());
    final List<Position> moveAfterUndo = this.engine.getHint().orElseThrow();
    this.engine.selectTile(moveAfterUndo.get(0).x(), moveAfterUndo.get(0).y(), moveAfterUndo.get(0).z());
    assertTrue(this.engine.selectTile(moveAfterUndo.get(1).x(), moveAfterUndo.get(1).y(), moveAfterUndo.get(1).z()));
    assertFalse(this.engine.redo(), "Una nuova mossa deve invalidare lo storico Redo");
  }

  @Test
  void testTimerAndComboScoring() {
    // 1. Prima coppia al secondo 2 -> 100 punti base, combo x1
    this.engine.tickSecond();
    this.engine.tickSecond();
    assertEquals(2, this.engine.getElapsedSeconds());

    final List<Position> firstPair = this.engine.getHint().orElseThrow();
    this.engine.selectTile(firstPair.get(0).x(), firstPair.get(0).y(), firstPair.get(0).z());
    assertTrue(this.engine.selectTile(firstPair.get(1).x(), firstPair.get(1).y(), firstPair.get(1).z()));
    assertEquals(100, this.engine.getScore());
    assertEquals(1, this.engine.getComboCount());

    // 2. Seconda coppia al secondo 7 (entro 10s) -> +125 punti (100 + 25 bonus),
    // combo x2
    for (int i = 0; i < 5; i++) {
      this.engine.tickSecond();
    }
    final List<Position> secondPair = this.engine.getHint().orElseThrow();
    this.engine.selectTile(secondPair.get(0).x(), secondPair.get(0).y(), secondPair.get(0).z());
    assertTrue(this.engine.selectTile(secondPair.get(1).x(), secondPair.get(1).y(), secondPair.get(1).z()));
    // 100 - 30 (penalità hint) + 125 (combo x2) = 195
    assertEquals(195, this.engine.getScore());
    assertEquals(2, this.engine.getComboCount());

    // 3. Undo rimuove esattamente i 125 punti guadagnati con la combo x2 (torna a
    // 70)
    assertTrue(this.engine.undo());
    assertEquals(70, this.engine.getScore());

    // 4. Terza coppia dopo 15 secondi (oltre la finestra combo) -> -30 hint + 100
    // punti base = 140
    for (int i = 0; i < 15; i++) {
      this.engine.tickSecond();
    }
    final List<Position> thirdPair = this.engine.getHint().orElseThrow();
    this.engine.selectTile(thirdPair.get(0).x(), thirdPair.get(0).y(), thirdPair.get(0).z());
    assertTrue(this.engine.selectTile(thirdPair.get(1).x(), thirdPair.get(1).y(), thirdPair.get(1).z()));
    assertEquals(140, this.engine.getScore());
    assertEquals(1, this.engine.getComboCount());
  }

  @Test
  void testStartNewGameResetsScoreTimerAndHistory() {
    this.engine.tickSecond();
    this.engine.tickSecond();
    final List<Position> pair = this.engine.getHint().orElseThrow();
    this.engine.selectTile(pair.get(0).x(), pair.get(0).y(), pair.get(0).z());
    this.engine.selectTile(pair.get(1).x(), pair.get(1).y(), pair.get(1).z());

    assertEquals(100, this.engine.getScore());
    assertEquals(2, this.engine.getElapsedSeconds());

    this.engine.startNewGame();

    assertEquals(0, this.engine.getScore());
    assertEquals(0, this.engine.getElapsedSeconds());
    assertEquals(0, this.engine.getComboCount());
    assertEquals(144, this.engine.getBoard().getRemainingTilesCount());
    assertFalse(this.engine.undo(), "Lo storico Undo deve azzerarsi all'avvio di una nuova partita");
    assertFalse(this.engine.redo(), "Lo storico Redo deve azzerarsi all'avvio di una nuova partita");
  }
}