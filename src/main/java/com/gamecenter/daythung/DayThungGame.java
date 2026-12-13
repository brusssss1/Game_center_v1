package com.gamecenter.daythung;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Một màn đẩy thùng, đọc theo định dạng XSB:
 * {@code #} tường, {@code .} đích, {@code $} thùng, {@code *} thùng trên đích, {@code @} người, {@code +} người trên đích.
 * Ô được đánh số {@code hàng * cols + cột}; ngoài bản đồ coi như tường.
 */
public class DayThungGame {
    private final int rows, cols;
    private final boolean[] wall, goal, box, floor;     // floor: ô bên trong tường mà người đi tới được (để vẽ nền)
    private final Deque<int[]> history = new ArrayDeque<>();   // {dr, dc, có đẩy thùng 1/0}
    private int player, moves, pushes;

    public DayThungGame(String[] map) {
        rows = map.length;
        int w = 0;
        for (String line : map) w = Math.max(w, line.length());
        cols = w;
        wall = new boolean[rows * cols];
        goal = new boolean[rows * cols];
        box = new boolean[rows * cols];
        floor = new boolean[rows * cols];
        int players = 0, boxes = 0, goals = 0;
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                char ch = c < map[r].length() ? map[r].charAt(c) : ' ';
                int i = r * cols + c;
                switch (ch) {
                    case '#' -> wall[i] = true;
                    case '.' -> goal[i] = true;
                    case '$' -> box[i] = true;
                    case '*' -> { box[i] = true; goal[i] = true; }
                    case '@' -> { player = i; players++; }
                    case '+' -> { player = i; goal[i] = true; players++; }
                    case ' ', '-', '_' -> { }
                    default -> throw new IllegalArgumentException("Ký tự lạ '" + ch + "' ở hàng " + r);
                }
                if (box[i]) boxes++;
                if (goal[i]) goals++;
            }
        if (players != 1) throw new IllegalArgumentException("Màn chơi phải có đúng 1 người, đang có " + players);
        if (boxes == 0 || boxes != goals) throw new IllegalArgumentException("Số thùng (" + boxes + ") phải bằng số đích (" + goals + ")");
        markFloor(player);
    }

    private void markFloor(int start) {
        Deque<Integer> todo = new ArrayDeque<>();
        todo.push(start);
        floor[start] = true;
        while (!todo.isEmpty()) {
            int i = todo.pop(), r = i / cols, c = i % cols;
            int[][] next = {{r - 1, c}, {r + 1, c}, {r, c - 1}, {r, c + 1}};
            for (int[] n : next)
                if (!blockedByWall(n[0], n[1]) && !floor[n[0] * cols + n[1]]) {
                    floor[n[0] * cols + n[1]] = true;
                    todo.push(n[0] * cols + n[1]);
                }
        }
    }

    /** Đi 1 ô theo hướng (dr, dc), đẩy thùng nếu phía trước có thùng; trả về false nếu bị chặn. */
    public boolean move(int dr, int dc) {
        int r = playerRow() + dr, c = playerCol() + dc;
        if (blockedByWall(r, c)) return false;
        int target = r * cols + c;
        boolean push = box[target];
        if (push) {
            int br = r + dr, bc = c + dc;
            if (blockedByWall(br, bc) || box[br * cols + bc]) return false;
            box[target] = false;
            box[br * cols + bc] = true;
            pushes++;
        }
        player = target;
        moves++;
        history.push(new int[]{dr, dc, push ? 1 : 0});
        return true;
    }

    /** Lùi 1 bước (kéo thùng về nếu bước đó có đẩy); trả về false nếu chưa đi bước nào. */
    public boolean undo() {
        if (history.isEmpty()) return false;
        int[] h = history.pop();
        int step = h[0] * cols + h[1];
        if (h[2] == 1) {
            box[player + step] = false;
            box[player] = true;
            pushes--;
        }
        player -= step;
        moves--;
        return true;
    }

    public boolean solved() {
        for (int i = 0; i < box.length; i++) if (box[i] && !goal[i]) return false;
        return true;
    }

    /** Hướng {dr, dc, có đẩy 1/0} của bước vừa đi, hoặc null. */
    public int[] lastStep() { return history.peek(); }

    private boolean blockedByWall(int r, int c) {
        return r < 0 || r >= rows || c < 0 || c >= cols || wall[r * cols + c];
    }

    public int rows() { return rows; }
    public int cols() { return cols; }
    public boolean isWall(int r, int c) { return wall[r * cols + c]; }
    public boolean isGoal(int r, int c) { return goal[r * cols + c]; }
    public boolean hasBox(int r, int c) { return box[r * cols + c]; }
    public boolean isFloor(int r, int c) { return floor[r * cols + c]; }
    public int playerRow() { return player / cols; }
    public int playerCol() { return player % cols; }
    public int moves() { return moves; }
    public int pushes() { return pushes; }
}
