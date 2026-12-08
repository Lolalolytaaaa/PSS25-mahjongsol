package it.unibo.mahjongsol.model;

import it.unibo.mahjongsol.api.Board;
import it.unibo.mahjongsol.api.GameEngine;
import it.unibo.mahjongsol.api.LayoutGenerator;
import it.unibo.mahjongsol.api.Position;
import it.unibo.mahjongsol.api.Tile;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementazione del motore di gioco del Mahjong Solitaire.
 * Gestisce lo stato della partita, la selezione delle tessere, gli abbinamenti,
 * il punteggio dinamico (combo, bonus tempo, penalità), il cronometro e lo
 * storico Undo/Redo.
 */
public class GameEngineImpl implements GameEngine {

    private static final int MATCH_POINTS = 100;
    private static final int COMBO_BONUS_STEP = 25;
    private static final int COMBO_WINDOW_SECONDS = 10;
    private static final int VICTORY_TIME_PAR_SECONDS = 600;
    private static final int VICTORY_TIME_BONUS_MULTIPLIER = 2;
    private static final int HINT_PENALTY = 30;
    private static final int SHUFFLE_PENALTY = 50;
    private static final int MAX_SHUFFLE_ATTEMPTS = 10;

    private record MoveRecord(Position pos1, Tile tile1, Position pos2, Tile tile2, int pointsEarned) {
    }

    private final BoardFactory boardFactory;
    private LayoutGenerator layoutGenerator;
    private final Deque<MoveRecord> moveHistory;
    private final Deque<MoveRecord> redoHistory;
    private Board board;
    private Position selectedPosition;
    private int score;
    private int elapsedSeconds;
    private int lastMatchSecond;
    private int comboCount;

    public GameEngineImpl() {
        this(new BoardFactory(), new ClassicTurtleLayout());
    }

    public GameEngineImpl(final BoardFactory boardFactory, final LayoutGenerator layoutGenerator) {
        this.boardFactory = Objects.requireNonNull(boardFactory);
        this.layoutGenerator = Objects.requireNonNull(layoutGenerator);
        this.moveHistory = new ArrayDeque<>();
        this.redoHistory = new ArrayDeque<>();
        startNewGame();
    }

    @Override
    public void startNewGame() {
        this.board = this.boardFactory.createBoard(this.layoutGenerator);
        this.selectedPosition = null;
        this.score = 0;
        this.elapsedSeconds = 0;
        this.lastMatchSecond = -COMBO_WINDOW_SECONDS - 1;
        this.comboCount = 0;
        if (this.moveHistory != null) {
            this.moveHistory.clear();
        }
        if (this.redoHistory != null) {
            this.redoHistory.clear();
        }
    }

    @Override
    public void startNewGame(final LayoutGenerator newLayoutGenerator) {
        this.layoutGenerator = Objects.requireNonNull(newLayoutGenerator);
        startNewGame();
    }

    @Override
    public Board getBoard() {
        return this.board;
    }

    public Optional<Position> getSelectedPosition() {
        return Optional.ofNullable(this.selectedPosition);
    }

    @Override
    public boolean selectTile(final int x, final int y, final int z) {
        final Position clickedPos = new Position(x, y, z);

        if (this.board.getTileAt(x, y, z).isEmpty() || !this.board.isTileFree(clickedPos)) {
            return false;
        }

        if (this.selectedPosition == null) {
            this.selectedPosition = clickedPos;
            return false;
        }

        if (this.selectedPosition.equals(clickedPos)) {
            this.selectedPosition = null;
            return false;
        }

        final Optional<Tile> firstTileOpt = this.board.getTileAt(
                this.selectedPosition.x(),
                this.selectedPosition.y(),
                this.selectedPosition.z());
        final Optional<Tile> secondTileOpt = this.board.getTileAt(x, y, z);

        if (firstTileOpt.isPresent() && secondTileOpt.isPresent()
                && areTilesMatching(firstTileOpt.get(), secondTileOpt.get())) {
            if (this.elapsedSeconds - this.lastMatchSecond <= COMBO_WINDOW_SECONDS) {
                this.comboCount++;
            } else {
                this.comboCount = 1;
            }
            this.lastMatchSecond = this.elapsedSeconds;

            int earnedPoints = MATCH_POINTS + (this.comboCount - 1) * COMBO_BONUS_STEP;

            this.board.removeTile(this.selectedPosition);
            this.board.removeTile(clickedPos);

            if (this.board.isEmpty()) {
                final int speedBonus = Math.max(0, VICTORY_TIME_PAR_SECONDS - this.elapsedSeconds)
                        * VICTORY_TIME_BONUS_MULTIPLIER;
                earnedPoints += speedBonus;
            }

            this.moveHistory.push(new MoveRecord(
                    this.selectedPosition, firstTileOpt.get(),
                    clickedPos, secondTileOpt.get(),
                    earnedPoints));
            this.redoHistory.clear();

            this.selectedPosition = null;
            this.score += earnedPoints;
            return true;
        }

        this.selectedPosition = clickedPos;
        return false;
    }

