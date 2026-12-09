package it.unibo.mahjongsol.model;

import it.unibo.mahjongsol.api.LeaderboardManager;
import it.unibo.mahjongsol.api.ScoreEntry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LeaderboardTest {

  @TempDir
  Path tempDir;

  @Test
  void testAddScoresSortedAndPersistedAcrossInstances() {
    final Path file = this.tempDir.resolve("leaderboard.csv");
    final LeaderboardManager manager1 = new FileLeaderboardManager(file);

    manager1.addScore(new ScoreEntry(7200, 140, "Tartaruga"));
    manager1.addScore(new ScoreEntry(8500, 95, "Piramide"));
    manager1.addScore(new ScoreEntry(8500, 80, "Tartaruga"));

    // Nuova istanza che ricarica i dati dal file su disco
    final LeaderboardManager manager2 = new FileLeaderboardManager(file);
    final List<ScoreEntry> scores = manager2.getTopScores();

    assertEquals(3, scores.size());
    assertEquals(8500, scores.get(0).score());
    assertEquals(80, scores.get(0).elapsedSeconds());
    assertEquals("Tartaruga", scores.get(0).layoutName());

    assertEquals(8500, scores.get(1).score());
    assertEquals(95, scores.get(1).elapsedSeconds());
    assertEquals("Piramide", scores.get(1).layoutName());

    assertEquals(7200, scores.get(2).score());
  }

  @Test
  void testTopTenCapAndClear() {
    final Path file = this.tempDir.resolve("top10.csv");
    final LeaderboardManager manager = new FileLeaderboardManager(file);

    for (int i = 1; i <= 15; i++) {
      manager.addScore(new ScoreEntry(i * 100, 60 + i, "Tartaruga"));
    }

    final List<ScoreEntry> top = manager.getTopScores();
    assertEquals(10, top.size());
    assertEquals(1500, top.get(0).score());
    assertEquals(600, top.get(9).score());

    manager.clear();
    assertTrue(manager.getTopScores().isEmpty());
    assertTrue(new FileLeaderboardManager(file).getTopScores().isEmpty());
  }

  @Test
  void testInvalidScoreEntryThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> new ScoreEntry(-10, 50, "Tartaruga"));
    assertThrows(IllegalArgumentException.class, () -> new ScoreEntry(100, -1, "Piramide"));
    assertThrows(NullPointerException.class, () -> new ScoreEntry(100, 50, null));
  }
}