package oo.math;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 含有exp项的类多项式：
 * sum(coeff * x^a * y^b * exp(inner)).
 */
public class Poly implements Arithmetic<Poly, Integer> {

    private final List<MixedTerm> terms;

    public Poly() {
        this.terms = new ArrayList<>();
    }

    public static Poly constant(BigInteger value) {
        Poly poly = new Poly();
        if (!value.equals(BigInteger.ZERO)) {
            poly.addMixedTerm(MixedTerm.pure(value, BigInteger.ZERO, BigInteger.ZERO));
        }
        return poly;
    }

    public static Poly variable(char variable, BigInteger exponent) {
        Poly poly = new Poly();
        if (variable == 'x') {
            poly.addMixedTerm(MixedTerm.pure(BigInteger.ONE, exponent, BigInteger.ZERO));
        } else if (variable == 'y') {
            poly.addMixedTerm(MixedTerm.pure(BigInteger.ONE, BigInteger.ZERO, exponent));
        } else {
            throw new IllegalArgumentException("Unsupported variable: " + variable);
        }
        return poly;
    }

    public static Poly one() {
        return constant(BigInteger.ONE);
    }

    public static Poly exp(Poly inner, BigInteger exponent) {
        Poly poly = new Poly();
        poly.addExpTerm(BigInteger.ONE, inner, exponent);
        return poly;
    }

    public static Poly singleTerm(MixedTerm term) {
        Poly poly = new Poly();
        poly.addMixedTerm(term);
        return poly;
    }

    public void addMixedTerm(MixedTerm term) {
        if (term == null || term.getCoeff().equals(BigInteger.ZERO)) {
            return;
        }
        for (int i = 0; i < terms.size(); i++) {
            MixedTerm current = terms.get(i);
            if (current.structureEquals(term)) {
                MixedTerm merged = current.add(term);
                if (merged.getCoeff().equals(BigInteger.ZERO)) {
                    terms.remove(i);
                } else {
                    terms.set(i, merged);
                }
                return;
            }
        }
        terms.add(term.copy());
    }

    public void addExpTerm(BigInteger coeff, Poly inner, BigInteger exponent) {
        if (coeff.equals(BigInteger.ZERO)) {
            return;
        }
        if (exponent.equals(BigInteger.ZERO) || inner.isZero()) {
            addMixedTerm(MixedTerm.pure(coeff, BigInteger.ZERO, BigInteger.ZERO));
            return;
        }
        addMixedTerm(MixedTerm.expOnly(coeff, inner, exponent));
    }

    @Override
    public Poly add(Poly other) {
        Poly result = this.copy();
        for (MixedTerm term : other.terms) {
            result.addMixedTerm(term);
        }
        return result;
    }

    public Poly multiplyByScalar(BigInteger scalar) {
        if (scalar.equals(BigInteger.ZERO)) {
            return new Poly();
        }
        Poly result = new Poly();
        for (MixedTerm term : terms) {
            result.addMixedTerm(term.multiplyByScalar(scalar));
        }
        return result;
    }

    @Override
    public Poly multiply(Poly other) {
        Poly result = new Poly();
        for (MixedTerm left : terms) {
            for (MixedTerm right : other.terms) {
                result.addMixedTerm(left.multiply(right));
            }
        }
        return result;
    }

    @Override
    public Poly pow(Integer n) {
        if (n < 0) {
            throw new IllegalArgumentException("Negative exponent is not supported");
        }
        if (n == 0) {
            return one();
        }
        if (n == 1) {
            return copy();
        }

        if (terms.size() == 1) {
            return singleTerm(terms.get(0).pow(n));
        }

        Poly result = one();
        for (int i = 0; i < n; i++) {
            result = result.multiply(this);
        }
        return result;
    }

    public Poly partialDerivativeX() {
        return partialDerivative(true);
    }

    public Poly partialDerivativeY() {
        return partialDerivative(false);
    }

