
package com.gamecenter.flappybird.tuongtac;

import javafx.fxml.FXML;
import javafx.scene.Scene;
<<<<<<< HEAD
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
=======
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.stage.WindowEvent;

public class FlappyBirdController {

    @FXML
    private StackPane root;

<<<<<<< HEAD
    private FlappyBirdGame game;
    private Scene currentScene;
=======
    @FXML
    private StackPane gameArea;

    @FXML
    private Label highScoreLabel;

    @FXML
    private Label currentScoreLabel;

    @FXML
    private VBox instructionPane;

    @FXML
    private VBox scorePane;

    private FlappyBirdGame game;

>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
    private Stage currentStage;

    @FXML
    private void initialize() {
<<<<<<< HEAD
        game = new FlappyBirdGame();
        game.attachToRoot(root);

        root.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (oldScene != null) {
                oldScene.removeEventFilter(
                        javafx.scene.input.KeyEvent.KEY_PRESSED,
                        keyHandler
                );
            }

            currentScene = newScene;

            if (newScene != null) {
                newScene.addEventFilter(
                        javafx.scene.input.KeyEvent.KEY_PRESSED,
                        keyHandler
                );

                attachWindow(newScene.getWindow());

                newScene.windowProperty().addListener(
                        (windowObs, oldWindow, newWindow) ->
                                attachWindow(newWindow)
                );
            }
        });
    }

    private final javafx.event.EventHandler<javafx.scene.input.KeyEvent>
            keyHandler = event -> {

        if (event.getCode() == KeyCode.SPACE) {
            game.flap();
            event.consume();
        }

        if (event.getCode() == KeyCode.ESCAPE) {
            if (currentStage != null) {
                currentStage.close();
            }
            event.consume();
        }
    };

    private void attachWindow(Window window) {
=======

        game = new FlappyBirdGame();

        // Kết nối trạng thái giao diện
        game.setOnReady(this::showReady);

        game.setOnStarted(this::showPlaying);

        // Cập nhật điểm hiện tại
        game.setOnScoreChanged(score ->
                currentScoreLabel.setText(
                        String.valueOf(score)
                )
        );

        // Cập nhật kỷ lục cao nhất
        game.setOnHighScoreChanged(highScore ->
                highScoreLabel.setText(
                        String.valueOf(highScore)
                )
        );

        // Đưa Canvas vào đúng khu vực gameplay
        game.attachToRoot(gameArea);

        // Theo dõi Scene
        root.sceneProperty().addListener(
                (obs, oldScene, newScene) -> {

                    if (oldScene != null) {

                        oldScene.removeEventFilter(
                                KeyEvent.KEY_PRESSED,
                                keyHandler
                        );
                    }

                    if (newScene != null) {

                        newScene.addEventFilter(
                                KeyEvent.KEY_PRESSED,
                                keyHandler
                        );

                        attachWindow(newScene.getWindow());

                        newScene.windowProperty().addListener(
                                (windowObs, oldWindow, newWindow) ->
                                        attachWindow(newWindow)
                        );
                    }
                }
        );
    }

    // Xử lý bàn phím
    private final javafx.event.EventHandler<KeyEvent> keyHandler =
            event -> {

                if (event.getCode() == KeyCode.SPACE) {

                    game.handleInput();

                    event.consume();
                }

                if (event.getCode() == KeyCode.ESCAPE) {

                    if (currentStage != null) {
                        currentStage.close();
                    }

                    event.consume();
                }
            };

    // Giao diện khi chưa bắt đầu
    private void showReady() {

        instructionPane.setVisible(true);
        instructionPane.setManaged(true);

        scorePane.setVisible(false);
        scorePane.setManaged(false);

        currentScoreLabel.setText("0");
    }

    // Giao diện khi bắt đầu chơi
    private void showPlaying() {

        instructionPane.setVisible(false);
        instructionPane.setManaged(false);

        scorePane.setVisible(true);
        scorePane.setManaged(true);

        currentScoreLabel.setText("0");
    }

    // Theo dõi cửa sổ
    private void attachWindow(Window window) {

>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
        if (!(window instanceof Stage stage)) {
            return;
        }

        if (currentStage == stage) {
            return;
        }

        currentStage = stage;

        stage.addEventHandler(
                WindowEvent.WINDOW_HIDDEN,
                event -> game.stop()
        );
<<<<<<< HEAD

        game.start();
=======
>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
    }
}
