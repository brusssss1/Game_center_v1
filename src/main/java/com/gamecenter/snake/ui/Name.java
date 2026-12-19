package com.gamecenter.snake.ui;

public final class Name {

    private int count;

    /** daCo = số thứ tự lớn nhất đã dùng (đọc từ bảng xếp hạng đã lưu), người chơi mới đánh số tiếp từ đó. */
    public Name(int daCo) {
        count = daCo;
    }

    // Tạo tên người chơi mới: Player 1, Player 2, ...
    public String next() {
        count++;
        return current();
    }

    public String current() {
        return count == 0 ? "" : "Player " + count;
    }
}