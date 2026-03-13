package oo.math;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

// 混合： coeff * x^power * exp(poly1)^exp1 * exp(poly2)^exp2 * ...
public class MixedTerm {

    private BigInteger coefficient;
    private BigInteger power;
    private List<ExpTerm> expTerms;

    public MixedTerm(BigInteger coefficient, BigInteger power) {
        this.setCoefficient(coefficient);
        this.setPower(power);
        this.setExpTerms(new ArrayList<>());
    }

    public MixedTerm copy() {
        MixedTerm copy = new MixedTerm(getCoefficient(), getPower());
        copy.mergeExpTermsFrom(this.expTerms);
        return copy;
    }

    public static MixedTerm expOnlyTerm(
        BigInteger coefficient,
        Poly innerPoly,
        BigInteger exponent
    ) {
        MixedTerm term = new MixedTerm(coefficient, BigInteger.ZERO);
        term.addExpTerm(innerPoly, exponent);
        return term;
    }

    public MixedTerm multiplyByPureTerm(BigInteger coefficient, BigInteger power) {
        MixedTerm newTerm = new MixedTerm(
            this.coefficient.multiply(coefficient),
            this.power.add(power)
        );
        newTerm.mergeExpTermsFrom(this.expTerms);
        return newTerm;
    }

    public MixedTerm multiply(MixedTerm other) {
        MixedTerm newTerm = new MixedTerm(
            this.coefficient.multiply(other.coefficient),
            this.power.add(other.power)
        );
        newTerm.mergeExpTermsFrom(this.expTerms);
        newTerm.mergeExpTermsFrom(other.expTerms);
        return newTerm;
    }

    public MixedTerm pow(int n) {
        BigInteger exponentMultiplier = BigInteger.valueOf(n);
        MixedTerm newTerm = new MixedTerm(
            this.coefficient.pow(n),
            this.power.multiply(exponentMultiplier)
        );
        for (ExpTerm expTerm : this.expTerms) {
            newTerm.addExpTerm(
                expTerm.getInnerPoly(),
                expTerm.getExponent().multiply(exponentMultiplier)
            );
        }
        return newTerm;
    }

    public void addExpTerm(Poly innerPoly, BigInteger exponent) {
        if (exponent.equals(BigInteger.ZERO)) {
            return;
        }
        Poly combined = getCombinedExpInner();
        Poly scaled = innerPoly.multiplyByScalar(exponent);
        if (combined == null) {
            combined = scaled;
        } else {
            combined = combined.add(scaled);
        }
        expTerms.clear();
        if (!combined.isZero()) {
            expTerms.add(new ExpTerm(combined, BigInteger.ONE, combined.isPolynomial()));
        }
    }

    public BigInteger getCoefficient() {
        return coefficient;
    }

    public void setCoefficient(BigInteger coefficient) {
        this.coefficient = coefficient;
    }

    public BigInteger getPower() {
        return power;
    }

    public void setPower(BigInteger power) {
        this.power = power;
    }

    public int getExpTermCount() {
        return expTerms.size();
    }

    public void setExpTerms(List<ExpTerm> expTerms) {
        this.expTerms = expTerms;
    }

    public boolean isPure() {
        return expTerms.isEmpty();
    }

    public boolean structureEquals(MixedTerm other) {
        if (!this.power.equals(other.power)) {
            return false;
        }
        if (this.expTerms.size() != other.expTerms.size()) {
            return false;
        }

        List<ExpTerm> sortedThis = ExpTerm.sortedCopy(this.expTerms);
        List<ExpTerm> sortedOther = ExpTerm.sortedCopy(other.expTerms);

        for (int i = 0; i < sortedThis.size(); i++) {
            if (!sortedThis.get(i).equals(sortedOther.get(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof MixedTerm)) {
            return false;
        }
        MixedTerm other = (MixedTerm) obj;

        if (!this.coefficient.equals(other.coefficient)) {
            return false;
        }
        return structureEquals(other);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        if (coefficient.equals(BigInteger.ONE.negate())) {
            sb.append("-");
        } else if (!coefficient.equals(BigInteger.ONE)) {
            sb.append(coefficient).append("*");
        }

        if (!power.equals(BigInteger.ZERO)) {
            sb.append("x");
            if (!power.equals(BigInteger.ONE)) {
                sb.append("^").append(power);
            }
            String expStr = buildOptimizedExpString();
            if (!expStr.isEmpty()) {
                sb.append("*");
            }
            sb.append(expStr);
            return sb.toString();
        }
        String expStr = buildOptimizedExpString();
        if (expStr.isEmpty() && sb.length() > 0 && sb.charAt(sb.length() - 1) == '*') {
            sb.deleteCharAt(sb.length() - 1);
        }
        sb.append(expStr);
        if (expStr.isEmpty() && sb.length() == 1 && sb.charAt(0) == '-') {
            sb.append("1");
        }
        return sb.toString();
    }

    private void mergeExpTermsFrom(List<ExpTerm> source) {
        for (ExpTerm expTerm : source) {
            addExpTerm(expTerm.getInnerPoly(), expTerm.getExponent());
        }
    }

    private Poly getCombinedExpInner() {
        Poly combined = null;
        for (ExpTerm expTerm : expTerms) {
            Poly scaled = expTerm.getInnerPoly().multiplyByScalar(expTerm.getExponent());
            if (combined == null) {
                combined = scaled;
            } else {
                combined = combined.add(scaled);
            }
        }
        return combined;
    }

    private String buildOptimizedExpString() {
        Poly combined = getCombinedExpInner();
        if (combined == null || combined.isZero()) {
            return "";
        }
        String best = ExpTerm.format(combined, BigInteger.ONE);
        int bestLen = best.length();

        BigInteger gcd = combined.gcdOfCoefficients();
        if (gcd.compareTo(BigInteger.ONE) <= 0) {
            return best;
        }

        for (BigInteger divisor : Divisors.of(gcd)) {
            if (divisor.equals(BigInteger.ONE)) {
                continue;
            }
            Poly reduced = combined.divideByScalar(divisor);
            String candidate = ExpTerm.format(reduced, divisor);
            int candidateLen = candidate.length();
            if (candidateLen < bestLen) {
                best = candidate;
                bestLen = candidateLen;
            }
        }
        return best;
    }

}
