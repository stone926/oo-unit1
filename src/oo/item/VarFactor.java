package oo.item;

import oo.math.Poly;

import java.math.BigInteger;

public class VarFactor implements Factor {

    private final char variable;
    private final BigInteger exponent;

    public VarFactor(char variable, BigInteger exponent) {
        this.variable = variable;
        this.exponent = exponent;
    }

    public char getVariable() {
        return variable;
    }

    public BigInteger getExponent() {
        return exponent;
    }

    @Override
    public Poly toSimplifiedPoly() {
        return Poly.variable(variable, exponent);
    }

}
