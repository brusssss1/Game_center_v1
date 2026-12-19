//package com.example.demo1.Core;
package com.gamecenter.covua.Core;

public enum Side {
<<<<<<< HEAD
    WHITE("Bên trắng"),  //0
    BLACK("Bên đen");    //1

    private final String label;

    Side(String label) { // contructor (private) gán lablel cho từng hàng
        this.label = label;
    }

    public String label() {
        return label;
    }
    public Side opposite() {
        if (this == WHITE) {
            return BLACK;
        }
        else {
            return WHITE;
        }
    }
    /*public Side opposite() {
        return this == WHITE ? BLACK : WHITE;
    }*/
}
=======
    WHITE("Bên trắng"),
    BLACK("Bên đen");

    private final String label;

    Side(String label) { this.label = label; }

    public String label() { return label; }

    public Side opposite() { return this == WHITE ? BLACK : WHITE; }
}
>>>>>>> dab8cacebfdaa578afd54017a8186e14f9d7949a
