//package com.example.demo1.Core;
package com.gamecenter.covua.Core;
<<<<<<< HEAD
// dữ liệu nền
=======

>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
public record Pos(int row, int col) {
    public boolean isValid() {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }
<<<<<<< HEAD
=======

>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
    public Pos plus(int dr, int dc) {
        return new Pos(row + dr, col + dc);
    }
}