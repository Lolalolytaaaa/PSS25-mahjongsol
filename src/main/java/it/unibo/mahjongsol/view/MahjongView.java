package it.unibo.mahjongsol.view;

import it.unibo.mahjongsol.api.LayoutGenerator;
import it.unibo.mahjongsol.api.Position;
import it.unibo.mahjongsol.api.Tile;
import it.unibo.mahjongsol.controller.GameController;
import it.unibo.mahjongsol.model.ClassicTurtleLayout;
import it.unibo.mahjongsol.model.PyramidLayout;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Window;
import javafx.util.Duration;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Vista principale del gioco Mahjong Solitaire in JavaFX con animazioni e UI
 * accessibile.
 */
public class MahjongView {

    private static final double TILE_WIDTH = 56.0;
    private static final double TILE_HEIGHT = 74.0;
    private static final double TILE_DEPTH = 5.0;
    private static final double STEP_X = TILE_WIDTH / 2.0;
    private static final double STEP_Y = TILE_HEIGHT / 2.0;
    private static final double LAYER_OFFSET_X = -6.0;
    private static final double LAYER_OFFSET_Y = -6.0;
    private static final double BOARD_PADDING_X = 60.0;
    private static final double BOARD_PADDING_Y = 36.0;
    private static final String LAYOUT_TURTLE = "Tartaruga";
    private static final String LAYOUT_PYRAMID = "Piramide";

    private final GameController controller;
    private final BorderPane root;
    private final Pane boardPane;
    private final Label scoreLabel;
    private final Label timerLabel;
    private final Label remainingLabel;
    private final Label toastLabel;
    private List<Position> hintedPositions;
    private Map<Position, Tile> lastRenderedTiles;
    private boolean animateNextHint;

    public MahjongView(final GameController controller) {
        this.controller = controller;
        this.root = new BorderPane();
        this.boardPane = new Pane();
        this.scoreLabel = new Label();
        this.timerLabel = new Label();
        this.remainingLabel = new Label();
        this.toastLabel = new Label();
        this.hintedPositions = Collections.emptyList();
        this.lastRenderedTiles = Collections.emptyMap();
        this.animateNextHint = false;

        setupLayout();
        this.controller.setOnTimerTick(
                seconds -> Platform.runLater(() -> this.timerLabel.setText("⏱ " + formatTime(seconds))));
        this.controller.setOnStateChanged(() -> Platform.runLater(this::render));
        render();
    }

    public Parent getRoot() {
        return this.root;
    }

