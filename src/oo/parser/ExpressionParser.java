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
    private final Expression expression = new Expression();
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
        String token = peekToken();
        Sign sign = Sign.PLUS;

        if (isPlusMinus(token)) {
            sign = Sign.from(token);
            nextToken();
            token = peekToken();
        }

        nextToken();
        BigInteger value = new BigInteger(token);
        if (sign == Sign.MINUS) {
            value = value.negate();
        }

        return new ConstFactor(value);
    }

    public VarFactor parseVarFactor() {
        nextToken();

        BigInteger exponent = BigInteger.ONE;

        if ("^".equals(peekToken())) {
            nextToken();
            String token = peekToken();

            if ("+".equals(token)) {
                nextToken();
                token = peekToken();
            }

            nextToken();
            exponent = new BigInteger(token);
        }

        return new VarFactor(exponent);
    }

    public ExpressionFactor parseExpressionFactor() {
        nextToken();

        Expression expr = parseExpression();

        nextToken();

        BigInteger exponent = BigInteger.ONE;

        if ("^".equals(peekToken())) {
            nextToken();
            String token = peekToken();

            if ("+".equals(token)) {
                nextToken();
                token = peekToken();
            }

            nextToken();
            exponent = new BigInteger(token);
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

    // 指数函数 → 'exp' '(' 因子 ')' ['^' 指数]
    public ExpFactor parseExpFactor() {
        nextToken(); // 消费 exp
        nextToken(); // 消费 (

        Factor innerFactor = parseFactor();

        nextToken(); // 消费 )

        BigInteger exponent = BigInteger.ONE;
        if ("^".equals(peekToken())) {
            nextToken(); // 消费 ^
            String token = peekToken();
            if ("+".equals(token)) {
                nextToken();
                token = peekToken();
            }
            nextToken();
            exponent = new BigInteger(token);
        }

        return new ExpFactor(innerFactor, exponent);
    }

    // 选择式因子 → '[' '(' 因子 '==' 因子 ')' '?' 因子 ':' 因子 ']'
    public SelectionFactor parseSelectionFactor() {
        nextToken(); // 消费 [
        nextToken(); // 消费 (

        Factor left = parseFactor();

        nextToken(); // 消费 ==

        Factor right = parseFactor();

        nextToken(); // 消费 )
        nextToken(); // 消费 ?

        Factor onTrue = parseFactor();

        nextToken(); // 消费 :

        Factor onFalse = parseFactor();

        nextToken(); // 消费 ]

        return new SelectionFactor(left, right, onTrue, onFalse);
    }

    // 函数调用 → 'f' '(' 因子 ')'
    public FunctionCallFactor parseFunctionCallFactor() {
        nextToken(); // 消费 f
        nextToken(); // 消费 (

        Factor argument = parseFactor();

        nextToken(); // 消费 )

        return new FunctionCallFactor(argument, functionDef);
    }

}
