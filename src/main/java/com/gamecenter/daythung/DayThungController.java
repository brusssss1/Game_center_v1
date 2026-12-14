package com.gamecenter.daythung;

import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.WindowEvent;
import javafx.util.StringConverter;

/** Đẩy thùng: bản đồ vẽ pixel art bằng Canvas; mũi tên/WASD để đi, Z đi lại, R chơi lại, N/Enter sang màn tiếp. */
public class DayThungController {
    private static final int UNIT = 16, MAX_SCALE = 4;                   // mỗi ô = 16x16 điểm ảnh, phóng tối đa 4 lần
    private static final long SLIDE_NS = 90_000_000L, WIN_PULSE_NS = 2_000_000_000L;

    private static final Color BG = Color.web("#1a1426"), K = Color.web("#0b0b14");
    private static final Color FLOOR = Color.web("#5c4a3d"), GROUT = Color.web("#4a3b30");
    private static final Color BRICK = Color.web("#b5523b"), MORTAR = Color.web("#6b2b1d"), BRICK_TOP = Color.web("#d97a5c");
    private static final Color TARGET = Color.web("#e84a5f");
    private static final Color[] CRATE = {Color.web("#d08b45"), Color.web("#9c6230"), Color.web("#e6a865")};       // thân, khung, sáng
    private static final Color[] CRATE_DONE = {Color.web("#7ccf6a"), Color.web("#3f8f3a"), Color.web("#a8e89a")};
    private static final Color SHIRT = Color.web("#3b7dd8"), SKIN = Color.web("#f5c9a0");
    private static final String[] PLAYER = {
            "....kkkk....", "...kbbbbk...", "..kbbbbbbk..", "..kkkkkkkk..", "..kssssssk..", "..kskssksk..",
            "..kssssssk..", "...kssssk...", "..kkbbbbkkk.", ".kbbbbbbbssk", ".kbbbbbbbssk", ".kbbbbbbkkk.",
            "..kbbbbbbk..", "..kbbkkbbk..", "..kkk..kkk.."};
    private static final String[] TARGET_SPRITE = {"..kk..", ".krrk.", "krrrrk", "krrrrk", ".krrk.", "..kk.."};

    @FXML private Canvas canvas;
    @FXML private ChoiceBox<Integer> levelChoice;
    @FXML private Label status, stats;
    @FXML private Button undoButton, nextButton;

    private DayThungGame game;
    private int level;                                                   // 0 = màn 1
    private boolean dirty = true, facingLeft;
    private long movedAt, solvedAt;                                       // nanoTime cho hiệu ứng trượt / thắng
    private int fromR, fromC, boxFromR = -1, boxFromC;                   // vị trí trước bước vừa đi (để trượt mượt)

    private final AnimationTimer timer = new AnimationTimer() {
        @Override public void handle(long now) {
            boolean animating = now - movedAt < SLIDE_NS || (game.solved() && now - solvedAt < WIN_PULSE_NS);
            if (dirty || animating) draw(now);
            dirty = false;
        }
    };

    @FXML
    private void initialize() {
        for (int i = 1; i <= DayThungLevels.ALL.length; i++) levelChoice.getItems().add(i);
        levelChoice.setConverter(new StringConverter<>() {
            @Override public String toString(Integer n) { return n == null ? "" : "Màn " + n; }
            @Override public Integer fromString(String s) { return Integer.valueOf(s.replaceAll("\\D", "")); }
        });
        levelChoice.valueProperty().addListener((o, was, n) -> { if (n != null && n - 1 != level) loadLevel(n - 1); });

        canvas.sceneProperty().addListener((o, was, scene) -> {
            if (scene == null) return;
            // Bắt phím ở mức Scene (filter) để nút/ô chọn không "nuốt" phím mũi tên
            scene.addEventFilter(KeyEvent.KEY_PRESSED, this::onKey);
            // ChoiceBox mở danh sách khi NHẢ phím ↓, nên chặn cả KEY_RELEASED của phím điều khiển
            scene.addEventFilter(KeyEvent.KEY_RELEASED, e -> {
                switch (e.getCode()) {
                    case UP, DOWN, LEFT, RIGHT, W, A, S, D -> e.consume();
                    default -> { }
                }
            });
            scene.windowProperty().addListener((o2, w, win) -> {
                if (win != null) win.addEventHandler(WindowEvent.WINDOW_HIDDEN, e -> timer.stop());
            });
        });
        loadLevel(0);
        timer.start();
    }

