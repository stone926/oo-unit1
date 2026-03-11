package oo.item;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Expression {

    private List<Pair> pairs = new ArrayList<>();

    public static class Pair {

        private Sign sign;
        private Term term;

        public Pair(Sign sign, Term term) {
            this.sign = sign;
            this.term = term;
        }

        public Sign getSign() {
            return sign;
        }

        public Term getTerm() {
            return term;
        }

    }

    public void addPair(Pair pair) {
        pairs.add(pair);
    }

    public List<Pair> getPairs() {
        return pairs;
    }

    public Map<BigInteger, BigInteger> toTermMap() {
        Map<BigInteger, BigInteger> terms = new TreeMap<>((a, b) -> b.compareTo(a));

        for (Pair pair : pairs) {
            processTerm(pair, terms);
        }

        return terms;
    }

    private void processTerm(Pair pair, Map<BigInteger, BigInteger> terms) {
        List<Map<BigInteger, BigInteger>> factorMaps = new ArrayList<>();
        factorMaps.add(new TreeMap<>());
        factorMaps.get(0).put(BigInteger.ZERO, BigInteger.ONE);

        for (Factor factor : pair.getTerm().getFactors()) {
            Map<BigInteger, BigInteger> factorMap = factor.simplify();
            List<Map<BigInteger, BigInteger>> newFactorMaps = new ArrayList<>();
            for (Map<BigInteger, BigInteger> map : factorMaps) {
                newFactorMaps.add(PolyUtil.multiplyMaps(map, factorMap));
            }
            factorMaps = newFactorMaps;
        }

        BigInteger sign = BigInteger.ONE;
        if (pair.getSign() == Sign.MINUS) {
            sign = sign.negate();
        }
        if (pair.getTerm().getSign() == Sign.MINUS) {
            sign = sign.negate();
        }

        for (Map<BigInteger, BigInteger> map : factorMaps) {
            for (Map.Entry<BigInteger, BigInteger> entry : map.entrySet()) {
                BigInteger coeff = entry.getValue().multiply(sign);
                terms.put(
                    entry.getKey(),
                    terms.getOrDefault(entry.getKey(), BigInteger.ZERO)
                        .add(coeff)
                );
            }
        }
    }

    public String simplify() {
        Map<BigInteger, BigInteger> terms = toTermMap();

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
                if (coeff.equals(BigInteger.ONE)) {
                    ;
                } else if (coeff.equals(BigInteger.ONE.negate())) {
                    sb.append("-");
                } else {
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
