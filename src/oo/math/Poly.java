package oo.math;

import java.math.BigInteger;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;

public class Poly {

    private final Map<BigInteger, BigInteger> terms;

    public Poly() {
        this.terms = new TreeMap<>(Comparator.reverseOrder());
    }

    public static Poly constant(BigInteger value) {
        Poly poly = new Poly();
        poly.terms.put(BigInteger.ZERO, value);
        return poly;
    }

    public static Poly variable(BigInteger exponent) {
        Poly poly = new Poly();
        poly.terms.put(exponent, BigInteger.ONE);
        return poly;
    }

    public static Poly one() {
        return constant(BigInteger.ONE);
    }

    // add的时候合并同类项
    public void addTerm(BigInteger exponent, BigInteger coefficient) {
        terms.put(exponent, terms.getOrDefault(exponent, BigInteger.ZERO).add(coefficient));
    }

    public Poly multiply(Poly other) {
        Poly result = new Poly();
        for (Map.Entry<BigInteger, BigInteger> e1 : this.terms.entrySet()) {
            for (Map.Entry<BigInteger, BigInteger> e2 : other.terms.entrySet()) {
                BigInteger exp = e1.getKey().add(e2.getKey());
                BigInteger coeff = e1.getValue().multiply(e2.getValue());
                result.addTerm(exp, coeff);
            }
        }
        return result;
    }

    public Poly multiplyByScalar(BigInteger scalar) {
        Poly result = new Poly();
        for (Map.Entry<BigInteger, BigInteger> entry : this.terms.entrySet()) {
            result.terms.put(entry.getKey(), entry.getValue().multiply(scalar));
        }
        return result;
    }

    public Poly add(Poly other) {
        Poly result = new Poly();
        result.terms.putAll(this.terms);
        for (Map.Entry<BigInteger, BigInteger> entry : other.terms.entrySet()) {
            result.addTerm(entry.getKey(), entry.getValue());
        }
        return result;
    }

    public Poly power(int n) {
        Poly result = Poly.one();
        for (int i = 0; i < n; i++) {
            result = result.multiply(this);
        }
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        boolean first = true;

        for (Map.Entry<BigInteger, BigInteger> entry : terms.entrySet()) {
            BigInteger coeff = entry.getValue();

            if (coeff.equals(BigInteger.ZERO)) {
                continue;
            }
            if (!first) {
                if (coeff.compareTo(BigInteger.ZERO) > 0) {
                    sb.append("+");
                }
            }
            first = false;

            BigInteger exp = entry.getKey();
            if (exp.equals(BigInteger.ZERO)) {
                sb.append(coeff);
            } else {
                if (coeff.equals(BigInteger.ONE.negate())) {
                    sb.append("-");
                } else if (!coeff.equals(BigInteger.ONE)) {
                    sb.append(coeff).append("*");
                }
                sb.append("x");
                if (!exp.equals(BigInteger.ONE)) {
                    sb.append("^").append(exp);
                }
            }
        }
        return sb.length() == 0 ? "0" : sb.toString();
    }

}