    private void onKey(KeyEvent e) {
        switch (e.getCode()) {
            case UP, W -> step(-1, 0);
            case DOWN, S -> step(1, 0);
            case LEFT, A -> step(0, -1);
            case RIGHT, D -> step(0, 1);
            case Z, BACK_SPACE -> onUndo();
            case R -> onRestart();
            case N -> onNext();
            case ENTER -> { if (game.solved()) onNext(); else return; }
            default -> { return; }
        }
        e.consume();
    }

    private void loadLevel(int index) {
        level = index;
        game = new DayThungGame(DayThungLevels.ALL[index]);
        levelChoice.setValue(index + 1);
        movedAt = 0;
        facingLeft = false;
        refresh();
    }

    private void step(int dr, int dc) {
        if (game.solved()) return;
        int pr = game.playerRow(), pc = game.playerCol();
        if (!game.move(dr, dc)) return;
        fromR = pr;
        fromC = pc;
        boolean pushed = game.lastStep()[2] == 1;
        boxFromR = pushed ? pr + dr : -1;
        boxFromC = pc + dc;
        if (dc != 0) facingLeft = dc < 0;
        movedAt = System.nanoTime();
        if (game.solved()) solvedAt = movedAt;
        refresh();
    }

    @FXML
    private void onUndo() {
        if (game.undo()) {
            movedAt = 0;
            refresh();
        }
    }

    @FXML
    private void onRestart() { loadLevel(level); }

    @FXML
    private void onNext() {
        if (level + 1 < DayThungLevels.ALL.length) loadLevel(level + 1);
    }

    private void refresh() {
        boolean last = level + 1 == DayThungLevels.ALL.length;
        if (!game.solved()) status.setText("Màn " + (level + 1) + "/" + DayThungLevels.ALL.length + ": đẩy hết thùng vào ô đích");
        else status.setText(last ? "Bạn đã qua hết các màn!" : "Hoàn thành màn " + (level + 1) + "! Bấm N để sang màn tiếp");
        stats.setText("Bước: " + game.moves() + "   Đẩy: " + game.pushes());
        undoButton.setDisable(game.moves() == 0);
        nextButton.setDisable(last);
        dirty = true;
    }

    // ---------- Vẽ ----------

    private void draw(long now) {
        GraphicsContext g = canvas.getGraphicsContext2D();
        double W = canvas.getWidth(), H = canvas.getHeight();
        g.setFill(BG);
        g.fillRect(0, 0, W, H);
        int rows = game.rows(), cols = game.cols();
        int scale = Math.max(1, Math.min(MAX_SCALE, (int) Math.min(W / (cols * UNIT), H / (rows * UNIT))));
        int cs = UNIT * scale;
        double ox = Math.floor((W - cols * cs) / 2), oy = Math.floor((H - rows * cs) / 2);

        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                double x = ox + c * cs, y = oy + r * cs;
                if (game.isWall(r, c)) wall(g, x, y, scale);
                else if (game.isFloor(r, c)) {
                    floor(g, x, y, scale);
                    if (game.isGoal(r, c)) sprite(g, TARGET_SPRITE, x + 5 * scale, y + 5 * scale, scale, false);
                }
            }

