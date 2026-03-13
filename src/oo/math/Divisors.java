package oo.math;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public final class Divisors {

    private Divisors() {
    }

    // 枚举一个正整数的所有约数
    public static List<BigInteger> of(BigInteger value) {
        List<BigInteger> divisors = new ArrayList<>();
        if (value.compareTo(BigInteger.ONE) <= 0) {
            divisors.add(BigInteger.ONE);
            return divisors;
        }
        if (value.bitLength() <= 62) {
            long n = value.longValue();
            long limit = (long) Math.sqrt(n);
            List<BigInteger> high = new ArrayList<>();
            for (long i = 1; i <= limit; i++) {
                if (n % i == 0) {
                    divisors.add(BigInteger.valueOf(i));
                    long other = n / i;
                    if (other != i) {
                        high.add(0, BigInteger.valueOf(other));
                    }
                }
            }
            divisors.addAll(high);
            return divisors;
        }
        divisors.add(BigInteger.ONE);
        divisors.add(value);
        return divisors;
    }

}
