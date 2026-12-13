package com.gamecenter.daythung;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DayThungGameTest {

    @Test
    void pushAndUndo() {
        DayThungGame g = new DayThungGame(new String[]{"#######", "# @$ .#", "#######"});
        assertFalse(g.move(-1, 0), "tường phía trên");
        assertTrue(g.move(0, 1));
        assertTrue(g.hasBox(1, 4));
        assertEquals(1, g.pushes());
        assertTrue(g.move(0, 1));
        assertTrue(g.solved());
        assertFalse(g.move(0, 1), "thùng sát tường không đẩy được");
        assertTrue(g.undo());
        assertTrue(g.undo());
        assertTrue(g.hasBox(1, 3));
        assertEquals(1, g.playerRow());
        assertEquals(2, g.playerCol());
        assertEquals(0, g.moves());
        assertEquals(0, g.pushes());
        assertFalse(g.undo());
    }

    @Test
    void cannotPushTwoBoxes() {
        DayThungGame g = new DayThungGame(new String[]{"########", "#@$$ ..#", "########"});
        assertFalse(g.move(0, 1));
        assertEquals(0, g.moves());
    }

    @Test
    void floorExcludesOutsideOfWalls() {
        DayThungGame g = new DayThungGame(DayThungLevels.ALL[3]);
        assertFalse(g.isFloor(0, 0));
        assertTrue(g.isFloor(g.playerRow(), g.playerCol()));
    }

    @Test
    void rejectsBrokenLevels() {
        assertThrows(IllegalArgumentException.class, () -> new DayThungGame(new String[]{"#####", "#@$ #", "#####"}));
        assertThrows(IllegalArgumentException.class, () -> new DayThungGame(new String[]{"#####", "# $.#", "#####"}));
    }

    @Test
    void everyLevelIsSolvable() {
        List<Integer> broken = new ArrayList<>();
        for (int i = 0; i < DayThungLevels.ALL.length; i++) {
            int pushes = minPushes(DayThungLevels.ALL[i]);
            System.out.println("Màn " + (i + 1) + ": ít nhất " + pushes + " lần đẩy");
            if (pushes <= 0) broken.add(i + 1);
        }
        assertTrue(broken.isEmpty(), "các màn không giải được (hoặc đã xong sẵn): " + broken);
    }

    // BFS theo số lần đẩy; trạng thái = vị trí thùng + ô nhỏ nhất người đi tới được. -1 nếu không giải được.
    static int minPushes(String[] map) {
        DayThungGame g = new DayThungGame(map);
        int R = g.rows(), C = g.cols();
        boolean[] wall = new boolean[R * C], goal = new boolean[R * C], dead = new boolean[R * C];
        List<Integer> start = new ArrayList<>();
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++) {
                wall[r * C + c] = g.isWall(r, c) || !g.isFloor(r, c);
                goal[r * C + c] = g.isGoal(r, c);
                if (g.hasBox(r, c)) start.add(r * C + c);
            }
        int[] dirs = {-C, C, -1, 1};
        for (int i = 0; i < R * C; i++)                                  // góc tường không phải đích: thùng vào là chết
            if (!wall[i] && !goal[i]) {
                boolean v = wall(wall, i - C, R, C) || wall(wall, i + C, R, C);
                boolean h = wall(wall, i - 1, R, C) || wall(wall, i + 1, R, C) || i % C == 0 || i % C == C - 1;
                dead[i] = v && h;
            }
        int[] boxes0 = start.stream().mapToInt(Integer::intValue).sorted().toArray();
        int p0 = g.playerRow() * C + g.playerCol();
        ArrayDeque<Object[]> q = new ArrayDeque<>();
        Set<String> seen = new HashSet<>();
        q.add(new Object[]{boxes0, p0, 0});
        seen.add(key(boxes0, reach(wall, boxes0, p0, R, C)));
        while (!q.isEmpty()) {
            Object[] s = q.poll();
            int[] boxes = (int[]) s[0];
            int depth = (int) s[2];
            boolean done = true;
            for (int b : boxes) done &= goal[b];
            if (done) return depth;
            boolean[] can = reachSet(wall, boxes, (int) s[1], R, C);
            for (int bi = 0; bi < boxes.length; bi++)
                for (int d : dirs) {
                    int b = boxes[bi], from = b - d, to = b + d;
                    if (!inside(from, b, d, R, C) || !inside(to, b, d, R, C) || !can[from] || wall[to] || dead[to] || has(boxes, to)) continue;
                    int[] nb = boxes.clone();
                    nb[bi] = to;
                    Arrays.sort(nb);
                    if (seen.add(key(nb, reach(wall, nb, b, R, C)))) q.add(new Object[]{nb, b, depth + 1});
                }
        }
        return -1;
    }

    private static boolean wall(boolean[] wall, int i, int R, int C) { return i < 0 || i >= R * C || wall[i]; }

    private static boolean inside(int i, int from, int d, int R, int C) {
        if (i < 0 || i >= R * C) return false;
        return Math.abs(d) != 1 || i / C == from / C;                    // đi ngang không được tràn sang hàng khác
    }

    private static boolean has(int[] a, int v) { for (int x : a) if (x == v) return true; return false; }

    private static boolean[] reachSet(boolean[] wall, int[] boxes, int p, int R, int C) {
        boolean[] seen = new boolean[R * C];
        ArrayDeque<Integer> q = new ArrayDeque<>(List.of(p));
        seen[p] = true;
        while (!q.isEmpty()) {
            int i = q.poll();
            for (int d : new int[]{-C, C, -1, 1}) {
                int n = i + d;
                if (inside(n, i, d, R, C) && !wall[n] && !seen[n] && !has(boxes, n)) { seen[n] = true; q.add(n); }
            }
        }
        return seen;
    }

    private static int reach(boolean[] wall, int[] boxes, int p, int R, int C) {
        boolean[] s = reachSet(wall, boxes, p, R, C);
        for (int i = 0; i < s.length; i++) if (s[i]) return i;
        return p;
    }

    private static String key(int[] boxes, int p) { return Arrays.toString(boxes) + p; }
}
