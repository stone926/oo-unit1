package oo.item;

import java.math.BigInteger;
import java.util.Map;
import java.util.TreeMap;

public class ConstFactor implements Factor {

    private BigInteger value;

    public ConstFactor(BigInteger value) {
        this.value = value;
    }

    public BigInteger getValue() {
        return value;
    }

    @Override
    public Map<BigInteger, BigInteger> simplify() {
        Map<BigInteger, BigInteger> result = new TreeMap<>();
        result.put(BigInteger.ZERO, value);
        return result;
    }

}
