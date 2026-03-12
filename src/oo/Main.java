package oo;

import oo.item.Expression;
import oo.parser.ExpressionParser;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = Integer.parseInt(scanner.nextLine().replaceAll("\\s+", ""));

        Expression functionDef = null;
        if (n == 1) {
            String defLine = scanner.nextLine().replaceAll("\\s+", "");
            int eqPos = defLine.indexOf('=');
            String funcBody = defLine.substring(eqPos + 1);
            ExpressionParser defParser = new ExpressionParser(funcBody);
            functionDef = defParser.parse();
        }

        String expression = scanner.nextLine().replaceAll("\\s+", "");
        ExpressionParser parser = new ExpressionParser(expression, functionDef);
        Expression expr = parser.parse();
        System.out.println(expr.simplify());
    }

}
