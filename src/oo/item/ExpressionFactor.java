package oo.item;

import oo.math.Poly;

import java.math.BigInteger;

public class ExpressionFactor implements Factor {

    private final Expression expression;
    private final BigInteger exponent;

    public ExpressionFactor(Expression expression, BigInteger exponent) {
        this.expression = expression;
        this.exponent = exponent;
    }

    public Expression getExpression() {
        return expression;
    }

    public BigInteger getExponent() {
        return exponent;
    }

    @Override
    public Poly toSimplifiedPoly() {
        Poly base = expression.toPoly();
        return base.pow(exponent.intValue());
    }

}
