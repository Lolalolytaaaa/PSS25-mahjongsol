package it.unibo.mahjongsol.view;

import it.unibo.mahjongsol.api.Tile;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Disegna l'illustrazione tradizionale di ogni tessera Mahjong su Canvas
 * ad alta risoluzione in stile classico.
 */
public final class TileRenderer {

    private static final Color JADE_GREEN = Color.web("#2B7A4B");
    private static final Color CRIMSON_RED = Color.web("#C93B2B");
    private static final Color COBALT_BLUE = Color.web("#255C99");
    private static final Color GOLD_AMBER = Color.web("#D49B2A");
    private static final Color BARK_BROWN = Color.web("#6B4423");
    private static final Color IVORY_BG = Color.web("#FFFDF7");

    private static final String[] CJK_NUMBERS = {
            "", "\u4E00", "\u4E8C", "\u4E09", "\u56DB", "\u4E94", "\u516D", "\u4E03", "\u516B", "\u4E5D"
    };
    private static final String CHAR_WAN = "\u842C";
    private static final String DRAGON_RED = "\u4E2D";
    private static final String DRAGON_GREEN = "\u767C";
    private static final String WIND_NORTH = "\u5317";
    private static final String WIND_SOUTH = "\u5357";
    private static final String WIND_EAST = "\u6771";
    private static final String WIND_WEST = "\u897F";

    private TileRenderer() {
    }

    /**
     * Crea un nodo Canvas con l'illustrazione tradizionale della tessera.
     */
    public static Canvas renderTileFace(final Tile tile, final double width, final double height,
            final boolean isFree) {
        return renderTileFace(tile.getSuit(), tile.getValue(), width, height, isFree);
    }

    /**
     * Crea un nodo Canvas a partire da seme e valore (utile anche per anteprime e
     * legenda).
     */
    public static Canvas renderTileFace(final String suit, final String value,
            final double width, final double height, final boolean isFree) {
        final Canvas canvas = new Canvas(width, height);
        final GraphicsContext gc = canvas.getGraphicsContext2D();

        gc.save();
        if (!isFree) {
            gc.setGlobalAlpha(0.62);
        }

        drawCornerIndex(gc, suit, value);

        switch (suit) {
            case "CIRCLES", "DOTS" -> drawDots(gc, width, height, parseNumber(value));
            case "BAMBOO" -> drawBamboos(gc, width, height, parseNumber(value));
            case "CHARACTERS" -> drawCharacters(gc, width, height, parseNumber(value));
            case "WINDS" -> drawWind(gc, width, height, value);
            case "DRAGONS" -> drawDragon(gc, width, height, value);
            case "FLOWERS" -> drawFlower(gc, width, height, value);
            case "SEASONS" -> drawSeason(gc, width, height, value);
            default -> {
            }
        }

        gc.restore();
        return canvas;
    }

    private static int parseNumber(final String value) {
        try {
            return Integer.parseInt(value);
        } catch (final NumberFormatException e) {
            return 1;
        }
    }

