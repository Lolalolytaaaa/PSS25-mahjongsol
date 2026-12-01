package it.unibo.mahjongsol.model;

import it.unibo.mahjongsol.api.Board;
import it.unibo.mahjongsol.api.Position;
import it.unibo.mahjongsol.api.Tile;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShuffleTest {

    private static Tile tile(final int id, final TileSuit suit, final String value) {
        return new Tile() {
            @Override
            public int getId() {
                return id;
            }

            @Override
            public String getSuit() {
                return suit.name();
            }

            @Override
            public String getValue() {
                return value;
            }
        };
    }

    @Test
    void testBoardShufflePreservesPositionsAndTileIds() {
        final Map<Position, Tile> initial = new HashMap<>();
        final Position p1 = new Position(0, 0, 0);
        final Position p2 = new Position(2, 0, 0);
        final Position p3 = new Position(4, 0, 0);
        final Position p4 = new Position(6, 0, 0);

        initial.put(p1, tile(1, TileSuit.BAMBOO, "1"));
        initial.put(p2, tile(2, TileSuit.BAMBOO, "2"));
        initial.put(p3, tile(3, TileSuit.CHARACTERS, "3"));
        initial.put(p4, tile(4, TileSuit.CHARACTERS, "4"));

        final Board board = new BoardImpl(initial);
        final Set<Position> expectedPositions = Set.of(p1, p2, p3, p4);
        final Set<Integer> expectedIds = Set.of(1, 2, 3, 4);

        board.shuffle(new Random(42L));

        assertEquals(4, board.getRemainingTilesCount());
        final Set<Integer> actualIds = new HashSet<>();
        for (final Position pos : expectedPositions) {
            assertTrue(board.getTileAt(pos.x(), pos.y(), pos.z()).isPresent());
            actualIds.add(board.getTileAt(pos.x(), pos.y(), pos.z()).get().getId());
        }
        assertEquals(expectedIds, actualIds);
    }

    @Test
    void testEngineShuffleClearsHistoryAndDeductsPenalty() {
        final GameEngineImpl engine = new GameEngineImpl();
        final var hint = engine.getHint().orElseThrow();
        final Position p1 = hint.get(0);
        final Position p2 = hint.get(1);

        // Eseguiamo una mossa valida per ottenere 100 punti e popolare lo stack Undo
        engine.selectTile(p1.x(), p1.y(), p1.z());
        assertTrue(engine.selectTile(p2.x(), p2.y(), p2.z()));
        assertEquals(100, engine.getScore());

        // Eseguiamo lo shuffle
        assertTrue(engine.shuffle());

        // Verifica penalità (-50 punti) e svuotamento storico Undo
        assertEquals(50, engine.getScore());
        assertFalse(engine.undo());
        assertTrue(engine.getSelectedPosition().isEmpty());
    }

    @Test
    void testShuffleFailsWhenFewerThanTwoTilesRemain() {
        final Map<Position, Tile> singleTile = Map.of(
                new Position(0, 0, 0),
                tile(1, TileSuit.BAMBOO, "1"));
        final Board board = new BoardImpl(singleTile);
        board.shuffle(new Random(1L));

        assertEquals(1, board.getRemainingTilesCount());
        assertEquals(1, board.getTileAt(0, 0, 0).orElseThrow().getId());
    }
}