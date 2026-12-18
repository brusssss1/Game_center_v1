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

    @Test
    void kyLucChiLuuDiemCaoNhatVaMoLaiVanCon(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("data/highscore_ran.txt");
        KyLuc k = new KyLuc(file);
        assertEquals("0", Files.readString(file), "mở game lần đầu đã tạo sẵn file");

        k.capNhat(12);
        k.capNhat(5);                                                   // thấp hơn kỷ lục thì không ghi đè
        assertEquals("12", Files.readString(file));
        assertEquals(12, new KyLuc(file).get(), "mở lại game vẫn còn kỷ lục");
    }
}
