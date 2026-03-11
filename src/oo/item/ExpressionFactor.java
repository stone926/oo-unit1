package oo.item;

import java.math.BigInteger;
import java.util.Map;
import java.util.TreeMap;

public class ExpressionFactor implements Factor {

    private Expression expression;
    private BigInteger exponent;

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
    public Map<BigInteger, BigInteger> simplify() {
        Map<BigInteger, BigInteger> base = expression.toTermMap();

        Map<BigInteger, BigInteger> result = new TreeMap<>();
        result.put(BigInteger.ZERO, BigInteger.ONE);

        for (int i = 0; i < exponent.intValue(); i++) {
            result = PolyUtil.multiplyMaps(result, base);
        }

        return result;
    }

}
