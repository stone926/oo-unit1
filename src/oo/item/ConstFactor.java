package oo.item;

import oo.math.Poly;

import java.math.BigInteger;

public class ConstFactor implements Factor {

    private final BigInteger value;

    public ConstFactor(BigInteger value) {
        this.value = value;
    }

    public BigInteger getValue() {
        return value;
    }

    @Override
    public Poly toSimplifiedPoly() {
        return Poly.constant(value);
    }

}
