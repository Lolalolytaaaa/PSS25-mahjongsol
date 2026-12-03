package it.unibo.mahjongsol.model;

import it.unibo.mahjongsol.api.Board;
import it.unibo.mahjongsol.api.LayoutGenerator;
import it.unibo.mahjongsol.api.Position;
import it.unibo.mahjongsol.api.Tile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Factory responsabile della creazione del mazzo standard da 144 tessere
 * e della generazione di una plancia matematicamente risolvibile tramite
 * algoritmo a ritroso.
 */
public class BoardFactory {

  private static final int MAX_GENERATION_ATTEMPTS = 200;
  private final Random random;

  public BoardFactory() {
    this(new Random());
  }

  public BoardFactory(final Random random) {
    this.random = random;
  }

  public Board createBoard(final LayoutGenerator layoutGenerator) {
    final List<Position> positions = layoutGenerator.generateLayout();
    final List<Tile> deck = generateStandardDeck();

    if (positions.size() != deck.size()) {
      throw new IllegalArgumentException(
          "Il layout richiede " + positions.size() + " tessere, ma il mazzo ne ha " + deck.size());
    }

    // Il mazzo standard è già ordinato in 72 coppie compatibili adiacenti
    final List<List<Tile>> pairs = new ArrayList<>(deck.size() / 2);
    for (int i = 0; i < deck.size(); i += 2) {
      pairs.add(List.of(deck.get(i), deck.get(i + 1)));
    }

    for (int attempt = 0; attempt < MAX_GENERATION_ATTEMPTS; attempt++) {
      final List<List<Tile>> shuffledPairs = new ArrayList<>(pairs);
      Collections.shuffle(shuffledPairs, this.random);

      final Map<Position, Tile> generatedMap = tryGenerateSolvableMap(positions, shuffledPairs);
      if (!generatedMap.isEmpty()) {
        return new BoardImpl(generatedMap);
      }
    }

    return createRandomFallbackBoard(positions, deck);
  }

  private Map<Position, Tile> tryGenerateSolvableMap(
      final List<Position> positions,
      final List<List<Tile>> pairs) {

    final Map<Position, Tile> simulationTiles = new HashMap<>();
    final Tile dummyTile = new TileImpl(0, TileSuit.BAMBOO, "1");
    for (final Position pos : positions) {
      simulationTiles.put(pos, dummyTile);
    }

    final BoardImpl simulationBoard = new BoardImpl(simulationTiles);
    final Map<Position, Tile> assignedBoard = new HashMap<>(positions.size());

    for (final List<Tile> pair : pairs) {
      final List<Position> freePositions = simulationBoard.getTiles().keySet().stream()
          .filter(simulationBoard::isTileFree)
          .toList();

      if (freePositions.size() < 2) {
        return Collections.emptyMap();
      }

      final List<Position> mutableFree = new ArrayList<>(freePositions);
      Collections.shuffle(mutableFree, this.random);

      final Position pos1 = mutableFree.get(0);
      final Position pos2 = mutableFree.get(1);

      assignedBoard.put(pos1, pair.get(0));
      assignedBoard.put(pos2, pair.get(1));
      simulationBoard.removeTile(pos1);
      simulationBoard.removeTile(pos2);
    }

    return assignedBoard;
  }

  private Board createRandomFallbackBoard(final List<Position> positions, final List<Tile> deck) {
    final List<Tile> shuffledDeck = new ArrayList<>(deck);
    Collections.shuffle(shuffledDeck, this.random);

    final Map<Position, Tile> boardMap = new HashMap<>();
    for (int i = 0; i < positions.size(); i++) {
      boardMap.put(positions.get(i), shuffledDeck.get(i));
    }
    return new BoardImpl(boardMap);
  }

  private List<Tile> generateStandardDeck() {
    final List<Tile> deck = new ArrayList<>(144);
    int idCounter = 1;

    final List<TileSuit> numberedSuits = List.of(TileSuit.BAMBOO, TileSuit.CHARACTERS, TileSuit.CIRCLES);
    for (final TileSuit suit : numberedSuits) {
      for (int value = 1; value <= 9; value++) {
        for (int copy = 0; copy < 4; copy++) {
          deck.add(new TileImpl(idCounter++, suit, String.valueOf(value)));
        }
      }
    }

    final List<String> winds = List.of("EAST", "SOUTH", "WEST", "NORTH");
    for (final String wind : winds) {
      for (int copy = 0; copy < 4; copy++) {
        deck.add(new TileImpl(idCounter++, TileSuit.WINDS, wind));
      }
    }

    final List<String> dragons = List.of("RED", "GREEN", "WHITE");
    for (final String dragon : dragons) {
      for (int copy = 0; copy < 4; copy++) {
        deck.add(new TileImpl(idCounter++, TileSuit.DRAGONS, dragon));
      }
    }

    for (int f = 1; f <= 4; f++) {
      deck.add(new TileImpl(idCounter++, TileSuit.FLOWERS, "FLOWER_" + f));
    }

    for (int s = 1; s <= 4; s++) {
      deck.add(new TileImpl(idCounter++, TileSuit.SEASONS, "SEASON_" + s));
    }

    return deck;
  }
}