package it.unibo.mahjongsol.model;

import it.unibo.mahjongsol.api.LayoutGenerator;
import it.unibo.mahjongsol.api.Position;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implementazione alternativa della disposizione 3D a "Piramide" (144 tessere).
 * Dispone le tessere su 6 livelli concentrici fino al vertice singolo centrale.
 */
public class PyramidLayout implements LayoutGenerator {

  @Override
  public List<Position> generateLayout() {
    final List<Position> positions = new ArrayList<>();

    // Livello 0: base 8x8 (64 tessere)
    for (int y = 0; y <= 14; y += 2) {
      addTileRow(positions, 6, 20, y, 0);
    }

    // Livello 1: quadrato 6x6 (36 tessere)
    for (int y = 2; y <= 12; y += 2) {
      addTileRow(positions, 8, 18, y, 1);
    }

    // Livello 2: quadrato 5x5 sfalsato (25 tessere)
    for (int y = 3; y <= 11; y += 2) {
      addTileRow(positions, 9, 17, y, 2);
    }

    // Livello 3: quadrato 4x4 (16 tessere)
    for (int y = 4; y <= 10; y += 2) {
      addTileRow(positions, 10, 16, y, 3);
    }

    // Livello 4: coppia centrale (2 tessere)
    positions.add(new Position(12, 7, 4));
    positions.add(new Position(14, 7, 4));

    // Livello 5: vertice singolo (1 tessera)
    positions.add(new Position(13, 7, 5));

    return Collections.unmodifiableList(positions);
  }

  private void addTileRow(final List<Position> list, final int startX, final int endX, final int y, final int z) {
    for (int x = startX; x <= endX; x += 2) {
      list.add(new Position(x, y, z));
    }
  }
}