package com.gamecenter.caro;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.stage.WindowEvent;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

/** Cờ caro: bàn vẽ bằng Canvas, máy nghĩ ở luồng riêng; có đi lại, tỉ số, hiệu ứng đặt quân và hàng thắng. */
public class CaroController {
    private static final int N = CaroBoard.N, C = 40, M = 20;           // số ô, cỡ ô, lề (pixel)
    private static final long PLACE_NS = 200_000_000L, WIN_LINE_NS = 450_000_000L, PULSE_NS = 3_000_000_000L;
    private static final long MIN_THINK_MS = 350;                       // máy đi quá nhanh thì người chơi không kịp thấy nước của mình
    private static final String VS_AI = "Chơi với máy", TWO_PLAYERS = "2 người";
    private static final String HUMAN_FIRST = "Bạn đi trước", AI_FIRST = "Máy đi trước";

    private static final Color BG = Color.web("#1a1426"), GRID = Color.web("#8a6a3e", 0.55);
    private static final Color X_COLOR = Color.web("#d63031"), O_COLOR = Color.web("#0b5ed7");
    private static final Color LAST_MOVE = Color.web("#ffd666", 0.6), WIN_CELL = Color.web("#2ecc71");
    private static final LinearGradient WOOD = new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#f7e2b2")), new Stop(1, Color.web("#e2b873")));

    @FXML private Canvas canvas;
    @FXML private ChoiceBox<String> mode, first;
    @FXML private ChoiceBox<CaroAI.Level> level;
    @FXML private Label status, score;
    @FXML private Button undoButton;
    @FXML private ProgressIndicator thinkingIndicator;

    private final Random rng = new Random();
    private final Deque<int[]> history = new ArrayDeque<>();            // {hàng, cột, quân}, nước mới nhất ở đầu
    private CaroBoard board = new CaroBoard();
    private int current = 1, human = 1;                                 // 1 = X (luôn đi trước), 2 = O
    private int leftWins, rightWins;                                    // Bạn–Máy hoặc X–O
    private boolean gameOver, dirty = true;
    private int[] winLine;                                              // {r1, c1, r2, c2}
    private CaroAI thinking;                                            // AI đang tính, null nếu không
    private int hoverR = -1, hoverC = -1;
    private long placedAt, wonAt;                                       // nanoTime để chạy hiệu ứng

    private final AnimationTimer timer = new AnimationTimer() {
        @Override public void handle(long now) {
            boolean animating = now - placedAt < PLACE_NS || (winLine != null && now - wonAt < PULSE_NS);
            if (dirty || animating) draw(now);
            dirty = false;
        }
    };

    @FXML
    private void initialize() {
        mode.getItems().addAll(VS_AI, TWO_PLAYERS);
        mode.setValue(VS_AI);
        first.getItems().addAll(HUMAN_FIRST, AI_FIRST);
        first.setValue(HUMAN_FIRST);
        level.getItems().addAll(CaroAI.Level.values());
        level.setValue(CaroAI.Level.MEDIUM);
        thinkingIndicator.managedProperty().bind(thinkingIndicator.visibleProperty());
        first.disableProperty().bind(mode.valueProperty().isEqualTo(TWO_PLAYERS));
        mode.valueProperty().addListener((o, was, now) -> { leftWins = rightWins = 0; onNewGame(); });
        first.valueProperty().addListener((o, was, now) -> onNewGame());

        canvas.setOnMouseClicked(e -> {
            int[] cell = cellAt(e.getX(), e.getY());
            if (cell != null && humanCanMove()) play(cell[0], cell[1]);
        });
        canvas.setOnMouseMoved(e -> setHover(cellAt(e.getX(), e.getY())));
        canvas.setOnMouseExited(e -> setHover(null));

        canvas.sceneProperty().addListener((o, was, scene) -> {
            if (scene == null) return;
            scene.getAccelerators().put(new KeyCodeCombination(KeyCode.Z, KeyCombination.SHORTCUT_DOWN), this::onUndo);
            scene.getAccelerators().put(new KeyCodeCombination(KeyCode.F2), this::onNewGame);
            // Đóng cửa sổ: dừng vẽ và dừng máy nghĩ, khỏi tốn CPU khi đã quay về menu
            scene.windowProperty().addListener((o2, w, win) -> {
                if (win != null) win.addEventHandler(WindowEvent.WINDOW_HIDDEN, e -> { timer.stop(); cancelThinking(); });
            });
        });
        onNewGame();
        timer.start();
    }

