package oo.parser;

import oo.item.ConstFactor;
import oo.item.ExpFactor;
import oo.item.Expression;
import oo.item.ExpressionFactor;
import oo.item.Factor;
import oo.item.FunctionCallFactor;
import oo.item.SelectionFactor;
import oo.item.Sign;
import oo.item.Term;
import oo.item.VarFactor;

import java.math.BigInteger;
import java.util.List;

public class ExpressionParser {

    private final List<String> tokens;
    private int pos = 0;
    private Expression functionDef = null;

    public ExpressionParser(String expression) {
        this.tokens = new Lexer(expression).getTokens();
    }

    public ExpressionParser(String expression, Expression functionDef) {
        this.tokens = new Lexer(expression).getTokens();
        this.functionDef = functionDef;
    }

    // 表达式 → [加减] 项 | 表达式 加减 项
    public Expression parse() {
        return parseExpression();
    }

    private Expression parseExpression() {
        Expression expression = new Expression();
        String firstToken = peekToken("+ or - or term");
        Sign firstSign = Sign.PLUS;

        // 前导符号
        if (isPlusMinus(firstToken)) {
            firstSign = Sign.from(firstToken);
            nextToken("+ or -");
        }

        Term firstTerm = parseTerm();
        expression.addPair(new Expression.Pair(firstSign, firstTerm));

        while (peekToken() != null && isPlusMinus(peekToken())) {
            String signToken = nextToken("+ or -");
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
        String firstToken = peekToken("+ or - or factor");

        // 前导符号
        if (isPlusMinus(firstToken)) {
            term.setSign(Sign.from(firstToken));
            nextToken("+ or -");
        }

        Factor factor = parseFactor();
        term.addFactor(factor);

        while (peekToken() != null && "*".equals(peekToken())) {
            nextToken("*");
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
        } else if ("[".equals(token)) {
            return parseSelectionFactor();
        } else if ("exp".equals(token)) {
            return parseExpFactor();
        } else if ("f".equals(token)) {
            return parseFunctionCallFactor();
        } else if (isPlusMinus(token)) {
            return parseConstFactor();
        } else {
            return parseConstFactor();
        }
    }

    public ConstFactor parseConstFactor() {
        String token = nextToken("+ or - or number");
        Sign sign = Sign.PLUS;

        if (isPlusMinus(token)) {
            sign = Sign.from(token);
            token = nextToken("number");
        }

        BigInteger value = new BigInteger(token);
        if (sign == Sign.MINUS) {
            value = value.negate();
        }

        return new ConstFactor(value);
    }

    public VarFactor parseVarFactor() {
        nextToken("x");
        BigInteger exponent = parseExponent();
        return new VarFactor(exponent);
    }

    public ExpressionFactor parseExpressionFactor() {
        nextToken("(");

        Expression expr = parseExpression();

        nextToken(")");

        BigInteger exponent = parseExponent();

        return new ExpressionFactor(expr, exponent);
    }

    // 指数函数 → 'exp' '(' 因子 ')' ['^' 指数]
    public ExpFactor parseExpFactor() {
        nextToken("exp");
        nextToken("(");

        Factor innerFactor = parseFactor();

        nextToken(")");

        BigInteger exponent = parseExponent();

        return new ExpFactor(innerFactor, exponent);
    }

    private BigInteger parseExponent() {
        BigInteger exponent = BigInteger.ONE;
        if ("^".equals(peekToken())) {
            nextToken("^");
            String token = peekToken("+ or number");
            if ("+".equals(token)) {
                nextToken("+");
                token = peekToken("number");
            }
            nextToken("number");
            exponent = new BigInteger(token);
        }
        return exponent;
    }

    // 选择式因子 → '[' '(' 因子 '==' 因子 ')' '?' 因子 ':' 因子 ']'
    public SelectionFactor parseSelectionFactor() {
        nextToken("[");
        nextToken("(");

        Factor left = parseFactor();

        nextToken("==");

        Factor right = parseFactor();

        nextToken(")");
        nextToken("?");

        Factor onTrue = parseFactor();

        nextToken(":");

        Factor onFalse = parseFactor();

        nextToken("]");

        return new SelectionFactor(left, right, onTrue, onFalse);
    }

    // 函数调用 → 'f' '(' 因子 ')'
    public FunctionCallFactor parseFunctionCallFactor() {
        nextToken("f");
        nextToken("(");

        Factor argument = parseFactor();

        nextToken(")");

        return new FunctionCallFactor(argument, functionDef);
    }

    private String nextToken() {
        if (pos >= tokens.size()) {
            return null;
        }
        return tokens.get(pos++);
    }

    private String nextToken(String consumed) {
        return nextToken();
    }

    private String peekToken() {
        if (pos >= tokens.size()) {
            return null;
        }
        return tokens.get(pos);
    }

    private String peekToken(String expected) {
        return peekToken();
    }

    private boolean isPlusMinus(String s) {
        return "+".equals(s) || "-".equals(s);
    }

}
