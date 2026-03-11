package oo.item;

import java.math.BigInteger;
import java.util.Map;
import java.util.TreeMap;

public class PolyUtil {

    public static Map<BigInteger, BigInteger> multiplyMaps(Map<BigInteger, BigInteger> m1, Map<BigInteger, BigInteger> m2) {
        Map<BigInteger, BigInteger> result = new TreeMap<>();
        for (Map.Entry<BigInteger, BigInteger> e1 : m1.entrySet()) {
            for (Map.Entry<BigInteger, BigInteger> e2 : m2.entrySet()) {
                BigInteger exp = e1.getKey().add(e2.getKey());
                BigInteger coeff = e1.getValue().multiply(e2.getValue());
                result.put(exp, result.getOrDefault(exp, BigInteger.ZERO).add(coeff));
            }
        }
        return result;
    }

}
