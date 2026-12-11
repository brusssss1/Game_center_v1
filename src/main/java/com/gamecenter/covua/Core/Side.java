//package com.example.demo1.Core;
package com.gamecenter.covua.Core;

public enum Side {
    WHITE("Bên trắng"),
    BLACK("Bên đen");

    private final String label;

    Side(String label) { this.label = label; }

    public String label() { return label; }

    public Side opposite() { return this == WHITE ? BLACK : WHITE; }
}