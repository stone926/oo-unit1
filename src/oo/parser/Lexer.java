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

    public String getNumber() {
        StringBuilder sb = new StringBuilder();
        while (pos < expression.length() && Character.isDigit(expression.charAt(pos))) {
            sb.append(expression.charAt(pos));
            pos++;
        }
        String num = sb.toString();
        return num.isEmpty() ? "0" : num;
    }

    public String next() {
        if (pos >= expression.length()) {
            return null;
        }
        char curChar = expression.charAt(pos);
        if (curChar == '+' || curChar == '-' || curChar == '(' ||
            curChar == ')' || curChar == '*' || curChar == '^' ||
            curChar == 'x'
        ) {
            pos++;
            return String.valueOf(curChar);
        } else if (Character.isDigit(curChar)) {
            return getNumber();
        } else {
            throw new RuntimeException("Unexpected character: " + curChar);
        }
    }

    public ArrayList<String> getTokens() {
        return tokens;
    }

}
