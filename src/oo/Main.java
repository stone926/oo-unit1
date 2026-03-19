package oo;

import oo.item.Expression;
import oo.item.FunctionRegistry;
import oo.parser.ExpressionParser;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        FunctionRegistry functionRegistry = new FunctionRegistry();

        int n = Integer.parseInt(scanner.nextLine().replaceAll("\\s+", ""));
        for (int i = 0; i < n; i++) {
            String defLine = scanner.nextLine().replaceAll("\\s+", "");
            int eqPos = defLine.indexOf('=');
            String funcBody = defLine.substring(eqPos + 1);
            ExpressionParser defParser = new ExpressionParser(funcBody, functionRegistry);
            functionRegistry.setNormalFunctionBody(defParser.parse());
        }

        int m = Integer.parseInt(scanner.nextLine().replaceAll("\\s+", ""));
        for (int i = 0; i < m; i++) {
            Expression base0 = null;
            Expression base1 = null;
            Expression recursiveTemplate = null;

            for (int j = 0; j < 3; j++) {
                String defLine = scanner.nextLine().replaceAll("\\s+", "");
                int eqPos = defLine.indexOf('=');
                String left = defLine.substring(0, eqPos);
                String right = defLine.substring(eqPos + 1);

                if ("f{0}(x)".equals(left)) {
                    base0 = new ExpressionParser(right, functionRegistry).parse();
                } else if ("f{1}(x)".equals(left)) {
                    base1 = new ExpressionParser(right, functionRegistry).parse();
                } else if ("f{n}(x)".equals(left)) {
                    recursiveTemplate =
                        new ExpressionParser(right, functionRegistry, true).parse();
                } else {
                    throw new RuntimeException("Invalid recursive function definition");
                }
            }

            functionRegistry.setRecursiveFunction(base0, base1, recursiveTemplate);
        }

        String expression = scanner.nextLine().replaceAll("\\s+", "");
        ExpressionParser parser = new ExpressionParser(expression, functionRegistry);
        Expression expr = parser.parse();
        System.out.println(expr.simplify());
    }

}
