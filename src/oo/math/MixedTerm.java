package oo.math;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

// 混合： coeff * x^power * exp(poly1)^exp1 * exp(poly2)^exp2 * ...
// TODO: 去掉expTerms的List，直接全部乘到一起
public class MixedTerm {

    private BigInteger coeff;
    private BigInteger power;
    private List<ExpTerm> expTerms;

    public MixedTerm(BigInteger coeff, BigInteger power) {
        this.setCoeff(coeff);
        this.setPower(power);
        this.setExpTerms(new ArrayList<>());
    }

    public MixedTerm copy() {
        MixedTerm copy = new MixedTerm(getCoeff(), getPower());
        copy.mergeExpTermsFrom(this.expTerms);
        return copy;
    }

    public static MixedTerm expOnlyTerm(BigInteger coeff, Poly inner, BigInteger exponent) {
        MixedTerm term = new MixedTerm(coeff, BigInteger.ZERO);
        term.addExpTerm(inner, exponent);
        return term;
    }

    public MixedTerm multiplyByPureTerm(BigInteger coefficient, BigInteger power) {
        MixedTerm newTerm = new MixedTerm(
            this.coeff.multiply(coefficient),
            this.power.add(power)
        );
        newTerm.mergeExpTermsFrom(this.expTerms);
        return newTerm;
    }

    public MixedTerm multiply(MixedTerm other) {
        MixedTerm newTerm = new MixedTerm(
            this.coeff.multiply(other.coeff),
            this.power.add(other.power)
        );
        newTerm.mergeExpTermsFrom(this.expTerms);
        newTerm.mergeExpTermsFrom(other.expTerms);
        return newTerm;
    }

    public MixedTerm pow(int n) {
        BigInteger exponentMultiplier = BigInteger.valueOf(n);
        MixedTerm newTerm = new MixedTerm(
            this.coeff.pow(n),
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
            expTerms.add(new ExpTerm(combined, BigInteger.ONE));
        }
    }

    public BigInteger getCoeff() {
        return coeff;
    }

    public void setCoeff(BigInteger coeff) {
        this.coeff = coeff;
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

    /**
     * 判断是否没有exp项
     * @return 若没有exp，返回true，否则false
     */
    public boolean isPure() {
        return expTerms.isEmpty();
    }

    /**
     * 忽略coeff，比较x^n部分和全体exp是否相同
     * @param other 待比较的MixedTerm
     * @return 忽略coeff时，若相同，返回true，否则false
     */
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

        if (!this.coeff.equals(other.coeff)) {
            return false;
        }
        return structureEquals(other);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        if (coeff.equals(BigInteger.ONE.negate())) {
            sb.append("-");
        } else if (!coeff.equals(BigInteger.ONE)) {
            sb.append(coeff).append("*");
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
