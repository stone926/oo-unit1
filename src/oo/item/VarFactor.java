package oo.item;

import java.math.BigInteger;
import java.util.Map;
import java.util.TreeMap;

public class VarFactor implements Factor {

    private BigInteger exponent;

    public VarFactor(BigInteger exponent) {
        this.exponent = exponent;
    }

    public BigInteger getExponent() {
        return exponent;
    }

    @Override
    public Map<BigInteger, BigInteger> simplify() {
        Map<BigInteger, BigInteger> result = new TreeMap<>();
        result.put(exponent, BigInteger.ONE);
        return result;
    }

}
