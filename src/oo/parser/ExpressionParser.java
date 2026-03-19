package oo.parser;

import oo.item.ConstFactor;
import oo.item.DerivativeFactor;
import oo.item.ExpFactor;
import oo.item.Expression;
import oo.item.ExpressionFactor;
import oo.item.Factor;
import oo.item.FunctionCallFactor;
import oo.item.FunctionRegistry;
import oo.item.SelectionFactor;
import oo.item.Sign;
import oo.item.Term;
import oo.item.VarFactor;

import java.math.BigInteger;
import java.util.List;

public class ExpressionParser {

    private final List<String> tokens;
    private int pos = 0;
    private final FunctionRegistry functionRegistry;
    private final boolean allowSymbolicRecursiveIndex;

    public ExpressionParser(String expression, FunctionRegistry functionRegistry) {
        this(expression, functionRegistry, false);
    }

    public ExpressionParser(
        String expression,
        FunctionRegistry functionRegistry,
        boolean allowSymbolicRecursiveIndex
    ) {
        this.tokens = new Lexer(expression).getTokens();
        this.functionRegistry = functionRegistry;
        this.allowSymbolicRecursiveIndex = allowSymbolicRecursiveIndex;
    }

    public Expression parse() {
        return parseExpression();
    }

    // 表达式 → [加减] 项 | 表达式 加减 项
    private Expression parseExpression() {
        Expression expression = new Expression();
        String firstToken = peekToken("+ or - or term");
        Sign firstSign = Sign.PLUS;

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
    private Term parseTerm() {
        Term term = new Term(Sign.PLUS);
        String firstToken = peekToken("+ or - or factor");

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

        if ("x".equals(token) || "y".equals(token)) {
            return parseVarFactor();
        }
        if ("(".equals(token)) {
            return parseExpressionFactor();
        }
        if ("[".equals(token)) {
            return parseSelectionFactor();
        }
        if ("exp".equals(token)) {
            return parseExpFactor();
        }
        if ("f".equals(token)) {
            return parseFunctionCallFactor();
        }
        if ("dx".equals(token) || "dy".equals(token) || "grad".equals(token)) {
            return parseDerivativeFactor();
        }
        return parseConstFactor();
    }

    private DerivativeFactor parseDerivativeFactor() {
        String token = nextToken("dx or dy or grad");
        DerivativeFactor.Type type;
        if ("dx".equals(token)) {
            type = DerivativeFactor.Type.DX;
        } else if ("dy".equals(token)) {
            type = DerivativeFactor.Type.DY;
        } else {
            type = DerivativeFactor.Type.GRAD;
        }

        nextToken("(");
        Expression expression = parseExpression();
        nextToken(")");
        return new DerivativeFactor(type, expression);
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
        String variableToken = nextToken("x or y");
        BigInteger exponent = parseExponent();
        return new VarFactor(variableToken.charAt(0), exponent);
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

    // 函数调用 → 'f' '(' 因子 ')' | 'f' '{' 序号 '}' '(' 因子 ')' | 'f' '{' 'n' '-' '1|2' '}' '(' 因子 ')'
    public FunctionCallFactor parseFunctionCallFactor() {
        nextToken("f");

        Integer fixedIndex = null;
        FunctionCallFactor.RelativeIndex relativeIndex = FunctionCallFactor.RelativeIndex.NONE;

        if ("{".equals(peekToken())) {
            nextToken("{");
            String token = nextToken("index");

            if ("n".equals(token)) {
                if (!allowSymbolicRecursiveIndex) {
                    throw new RuntimeException("Unexpected Token: Symbolic recursive index is not allowed here");
                }
                if ("}".equals(peekToken())) {
                    nextToken("}");
                    relativeIndex = FunctionCallFactor.RelativeIndex.N;
                } else {
                    String operator = nextToken("-");
                    String number = nextToken("number");
                    nextToken("}");
                    if ("-".equals(operator) && "1".equals(number)) {
                        relativeIndex = FunctionCallFactor.RelativeIndex.N_MINUS_1;
                    } else if ("-".equals(operator) && "2".equals(number)) {
                        relativeIndex = FunctionCallFactor.RelativeIndex.N_MINUS_2;
                    } else {
                        throw new RuntimeException("Unexpected Token: Unsupported symbolic recursive index");
                    }
                }
            } else {
                fixedIndex = Integer.parseInt(token);
                nextToken("}");
            }
        }

        nextToken("(");
        Factor argument = parseFactor();
        nextToken(")");

        return new FunctionCallFactor(argument, functionRegistry, fixedIndex, relativeIndex);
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