    private Poly partialDerivative(boolean byX) {
        Poly result = new Poly();
        for (MixedTerm term : terms) {
            BigInteger power = byX ? term.getPowerX() : term.getPowerY();

            if (power.compareTo(BigInteger.ZERO) > 0) {
                BigInteger newCoeff = term.getCoeff().multiply(power);
                BigInteger newX = term.getPowerX();
                BigInteger newY = term.getPowerY();
                if (byX) {
                    newX = newX.subtract(BigInteger.ONE);
                } else {
                    newY = newY.subtract(BigInteger.ONE);
                }
                result.addMixedTerm(new MixedTerm(newCoeff, newX, newY, term.getExpTerm()));
            }

            if (term.getExpTerm() != null) {
                Poly termAsPoly = Poly.singleTerm(term);
                Poly innerDerivative = byX
                    ? term.getExpTerm().getInner().partialDerivativeX()
                    : term.getExpTerm().getInner().partialDerivativeY();
                if (!innerDerivative.isZero()) {
                    result = result.add(termAsPoly.multiply(innerDerivative));
                }
            }
        }
        return result;
    }

    public boolean needParentheses() {
        int count = terms.size();
        if (count == 0) {
            return false;
        }
        if (count > 1) {
            return true;
        }
        MixedTerm term = terms.get(0);

        if (!term.hasExpTerm()) {
            if (term.getPowerX().equals(BigInteger.ZERO) && term.getPowerY().equals(BigInteger.ZERO)) {
                return false; // pure constant
            }
            if (!term.getCoeff().equals(BigInteger.ONE)) {
                return true;
            }
            int varCount = 0;
            if (term.getPowerX().compareTo(BigInteger.ZERO) > 0) {
                varCount++;
            }
            if (term.getPowerY().compareTo(BigInteger.ZERO) > 0) {
                varCount++;
            }
            return varCount != 1;
        }

        return !(term.getCoeff().equals(BigInteger.ONE)
            && term.getPowerX().equals(BigInteger.ZERO)
            && term.getPowerY().equals(BigInteger.ZERO));
    }

    public boolean isZero() {
        return terms.isEmpty();
    }

    @Override
    public Poly copy() {
        Poly copy = new Poly();
        for (MixedTerm term : terms) {
            copy.addMixedTerm(term);
        }
        return copy;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Poly)) {
            return false;
        }
        Poly other = (Poly) obj;
        return this.add(other.multiplyByScalar(BigInteger.valueOf(-1))).isZero();
    }

    @Override
    public int hashCode() {
        return terms.hashCode();
    }

    @Override
    public String toString() {
        if (terms.isEmpty()) {
            return "0";
        }

        List<MixedTerm> ordered = new ArrayList<>();
        for (MixedTerm term : terms) {
            if (!term.getCoeff().equals(BigInteger.ZERO)) {
                ordered.add(term);
            }
        }
        ordered.sort(new TermComparator());

        StringBuilder sb = new StringBuilder();
        for (MixedTerm term : ordered) {
            String termString = term.toString();
            if (sb.length() == 0) {
                sb.append(termString);
            } else if (termString.startsWith("-")) {
                sb.append(termString);
            } else {
                sb.append("+").append(termString);
            }
        }
        return sb.length() == 0 ? "0" : sb.toString();
    }

    private static final class TermComparator implements Comparator<MixedTerm> {

        @Override
        public int compare(MixedTerm a, MixedTerm b) {
            if (a.hasExpTerm() != b.hasExpTerm()) {
                return a.hasExpTerm() ? 1 : -1;
            }

            int cmp = b.getPowerX().compareTo(a.getPowerX());
            if (cmp != 0) {
                return cmp;
            }

            cmp = b.getPowerY().compareTo(a.getPowerY());
            if (cmp != 0) {
                return cmp;
            }

            if (a.hasExpTerm()) {
                cmp = a.getExpTerm().toString().compareTo(b.getExpTerm().toString());
                if (cmp != 0) {
                    return cmp;
                }
            }

            return b.getCoeff().abs().compareTo(a.getCoeff().abs());
        }

    }

}