        double p = ease((now - movedAt) / (double) SLIDE_NS);
        int[] last = game.lastStep();
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                if (!game.hasBox(r, c)) continue;
                double x = ox + c * cs, y = oy + r * cs;
                boolean sliding = p < 1 && boxFromR >= 0 && last != null && r == boxFromR + last[0] && c == boxFromC + last[1];
                if (sliding) {
                    x = ox + (boxFromC + last[1] * p) * cs;
                    y = oy + (boxFromR + last[0] * p) * cs;
                }
                crate(g, x, y, scale, game.isGoal(r, c) ? CRATE_DONE : CRATE);
            }

        double pr = game.playerRow(), pc = game.playerCol();
        if (p < 1) {
            pr = fromR + (pr - fromR) * p;
            pc = fromC + (pc - fromC) * p;
        }
        sprite(g, PLAYER, ox + pc * cs + 2 * scale, oy + pr * cs + scale, scale, facingLeft);

        if (game.solved()) banner(g, now, W, H);
    }

    private void banner(GraphicsContext g, long now, double W, double H) {
        long t = now - solvedAt;
        double pulse = t < WIN_PULSE_NS ? 0.5 + 0.5 * Math.sin(t / 1e9 * Math.PI * 4) : 1;
        double bw = 360, bh = 96, bx = (W - bw) / 2, by = (H - bh) / 2;
        g.setFill(Color.web("#0b0b14", 0.85));
        g.fillRoundRect(bx, by, bw, bh, 16, 16);
        g.setStroke(Color.web("#f5a623").interpolate(Color.web("#ffe08a"), pulse));
        g.setLineWidth(3);
        g.strokeRoundRect(bx, by, bw, bh, 16, 16);
        g.setTextAlign(TextAlignment.CENTER);
        g.setFill(Color.web("#ffe08a"));
        g.setFont(Font.font("System", FontWeight.BOLD, 30));
        g.fillText("HOÀN THÀNH!", W / 2, by + 44);
        g.setFill(Color.web("#e8e4f0"));
        g.setFont(Font.font("System", 14));
        boolean last = level + 1 == DayThungLevels.ALL.length;
        g.fillText(game.moves() + " bước, " + game.pushes() + " lần đẩy" + (last ? "" : "  ·  N / Enter: màn tiếp"), W / 2, by + 74);
    }

    private static void floor(GraphicsContext g, double x, double y, int s) {
        rect(g, x, y, 0, 0, 16, 16, s, FLOOR);
        rect(g, x, y, 0, 15, 16, 1, s, GROUT);
        rect(g, x, y, 15, 0, 1, 16, s, GROUT);
    }

    // Gạch so le: mỗi ô 2 hàng gạch, mạch dọc lệch nhau giữa 2 hàng
    private static void wall(GraphicsContext g, double x, double y, int s) {
        rect(g, x, y, 0, 0, 16, 16, s, BRICK);
        for (int band = 0; band < 2; band++) {
            int by = band * 8;
            rect(g, x, y, 0, by, 16, 1, s, BRICK_TOP);
            rect(g, x, y, 0, by + 7, 16, 1, s, MORTAR);
            rect(g, x, y, band == 0 ? 7 : 15, by, 1, 7, s, MORTAR);
        }
    }

    private static void crate(GraphicsContext g, double x, double y, int s, Color[] c) {
        rect(g, x, y, 1, 1, 14, 14, s, K);
        rect(g, x, y, 2, 2, 12, 12, s, c[1]);
        rect(g, x, y, 4, 4, 8, 8, s, c[0]);
        for (int i = 0; i < 8; i++) {
            rect(g, x, y, 4 + i, 4 + i, 1, 1, s, c[1]);
            rect(g, x, y, 4 + i, 11 - i, 1, 1, s, c[1]);
        }
        rect(g, x, y, 2, 2, 12, 1, s, c[2]);
        rect(g, x, y, 2, 2, 1, 12, s, c[2]);
    }

    private static void sprite(GraphicsContext g, String[] rows, double x, double y, int s, boolean flip) {
        for (int j = 0; j < rows.length; j++)
            for (int i = 0; i < rows[j].length(); i++) {
                Color c = switch (rows[j].charAt(flip ? rows[j].length() - 1 - i : i)) {
                    case 'k' -> K;
                    case 'b' -> SHIRT;
                    case 's' -> SKIN;
                    case 'r' -> TARGET;
                    default -> null;
                };
                if (c != null) rect(g, x, y, i, j, 1, 1, s, c);
            }
    }

    private static void rect(GraphicsContext g, double x, double y, int ux, int uy, int uw, int uh, int s, Color c) {
        g.setFill(c);
        g.fillRect(x + ux * s, y + uy * s, uw * s, uh * s);
    }

    private static double ease(double t) {
        t = Math.max(0, Math.min(1, t));
        return 1 - Math.pow(1 - t, 3);
    }
}
