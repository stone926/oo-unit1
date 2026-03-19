package oo.parser;

import java.util.ArrayList;

public class Lexer {

    private final String expression;
    private int pos = 0;
    private final ArrayList<String> tokens = new ArrayList<>();

    public Lexer(String expression) {
        this.expression = expression;
        String token = next();
        while (token != null) {
            tokens.add(token);
            token = next();
        }
    }

    public String next() {
        if (pos >= expression.length()) {
            return null;
        }
        char curChar = expression.charAt(pos);
        if ("+-()*^x[]?:{}y".contains(String.valueOf(curChar))) {
            pos++;
            return String.valueOf(curChar);
        } else if (curChar == '=') {
            if (pos + 1 < expression.length() && expression.charAt(pos + 1) == '=') {
                pos += 2;
                return "==";
            } else {
                pos++;
                return "=";
            }
        } else if (Character.isDigit(curChar)) {
            return getNumber();
        } else if (Character.isLetter(curChar)) {
            return getIdentifier();
        } else {
            throw new RuntimeException("Unexpected character: " + curChar);
        }
    }

    public String getIdentifier() {
        StringBuilder sb = new StringBuilder();
        while (pos < expression.length() && Character.isLetter(expression.charAt(pos))) {
            sb.append(expression.charAt(pos));
            pos++;
        }
        return sb.toString();
    }

    public String getNumber() {
        StringBuilder sb = new StringBuilder();
        while (pos < expression.length() && Character.isDigit(expression.charAt(pos))) {
            sb.append(expression.charAt(pos));
            pos++;
        }
        String num = sb.toString();
        return num.isEmpty() ? "0" : num;
    }

    public ArrayList<String> getTokens() {
        return tokens;
    }

}
