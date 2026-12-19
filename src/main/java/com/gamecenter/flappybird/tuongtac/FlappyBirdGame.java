
package com.gamecenter.flappybird.tuongtac;

import com.gamecenter.flappybird.chuthe.Bird;
import com.gamecenter.flappybird.chuthe.Pipe;
import com.gamecenter.flappybird.diem.HighScoreManager;
import com.gamecenter.flappybird.giaodien.GameOverOverlay;
import com.gamecenter.flappybird.quanlyhinhanh.GameRenderer;

import javafx.animation.AnimationTimer;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.StackPane;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.IntConsumer;

public class FlappyBirdGame {

    private enum GameState {
        READY,
        PLAYING,
        GAME_OVER
    }

    private final GameRenderer renderer = new GameRenderer();

    private final HighScoreManager highScoreManager =
            new HighScoreManager();

    private final List<Pipe> pipes = new ArrayList<>();

    private Bird bird;
    private GameOverOverlay overlay;

    private GameState state = GameState.READY;

    private int score;

    private double pipeSpawnTimer;
    private double animationTime;
    private long lastTime;

    // Callback cập nhật giao diện
    private Runnable onReady = () -> {};
    private Runnable onStarted = () -> {};

    private IntConsumer onScoreChanged = value -> {};
    private IntConsumer onHighScoreChanged = value -> {};

    private final AnimationTimer timer = new AnimationTimer() {

        @Override
        public void handle(long now) {

            if (state != GameState.PLAYING) {
                return;
            }

            if (lastTime == 0) {
                lastTime = now;
                return;
            }

            double deltaTime =
                    (now - lastTime) / 1_000_000_000.0;

            lastTime = now;

            deltaTime = Math.min(
                    deltaTime,
                    GameConfig.MAX_DELTA_TIME
            );

            update(deltaTime);
            draw();
        }
    };

    // Đăng ký callback
    public void setOnReady(Runnable callback) {
        onReady = callback;
    }

    public void setOnStarted(Runnable callback) {
        onStarted = callback;
    }

    public void setOnScoreChanged(IntConsumer callback) {
        onScoreChanged = callback;
    }

    public void setOnHighScoreChanged(IntConsumer callback) {
        onHighScoreChanged = callback;
    }

    // Gắn Canvas vào vùng chơi của FXML
    public void attachToRoot(StackPane gameArea) {

        overlay = new GameOverOverlay(this::restart);

        gameArea.getChildren().setAll(
                renderer.getCanvas(),
                overlay
        );

        renderer.getCanvas().setOnMouseClicked(event -> {

            if (event.getButton() == MouseButton.PRIMARY) {
                handleInput();
            }
        });

        reset();

        onHighScoreChanged.accept(
                highScoreManager.getHighScore()
        );

        onReady.run();

        draw();
    }

    // Xử lý thao tác người chơi
    public void handleInput() {

        if (state == GameState.READY) {

            startGame();

        } else if (state == GameState.PLAYING) {

            bird.flap();
        }
    }

    // Bắt đầu game
    private void startGame() {

        if (state != GameState.READY) {
            return;
        }

        state = GameState.PLAYING;

        onStarted.run();

        // Nhấn lần đầu cũng làm chim bay lên
        bird.flap();

        lastTime = 0;
        timer.start();
    }

    public void stop() {
        timer.stop();
    }

    // Cập nhật gameplay
    private void update(double deltaTime) {

        if (state != GameState.PLAYING) {
            return;
        }

        animationTime += deltaTime;

        bird.update(deltaTime);

        pipeSpawnTimer += deltaTime;

        if (pipeSpawnTimer >= GameConfig.PIPE_SPAWN_INTERVAL) {

            pipes.add(new Pipe());

            pipeSpawnTimer = 0;
        }

        Iterator<Pipe> iterator = pipes.iterator();

        while (iterator.hasNext()) {

            Pipe pipe = iterator.next();

            pipe.update(deltaTime);

            // Cộng điểm khi vượt qua ống
            if (!pipe.isScored()
                    && pipe.getX() + pipe.getWidth()
                    < bird.getX()) {

                pipe.markScored();

                score += GameConfig.SCORE_PER_PIPE;

                onScoreChanged.accept(score);
            }

            if (pipe.isOffScreen()) {
                iterator.remove();
            }

            if (CollisionDetector.hitPipe(bird, pipe)) {

                gameOver();

                return;
            }
        }

        if (CollisionDetector.hitBoundary(bird)) {

            gameOver();
        }
    }

    // Vẽ gameplay
    private void draw() {

        renderer.draw(
                bird,
                pipes,
                animationTime
        );
    }

    // Kết thúc game
    private void gameOver() {

        if (state != GameState.PLAYING) {
            return;
        }

        state = GameState.GAME_OVER;

        timer.stop();

        int highScore =
                highScoreManager.updateHighScore(score);

        onHighScoreChanged.accept(highScore);

        overlay.show(score, highScore);
    }

    // Chơi lại
    private void restart() {

        reset();

        overlay.setVisible(false);

        onScoreChanged.accept(0);

        onHighScoreChanged.accept(
                highScoreManager.getHighScore()
        );

        onReady.run();

        draw();
    }

    // Đặt lại game về trạng thái ban đầu
    private void reset() {

        timer.stop();

        bird = new Bird();

        pipes.clear();

        score = 0;

        state = GameState.READY;

        pipeSpawnTimer = 0;
        animationTime = 0;
        lastTime = 0;

        draw();
    }
}
