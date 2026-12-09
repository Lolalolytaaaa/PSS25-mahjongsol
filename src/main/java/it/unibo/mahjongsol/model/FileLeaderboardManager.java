package it.unibo.mahjongsol.model;

import it.unibo.mahjongsol.api.LeaderboardManager;
import it.unibo.mahjongsol.api.ScoreEntry;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Implementazione basata su file della classifica persistente.
 * Salva i primi {@value #MAX_ENTRIES} risultati in formato CSV nella directory
 * home dell'utente o in un percorso personalizzato.
 */
public class FileLeaderboardManager implements LeaderboardManager {

  private static final int MAX_ENTRIES = 10;
  private static final String SEPARATOR = ";";

  private final Path storagePath;
  private final List<ScoreEntry> entries;

  public FileLeaderboardManager() {
    this(Path.of(System.getProperty("user.home"), ".mahjongsol", "leaderboard.csv"));
  }

  public FileLeaderboardManager(final Path storagePath) {
    this.storagePath = Objects.requireNonNull(storagePath);
    this.entries = new ArrayList<>();
    loadFromFile();
  }

  @Override
  public synchronized void addScore(final ScoreEntry entry) {
    Objects.requireNonNull(entry);
    this.entries.add(entry);
    Collections.sort(this.entries);
    while (this.entries.size() > MAX_ENTRIES) {
      this.entries.remove(this.entries.size() - 1);
    }
    saveToFile();
  }

  @Override
  public synchronized List<ScoreEntry> getTopScores() {
    return List.copyOf(this.entries);
  }

  @Override
  public synchronized void clear() {
    this.entries.clear();
    saveToFile();
  }

  private void loadFromFile() {
    this.entries.clear();
    if (!Files.exists(this.storagePath)) {
      return;
    }
    try {
      final List<String> lines = Files.readAllLines(this.storagePath, StandardCharsets.UTF_8);
      for (final String line : lines) {
        final String trimmed = line.trim();
        if (trimmed.isEmpty()) {
          continue;
        }
        final String[] parts = trimmed.split(SEPARATOR, 3);
        if (parts.length == 3) {
          final int score = Integer.parseInt(parts[0]);
          final int seconds = Integer.parseInt(parts[1]);
          final String layout = parts[2];
          this.entries.add(new ScoreEntry(score, seconds, layout));
        }
      }
      Collections.sort(this.entries);
    } catch (final IOException | NumberFormatException ignored) {
      this.entries.clear();
    }
  }

  private void saveToFile() {
    try {
      final Path parent = this.storagePath.getParent();
      if (parent != null && !Files.exists(parent)) {
        Files.createDirectories(parent);
      }
      final List<String> lines = new ArrayList<>();
      for (final ScoreEntry entry : this.entries) {
        lines.add(entry.score() + SEPARATOR + entry.elapsedSeconds() + SEPARATOR + entry.layoutName());
      }
      Files.write(this.storagePath, lines, StandardCharsets.UTF_8);
    } catch (final IOException ignored) {
      // In caso di errori I/O manteniamo comunque i dati in memoria per la sessione
      // corrente
    }
  }
}