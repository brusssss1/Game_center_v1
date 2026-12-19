<<<<<<< HEAD
=======

>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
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
<<<<<<< HEAD

public class FlappyBirdGame {

    private final GameRenderer renderer = new GameRenderer();
=======
import java.util.function.IntConsumer;

public class FlappyBirdGame {

    private enum GameState {
        READY,
        PLAYING,
        GAME_OVER
    }

    private final GameRenderer renderer = new GameRenderer();

>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
    private final HighScoreManager highScoreManager =
            new HighScoreManager();

    private final List<Pipe> pipes = new ArrayList<>();

    private Bird bird;
    private GameOverOverlay overlay;
<<<<<<< HEAD
    private StackPane root;

    private int score;
    private boolean finished;
=======

    private GameState state = GameState.READY;

    private int score;
>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a

    private double pipeSpawnTimer;
    private double animationTime;
    private long lastTime;

<<<<<<< HEAD
    private final AnimationTimer timer = new AnimationTimer() {
        @Override
        public void handle(long now) {

=======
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

>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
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

<<<<<<< HEAD
    public void attachToRoot(StackPane root) {
        this.root = root;

        overlay = new GameOverOverlay(this::restart);

        root.getChildren().addAll(
=======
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
>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
                renderer.getCanvas(),
                overlay
        );

        renderer.getCanvas().setOnMouseClicked(event -> {
<<<<<<< HEAD
            if (event.getButton() == MouseButton.PRIMARY) {
                flap();
=======

            if (event.getButton() == MouseButton.PRIMARY) {
                handleInput();
>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
            }
        });

        reset();
<<<<<<< HEAD
        draw();
    }

    public void start() {
        if (finished) {
            return;
        }

=======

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

>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
        lastTime = 0;
        timer.start();
    }

    public void stop() {
        timer.stop();
    }

<<<<<<< HEAD
    public void flap() {
        if (finished) {
            return;
        }

        bird.flap();
    }

    private void update(double deltaTime) {

        if (finished) {
=======
    // Cập nhật gameplay
    private void update(double deltaTime) {

        if (state != GameState.PLAYING) {
>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
            return;
        }

        animationTime += deltaTime;

        bird.update(deltaTime);

        pipeSpawnTimer += deltaTime;

        if (pipeSpawnTimer >= GameConfig.PIPE_SPAWN_INTERVAL) {
<<<<<<< HEAD
            pipes.add(new Pipe());
=======

            pipes.add(new Pipe());

>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
            pipeSpawnTimer = 0;
        }

        Iterator<Pipe> iterator = pipes.iterator();

        while (iterator.hasNext()) {
<<<<<<< HEAD
=======

>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
            Pipe pipe = iterator.next();

            pipe.update(deltaTime);

<<<<<<< HEAD
=======
            // Cộng điểm khi vượt qua ống
>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
            if (!pipe.isScored()
                    && pipe.getX() + pipe.getWidth()
                    < bird.getX()) {

                pipe.markScored();
<<<<<<< HEAD
                score += GameConfig.SCORE_PER_PIPE;
=======

                score += GameConfig.SCORE_PER_PIPE;

                onScoreChanged.accept(score);
>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
            }

            if (pipe.isOffScreen()) {
                iterator.remove();
            }

            if (CollisionDetector.hitPipe(bird, pipe)) {
<<<<<<< HEAD
                gameOver();
=======

                gameOver();

>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
                return;
            }
        }

        if (CollisionDetector.hitBoundary(bird)) {
<<<<<<< HEAD
=======

>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
            gameOver();
        }
    }

<<<<<<< HEAD
    private void draw() {
        renderer.draw(
                bird,
                pipes,
                score,
=======
    // Vẽ gameplay
    private void draw() {

        renderer.draw(
                bird,
                pipes,
>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
                animationTime
        );
    }

<<<<<<< HEAD
    private void gameOver() {
        if (finished) {
            return;
        }

        finished = true;
=======
    // Kết thúc game
    private void gameOver() {

        if (state != GameState.PLAYING) {
            return;
        }

        state = GameState.GAME_OVER;

        timer.stop();
>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a

        int highScore =
                highScoreManager.updateHighScore(score);

<<<<<<< HEAD
        overlay.show(score, highScore);
    }

    private void restart() {
        reset();
        overlay.setVisible(false);
        start();
    }

    private void reset() {
=======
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

>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
        bird = new Bird();

        pipes.clear();

        score = 0;
<<<<<<< HEAD
        finished = false;
=======

        state = GameState.READY;
>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a

        pipeSpawnTimer = 0;
        animationTime = 0;
        lastTime = 0;

        draw();
    }
}
