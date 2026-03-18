package oo.item;

import oo.math.Poly;

import java.math.BigInteger;

public class ExpFactor implements Factor {

    private final Factor innerFactor;
    private final BigInteger exponent;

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

        if (innerPoly.isZero()) {
            return Poly.one();
        }

        Poly result = new Poly();
        result.addExpTerm(BigInteger.ONE, innerPoly, exponent);
        return result;
    }

}