    private static void drawCornerIndex(final GraphicsContext gc, final String suit, final String value) {
        final String label = switch (suit) {
            case "WINDS" -> switch (value) {
                case "NORTH" -> "N";
                case "SOUTH" -> "S";
                case "EAST" -> "E";
                case "WEST" -> "O";
                default -> value;
            };
            case "DRAGONS" -> switch (value) {
                case "RED" -> "R";
                case "GREEN" -> "V";
                case "WHITE" -> "B";
                default -> value;
            };
            case "FLOWERS" -> value.replace("FLOWER_", "");
            case "SEASONS" -> value.replace("SEASON_", "");
            default -> value;
        };

        final Color indexColor = switch (suit) {
            case "BAMBOO" -> JADE_GREEN;
            case "CHARACTERS" -> COBALT_BLUE;
            case "CIRCLES", "DOTS" -> COBALT_BLUE;
            case "WINDS" -> COBALT_BLUE;
            case "DRAGONS" -> "RED".equals(value) ? CRIMSON_RED : ("GREEN".equals(value) ? JADE_GREEN : COBALT_BLUE);
            case "FLOWERS" -> CRIMSON_RED;
            case "SEASONS" -> COBALT_BLUE;
            default -> COBALT_BLUE;
        };

        gc.setFill(indexColor);
        gc.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 10));
        gc.setTextAlign(TextAlignment.LEFT);
        gc.fillText(label, 5.5, 13.0);
    }

    // --- 1. CERCHI / DOTS (Rosoni tradizionali bianchi e colorati 1..9) ---
    private static void drawDots(final GraphicsContext gc, final double w, final double h, final int n) {
        final double cx = w / 2.0 + 1.0;
        final double cy = h / 2.0 + 2.5;

        if (n == 1) {
            drawRosette(gc, cx, cy, 18.0, JADE_GREEN, CRIMSON_RED, true);
            return;
        }

        switch (n) {
            case 2 -> {
                drawRosette(gc, cx, cy - 13.5, 10.5, CRIMSON_RED, GOLD_AMBER, false);
                drawRosette(gc, cx, cy + 13.5, 10.5, COBALT_BLUE, JADE_GREEN, false);
            }
            case 3 -> {
                drawRosette(gc, cx - 10.5, cy - 15.5, 8.2, JADE_GREEN, COBALT_BLUE, false);
                drawRosette(gc, cx, cy, 8.2, CRIMSON_RED, GOLD_AMBER, false);
                drawRosette(gc, cx + 10.5, cy + 15.5, 8.2, COBALT_BLUE, JADE_GREEN, false);
            }
            case 4 -> {
                drawRosette(gc, cx - 10.5, cy - 13.5, 8.5, COBALT_BLUE, JADE_GREEN, false);
                drawRosette(gc, cx + 10.5, cy - 13.5, 8.5, JADE_GREEN, COBALT_BLUE, false);
                drawRosette(gc, cx - 10.5, cy + 13.5, 8.5, JADE_GREEN, COBALT_BLUE, false);
                drawRosette(gc, cx + 10.5, cy + 13.5, 8.5, COBALT_BLUE, JADE_GREEN, false);
            }
            case 5 -> {
                drawRosette(gc, cx - 11.0, cy - 15.0, 7.6, COBALT_BLUE, JADE_GREEN, false);
                drawRosette(gc, cx + 11.0, cy - 15.0, 7.6, JADE_GREEN, COBALT_BLUE, false);
                drawRosette(gc, cx, cy, 7.8, CRIMSON_RED, GOLD_AMBER, false);
                drawRosette(gc, cx - 11.0, cy + 15.0, 7.6, JADE_GREEN, COBALT_BLUE, false);
                drawRosette(gc, cx + 11.0, cy + 15.0, 7.6, COBALT_BLUE, JADE_GREEN, false);
            }
            case 6 -> {
                drawRosette(gc, cx - 10.5, cy - 17.5, 7.2, JADE_GREEN, COBALT_BLUE, false);
                drawRosette(gc, cx + 10.5, cy - 17.5, 7.2, JADE_GREEN, COBALT_BLUE, false);
                drawRosette(gc, cx - 10.5, cy + 0.5, 7.2, CRIMSON_RED, GOLD_AMBER, false);
                drawRosette(gc, cx + 10.5, cy + 0.5, 7.2, CRIMSON_RED, GOLD_AMBER, false);
                drawRosette(gc, cx - 10.5, cy + 18.5, 7.2, CRIMSON_RED, GOLD_AMBER, false);
                drawRosette(gc, cx + 10.5, cy + 18.5, 7.2, CRIMSON_RED, GOLD_AMBER, false);
            }
            case 7 -> {
                drawRosette(gc, cx - 11.5, cy - 19.0, 5.8, COBALT_BLUE, JADE_GREEN, false);
                drawRosette(gc, cx, cy - 15.0, 5.8, COBALT_BLUE, JADE_GREEN, false);
                drawRosette(gc, cx + 11.5, cy - 11.0, 5.8, COBALT_BLUE, JADE_GREEN, false);
                drawRosette(gc, cx - 9.5, cy + 4.0, 6.4, CRIMSON_RED, GOLD_AMBER, false);
                drawRosette(gc, cx + 9.5, cy + 4.0, 6.4, CRIMSON_RED, GOLD_AMBER, false);
                drawRosette(gc, cx - 9.5, cy + 18.5, 6.4, CRIMSON_RED, GOLD_AMBER, false);
                drawRosette(gc, cx + 9.5, cy + 18.5, 6.4, CRIMSON_RED, GOLD_AMBER, false);
            }
            case 8 -> {
                for (int row = 0; row < 4; row++) {
                    final double y = cy - 20.0 + row * 13.3;
                    drawRosette(gc, cx - 9.5, y, 5.6, COBALT_BLUE, JADE_GREEN, false);
                    drawRosette(gc, cx + 9.5, y, 5.6, COBALT_BLUE, JADE_GREEN, false);
                }
            }
            default -> {
                final Color[] rowColors = { JADE_GREEN, CRIMSON_RED, COBALT_BLUE };
                for (int row = 0; row < 3; row++) {
                    for (int col = 0; col < 3; col++) {
                        drawRosette(gc,
                                cx + (col - 1) * 12.6,
                                cy + (row - 1) * 15.0,
                                5.6,
                                rowColors[row],
                                GOLD_AMBER,
                                false);
                    }
                }
            }
        }
    }

    private static void drawRosette(final GraphicsContext gc, final double cx, final double cy,
            final double radius, final Color primary, final Color accent, final boolean bigOne) {
        gc.setFill(primary);
        gc.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);

        gc.setStroke(IVORY_BG);
        gc.setLineWidth(bigOne ? 1.8 : 1.2);
        gc.strokeOval(cx - radius * 0.72, cy - radius * 0.72, radius * 1.44, radius * 1.44);

        final int petals = bigOne ? 8 : 6;
        final double ringR = radius * 0.52;
        final double dotR = bigOne ? 2.3 : Math.max(1.2, radius * 0.16);
        gc.setFill(IVORY_BG);
        for (int i = 0; i < petals; i++) {
            final double ang = Math.toRadians(i * (360.0 / petals));
            final double px = cx + Math.cos(ang) * ringR;
            final double py = cy + Math.sin(ang) * ringR;
            gc.fillOval(px - dotR, py - dotR, dotR * 2, dotR * 2);
        }

        gc.setFill(bigOne ? accent : IVORY_BG);
        gc.fillOval(cx - radius * 0.28, cy - radius * 0.28, radius * 0.56, radius * 0.56);
        if (bigOne) {
            gc.setStroke(IVORY_BG);
            gc.setLineWidth(1.1);
            gc.strokeOval(cx - radius * 0.28, cy - radius * 0.28, radius * 0.56, radius * 0.56);
        }
    }

    // --- 2. BAMBÙ (Uccellino sull'1, canne classiche 2..9 con 8 ad arco) ---
    private static void drawBamboos(final GraphicsContext gc, final double w, final double h, final int n) {
        final double cx = w / 2.0 + 1.0;
        final double cy = h / 2.0 + 2.5;

        if (n == 1) {
            drawBirdOne(gc, cx, cy);
            return;
        }

        switch (n) {
            case 2 -> {
                drawVerticalStalk(gc, cx, cy - 12.5, 19.0, JADE_GREEN);
                drawVerticalStalk(gc, cx, cy + 12.5, 19.0, COBALT_BLUE);
            }
            case 3 -> {
                drawVerticalStalk(gc, cx, cy - 12.5, 19.0, COBALT_BLUE);
                drawVerticalStalk(gc, cx - 9.5, cy + 12.5, 19.0, JADE_GREEN);
                drawVerticalStalk(gc, cx + 9.5, cy + 12.5, 19.0, JADE_GREEN);
            }
            case 4 -> {
                drawVerticalStalk(gc, cx - 9.5, cy - 12.5, 19.0, COBALT_BLUE);
                drawVerticalStalk(gc, cx + 9.5, cy - 12.5, 19.0, JADE_GREEN);
                drawVerticalStalk(gc, cx - 9.5, cy + 12.5, 19.0, JADE_GREEN);
                drawVerticalStalk(gc, cx + 9.5, cy + 12.5, 19.0, COBALT_BLUE);
            }
            case 5 -> {
                drawVerticalStalk(gc, cx - 11.0, cy - 12.5, 19.0, JADE_GREEN);
                drawVerticalStalk(gc, cx + 11.0, cy - 12.5, 19.0, COBALT_BLUE);
                drawVerticalStalk(gc, cx, cy, 17.0, CRIMSON_RED);
                drawVerticalStalk(gc, cx - 11.0, cy + 12.5, 19.0, COBALT_BLUE);
                drawVerticalStalk(gc, cx + 11.0, cy + 12.5, 19.0, JADE_GREEN);
            }
            case 6 -> {
                for (final double dx : new double[] { -11.0, 0.0, 11.0 }) {
                    drawVerticalStalk(gc, cx + dx, cy - 12.5, 19.0, JADE_GREEN);
                    drawVerticalStalk(gc, cx + dx, cy + 12.5, 19.0, COBALT_BLUE);
                }
            }
            case 7 -> {
                drawVerticalStalk(gc, cx, cy - 17.5, 13.5, CRIMSON_RED);
                for (final double dx : new double[] { -11.0, 0.0, 11.0 }) {
                    drawVerticalStalk(gc, cx + dx, cy - 1.0, 13.5, JADE_GREEN);
                    drawVerticalStalk(gc, cx + dx, cy + 15.5, 13.5, COBALT_BLUE);
                }
            }
            case 8 -> {
                // Disposizione tradizionale dell'8 di Bambù
                drawVerticalStalk(gc, cx - 11.5, cy - 15.0, 13.5, JADE_GREEN);
                drawHorizontalStalk(gc, cx, cy - 17.0, 14.0, JADE_GREEN);
                drawVerticalStalk(gc, cx + 11.5, cy - 15.0, 13.5, JADE_GREEN);

                drawVerticalStalk(gc, cx - 6.0, cy, 12.5, CRIMSON_RED);
                drawVerticalStalk(gc, cx + 6.0, cy, 12.5, CRIMSON_RED);

                drawVerticalStalk(gc, cx - 11.5, cy + 15.0, 13.5, COBALT_BLUE);
                drawHorizontalStalk(gc, cx, cy + 17.0, 14.0, COBALT_BLUE);
                drawVerticalStalk(gc, cx + 11.5, cy + 15.0, 13.5, COBALT_BLUE);
            }
            default -> {
                final Color[] cols = { CRIMSON_RED, COBALT_BLUE, JADE_GREEN };
                for (int c = 0; c < 3; c++) {
                    for (int r = 0; r < 3; r++) {
                        drawVerticalStalk(gc, cx + (c - 1) * 11.0, cy + (r - 1) * 16.0, 13.0, cols[c]);
                    }
                }
            }
        }
    }

    private static void drawVerticalStalk(final GraphicsContext gc, final double cx, final double cy,
            final double height, final Color color) {
        final double w = 4.4;
        final double top = cy - height / 2.0;

        gc.setFill(color);
        gc.fillRoundRect(cx - w / 2.0, top, w, height, 3.0, 3.0);

        // Nodi scolpiti alle estremità e al centro
        gc.setStroke(IVORY_BG);
        gc.setLineWidth(1.2);
        gc.strokeLine(cx - w * 0.45, cy, cx + w * 0.45, cy);

        gc.setStroke(color);
        gc.setLineWidth(1.6);
        gc.strokeLine(cx - w * 0.72, top + 0.8, cx + w * 0.72, top + 0.8);
        gc.strokeLine(cx - w * 0.65, cy, cx + w * 0.65, cy);
        gc.strokeLine(cx - w * 0.72, top + height - 0.8, cx + w * 0.72, top + height - 0.8);
    }

    private static void drawHorizontalStalk(final GraphicsContext gc, final double cx, final double cy,
            final double width, final Color color) {
        final double h = 4.2;
        final double left = cx - width / 2.0;

        gc.setFill(color);
        gc.fillRoundRect(left, cy - h / 2.0, width, h, 3.0, 3.0);

        gc.setStroke(IVORY_BG);
        gc.setLineWidth(1.2);
        gc.strokeLine(cx, cy - h * 0.45, cx, cy + h * 0.45);

        gc.setStroke(color);
        gc.setLineWidth(1.6);
        gc.strokeLine(left + 0.8, cy - h * 0.72, left + 0.8, cy + h * 0.72);
        gc.strokeLine(left + width - 0.8, cy - h * 0.72, left + width - 0.8, cy + h * 0.72);
    }

    private static void drawBirdOne(final GraphicsContext gc, final double cx, final double cy) {
        // Coda elegante curva verso il basso
        gc.setFill(CRIMSON_RED);
        gc.fillArc(cx - 10.0, cy + 2.0, 22.0, 22.0, 240.0, 140.0, ArcType.ROUND);
        gc.setFill(GOLD_AMBER);
        gc.fillOval(cx + 1.0, cy + 8.0, 8.0, 12.0);

        // Corpo verde smeraldo e petto chiaro
        gc.setFill(JADE_GREEN);
        gc.fillOval(cx - 9.0, cy - 6.0, 17.0, 16.0);
        gc.fillOval(cx - 8.0, cy - 16.0, 12.0, 12.0);

        // Ala e dettagli
        gc.setFill(CRIMSON_RED);
        gc.fillOval(cx - 5.0, cy - 3.0, 10.0, 7.0);
        gc.setFill(GOLD_AMBER);
        gc.fillPolygon(new double[] { cx - 8.0, cx - 14.0, cx - 8.0 },
                new double[] { cy - 12.0, cy - 10.0, cy - 8.0 }, 3);
        gc.setFill(IVORY_BG);
        gc.fillOval(cx - 5.0, cy - 13.0, 3.0, 3.0);
    }

    // --- 3. CARATTERI / NUMBERS (Numero cinese BLU sopra + 萬 ROSSO sotto) ---
    private static void drawCharacters(final GraphicsContext gc, final double w, final double h, final int n) {
        final double cx = w / 2.0 + 1.0;
        final String topChar = (n >= 1 && n < CJK_NUMBERS.length) ? CJK_NUMBERS[n] : String.valueOf(n);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(COBALT_BLUE);
        gc.setFont(Font.font("Serif", FontWeight.BOLD, 21));
        gc.fillText(topChar, cx, h * 0.43);

        gc.setFill(CRIMSON_RED);
        gc.setFont(Font.font("Serif", FontWeight.EXTRA_BOLD, 23));
        gc.fillText(CHAR_WAN, cx, h * 0.81);
    }

    // --- 4. VENTI / WINGS (Ideogramma calligrafico BLU) ---
    private static void drawWind(final GraphicsContext gc, final double w, final double h, final String value) {
        final String symbol = switch (value) {
            case "NORTH" -> WIND_NORTH;
            case "SOUTH" -> WIND_SOUTH;
            case "EAST" -> WIND_EAST;
            case "WEST" -> WIND_WEST;
            default -> "V";
        };
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(COBALT_BLUE);
        gc.setFont(Font.font("Serif", FontWeight.EXTRA_BOLD, 31));
        gc.fillText(symbol, w / 2.0 + 1.0, h * 0.68);
    }

    // --- 5. DRAGHI (中 Rosso, 發 Verde, Cornice blu elaborata per Drago Bianco) ---
    private static void drawDragon(final GraphicsContext gc, final double w, final double h, final String value) {
        final double cx = w / 2.0 + 1.0;
        final double cy = h / 2.0 + 2.5;

        if ("WHITE".equals(value)) {
            gc.setStroke(COBALT_BLUE);
            gc.setLineWidth(2.4);
            gc.strokeRoundRect(cx - 15.0, cy - 20.0, 30.0, 40.0, 4.0, 4.0);
            gc.setLineWidth(1.2);
            gc.strokeRoundRect(cx - 11.5, cy - 16.5, 23.0, 33.0, 2.0, 2.0);
            // Tacche decorative sugli angoli come nella tessera classica
            gc.setFill(COBALT_BLUE);
            gc.fillRect(cx - 15.5, cy - 20.5, 5.0, 5.0);
            gc.fillRect(cx + 10.5, cy - 20.5, 5.0, 5.0);
            gc.fillRect(cx - 15.5, cy + 15.5, 5.0, 5.0);
            gc.fillRect(cx + 10.5, cy + 15.5, 5.0, 5.0);
            return;
        }

        final boolean isRed = "RED".equals(value);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(isRed ? CRIMSON_RED : JADE_GREEN);
        gc.setFont(Font.font("Serif", FontWeight.EXTRA_BOLD, 32));
        gc.fillText(isRed ? DRAGON_RED : DRAGON_GREEN, cx, h * 0.68);
    }

    // --- 6. FIORI / FLOWERS (Pruno, Orchidea, Crisantemo, Bambù) ---
    private static void drawFlower(final GraphicsContext gc, final double w, final double h, final String value) {
        final double cx = w / 2.0 + 1.0;
        final double cy = h / 2.0 + 4.0;

        switch (value) {
            case "FLOWER_1" -> {
                // Rametto di pruno in fiore (rosso corallo)
                drawBranch(gc, cx - 10.0, cy + 16.0, cx + 8.0, cy - 12.0);
                drawSmallBlossom(gc, cx - 3.0, cy - 5.0, 5.5, CRIMSON_RED);
                drawSmallBlossom(gc, cx + 8.0, cy + 3.0, 5.0, CRIMSON_RED);
            }
            case "FLOWER_2" -> {
                // Orchidea gialla con foglie lunghe verdi
                gc.setStroke(JADE_GREEN);
                gc.setLineWidth(2.0);
                gc.strokeLine(cx - 2.0, cy + 17.0, cx - 10.0, cy - 6.0);
                gc.strokeLine(cx, cy + 17.0, cx + 10.0, cy - 4.0);
                gc.strokeLine(cx - 1.0, cy + 17.0, cx + 1.0, cy - 13.0);
                drawSmallBlossom(gc, cx - 5.0, cy - 4.0, 4.8, GOLD_AMBER);
                drawSmallBlossom(gc, cx + 5.0, cy - 9.0, 4.8, GOLD_AMBER);
            }
            case "FLOWER_3" -> {
                // Crisantemo dorato
                gc.setStroke(JADE_GREEN);
                gc.setLineWidth(2.2);
                gc.strokeLine(cx, cy + 17.0, cx, cy - 2.0);
                gc.setFill(JADE_GREEN);
                gc.fillOval(cx - 9.0, cy + 5.0, 9.0, 5.0);
                gc.fillOval(cx, cy + 8.0, 9.0, 5.0);
                drawSmallBlossom(gc, cx, cy - 6.0, 8.5, GOLD_AMBER);
            }
            default -> {
                // Canna di bambù con foglie verdi
                gc.setStroke(JADE_GREEN);
                gc.setLineWidth(2.4);
                gc.strokeLine(cx - 3.0, cy + 17.0, cx - 3.0, cy - 16.0);
                gc.strokeLine(cx + 5.0, cy + 17.0, cx + 5.0, cy - 10.0);
                gc.setFill(JADE_GREEN);
                gc.fillOval(cx - 13.0, cy - 10.0, 10.0, 4.5);
                gc.fillOval(cx + 4.0, cy - 4.0, 10.0, 4.5);
                gc.fillOval(cx - 12.0, cy + 3.0, 9.0, 4.5);
            }
        }
    }

    // --- 7. STAGIONI / SEASONS (Primavera, Estate, Autunno, Inverno) ---
    private static void drawSeason(final GraphicsContext gc, final double w, final double h, final String value) {
        final double cx = w / 2.0 + 1.0;
        final double cy = h / 2.0 + 4.0;

        switch (value) {
            case "SEASON_1" -> {
                // Primavera: rametto con fiori gialli
                drawBranch(gc, cx - 10.0, cy + 16.0, cx + 9.0, cy - 12.0);
                drawSmallBlossom(gc, cx - 4.0, cy - 4.0, 5.5, GOLD_AMBER);
                drawSmallBlossom(gc, cx + 7.0, cy + 4.0, 5.0, GOLD_AMBER);
            }
            case "SEASON_2" -> {
                // Estate: tulipano rosso con foglie verdi
                gc.setStroke(JADE_GREEN);
                gc.setLineWidth(2.2);
                gc.strokeLine(cx, cy + 17.0, cx, cy);
                gc.setFill(JADE_GREEN);
                gc.fillOval(cx - 10.0, cy + 4.0, 10.0, 6.0);
                gc.fillOval(cx, cy + 6.0, 10.0, 6.0);
                gc.setFill(CRIMSON_RED);
                gc.fillArc(cx - 8.0, cy - 14.0, 16.0, 18.0, 180.0, 180.0, ArcType.ROUND);
                gc.fillPolygon(new double[] { cx - 8.0, cx - 4.0, cx },
                        new double[] { cy - 5.0, cy - 14.0, cy - 5.0 }, 3);
                gc.fillPolygon(new double[] { cx - 3.0, cx, cx + 3.0 },
                        new double[] { cy - 5.0, cy - 15.0, cy - 5.0 }, 3);
                gc.fillPolygon(new double[] { cx, cx + 4.0, cx + 8.0 },
                        new double[] { cy - 5.0, cy - 14.0, cy - 5.0 }, 3);
            }
            case "SEASON_3" -> {
                // Autunno: foglie d'acero ramate/arancio
                drawAutumnLeaf(gc, cx - 6.0, cy - 5.0, CRIMSON_RED);
                drawAutumnLeaf(gc, cx + 7.0, cy + 2.0, GOLD_AMBER);
                drawAutumnLeaf(gc, cx - 2.0, cy + 10.0, BARK_BROWN);
            }
            default -> {
                // Inverno: rametto spoglio con gemme azzurre
                drawBranch(gc, cx - 10.0, cy + 16.0, cx + 10.0, cy - 14.0);
                gc.setFill(COBALT_BLUE);
                gc.fillOval(cx - 6.0, cy - 6.0, 4.0, 4.0);
                gc.fillOval(cx + 6.0, cy - 9.0, 4.0, 4.0);
                gc.fillOval(cx + 5.0, cy + 5.0, 4.0, 4.0);
            }
        }
    }

    private static void drawBranch(final GraphicsContext gc, final double x1, final double y1,
            final double x2, final double y2) {
        gc.setStroke(BARK_BROWN);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setLineWidth(2.2);
        gc.strokeLine(x1, y1, x2, y2);
        gc.strokeLine((x1 + x2) / 2.0, (y1 + y2) / 2.0, x2 + 2.0, (y1 + y2) / 2.0 + 6.0);
    }

    private static void drawSmallBlossom(final GraphicsContext gc, final double cx, final double cy,
            final double radius, final Color color) {
        gc.setFill(color);
        for (int i = 0; i < 5; i++) {
            final double ang = Math.toRadians(i * 72.0 - 90.0);
            final double px = cx + Math.cos(ang) * (radius * 0.65);
            final double py = cy + Math.sin(ang) * (radius * 0.65);
            gc.fillOval(px - radius * 0.45, py - radius * 0.45, radius * 0.9, radius * 0.9);
        }
        gc.setFill(IVORY_BG);
        gc.fillOval(cx - radius * 0.25, cy - radius * 0.25, radius * 0.5, radius * 0.5);
    }

    private static void drawAutumnLeaf(final GraphicsContext gc, final double cx, final double cy, final Color color) {
        gc.setFill(color);
        gc.fillPolygon(
                new double[] { cx, cx + 6.0, cx + 3.0, cx, cx - 3.0, cx - 6.0 },
                new double[] { cy - 6.0, cy - 1.0, cy + 5.0, cy + 3.0, cy + 5.0, cy - 1.0 },
                6);
    }
}