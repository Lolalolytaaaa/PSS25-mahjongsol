package it.unibo.mahjongsol.view;

import it.unibo.mahjongsol.api.ScoreEntry;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

import java.util.List;
import java.util.Locale;

/**
 * Finestre modali personalizzate a tema Mahjong per Classifica, Regole e Fine
 * Partita.
 */
public final class MahjongDialogs {

  private static final String DIALOG_BORDER_HEX = "#3D6152";
  private static final String CLOSE_BTN_BASE = "#284639";
  private static final String CLOSE_BTN_HOVER = "#3D6B56";
  private static final String DANGER_BTN_BASE = "#7F2323";
  private static final String DANGER_BTN_HOVER = "#A63232";

  private MahjongDialogs() {
  }

  /**
   * Mostra la finestra personalizzata della Classifica Top 10.
   */
  public static void showLeaderboard(final Window owner, final List<ScoreEntry> entries, final Runnable onClear) {
    final Stage dialog = createBaseStage(owner, "Classifica Migliori Punteggi");

    final VBox container = createDialogFrame(
        "CLASSIFICA TOP 10",
        "I migliori risultati salvati sul tuo dispositivo",
        DIALOG_BORDER_HEX);

    final VBox listBox = new VBox(8);
    listBox.setPadding(new Insets(4, 2, 4, 2));

    if (entries.isEmpty()) {
      final VBox emptyCard = new VBox(6);
      emptyCard.setAlignment(Pos.CENTER);
      emptyCard.setPadding(new Insets(28, 20, 28, 20));
      emptyCard.setStyle("-fx-background-color: #1F352B; -fx-background-radius: 10; "
          + "-fx-border-color: #3D6152; -fx-border-radius: 10;");

      final Label emptyTitle = new Label("Nessun record salvato");
      emptyTitle.setFont(Font.font("System", FontWeight.BOLD, 15));
      emptyTitle.setTextFill(Color.web("#FAF6EE"));

      final Label emptySub = new Label("Completa una partita per entrare nella Top 10!");
      emptySub.setFont(Font.font("System", FontWeight.NORMAL, 12.5));
      emptySub.setTextFill(Color.web("#A8C5B8"));

      emptyCard.getChildren().addAll(emptyTitle, emptySub);
      listBox.getChildren().add(emptyCard);
    } else {
      final HBox headerRow = new HBox(10);
      headerRow.setPadding(new Insets(4, 12, 4, 12));
      headerRow.setAlignment(Pos.CENTER_LEFT);
      headerRow.getChildren().addAll(
          createHeaderCol("POS", 48),
          createHeaderCol("PUNTEGGIO", 120),
          createHeaderCol("TEMPO", 90),
          createHeaderCol("LAYOUT", 110));
      listBox.getChildren().add(headerRow);

      for (int i = 0; i < entries.size(); i++) {
        listBox.getChildren().add(createScoreRow(i + 1, entries.get(i)));
      }
    }

    final ScrollPane scrollPane = createCleanScrollPane(listBox, 330);

    final HBox footer = new HBox(10);
    footer.setAlignment(Pos.CENTER_RIGHT);

    if (!entries.isEmpty()) {
      final Button clearBtn = createDialogButton("Azzera Classifica", DANGER_BTN_BASE, DANGER_BTN_HOVER, "#B85C5C");
      clearBtn.setOnAction(e -> {
        onClear.run();
        dialog.close();
      });

      final Region spacer = new Region();
      HBox.setHgrow(spacer, Priority.ALWAYS);
      footer.getChildren().addAll(clearBtn, spacer);
    }

    final Button closeBtn = createDialogButton("Chiudi", CLOSE_BTN_BASE, CLOSE_BTN_HOVER, "#52826C");
    closeBtn.setOnAction(e -> dialog.close());
    footer.getChildren().add(closeBtn);

    container.getChildren().addAll(scrollPane, footer);
    showStage(dialog, container, 470, 480);
  }

