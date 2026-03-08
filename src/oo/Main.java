package oo;

import oo.parser.ExpressionParser;
import oo.parser.Lexer;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String expression = scanner.nextLine();
        expression = expression.replaceAll("\\s+", "");
        ExpressionParser parser = new ExpressionParser(expression);
        oo.item.Expression expr = parser.parse();
        System.out.println(expr.simplify());
    }

}
