package oo.item;

import oo.math.Poly;

import java.math.BigInteger;

public class ExpFactor implements Factor {

    private Factor innerFactor;
    private BigInteger exponent;

    public ExpFactor(Factor innerFactor, BigInteger exponent) {
        this.innerFactor = innerFactor;
        this.exponent = exponent;
    }

    public Factor getInnerFactor() {
        return innerFactor;
    }

    public BigInteger getExponent() {
        return exponent;
    }

    @Override
    public Poly toSimplifiedPoly() {
        Poly innerPoly = innerFactor.toSimplifiedPoly();

        if (innerPoly.toString().equals("0")) {
            return Poly.one();
        }

        boolean needsParentheses;
        if (innerFactor instanceof ExpressionFactor) {
            ExpressionFactor exprFactor = (ExpressionFactor) innerFactor;
            needsParentheses = exprFactor.getExponent().equals(BigInteger.ONE);
        } else {
            needsParentheses = innerPoly.isPolynomial();
        }

        // 当exp带指数，比较展开和不展开的长度
        if (exponent.compareTo(BigInteger.ONE) > 0 && needsParentheses) {
            String innerStr = innerPoly.toString();
            int unexpandedLen = 4 + 2 + innerStr.length() + 1 + 1 + exponent.toString().length();
            // "exp(" + "(内容)" + ")" + "^" + "指数"

            Poly expanded = innerPoly.power(exponent.intValue());
            String expandedStr = expanded.toString();
            int expandedLen = 4 + 2 + expandedStr.length() + 1;
            // "exp(" + "(展开内容)" + ")"

            if (expandedLen < unexpandedLen) {
                Poly result = new Poly();
                result.addExpTerm(expanded, BigInteger.ONE, BigInteger.ONE, expanded.isPolynomial());
                return result;
            }
        }

        // 不展开
        Poly result = new Poly();
        result.addExpTerm(innerPoly, exponent, BigInteger.ONE, needsParentheses);
        return result;
    }

}
