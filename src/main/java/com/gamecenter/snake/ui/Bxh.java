package com.gamecenter.snake.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Bảng xếp hạng top 5, lưu ra file để tắt game mở lại vẫn còn (giống điểm cao của Flappy Bird). */
public final class Bxh {

    public static final int MAX = 5;
    /** File lưu bảng xếp hạng, mỗi dòng "tên;điểm", điểm cao nhất ở dòng đầu. */
    public static final Path FILE = Path.of("data/snake_bxh.txt");
    private static final Pattern PLAYER_NUMBER = Pattern.compile("Player (\\d+)");

    public static class Entry {
        private final String ten;
        private final int diemSo;

        public Entry(String ten, int diemSo) {
            this.ten = ten;
            this.diemSo = diemSo;
        }

        public String ten() { return ten; }
        public int diemSo() { return diemSo; }
    }

    private final VBox box;
    private final List<Entry> entries = new ArrayList<>();

    public Bxh(VBox box) {
        this.box = box;
        entries.addAll(doc(FILE));                                     // nạp bảng xếp hạng đã lưu
        render();
    }

    public void them(String ten, int diemSo) {
        entries.add(new Entry(ten, diemSo));
        entries.sort(Comparator.comparingInt(Entry::diemSo).reversed());
        while (entries.size() > MAX) {
            entries.remove(entries.size() - 1);
        }
        ghi(FILE, entries);                                             // lưu ngay sau mỗi ván
        render();
    }

    /** Điểm cao nhất từng đạt (kỷ lục), 0 nếu chưa có ai chơi. */
    public int caoNhat() {
        return entries.isEmpty() ? 0 : entries.get(0).diemSo();
    }

    /** Số lớn nhất trong các tên "Player N" đang có trên bảng, để người chơi mới đặt tên tiếp theo không bị trùng. */
    public int soNguoiChoiLonNhat() {
        int max = 0;
        for (Entry e : entries) {
            Matcher m = PLAYER_NUMBER.matcher(e.ten());
            if (m.matches()) max = Math.max(max, Integer.parseInt(m.group(1)));
        }
        return max;
    }

    /** Đọc bảng xếp hạng từ file; file chưa có hoặc dòng nào hỏng thì bỏ qua. */
    public static List<Entry> doc(Path file) {
        List<Entry> list = new ArrayList<>();
        try {
            if (!Files.exists(file)) return list;
            for (String line : Files.readAllLines(file)) {
                int cut = line.lastIndexOf(';');
                if (cut <= 0) continue;
                try {
                    list.add(new Entry(line.substring(0, cut).trim(), Math.max(0, Integer.parseInt(line.substring(cut + 1).trim()))));
                } catch (NumberFormatException ignored) {
                    // dòng hỏng: bỏ qua, giữ các dòng còn lại
                }
            }
        } catch (IOException e) {
            System.err.println("Lỗi đọc bảng xếp hạng: " + e.getMessage());
        }
        list.sort(Comparator.comparingInt(Entry::diemSo).reversed());
        return new ArrayList<>(list.subList(0, Math.min(MAX, list.size())));
    }

    /** Ghi bảng xếp hạng ra file (tạo thư mục data nếu chưa có). */
    public static void ghi(Path file, List<Entry> list) {
        List<String> lines = new ArrayList<>();
        for (Entry e : list) lines.add(e.ten() + ";" + e.diemSo());
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.write(file, lines);
        } catch (IOException e) {
            System.err.println("Lỗi lưu bảng xếp hạng: " + e.getMessage());
        }
    }

    private void render() {
        box.getChildren().clear();
        box.setSpacing(6);
        box.setPadding(new Insets(8));

        for (int i = 0; i < MAX; i++) {
            boolean has = i < entries.size();
            Entry e = has ? entries.get(i) : null;

            Label rank = new Label((i + 1) + ".");
            Label ten = new Label(has ? e.ten() : "---");
            Label diemSo = new Label(has ? e.diemSo() + "đ" : "-");
            ten.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(ten, Priority.ALWAYS);

            HBox row = new HBox(8, rank, ten, diemSo);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(6));

            // Người có điểm cao nhất
            if (has && i == 0) {
                row.setStyle("-fx-background-color: #ffd700; -fx-background-radius: 6;");
                ten.setText("★ " + e.ten());
                ten.setStyle("-fx-font-weight: bold;");
                diemSo.setStyle("-fx-font-weight: bold;");
            }
            box.getChildren().add(row);
        }

        if (!entries.isEmpty()) {
            Entry best = entries.get(0);
            Label lbl = new Label("Cao nhất: " + best.ten() + " (" + best.diemSo() + "đ)");
            lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #b8860b;");
            box.getChildren().add(lbl);
        }
    }
}