package oo;

import oo.item.Expression;
import oo.parser.ExpressionParser;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String expression = scanner.nextLine();
        expression = expression.replaceAll("\\s+", "");
        ExpressionParser parser = new ExpressionParser(expression);
        Expression expr = parser.parse();
        System.out.println(expr.simplify());
    }

}