    @Override
    public int getScore() {
        return this.score;
    }

    @Override
    public int getComboCount() {
        return this.comboCount;
    }

    @Override
    public int getElapsedSeconds() {
        return this.elapsedSeconds;
    }

    @Override
    public void tickSecond() {
        if (!this.board.isEmpty()) {
            this.elapsedSeconds++;
        }
    }

    @Override
    public boolean isGameOver() {
        if (this.board.isEmpty()) {
            return false;
        }
        return findAvailablePair().isEmpty();
    }

    @Override
    public Optional<List<Position>> getHint() {
        final Optional<List<Position>> hint = findAvailablePair();
        if (hint.isPresent()) {
            this.score = Math.max(0, this.score - HINT_PENALTY);
        }
        return hint;
    }

    @Override
    public boolean undo() {
        if (this.moveHistory.isEmpty()) {
            return false;
        }
        final MoveRecord lastMove = this.moveHistory.pop();
        this.board.placeTile(lastMove.pos1(), lastMove.tile1());
        this.board.placeTile(lastMove.pos2(), lastMove.tile2());
        this.redoHistory.push(lastMove);
        this.selectedPosition = null;
        this.comboCount = 0;
        this.score = Math.max(0, this.score - lastMove.pointsEarned());
        return true;
    }

    @Override
    public boolean redo() {
        if (this.redoHistory.isEmpty()) {
            return false;
        }
        final MoveRecord moveToRedo = this.redoHistory.pop();
        this.board.removeTile(moveToRedo.pos1());
        this.board.removeTile(moveToRedo.pos2());
        this.moveHistory.push(moveToRedo);
        this.selectedPosition = null;
        this.score += moveToRedo.pointsEarned();
        return true;
    }

    @Override
    public boolean shuffle() {
        if (this.board.getRemainingTilesCount() < 2) {
            return false;
        }

        int attempts = 0;
        do {
            this.board.shuffle();
            attempts++;
        } while (findAvailablePair().isEmpty() && attempts < MAX_SHUFFLE_ATTEMPTS);

        this.selectedPosition = null;
        this.moveHistory.clear();
        this.redoHistory.clear();
        this.comboCount = 0;
        this.score = Math.max(0, this.score - SHUFFLE_PENALTY);
        return true;
    }

    private Optional<List<Position>> findAvailablePair() {
        final List<Position> freePositions = new ArrayList<>();
        for (final Position pos : this.layoutGenerator.generateLayout()) {
            final Optional<Tile> tile = this.board.getTileAt(pos.x(), pos.y(), pos.z());
            if (tile.isPresent() && this.board.isTileFree(pos)) {
                freePositions.add(pos);
            }
        }

        for (int i = 0; i < freePositions.size(); i++) {
            for (int j = i + 1; j < freePositions.size(); j++) {
                final Position p1 = freePositions.get(i);
                final Position p2 = freePositions.get(j);
                final Tile t1 = this.board.getTileAt(p1.x(), p1.y(), p1.z()).orElseThrow();
                final Tile t2 = this.board.getTileAt(p2.x(), p2.y(), p2.z()).orElseThrow();
                if (areTilesMatching(t1, t2)) {
                    return Optional.of(List.of(p1, p2));
                }
            }
        }
        return Optional.empty();
    }

    private boolean areTilesMatching(final Tile t1, final Tile t2) {
        if (!t1.getSuit().equals(t2.getSuit())) {
            return false;
        }
        if (TileSuit.FLOWERS.name().equals(t1.getSuit()) || TileSuit.SEASONS.name().equals(t1.getSuit())) {
            return true;
        }
        return t1.getValue().equals(t2.getValue());
    }
}