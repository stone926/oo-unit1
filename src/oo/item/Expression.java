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
            if (factor instanceof ConstFactor) {
                BigInteger value = ((ConstFactor) factor).getValue();
                for (Map<BigInteger, BigInteger> map : factorMaps) {
                    for (BigInteger key : new ArrayList<>(map.keySet())) {
                        map.put(key, map.get(key).multiply(value));
                    }
                }
            } else if (factor instanceof VarFactor) {
                BigInteger exp = ((VarFactor) factor).getExponent();
                for (Map<BigInteger, BigInteger> map : factorMaps) {
                    Map<BigInteger, BigInteger> newMap = new TreeMap<>();
                    for (Map.Entry<BigInteger, BigInteger> entry : map.entrySet()) {
                        newMap.put(entry.getKey().add(exp), entry.getValue());
                    }
                    map.clear();
                    map.putAll(newMap);
                }
            } else if (factor instanceof ExpressionFactor) {
                Expression subExpr = ((ExpressionFactor) factor).getExpression();
                BigInteger power = ((ExpressionFactor) factor).getExponent();
                Map<BigInteger, BigInteger> base = subExpr.toTermMap();

                Map<BigInteger, BigInteger> result = new TreeMap<>();
                result.put(BigInteger.ZERO, BigInteger.ONE);

                for (int i = 0; i < power.intValue(); i++) {
                    result = multiplyMaps(result, base);
                }

                List<Map<BigInteger, BigInteger>> newFactorMaps = new ArrayList<>();
                for (Map<BigInteger, BigInteger> map : factorMaps) {
                    newFactorMaps.add(multiplyMaps(map, result));
                }
                factorMaps = newFactorMaps;
            }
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
                terms.put(entry.getKey(), terms.getOrDefault(entry.getKey(), BigInteger.ZERO).add(coeff));
            }
        }
    }

    private Map<BigInteger, BigInteger> multiplyMaps(Map<BigInteger, BigInteger> m1, Map<BigInteger, BigInteger> m2) {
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

    public String simplify() {
        Map<BigInteger, BigInteger> terms = toTermMap();

        StringBuilder sb = new StringBuilder();
        boolean first = true;

        for (Map.Entry<BigInteger, BigInteger> entry : terms.entrySet()) {
            BigInteger exp = entry.getKey();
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

            if (exp.equals(BigInteger.ZERO)) {
                sb.append(coeff);
            } else {
                if (coeff.equals(BigInteger.ONE)) {
                    // 系数为1时不输出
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
