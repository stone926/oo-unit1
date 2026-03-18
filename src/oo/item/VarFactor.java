package oo.item;

import oo.math.Poly;

import java.math.BigInteger;

public class VarFactor implements Factor {

    private final BigInteger exponent;

    public VarFactor(BigInteger exponent) {
        this.exponent = exponent;
    }

    public BigInteger getExponent() {
        return exponent;
    }

    @Override
    public Poly toSimplifiedPoly() {
        return Poly.variable(exponent);
    }

}
