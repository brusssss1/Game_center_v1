package com.gamecenter.snake.ui;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Kỷ lục cao nhất của game rắn: một con số lưu trong data/highscore_ran.txt, tắt game mở lại vẫn còn. */
public final class KyLuc {

    public static final Path FILE = Path.of("data/highscore_ran.txt");

    private final Path file;
    private int kyLuc;

    public KyLuc(Path file) {
        this.file = file;
        kyLuc = doc();
        if (!Files.exists(file)) ghi();                                 // chưa có file thì tạo sẵn với kỷ lục 0
    }

    public int get() {
        return kyLuc;
    }

    /** Điểm ván vừa chơi cao hơn kỷ lục thì lưu lại; trả về kỷ lục hiện tại. */
    public int capNhat(int diem) {
        if (diem > kyLuc) {
            kyLuc = diem;
            ghi();
        }
        return kyLuc;
    }

    private int doc() {
        try {
            if (Files.exists(file)) {
                String s = Files.readString(file).trim();
                if (!s.isEmpty()) return Math.max(0, Integer.parseInt(s));
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Lỗi đọc kỷ lục rắn: " + e.getMessage());   // file hỏng thì coi như kỷ lục 0
        }
        return 0;
    }

    private void ghi() {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.writeString(file, String.valueOf(kyLuc));
        } catch (IOException e) {
            System.err.println("Lỗi lưu kỷ lục rắn: " + e.getMessage());
        }
    }
}