    private void setupLayout() {
        this.root.setStyle("-fx-background-color: radial-gradient(center 50% 50%, radius 75%, #2D4D3E, #182B23);");

        // Barra superiore riorganizzata in 3 gruppi: Info | Azioni Icona | Info &
        // Classifica
        final HBox topBar = new HBox(10);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10, 18, 10, 18));
        topBar.setMinHeight(56);
        topBar.setPrefHeight(56);
        topBar.setMaxHeight(56);
        topBar.setStyle("-fx-background-color: #13221C; -fx-border-color: #3D6152; -fx-border-width: 0 0 2 0;");

        final Label titleLabel = new Label("MAHJONG");
        titleLabel.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 16));
        titleLabel.setTextFill(Color.web("#F5EFE6"));
        titleLabel.setMinWidth(Region.USE_PREF_SIZE);

        final String badgeStyle = "-fx-background-color: #1E332A; -fx-padding: 6 11 6 11; "
                + "-fx-background-radius: 14; -fx-border-color: #3D6152; -fx-border-radius: 14;";

        this.scoreLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        this.scoreLabel.setTextFill(Color.web("#E9C46A"));
        this.scoreLabel.setStyle(badgeStyle);
        this.scoreLabel.setMinWidth(Region.USE_PREF_SIZE);
        this.scoreLabel.setTooltip(createTooltip("Punteggio attuale e moltiplicatore Combo"));

        this.timerLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        this.timerLabel.setTextFill(Color.web("#A8DADC"));
        this.timerLabel.setStyle(badgeStyle);
        this.timerLabel.setMinWidth(Region.USE_PREF_SIZE);
        this.timerLabel.setTooltip(createTooltip("Tempo trascorso dall'inizio della partita"));

        this.remainingLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        this.remainingLabel.setTextFill(Color.web("#E2ECE9"));
        this.remainingLabel.setStyle(badgeStyle);
        this.remainingLabel.setMinWidth(Region.USE_PREF_SIZE);
        this.remainingLabel.setTooltip(createTooltip("Tessere ancora presenti sulla plancia"));

        final HBox statsGroup = new HBox(8, titleLabel, this.scoreLabel, this.timerLabel, this.remainingLabel);
        statsGroup.setAlignment(Pos.CENTER_LEFT);

        // Gruppo centrale: Selettore layout stabile + Pulsanti icona con feedback
        // visivo e tooltip
        final ComboBox<String> layoutSelector = new ComboBox<>();
        layoutSelector.getItems().addAll(LAYOUT_TURTLE, LAYOUT_PYRAMID);
        layoutSelector.setValue(LAYOUT_TURTLE);
        layoutSelector.setMinSize(118, 34);
        layoutSelector.setPrefSize(118, 34);
        layoutSelector.setMaxSize(118, 34);
        layoutSelector.setTooltip(createTooltip("Scegli la disposizione delle tessere"));
        layoutSelector.setStyle("-fx-background-color: #FAF6EE; -fx-font-size: 13px; -fx-font-weight: bold; "
                + "-fx-background-radius: 9; -fx-border-color: #B5A792; -fx-border-width: 1.5; "
                + "-fx-border-radius: 9; -fx-cursor: hand; -fx-focus-color: transparent; "
                + "-fx-faint-focus-color: transparent;");
        layoutSelector.setOnAction(e -> {
            this.hintedPositions = Collections.emptyList();
            this.lastRenderedTiles = Collections.emptyMap();
            this.controller.newGame(resolveLayout(layoutSelector.getValue()));
            this.boardPane.requestFocus();
        });

        final Button newGameBtn = createIconButton("↻", "Nuova partita: mescola e ricomincia da zero",
                "#3B6E57", "#4D8A6F");
        newGameBtn.setOnAction(e -> {
            this.hintedPositions = Collections.emptyList();
            this.lastRenderedTiles = Collections.emptyMap();
            this.controller.newGame(resolveLayout(layoutSelector.getValue()));
            showToast("Nuova partita avviata");
        });

        final Button hintBtn = createIconButton("💡", "Suggerimento: evidenzia una coppia libera (-30 pt)",
                "#3B6E57", "#4D8A6F");
        hintBtn.setOnAction(e -> {
            final Optional<List<Position>> hint = this.controller.getHint();
            this.hintedPositions = hint.orElse(Collections.emptyList());
            if (hint.isPresent()) {
                this.animateNextHint = true;
                showToast("Coppia suggerita (-30 pt)");
            } else {
                showToast("Nessuna coppia disponibile: prova a mescolare!");
            }
            render();
        });

        final Button undoBtn = createIconButton("↶", "Annulla: riporta sulla plancia l'ultima coppia rimossa",
                "#3B6E57", "#4D8A6F");
        undoBtn.setOnAction(e -> {
            if (this.controller.undo()) {
                this.hintedPositions = Collections.emptyList();
                this.lastRenderedTiles = Collections.emptyMap();
                showToast("Mossa annullata");
            } else {
                showToast("Nessuna mossa da annullare");
            }
        });

        final Button redoBtn = createIconButton("↷", "Ripristina: riapplica l'ultima mossa annullata",
                "#3B6E57", "#4D8A6F");
        redoBtn.setOnAction(e -> {
            if (this.controller.redo()) {
                this.hintedPositions = Collections.emptyList();
                showToast("Mossa ripristinata");
                checkEndGame();
            } else {
                showToast("Nessuna mossa da ripristinare");
            }
        });

        final Button shuffleBtn = createIconButton("⇄", "Mescola: riorganizza le tessere rimaste sulla plancia",
                "#3B6E57", "#4D8A6F");
        shuffleBtn.setOnAction(e -> {
            if (this.controller.shuffle()) {
                this.hintedPositions = Collections.emptyList();
                this.lastRenderedTiles = Collections.emptyMap();
                playShuffleAnimation();
                showToast("Plancia rimescolata!");
                checkEndGame();
            }
        });

        final HBox controlsGroup = new HBox(7, layoutSelector, newGameBtn, hintBtn, undoBtn, redoBtn, shuffleBtn);
        controlsGroup.setAlignment(Pos.CENTER);

        // Gruppo destro: Classifica e Regole
        final Button leaderboardBtn = createTextButton("🏆 Classifica",
                "Visualizza la Top 10 dei migliori punteggi salvati",
                "#B58932", "#CFA040");
        leaderboardBtn.setOnAction(e -> {
            MahjongDialogs.showLeaderboard(
                    this.root.getScene() != null ? this.root.getScene().getWindow() : null,
                    this.controller.getLeaderboard(),
                    this.controller::clearLeaderboard);
            this.boardPane.requestFocus();
        });

        final Button rulesBtn = createTextButton("? Regole",
                "Apri la guida rapida e la legenda delle tessere",
                "#2E5A88", "#3B70A8");
        rulesBtn.setOnAction(e -> {
            MahjongDialogs.showRules(
                    this.root.getScene() != null ? this.root.getScene().getWindow() : null);
            this.boardPane.requestFocus();
        });

        final HBox infoGroup = new HBox(8, leaderboardBtn, rulesBtn);
        infoGroup.setAlignment(Pos.CENTER_RIGHT);

        final Region leftSpacer = new Region();
        final Region rightSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);

        topBar.getChildren().addAll(statsGroup, leftSpacer, controlsGroup, rightSpacer, infoGroup);
        this.root.setTop(topBar);

        // Banner di feedback visivo (toast in sovrimpressione in basso)
        this.toastLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        this.toastLabel.setTextFill(Color.web("#F5EFE6"));
        this.toastLabel.setStyle("-fx-background-color: rgba(19, 34, 28, 0.94); "
                + "-fx-padding: 8 18 8 18; -fx-background-radius: 20; "
                + "-fx-border-color: #4A7C66; -fx-border-width: 1.5; -fx-border-radius: 20;");
        this.toastLabel.setVisible(false);
        this.toastLabel.setMouseTransparent(true);

        // Area centrale della plancia
        final StackPane centerWrapper = new StackPane(this.boardPane, this.toastLabel);
        StackPane.setAlignment(this.toastLabel, Pos.BOTTOM_CENTER);
        StackPane.setMargin(this.toastLabel, new Insets(0, 0, 18, 0));
        centerWrapper.setPadding(new Insets(10));
        this.boardPane.setMaxSize(960, 660);
        this.boardPane.setPrefSize(960, 660);
        this.root.setCenter(centerWrapper);
    }

    private Button createIconButton(final String icon, final String tooltipText,
            final String baseHex, final String hoverHex) {
        final Button btn = new Button(icon);
        btn.setAccessibleText(tooltipText);
        btn.setTooltip(createTooltip(tooltipText));
        btn.setMinSize(38, 34);
        btn.setPrefSize(38, 34);
        styleInteractiveControl(btn, baseHex, hoverHex, "#FFFFFF", "#5E9B80", 16, 4, 8);
        return btn;
    }

    private Button createTextButton(final String label, final String tooltipText,
            final String baseHex, final String hoverHex) {
        final Button btn = new Button(label);
        btn.setAccessibleText(tooltipText);
        btn.setTooltip(createTooltip(tooltipText));
        btn.setMinWidth(Region.USE_PREF_SIZE);
        styleInteractiveControl(btn, baseHex, hoverHex, "#FFFFFF", "rgba(255,255,255,0.35)", 13, 7, 12);
        return btn;
    }

    private void styleInteractiveControl(final Region control, final String baseHex, final String hoverHex,
            final String textHex, final String borderHex, final double fontSize,
            final double padV, final double padH) {
        final DropShadow restShadow = new DropShadow();
        restShadow.setOffsetY(2);
        restShadow.setRadius(4);
        restShadow.setColor(Color.rgb(0, 0, 0, 0.35));

        final DropShadow hoverShadow = new DropShadow();
        hoverShadow.setOffsetY(3);
        hoverShadow.setRadius(8);
        hoverShadow.setColor(Color.rgb(0, 0, 0, 0.55));

        final String common = String.format(Locale.ROOT,
                "-fx-font-size: %.1fpx; -fx-font-weight: bold; -fx-text-fill: %s; "
                        + "-fx-padding: %.1f %.1f %.1f %.1f; -fx-background-radius: 9; "
                        + "-fx-border-radius: 9; -fx-cursor: hand;",
                fontSize, textHex, padV, padH, padV, padH);

        final String restStyle = common + "-fx-background-color: " + baseHex
                + "; -fx-border-color: " + borderHex + "; -fx-border-width: 1.5;";
        final String hoverStyle = common + "-fx-background-color: " + hoverHex
                + "; -fx-border-color: #FFFDF7; -fx-border-width: 1.5;";
        final String focusStyle = common + "-fx-background-color: " + hoverHex
                + "; -fx-border-color: #A7F3D0; -fx-border-width: 1.5;";

        control.setStyle(restStyle);
        control.setEffect(restShadow);

        control.setOnMouseEntered(e -> {
            control.setStyle(hoverStyle);
            control.setEffect(hoverShadow);
        });
        control.setOnMouseExited(e -> {
            control.setStyle(restStyle);
            control.setEffect(restShadow);
            control.setTranslateY(0);
        });
        control.setOnMousePressed(e -> {
            control.setTranslateY(1.5);
            control.setEffect(null);
        });
        control.setOnMouseReleased(e -> {
            control.setTranslateY(0);
            control.setEffect(control.isHover() ? hoverShadow : restShadow);
            control.setStyle(control.isHover() ? hoverStyle : restStyle);
            if (control instanceof ButtonBase) {
                this.boardPane.requestFocus();
            }
        });
        control.focusedProperty().addListener((obs, oldVal, focused) -> {
            if (focused && !control.isHover()) {
                control.setStyle(focusStyle);
            } else if (!focused) {
                control.setStyle(control.isHover() ? hoverStyle : restStyle);
            }
        });
    }

    private Tooltip createTooltip(final String text) {
        final Tooltip tooltip = new Tooltip(text);
        tooltip.setShowDelay(Duration.millis(250));
        tooltip.setStyle("-fx-background-color: #13221C; -fx-text-fill: #FFFDF7; "
                + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 6 10 6 10; "
                + "-fx-background-radius: 6; -fx-border-color: #4A7C66; -fx-border-radius: 6;");
        return tooltip;
    }

    private LayoutGenerator resolveLayout(final String layoutName) {
        if (LAYOUT_PYRAMID.equals(layoutName)) {
            return new PyramidLayout();
        }
        return new ClassicTurtleLayout();
    }

    private void render() {
        final Map<Position, Tile> tiles = this.controller.getVisibleTiles();
        final Optional<Position> selectedPos = this.controller.getSelectedTile();

        // Rileva se una coppia di tessere è appena stata abbinata e rimossa
        final Map<Position, Tile> matchedPair = detectMatchedPair(this.lastRenderedTiles, tiles);

        this.boardPane.getChildren().clear();

        final int combo = this.controller.getComboCount();
        final String comboSuffix = combo > 1 ? "  x" + combo : "";
        this.scoreLabel.setText("★ " + this.controller.getScore() + comboSuffix);
        this.timerLabel.setText("⏱ " + formatTime(this.controller.getElapsedSeconds()));
        this.remainingLabel.setText("🀄 " + tiles.size());

        tiles.entrySet().stream()
                .sorted(Comparator
                        .comparingInt((Map.Entry<Position, Tile> e) -> e.getKey().z())
                        .thenComparingInt(e -> e.getKey().y())
                        .thenComparingInt(e -> e.getKey().x()))
                .forEach(entry -> {
                    final Position pos = entry.getKey();
                    final Tile tile = entry.getValue();
                    final boolean isSelected = selectedPos.isPresent() && selectedPos.get().equals(pos);
                    final boolean isFree = this.controller.isTileFree(pos);
                    final boolean isHinted = this.hintedPositions.contains(pos);

                    final StackPane tileNode = createTileNode(pos, tile, isSelected, isFree, isHinted, false);
                    this.boardPane.getChildren().add(tileNode);

                    if (isHinted && this.animateNextHint) {
                        playHintPulse(tileNode);
                    }
                });

        this.animateNextHint = false;

        // Riproduce l'animazione di sollevamento e scomparsa sulle due tessere appena
        // abbinate
        if (!matchedPair.isEmpty()) {
            for (final Map.Entry<Position, Tile> matched : matchedPair.entrySet()) {
                final StackPane ghost = createTileNode(
                        matched.getKey(), matched.getValue(), false, true, false, true);
                ghost.setMouseTransparent(true);
                this.boardPane.getChildren().add(ghost);
                playMatchAnimation(ghost);
            }
            if (combo > 1) {
                showToast("Combo x" + combo + "! (+" + (100 + (combo - 1) * 25) + " pt)");
            } else {
                showToast("+100 pt");
            }
        }

        this.lastRenderedTiles = new HashMap<>(tiles);
    }

    private Map<Position, Tile> detectMatchedPair(final Map<Position, Tile> previous,
            final Map<Position, Tile> current) {
        if (previous.isEmpty() || previous.size() - current.size() != 2) {
            return Collections.emptyMap();
        }
        final Map<Position, Tile> removed = new HashMap<>();
        for (final Map.Entry<Position, Tile> entry : previous.entrySet()) {
            if (!current.containsKey(entry.getKey())) {
                removed.put(entry.getKey(), entry.getValue());
            }
        }
        return removed.size() == 2 ? removed : Collections.emptyMap();
    }

    private void playMatchAnimation(final Node node) {
        final TranslateTransition lift = new TranslateTransition(Duration.millis(420), node);
        lift.setFromY(0.0);
        lift.setToY(-16.0);
        lift.setInterpolator(Interpolator.EASE_OUT);

        final ScaleTransition shrink = new ScaleTransition(Duration.millis(420), node);
        shrink.setFromX(1.0);
        shrink.setFromY(1.0);
        shrink.setToX(0.86);
        shrink.setToY(0.86);
        shrink.setInterpolator(Interpolator.EASE_OUT);

        final FadeTransition fade = new FadeTransition(Duration.millis(420), node);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.setInterpolator(Interpolator.EASE_IN);

        final ParallelTransition anim = new ParallelTransition(lift, shrink, fade);
        anim.setOnFinished(e -> this.boardPane.getChildren().remove(node));
        anim.play();
    }

    private void playHintPulse(final Node node) {
        final ScaleTransition pulse = new ScaleTransition(Duration.millis(220), node);
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.13);
        pulse.setToY(1.13);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(4);
        pulse.play();
    }

    private void playShuffleAnimation() {
        final ScaleTransition shrink = new ScaleTransition(Duration.millis(140), this.boardPane);
        shrink.setToX(0.95);
        shrink.setToY(0.95);

        final ScaleTransition expand = new ScaleTransition(Duration.millis(180), this.boardPane);
        expand.setToX(1.0);
        expand.setToY(1.0);

        final FadeTransition fadeIn = new FadeTransition(Duration.millis(260), this.boardPane);
        fadeIn.setFromValue(0.45);
        fadeIn.setToValue(1.0);

        final SequentialTransition seq = new SequentialTransition(shrink, expand);
        new ParallelTransition(seq, fadeIn).play();
    }

    private void showToast(final String message) {
        this.toastLabel.setText(message);
        this.toastLabel.setVisible(true);
        this.toastLabel.setOpacity(1.0);

        final PauseTransition stay = new PauseTransition(Duration.millis(1400));
        final FadeTransition fade = new FadeTransition(Duration.millis(400), this.toastLabel);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.setOnFinished(e -> this.toastLabel.setVisible(false));

        new SequentialTransition(stay, fade).play();
    }

    private StackPane createTileNode(final Position pos, final Tile tile, final boolean isSelected,
            final boolean isFree, final boolean isHinted, final boolean isMatchedGhost) {
        final double screenX = BOARD_PADDING_X + pos.x() * STEP_X + pos.z() * LAYER_OFFSET_X;
        final double screenY = BOARD_PADDING_Y + pos.y() * STEP_Y + pos.z() * LAYER_OFFSET_Y;

        // Base 3D (dorso in stile bambù/giada)
        final Rectangle backing = new Rectangle(TILE_WIDTH, TILE_HEIGHT);
        backing.setArcWidth(11);
        backing.setArcHeight(11);
        backing.setFill(isFree ? Color.web("#3D6B56") : Color.web("#253B32"));
        backing.setTranslateX(TILE_DEPTH);
        backing.setTranslateY(TILE_DEPTH);

        final DropShadow shadow = new DropShadow();
        shadow.setOffsetX(2);
        shadow.setOffsetY(3);
        shadow.setRadius(4);
        shadow.setColor(Color.rgb(0, 0, 0, 0.5));
        backing.setEffect(shadow);

        // Faccia superiore in avorio
        final Rectangle face = new Rectangle(TILE_WIDTH, TILE_HEIGHT);
        face.setArcWidth(11);
        face.setArcHeight(11);

        if (isMatchedGhost) {
            face.setFill(Color.web("#E6F4EA"));
            face.setStroke(Color.web("#4A7C66"));
            face.setStrokeWidth(2.6);
            final DropShadow glow = new DropShadow();
            glow.setColor(Color.web("#6EE7B7"));
            glow.setRadius(12);
            face.setEffect(glow);
        } else if (isSelected) {
            face.setFill(Color.web("#FFF099"));
            face.setStroke(Color.web("#E08E26"));
            face.setStrokeWidth(3.0);
        } else if (isHinted) {
            face.setFill(Color.web("#C7F9CC"));
            face.setStroke(Color.web("#2D6A4F"));
            face.setStrokeWidth(3.0);
        } else if (isFree) {
            face.setFill(Color.web("#FFFDF7"));
            face.setStroke(Color.web("#B5A792"));
            face.setStrokeWidth(1.4);
        } else {
            face.setFill(Color.web("#C8C1B4"));
            face.setStroke(Color.web("#7B7265"));
            face.setStrokeWidth(1.2);
        }

        final Canvas artwork = TileRenderer.renderTileFace(tile, TILE_WIDTH, TILE_HEIGHT, isFree);

        final StackPane tilePane = new StackPane(backing, face, artwork);
        tilePane.setLayoutX(screenX);
        tilePane.setLayoutY(screenY - (isSelected ? 4.0 : 0.0));

        if (isFree && !isMatchedGhost) {
            tilePane.setStyle("-fx-cursor: hand;");
            tilePane.setOnMouseEntered(e -> {
                if (!isSelected) {
                    face.setFill(Color.web("#FFFFFF"));
                    face.setStroke(Color.web("#4A7C66"));
                    face.setStrokeWidth(2.2);
                }
            });
            tilePane.setOnMouseExited(e -> {
                if (!isSelected && !this.hintedPositions.contains(pos)) {
                    face.setFill(Color.web("#FFFDF7"));
                    face.setStroke(Color.web("#B5A792"));
                    face.setStrokeWidth(1.4);
                }
            });
            tilePane.setOnMouseClicked(event -> {
                this.hintedPositions = Collections.emptyList();
                this.controller.onTileClicked(pos);
                checkEndGame();
            });
        }

        return tilePane;
    }

    private void checkEndGame() {
        final Window owner = this.root.getScene() != null ? this.root.getScene().getWindow() : null;
        if (this.controller.isVictory()) {
            MahjongDialogs.showEndGame(
                    owner,
                    true,
                    this.controller.getScore(),
                    formatTime(this.controller.getElapsedSeconds()));
            this.boardPane.requestFocus();
        } else if (this.controller.isGameOver()) {
            MahjongDialogs.showEndGame(
                    owner,
                    false,
                    this.controller.getScore(),
                    formatTime(this.controller.getElapsedSeconds()));
            this.boardPane.requestFocus();
        }
    }

    private String formatTime(final int totalSeconds) {
        final int minutes = totalSeconds / 60;
        final int seconds = totalSeconds % 60;
        return String.format(Locale.ROOT, "%02d:%02d", minutes, seconds);
    }
}