  /**
   * Mostra la finestra personalizzata con Regole e Legenda illustrata.
   */
  public static void showRules(final Window owner) {
    final Stage dialog = createBaseStage(owner, "Regole e Legenda Tessere");

    final VBox container = createDialogFrame(
        "REGOLE E LEGENDA",
        "Guida rapida al Mahjong Solitaire",
        DIALOG_BORDER_HEX);

    final VBox contentBox = new VBox(10);
    contentBox.setPadding(new Insets(2, 4, 2, 4));

    contentBox.getChildren().addAll(
        createRuleCard("1. Obiettivo e Tessere Libere",
            "Rimuovi tutte le 144 tessere abbinandole a coppie. Puoi cliccare solo le tessere "
                + "illuminate in bianco avorio: non devono avere tessere sopra di loro e devono "
                + "avere almeno un lato (sinistro o destro) completamente libero.",
            List.of()),
        createRuleCard("2. Semi Numerici (1–9)",
            "Abbina due tessere identiche dello stesso seme: Caratteri (numero blu + 萬 rosso), "
                + "Bambù (l'1 è raffigurato con l'uccellino) e Cerchi (rosoni decorati).",
            List.of(
                sampleTile("CHARACTERS", "5"),
                sampleTile("BAMBOO", "1"),
                sampleTile("CIRCLES", "1"))),
        createRuleCard("3. Venti e Draghi",
            "Abbina due tessere identiche tra i 4 Venti (Est, Sud, Ovest, Nord) oppure tra i "
                + "3 Draghi (Rosso 中, Verde 發, Bianco con cornice blu).",
            List.of(
                sampleTile("WINDS", "EAST"),
                sampleTile("DRAGONS", "RED"),
                sampleTile("DRAGONS", "WHITE"))),
        createRuleCard("4. Coppie Speciali: Stagioni e Fiori",
            "Queste tessere esistono in 1 sola copia ciascuna! Per questo qualsiasi Stagione (1–4 blu) "
                + "si abbina con un'altra Stagione, e qualsiasi Fiore (1–4 rosso) con un altro Fiore.",
            List.of(
                sampleTile("SEASONS", "SEASON_1"),
                sampleTile("SEASONS", "SEASON_2"),
                sampleTile("FLOWERS", "FLOWER_1"),
                sampleTile("FLOWERS", "FLOWER_3"))),
        createRuleCard("5. Punteggio, Combo e Aiuti",
            "Abbinare due coppie entro 10 secondi attiva il moltiplicatore Combo (+25 pt per livello). "
                + "Il pulsante Suggerimento evidenzia una coppia libera (-30 pt). Usa Annulla/Ripristina "
                + "o Mescola se resti bloccato.",
            List.of()));

    final ScrollPane scrollPane = createCleanScrollPane(contentBox, 390);

    final HBox footer = new HBox();
    footer.setAlignment(Pos.CENTER_RIGHT);
    final Button closeBtn = createDialogButton("Ho capito", CLOSE_BTN_BASE, CLOSE_BTN_HOVER, "#52826C");
    closeBtn.setOnAction(e -> dialog.close());
    footer.getChildren().add(closeBtn);

    container.getChildren().addAll(scrollPane, footer);
    showStage(dialog, container, 610, 540);
  }