    @FXML
    private void onNewGame() {
        cancelThinking();
        board = new CaroBoard();
        history.clear();
        current = 1;
        human = vsAI() && AI_FIRST.equals(first.getValue()) ? 2 : 1;
        gameOver = false;
        winLine = null;
        placedAt = 0;
        refresh();
        if (computerTurn()) startComputerMove();
    }

    // Chơi với máy: lùi tới lượt người gần nhất (thường là 2 nước); 2 người: lùi 1 nước
    @FXML
    private void onUndo() {
        cancelThinking();
        if (history.isEmpty()) return;
        do {
            int[] m = history.pop();
            board.remove(m[0], m[1]);
            if (winLine != null) addWin(m[2], -1);
            winLine = null;
            gameOver = false;
            current = m[2];
        } while (vsAI() && current != human && !history.isEmpty());
        placedAt = 0;
        refresh();
        if (computerTurn()) startComputerMove();
    }

    private void play(int r, int c) {
        if (!board.place(r, c, current)) return;
        history.push(new int[]{r, c, current});
        placedAt = System.nanoTime();
        winLine = board.winLine(r, c);
        if (winLine != null) {
            gameOver = true;
            wonAt = placedAt;
            addWin(current, 1);
        } else if (board.full()) {
            gameOver = true;
        } else {
            current = 3 - current;
        }
        refresh();
        if (computerTurn()) startComputerMove();
    }

    // Máy nghĩ trên luồng riêng (mức Khó có thể vài giây) để giao diện không bị treo
    private void startComputerMove() {
        CaroAI ai = new CaroAI(current, 3 - current, rng);
        CaroBoard snapshot = board.copy();
        CaroAI.Level lvl = level.getValue();
        thinking = ai;
        refresh();
        Thread t = new Thread(() -> {
            long start = System.currentTimeMillis();
            int[] mv = ai.move(snapshot, lvl);
            long wait = MIN_THINK_MS - (System.currentTimeMillis() - start);
            if (wait > 0) try { Thread.sleep(wait); } catch (InterruptedException ignored) { }
            Platform.runLater(() -> {
                if (thinking != ai) return;                             // đã hủy: ván mới / đi lại / đổi chế độ
                thinking = null;
                if (mv != null) play(mv[0], mv[1]);
                else refresh();
            });
        }, "caro-ai");
        t.setDaemon(true);
        t.start();
    }

    private void cancelThinking() {
        if (thinking != null) thinking.cancel();
        thinking = null;
    }

    private void addWin(int player, int delta) {
        boolean left = vsAI() ? player == human : player == 1;
        if (left) leftWins += delta;
        else rightWins += delta;
    }

    private boolean vsAI() { return VS_AI.equals(mode.getValue()); }

    private boolean computerTurn() { return vsAI() && !gameOver && current != human; }

    private boolean humanCanMove() { return !gameOver && thinking == null && !computerTurn(); }

    private String name(int player) {
        if (vsAI()) return player == human ? "Bạn" : "Máy";
        return player == 1 ? "X" : "O";
    }

    private void refresh() {
        boolean busy = thinking != null;
        thinkingIndicator.setVisible(busy);
        if (gameOver && winLine == null) status.setText("Hòa! Bàn cờ đã kín");
        else if (gameOver) status.setText(vsAI() ? (current == human ? "Bạn thắng!" : "Máy thắng!") : name(current) + " thắng!");
        else if (busy) status.setText("Máy đang nghĩ...");
        else status.setText("Lượt: " + (vsAI() ? "Bạn (" + (human == 1 ? "X" : "O") + ")" : name(current)));
        score.setText(vsAI() ? "Bạn  " + leftWins + " – " + rightWins + "  Máy" : "X  " + leftWins + " – " + rightWins + "  O");
        undoButton.setDisable(history.isEmpty());
        canvas.setCursor(humanCanMove() && hoverR >= 0 && board.get(hoverR, hoverC) == 0 ? Cursor.HAND : Cursor.DEFAULT);
        dirty = true;
    }

    private void setHover(int[] cell) {
        int r = cell == null ? -1 : cell[0], c = cell == null ? -1 : cell[1];
        if (r == hoverR && c == hoverC) return;
        hoverR = r;
        hoverC = c;
        refresh();
    }

