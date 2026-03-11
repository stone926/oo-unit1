package oo.item;

public enum Sign {
    PLUS, MINUS;

    public static Sign from(String s) {
        if ("+".equals(s)) { return PLUS; }
        if ("-".equals(s)) { return MINUS; }
        return null;
    }
}
