package it.unibo.mahjongsol.controller;

import it.unibo.mahjongsol.api.LayoutGenerator;
import it.unibo.mahjongsol.api.LeaderboardManager;
import it.unibo.mahjongsol.api.Position;
import it.unibo.mahjongsol.api.ScoreEntry;
import it.unibo.mahjongsol.api.Tile;
import it.unibo.mahjongsol.model.BoardImpl;
import it.unibo.mahjongsol.model.FileLeaderboardManager;
import it.unibo.mahjongsol.model.GameEngineImpl;
import it.unibo.mahjongsol.model.PyramidLayout;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.IntConsumer;

/**
 * Implementazione concreta del Controller di gioco con gestione concorrente del
 * timer, notifica Observer verso la View e persistenza della classifica.
 */
public class GameControllerImpl implements GameController {

    private final GameEngineImpl engine;
    private final LeaderboardManager leaderboardManager;
    private final ScheduledExecutorService timerExecutor;
    private ScheduledFuture<?> timerTask;
    private volatile IntConsumer onTimerTick;
    private volatile Runnable onStateChanged;
    private String currentLayoutName;
    private boolean scoreRecordedForCurrentGame;

    public GameControllerImpl() {
        this(new FileLeaderboardManager());
    }

    public GameControllerImpl(final LeaderboardManager leaderboardManager) {
        this.engine = new GameEngineImpl();
        this.leaderboardManager = Objects.requireNonNull(leaderboardManager);
        this.currentLayoutName = "Tartaruga";
        this.scoreRecordedForCurrentGame = false;
        this.timerExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            final Thread t = new Thread(r, "mahjong-timer-thread");
            t.setDaemon(true);
            return t;
        });
        startTimer();
    }

    private synchronized void startTimer() {
        stopTimer();
        this.timerTask = this.timerExecutor.scheduleAtFixedRate(() -> {
            if (!isVictory() && !isGameOver()) {
                this.engine.tickSecond();
                final IntConsumer listener = this.onTimerTick;
                if (listener != null) {
                    listener.accept(this.engine.getElapsedSeconds());
                }
            } else {
                stopTimer();
            }
        }, 1, 1, TimeUnit.SECONDS);
    }

    private synchronized void stopTimer() {
        if (this.timerTask != null && !this.timerTask.isCancelled()) {
            this.timerTask.cancel(false);
        }
    }

    private void notifyStateChanged() {
        final Runnable listener = this.onStateChanged;
        if (listener != null) {
            listener.run();
        }
    }

    private void recordVictoryIfNeeded() {
        if (isVictory() && !this.scoreRecordedForCurrentGame) {
            this.scoreRecordedForCurrentGame = true;
            this.leaderboardManager.addScore(
                    new ScoreEntry(getScore(), getElapsedSeconds(), this.currentLayoutName));
        }
    }

    @Override
    public void newGame() {
        this.scoreRecordedForCurrentGame = false;
        this.engine.startNewGame();
        final IntConsumer listener = this.onTimerTick;
        if (listener != null) {
            listener.accept(0);
        }
        startTimer();
        notifyStateChanged();
    }

    @Override
    public void newGame(final LayoutGenerator layoutGenerator) {
        Objects.requireNonNull(layoutGenerator);
        this.currentLayoutName = layoutGenerator instanceof PyramidLayout ? "Piramide" : "Tartaruga";
        this.scoreRecordedForCurrentGame = false;
        this.engine.startNewGame(layoutGenerator);
        final IntConsumer listener = this.onTimerTick;
        if (listener != null) {
            listener.accept(0);
        }
        startTimer();
        notifyStateChanged();
    }

    @Override
    public void onTileClicked(final Position pos) {
        this.engine.selectTile(pos.x(), pos.y(), pos.z());
        if (isVictory() || isGameOver()) {
            stopTimer();
            recordVictoryIfNeeded();
        }
        notifyStateChanged();
    }

    @Override
    public Map<Position, Tile> getVisibleTiles() {
        if (this.engine.getBoard() instanceof BoardImpl boardImpl) {
            return boardImpl.getTiles();
        }
        return Collections.emptyMap();
    }

    @Override
    public Optional<Position> getSelectedTile() {
        return this.engine.getSelectedPosition();
    }

    @Override
    public boolean isTileFree(final Position pos) {
        return this.engine.getBoard().isTileFree(pos);
    }

    @Override
    public int getScore() {
        return this.engine.getScore();
    }

    @Override
    public int getComboCount() {
        return this.engine.getComboCount();
    }

    @Override
    public int getElapsedSeconds() {
        return this.engine.getElapsedSeconds();
    }

    @Override
    public void setOnTimerTick(final IntConsumer listener) {
        this.onTimerTick = listener;
    }

    @Override
    public void setOnStateChanged(final Runnable listener) {
        this.onStateChanged = listener;
    }

    @Override
    public void shutdown() {
        stopTimer();
        this.timerExecutor.shutdownNow();
    }

    @Override
    public boolean isVictory() {
        return this.engine.getBoard().isEmpty();
    }

    @Override
    public boolean isGameOver() {
        return this.engine.isGameOver();
    }

    @Override
    public Optional<List<Position>> getHint() {
        final Optional<List<Position>> hint = this.engine.getHint();
        notifyStateChanged();
        return hint;
    }

    @Override
    public boolean undo() {
        final boolean undone = this.engine.undo();
        if (undone) {
            notifyStateChanged();
        }
        return undone;
    }

    @Override
    public boolean redo() {
        final boolean redone = this.engine.redo();
        if (redone) {
            if (isVictory() || isGameOver()) {
                stopTimer();
                recordVictoryIfNeeded();
            }
            notifyStateChanged();
        }
        return redone;
    }

    @Override
    public boolean shuffle() {
        final boolean shuffled = this.engine.shuffle();
        if (shuffled) {
            if (isGameOver()) {
                stopTimer();
            }
            notifyStateChanged();
        }
        return shuffled;
    }

    @Override
    public List<ScoreEntry> getLeaderboard() {
        return this.leaderboardManager.getTopScores();
    }

    @Override
    public void clearLeaderboard() {
        this.leaderboardManager.clear();
    }
}