    private int[] cellAt(double x, double y) {
        if (x < M || y < M) return null;
        int c = (int) ((x - M) / C), r = (int) ((y - M) / C);
        return r < N && c < N ? new int[]{r, c} : null;
    }

    // ---------- Vẽ ----------

    private void draw(long now) {
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(BG);
        g.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        g.setFill(WOOD);
        g.fillRoundRect(M - 10, M - 10, N * C + 20, N * C + 20, 18, 18);

        int[] last = history.peek();
        if (last != null && winLine == null) {
            g.setFill(LAST_MOVE);
            g.fillRoundRect(M + last[1] * C + 2, M + last[0] * C + 2, C - 4, C - 4, 8, 8);
        }
        if (winLine != null) drawWinCells(g, now);

        g.setStroke(GRID);
        g.setLineWidth(1);
        for (int i = 0; i <= N; i++) {
            g.strokeLine(M, M + i * C, M + N * C, M + i * C);
            g.strokeLine(M + i * C, M, M + i * C, M + N * C);
        }

        for (int r = 0; r < N; r++)
            for (int c = 0; c < N; c++) {
                int v = board.get(r, c);
                if (v == 0) continue;
                boolean newest = last != null && last[0] == r && last[1] == c;
                drawStone(g, r, c, v, newest ? ease((now - placedAt) / (double) PLACE_NS) : 1);
            }

        if (humanCanMove() && hoverR >= 0 && board.get(hoverR, hoverC) == 0) {
            g.setGlobalAlpha(0.3);
            drawStone(g, hoverR, hoverC, current, 1);
            g.setGlobalAlpha(1);
        }
        if (winLine != null) drawWinLine(g, now);
    }

    // 5 ô thắng nhấp nháy vài giây rồi giữ nguyên
    private void drawWinCells(GraphicsContext g, long now) {
        long t = now - wonAt;
        double alpha = t < PULSE_NS ? 0.4 + 0.25 * Math.sin(t / 1e9 * Math.PI * 3) : 0.45;
        g.setFill(WIN_CELL.deriveColor(0, 1, 1, alpha));
        int dr = Integer.signum(winLine[2] - winLine[0]), dc = Integer.signum(winLine[3] - winLine[1]);
        for (int r = winLine[0], c = winLine[1]; ; r += dr, c += dc) {
            g.fillRoundRect(M + c * C + 2, M + r * C + 2, C - 4, C - 4, 8, 8);
            if (r == winLine[2] && c == winLine[3]) break;
        }
    }

    // Gạch ngang hàng thắng, kéo dài dần sau khi quân cuối đặt xong
    private void drawWinLine(GraphicsContext g, long now) {
        double p = ease((now - wonAt - PLACE_NS) / (double) WIN_LINE_NS);
        if (p <= 0) return;
        double x1 = M + winLine[1] * C + C / 2.0, y1 = M + winLine[0] * C + C / 2.0;
        double x2 = M + winLine[3] * C + C / 2.0, y2 = M + winLine[2] * C + C / 2.0;
        g.setLineCap(StrokeLineCap.ROUND);
        g.setStroke(Color.web("#ffffff", 0.85));
        g.setLineWidth(6);
        g.strokeLine(x1, y1, x1 + (x2 - x1) * p, y1 + (y2 - y1) * p);
    }

    // p từ 0 tới 1: X vẽ nét thứ nhất rồi nét thứ hai, O vẽ vòng tròn theo chiều kim đồng hồ
    private void drawStone(GraphicsContext g, int r, int c, int player, double p) {
        double x = M + c * C, y = M + r * C, pad = 9, s = C - 2 * pad;
        g.setLineCap(StrokeLineCap.ROUND);
        g.setLineWidth(4);
        if (player == 1) {
            g.setStroke(X_COLOR);
            double p1 = Math.min(1, p * 2), p2 = Math.max(0, p * 2 - 1);
            g.strokeLine(x + pad, y + pad, x + pad + s * p1, y + pad + s * p1);
            if (p2 > 0) g.strokeLine(x + C - pad, y + pad, x + C - pad - s * p2, y + pad + s * p2);
        } else {
            g.setStroke(O_COLOR);
            g.strokeArc(x + pad, y + pad, s, s, 90, -360 * p, ArcType.OPEN);
        }
    }

    private static double ease(double t) {
        t = Math.max(0, Math.min(1, t));
        return 1 - Math.pow(1 - t, 3);
    }
}
