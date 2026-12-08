package it.unibo.mahjongsol.model;

import it.unibo.mahjongsol.api.Board;
import it.unibo.mahjongsol.api.Position;
import it.unibo.mahjongsol.api.Tile;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardFactoryTest {

  @Test
  void testCreateClassicBoard() {
    final BoardFactory factory = new BoardFactory();
    final Board board = factory.createBoard(new ClassicTurtleLayout());

    assertFalse(board.isEmpty());
    assertEquals(144, board.getRemainingTilesCount());
  }

  @Test
  void testCreatePyramidBoard() {
    final BoardFactory factory = new BoardFactory(new Random(99L));
    final BoardImpl board = (BoardImpl) factory.createBoard(new PyramidLayout());
    final Map<Position, Tile> tiles = board.getTiles();

    assertFalse(board.isEmpty());
    assertEquals(144, tiles.size());

    final Set<Integer> uniqueIds = new HashSet<>();
    for (final Tile tile : tiles.values()) {
      uniqueIds.add(tile.getId());
    }
    assertEquals(144, uniqueIds.size());
  }

  @Test
  void testCreateClassicBoardContainsUnique144Tiles() {
    final BoardFactory factory = new BoardFactory(new Random(42L));
    final BoardImpl board = (BoardImpl) factory.createBoard(new ClassicTurtleLayout());
    final Map<Position, Tile> tiles = board.getTiles();

    assertEquals(144, tiles.size());

    final Set<Integer> uniqueIds = new HashSet<>();
    for (final Tile tile : tiles.values()) {
      uniqueIds.add(tile.getId());
    }
    assertEquals(144, uniqueIds.size());
  }

  @Test
  void testGeneratedBoardHasImmediateLegalMoves() {
    for (long seed = 1L; seed <= 20L; seed++) {
      final BoardFactory factory = new BoardFactory(new Random(seed));
      final BoardImpl board = (BoardImpl) factory.createBoard(new ClassicTurtleLayout());

      assertTrue(hasAtLeastOneValidPair(board),
          "La plancia classica generata con seed " + seed + " deve avere almeno una coppia libera");
    }

    final GameEngineImpl engine = new GameEngineImpl();
    assertFalse(engine.isGameOver(), "Una nuova partita non deve essere in stallo all'avvio");
    assertEquals(2, engine.getHint().orElse(List.of()).size());
  }

  @Test
  void testPyramidBoardHasImmediateLegalMoves() {
    for (long seed = 1L; seed <= 20L; seed++) {
      final BoardFactory factory = new BoardFactory(new Random(seed));
      final BoardImpl board = (BoardImpl) factory.createBoard(new PyramidLayout());

      assertTrue(hasAtLeastOneValidPair(board),
          "La plancia piramidale generata con seed " + seed + " deve avere almeno una coppia libera");
    }

    final GameEngineImpl engine = new GameEngineImpl();
    engine.startNewGame(new PyramidLayout());
    assertFalse(engine.isGameOver(), "Una nuova partita a Piramide non deve essere in stallo all'avvio");
    assertEquals(2, engine.getHint().orElse(List.of()).size());
  }

  private boolean hasAtLeastOneValidPair(final BoardImpl board) {
    final List<Position> freePositions = new ArrayList<>();
    for (final Position pos : board.getTiles().keySet()) {
      if (board.isTileFree(pos)) {
        freePositions.add(pos);
      }
    }

    for (int i = 0; i < freePositions.size(); i++) {
      for (int j = i + 1; j < freePositions.size(); j++) {
        final Tile t1 = board.getTiles().get(freePositions.get(i));
        final Tile t2 = board.getTiles().get(freePositions.get(j));
        if (areCompatible(t1, t2)) {
          return true;
        }
      }
    }
    return false;
  }

  private boolean areCompatible(final Tile t1, final Tile t2) {
    if (!t1.getSuit().equals(t2.getSuit())) {
      return false;
    }
    if (TileSuit.FLOWERS.name().equals(t1.getSuit()) || TileSuit.SEASONS.name().equals(t1.getSuit())) {
      return true;
    }
    return t1.getValue().equals(t2.getValue());
  }
}