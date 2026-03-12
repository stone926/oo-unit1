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
        // 直接获取内部因子的化简结果
        Poly innerPoly = innerFactor.toSimplifiedPoly();

        // 特殊情况 exp(0) = 1
        if (innerPoly.toString().equals("0")) {
            return Poly.one();
        }

        // 只有当innerPoly是多项式时才需要括号
        boolean needsParentheses = innerPoly.isPolynomial();

        // 优化性能，当exp带指数，比较展开和不展开的长度
        if (exponent.compareTo(BigInteger.ONE) > 0 && needsParentheses) {
            // 不展开 exp((内容))^exponent
            String innerStr = innerPoly.toString();
            int unexpandedLen = 4 + 2 + innerStr.length() + 1 + 1 + exponent.toString().length();
            // "exp(" + "(内容)" + ")" + "^" + "指数"

            // 展开 先计算innerPoly^exponent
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
