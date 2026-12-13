package com.gamecenter.caro;

/** Bàn cờ caro 15x15, luật tự do: từ 5 quân liên tiếp trở lên là thắng. Ô: 0 trống, 1 = X, 2 = O. */
public class CaroBoard {
    public static final int N = 15;
    private static final int[][] DIRS = {{1, 0}, {0, 1}, {1, 1}, {1, -1}};

    private final int[][] cells = new int[N][N];
    private int count;

    public boolean place(int r, int c, int player) {
        if (!inside(r, c) || cells[r][c] != 0) return false;
        cells[r][c] = player;
        count++;
        return true;
    }

    public void remove(int r, int c) {
        if (cells[r][c] != 0) count--;
        cells[r][c] = 0;
    }

    public CaroBoard copy() {
        CaroBoard b = new CaroBoard();
        for (int r = 0; r < N; r++) b.cells[r] = cells[r].clone();
        b.count = count;
        return b;
    }

    public int get(int r, int c) { return cells[r][c]; }

    public boolean full() { return count == N * N; }

    public boolean isEmpty() { return count == 0; }

    public boolean wins(int r, int c) { return winLine(r, c) != null; }

    /** Hai đầu mút {r1, c1, r2, c2} của hàng thắng đi qua ô (r, c), hoặc null nếu chưa thắng. */
    public int[] winLine(int r, int c) {
        int player = cells[r][c];
        if (player == 0) return null;
        for (int[] d : DIRS) {
            int fwd = countDir(r, c, d[0], d[1], player), back = countDir(r, c, -d[0], -d[1], player);
            if (1 + fwd + back >= 5)
                return new int[]{r - back * d[0], c - back * d[1], r + fwd * d[0], c + fwd * d[1]};
        }
        return null;
    }

    private int countDir(int r, int c, int dr, int dc, int player) {
        int count = 0, rr = r + dr, cc = c + dc;
        while (inside(rr, cc) && cells[rr][cc] == player) {
            count++;
            rr += dr;
            cc += dc;
        }
        return count;
    }

    private static boolean inside(int r, int c) {
        return r >= 0 && r < N && c >= 0 && c < N;
    }
}
