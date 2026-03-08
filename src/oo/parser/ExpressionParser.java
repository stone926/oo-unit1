package oo.parser;

import oo.item.ConstFactor;
import oo.item.Expression;
import oo.item.ExpressionFactor;
import oo.item.Factor;
import oo.item.Sign;
import oo.item.Term;
import oo.item.VarFactor;

import java.util.List;

public class ExpressionParser {

    private final List<String> tokens;
    private int pos = 0;
    private final Expression expression = new Expression();

    public ExpressionParser(String expression) {
        this.tokens = new Lexer(expression).getTokens();
    }

    // 表达式 → [加减] 项 | 表达式 加减 项
    public Expression parse() {
        String firstToken = peekToken();
        Sign firstSign = Sign.PLUS;

        if (isPlusMinus(firstToken)) {
            firstSign = Sign.from(firstToken);
            nextToken();
        }

        Term firstTerm = parseTerm();
        expression.addPair(new Expression.Pair(firstSign, firstTerm));

        while (peekToken() != null && isPlusMinus(peekToken())) {
            String signToken = nextToken();
            Sign sign = Sign.from(signToken);
            Term term = parseTerm();
            expression.addPair(new Expression.Pair(sign, term));
        }

        return expression;
    }

    // 项 → [加减] 因子 | 项 '*' 因子
    // 项 → [加减] 因子 ['*' 因子]
    public Term parseTerm() {
        Term term = new Term(Sign.PLUS);
        String token = peekToken();

        // 处理前导符号
        if (isPlusMinus(token)) {
            term.setSign(Sign.from(token));
            nextToken();
            token = peekToken();
        }

        // 解析第一个因子
        Factor factor = parseFactor();
        term.addFactor(factor);

        // 解析后续因子
        while (peekToken() != null && "*".equals(peekToken())) {
            nextToken(); // 消费 '*'
            factor = parseFactor();
            term.addFactor(factor);
        }

        return term;
    }

    private Factor parseFactor() {
        String token = peekToken();

        if ("x".equals(token)) {
            return parseVarFactor();
        } else if ("(".equals(token)) {
            return parseExpressionFactor();
        } else if (isPlusMinus(token)) {
            // 如果是符号，判断下一个token
            String nextToken = tokens.get(pos + 1);
            if ("x".equals(nextToken) || "(".equals(nextToken)) {
                // 符号后是x或(，说明这不是常数因子
                // 根据文法，这种情况不应该出现在这里
                // 但如果出现，可能是解析错误
                return parseConstFactor();
            } else {
                // 符号后是数字，这是带符号的常数因子
                return parseConstFactor();
            }
        } else {
            return parseConstFactor();
        }
    }

    public ConstFactor parseConstFactor() {
        String token = peekToken();
        Sign sign = Sign.PLUS;

        if (isPlusMinus(token)) {
            sign = Sign.from(token);
            nextToken();
            token = peekToken();
        }

        nextToken(); // 消费数字
        java.math.BigInteger value = new java.math.BigInteger(token);
        if (sign == Sign.MINUS) {
            value = value.negate();
        }

        return new ConstFactor(value);
    }

    public VarFactor parseVarFactor() {
        nextToken();

        java.math.BigInteger exponent = java.math.BigInteger.ONE;

        if ("^".equals(peekToken())) {
            nextToken();
            String token = peekToken();

            if ("+".equals(token)) {
                nextToken();
                token = peekToken();
            }

            nextToken();
            exponent = new java.math.BigInteger(token);
        }

        return new VarFactor(exponent);
    }

    public ExpressionFactor parseExpressionFactor() {
        nextToken();

        Expression expr = parseExpression();

        nextToken();

        java.math.BigInteger exponent = java.math.BigInteger.ONE;

        if ("^".equals(peekToken())) {
            nextToken();
            String token = peekToken();

            if ("+".equals(token)) {
                nextToken(); // 消费 '+'
                token = peekToken();
            }

            nextToken(); // 消费指数
            exponent = new java.math.BigInteger(token);
        }

        return new ExpressionFactor(expr, exponent);
    }

    private Expression parseExpression() {
        Expression expr = new Expression();
        String firstToken = peekToken();
        Sign firstSign = Sign.PLUS;

        if (isPlusMinus(firstToken)) {
            firstSign = Sign.from(firstToken);
            nextToken();
        }

        Term firstTerm = parseTerm();
        expr.addPair(new Expression.Pair(firstSign, firstTerm));

        while (peekToken() != null && isPlusMinus(peekToken())) {
            String signToken = nextToken();
            Sign sign = Sign.from(signToken);
            Term term = parseTerm();
            expr.addPair(new Expression.Pair(sign, term));
        }

        return expr;
    }

    private String nextToken() {
        if (pos >= tokens.size()) {
            return null;
        }
        return tokens.get(pos++);
    }

    private String peekToken() {
        if (pos >= tokens.size()) {
            return null;
        }
        return tokens.get(pos);
    }

    private boolean isPlusMinus(String s) {
        return "+".equals(s) || "-".equals(s);
    }

}