  /**
   * Mostra la finestra personalizzata di fine partita (Vittoria o Game Over).
   */
  public static void showEndGame(final Window owner, final boolean victory,
      final int score, final String formattedTime) {
    final String windowTitle = victory ? "Vittoria!" : "Nessuna mossa disponibile";
    final Stage dialog = createBaseStage(owner, windowTitle);

    final String headerTitle = victory ? "PARTITA COMPLETATA!" : "NESSUNA MOSSA DISPONIBILE";
    final String headerSub = victory
        ? "Complimenti, hai rimosso tutte le tessere dalla plancia!"
        : "Game Over! Non ci sono più coppie libere da abbinare.";

    final VBox container = createDialogFrame(headerTitle, headerSub, DIALOG_BORDER_HEX);

    final VBox summaryCard = new VBox(12);
    summaryCard.setAlignment(Pos.CENTER);
    summaryCard.setPadding(new Insets(18, 16, 18, 16));
    summaryCard.setStyle("-fx-background-color: #1F352B; "
        + "-fx-background-radius: 10; "
        + "-fx-border-color: #355849; "
        + "-fx-border-radius: 10;");

    final HBox statsRow = new HBox(14);
    statsRow.setAlignment(Pos.CENTER);
    statsRow.getChildren().addAll(
        createStatBadge("PUNTEGGIO FINALE", score + " pt", "#E9C46A"),
        createStatBadge("TEMPO IMPIEGATO", formattedTime, "#A8DADC"));

    summaryCard.getChildren().add(statsRow);

    if (victory) {
      final Label savedLbl = new Label("Risultato salvato nella Classifica Top 10");
      savedLbl.setFont(Font.font("System", FontWeight.BOLD, 12));
      savedLbl.setTextFill(Color.web("#A7F3D0"));
      summaryCard.getChildren().add(savedLbl);
    }

    final HBox footer = new HBox();
    footer.setAlignment(Pos.CENTER_RIGHT);
    final Button okBtn = createDialogButton("OK", CLOSE_BTN_BASE, CLOSE_BTN_HOVER, "#52826C");
    okBtn.setOnAction(e -> dialog.close());
    footer.getChildren().add(okBtn);

    container.getChildren().addAll(summaryCard, footer);
    showStage(dialog, container, 450, victory ? 275 : 250);
  }

