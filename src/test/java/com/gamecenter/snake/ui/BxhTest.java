package com.gamecenter.snake.ui;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BxhTest {

    @Test
    void saveThenLoadKeepsTop5SortedAndSkipsBadLines(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("data/snake_bxh.txt");
        assertTrue(Bxh.doc(file).isEmpty(), "chưa có file thì bảng rỗng");

        Bxh.ghi(file, List.of(new Bxh.Entry("Player 2", 120), new Bxh.Entry("Player 7", 40)));
        List<Bxh.Entry> loaded = Bxh.doc(file);
        assertEquals(2, loaded.size());
        assertEquals("Player 2", loaded.get(0).ten());
        assertEquals(120, loaded.get(0).diemSo());

        // File bị sửa tay: dòng hỏng bị bỏ qua, còn lại vẫn xếp đúng và chỉ giữ 5 dòng cao nhất
        Files.writeString(file, "A;10\nhỏng\nB;abc\nC;90\nD;30\nE;70\nF;50\nG;60\n");
        List<Bxh.Entry> fixed = Bxh.doc(file);
        assertEquals(List.of("C", "E", "G", "F", "D"), fixed.stream().map(Bxh.Entry::ten).toList());
    }
}
