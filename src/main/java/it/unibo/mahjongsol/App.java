package it.unibo.mahjongsol;

import it.unibo.mahjongsol.controller.GameController;
import it.unibo.mahjongsol.controller.GameControllerImpl;
import it.unibo.mahjongsol.view.MahjongView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Entry point dell'applicazione JavaFX Mahjong Solitaire.
 */
public class App extends Application {

    private GameController controller;

    @Override
    public void start(final Stage primaryStage) {
        this.controller = new GameControllerImpl();
        final MahjongView view = new MahjongView(this.controller);

        final Scene scene = new Scene(view.getRoot(), 1060, 740);
        primaryStage.setTitle("Mahjong Solitaire");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.setOnCloseRequest(event -> this.controller.shutdown());
        primaryStage.show();
    }

    @Override
    public void stop() {
        if (this.controller != null) {
            this.controller.shutdown();
        }
    }

    public static void main(final String[] args) {
        launch(args);
    }
}