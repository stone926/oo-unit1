package oo.item;

import oo.math.Poly;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class Expression {

    private final List<Pair> pairs = new ArrayList<>();

    public static class Pair {

        private final Sign sign;
        private final Term term;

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

        public BigInteger getFinalSign() {
            BigInteger sign = BigInteger.ONE;
            if (this.sign == Sign.MINUS) {
                sign = sign.negate();
            }
            if (term.getSign() == Sign.MINUS) {
                sign = sign.negate();
            }
            return sign;
        }

    }

    public void addPair(Pair pair) {
        pairs.add(pair);
    }

    public List<Pair> getPairs() {
        return pairs;
    }

    public Poly toPoly() {
        Poly result = new Poly();
        for (Pair pair : pairs) {
            Poly termPoly = processTerm(pair);
            result = result.add(termPoly);
        }
        return result;
    }

    private Poly processTerm(Pair pair) {
        Poly termPoly = Poly.one();
        for (Factor factor : pair.getTerm().getFactors()) {
            Poly factorPoly = factor.toSimplifiedPoly();
            termPoly = termPoly.multiply(factorPoly);
        }
        return termPoly.multiplyByScalar(pair.getFinalSign());
    }

    public String simplify() {
        return toPoly().toString();
    }

}