  private static ScrollPane createCleanScrollPane(final Node content, final double prefHeight) {
    final ScrollPane scrollPane = new ScrollPane(content);
    scrollPane.setFitToWidth(true);
    scrollPane.setPrefHeight(prefHeight);
    scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent; "
        + "-fx-border-color: transparent; -fx-focus-color: transparent; -fx-faint-focus-color: transparent;");
    return scrollPane;
  }

  private static Button createDialogButton(final String text, final String baseHex,
      final String hoverHex, final String borderHex) {
    final Button btn = new Button(text);
    btn.setMinWidth(Region.USE_PREF_SIZE);

    final DropShadow restShadow = new DropShadow();
    restShadow.setOffsetY(2);
    restShadow.setRadius(4);
    restShadow.setColor(Color.rgb(0, 0, 0, 0.4));

    final DropShadow hoverShadow = new DropShadow();
    hoverShadow.setOffsetY(3);
    hoverShadow.setRadius(8);
    hoverShadow.setColor(Color.rgb(0, 0, 0, 0.6));

    final String common = "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #F5EFE6; "
        + "-fx-padding: 8 18 8 18; -fx-background-radius: 9; -fx-border-radius: 9; -fx-cursor: hand;";

    final String restStyle = common + "-fx-background-color: " + baseHex
        + "; -fx-border-color: " + borderHex + "; -fx-border-width: 1.5;";
    final String hoverStyle = common + "-fx-background-color: " + hoverHex
        + "; -fx-border-color: #FFFDF7; -fx-border-width: 1.5;";
    final String focusStyle = common + "-fx-background-color: " + hoverHex
        + "; -fx-border-color: #A7F3D0; -fx-border-width: 1.5;";

    btn.setStyle(restStyle);
    btn.setEffect(restShadow);

    btn.setOnMouseEntered(e -> {
      btn.setStyle(hoverStyle);
      btn.setEffect(hoverShadow);
    });
    btn.setOnMouseExited(e -> {
      btn.setStyle(restStyle);
      btn.setEffect(restShadow);
      btn.setTranslateY(0);
    });
    btn.setOnMousePressed(e -> {
      btn.setTranslateY(1.5);
      btn.setEffect(null);
    });
    btn.setOnMouseReleased(e -> {
      btn.setTranslateY(0);
      btn.setEffect(btn.isHover() ? hoverShadow : restShadow);
      btn.setStyle(btn.isHover() ? hoverStyle : restStyle);
    });
    btn.focusedProperty().addListener((obs, oldVal, focused) -> {
      if (focused && !btn.isHover()) {
        btn.setStyle(focusStyle);
      } else if (!focused) {
        btn.setStyle(btn.isHover() ? hoverStyle : restStyle);
      }
    });

    return btn;
  }

  private static Stage createBaseStage(final Window owner, final String title) {
    final Stage dialog = new Stage(StageStyle.TRANSPARENT);
    dialog.setTitle(title);
    if (owner != null) {
      dialog.initOwner(owner);
      dialog.initModality(Modality.WINDOW_MODAL);
    } else {
      dialog.initModality(Modality.APPLICATION_MODAL);
    }
    return dialog;
  }

  private static void showStage(final Stage dialog, final VBox rootNode, final double width, final double height) {
    final StackPane wrapper = new StackPane(rootNode);
    wrapper.setPadding(new Insets(14));
    wrapper.setStyle("-fx-background-color: transparent;");

    final Scene scene = new Scene(wrapper, width, height, Color.TRANSPARENT);
    dialog.setScene(scene);
    dialog.showAndWait();
  }

  private static VBox createDialogFrame(final String title, final String subtitle, final String accentHex) {
    final VBox box = new VBox(12);
    box.setPadding(new Insets(18, 20, 18, 20));
    box.setStyle("-fx-background-color: #162820; "
        + "-fx-background-radius: 14; "
        + "-fx-border-color: " + accentHex + "; "
        + "-fx-border-width: 1.5; "
        + "-fx-border-radius: 14;");

    final DropShadow shadow = new DropShadow();
    shadow.setRadius(18);
    shadow.setColor(Color.rgb(0, 0, 0, 0.65));
    box.setEffect(shadow);

    final Label titleLbl = new Label(title);
    titleLbl.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 18));
    titleLbl.setTextFill(Color.web("#FAF6EE"));

    final Label subLbl = new Label(subtitle);
    subLbl.setFont(Font.font("System", FontWeight.NORMAL, 12.5));
    subLbl.setTextFill(Color.web("#A8C5B8"));

    final VBox header = new VBox(2, titleLbl, subLbl);
    header.setPadding(new Insets(0, 0, 6, 0));
    header.setStyle("-fx-border-color: #2E4D3E; -fx-border-width: 0 0 1.5 0;");

    box.getChildren().add(header);
    return box;
  }

  private static Label createHeaderCol(final String text, final double width) {
    final Label lbl = new Label(text);
    lbl.setPrefWidth(width);
    lbl.setFont(Font.font("System", FontWeight.BOLD, 11));
    lbl.setTextFill(Color.web("#8FB3A3"));
    return lbl;
  }

  private static HBox createScoreRow(final int rank, final ScoreEntry entry) {
    final HBox row = new HBox(10);
    row.setPadding(new Insets(9, 12, 9, 12));
    row.setAlignment(Pos.CENTER_LEFT);

    final String borderHex = switch (rank) {
      case 1 -> "#E9C46A";
      case 2 -> "#CBD5E1";
      case 3 -> "#D97706";
      default -> "#355849";
    };
    final String bgHex = (rank <= 3) ? "#233C31" : "#1C3027";
    row.setStyle("-fx-background-color: " + bgHex + "; "
        + "-fx-background-radius: 9; "
        + "-fx-border-color: " + borderHex + "; "
        + "-fx-border-width: " + (rank <= 3 ? "1.5" : "1.0") + "; "
        + "-fx-border-radius: 9;");

    final Label rankLbl = new Label(rank + "°");
    rankLbl.setPrefWidth(48);
    rankLbl.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 14));
    rankLbl.setTextFill(Color.web(borderHex));

    final Label scoreLbl = new Label(entry.score() + " pt");
    scoreLbl.setPrefWidth(120);
    scoreLbl.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 14));
    scoreLbl.setTextFill(Color.web("#FFFDF7"));

    final int mins = entry.elapsedSeconds() / 60;
    final int secs = entry.elapsedSeconds() % 60;
    final Label timeLbl = new Label(String.format(Locale.ROOT, "%02d:%02d", mins, secs));
    timeLbl.setPrefWidth(90);
    timeLbl.setFont(Font.font("System", FontWeight.BOLD, 13));
    timeLbl.setTextFill(Color.web("#A8DADC"));

    final Label layoutLbl = new Label(entry.layoutName());
    layoutLbl.setPrefWidth(110);
    layoutLbl.setFont(Font.font("System", FontWeight.BOLD, 12.5));
    layoutLbl.setTextFill(Color.web("#D8F3DC"));

    row.getChildren().addAll(rankLbl, scoreLbl, timeLbl, layoutLbl);
    return row;
  }

  private static HBox createRuleCard(final String title, final String description, final List<Node> sampleTiles) {
    final HBox card = new HBox(12);
    card.setAlignment(Pos.CENTER_LEFT);
    card.setPadding(new Insets(10, 12, 10, 12));
    card.setStyle("-fx-background-color: #1F352B; "
        + "-fx-background-radius: 10; "
        + "-fx-border-color: #355849; "
        + "-fx-border-radius: 10;");

    final VBox textBox = new VBox(4);
    HBox.setHgrow(textBox, Priority.ALWAYS);

    final Label titleLbl = new Label(title);
    titleLbl.setFont(Font.font("System", FontWeight.BOLD, 13.5));
    titleLbl.setTextFill(Color.web("#E9C46A"));

    final Label descLbl = new Label(description);
    descLbl.setWrapText(true);
    descLbl.setFont(Font.font("System", FontWeight.NORMAL, 12));
    descLbl.setTextFill(Color.web("#E2ECE9"));

    textBox.getChildren().addAll(titleLbl, descLbl);
    card.getChildren().add(textBox);

    if (!sampleTiles.isEmpty()) {
      final HBox tilesPreview = new HBox(5);
      tilesPreview.setAlignment(Pos.CENTER_RIGHT);
      tilesPreview.getChildren().addAll(sampleTiles);
      card.getChildren().add(tilesPreview);
    }

    return card;
  }

  private static VBox createStatBadge(final String label, final String value, final String valueColorHex) {
    final VBox box = new VBox(4);
    box.setAlignment(Pos.CENTER);
    box.setPrefWidth(175);
    box.setPadding(new Insets(10, 12, 10, 12));
    box.setStyle("-fx-background-color: #162820; "
        + "-fx-background-radius: 8; "
        + "-fx-border-color: #2E4D3E; "
        + "-fx-border-radius: 8;");

    final Label lbl = new Label(label);
    lbl.setFont(Font.font("System", FontWeight.BOLD, 10.5));
    lbl.setTextFill(Color.web("#8FB3A3"));

    final Label val = new Label(value);
    val.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 18));
    val.setTextFill(Color.web(valueColorHex));

    box.getChildren().addAll(lbl, val);
    return box;
  }

  private static Node sampleTile(final String suit, final String value) {
    final double w = 38.0;
    final double h = 50.0;

    final Rectangle face = new Rectangle(w, h);
    face.setArcWidth(8);
    face.setArcHeight(8);
    face.setFill(Color.web("#FFFDF7"));
    face.setStroke(Color.web("#B5A792"));
    face.setStrokeWidth(1.2);

    final Canvas canvas = TileRenderer.renderTileFace(suit, value, w, h, true);
    return new StackPane(face, canvas);
  }
}