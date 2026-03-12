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
        this.setExpFactors(new ArrayList<>());
    }

    public MixedTerm copy() {
        MixedTerm copy = new MixedTerm(getCoefficient(), getPower());
        for (ExpTerm et : getExpFactors()) {
            copy.getExpFactors().add(new ExpTerm(
                et.getInnerPoly(), et.getExponent(), et.isNeedsParentheses()
            ));
        }
        return copy;
    }

    public void addExpTerm(String innerPoly, BigInteger exponent, boolean needsParentheses) {
        for (ExpTerm et : getExpFactors()) {
            if (et.getInnerPoly().equals(innerPoly)) {
                et.setExponent(et.getExponent().add(exponent));
                return;
            }
        }
        getExpFactors().add(new ExpTerm(innerPoly, exponent, needsParentheses));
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

    public List<ExpTerm> getExpFactors() {
        return expTerms;
    }

    public void setExpFactors(List<ExpTerm> expTerms) {
        this.expTerms = expTerms;
    }

    public boolean structureEquals(MixedTerm other) {
        if (!this.power.equals(other.power)) {
            return false;
        }
        if (this.expTerms.size() != other.expTerms.size()) {
            return false;
        }

        List<ExpTerm> sortedThis = Poly.getSortedExpTerms(this.expTerms);
        List<ExpTerm> sortedOther = Poly.getSortedExpTerms(other.expTerms);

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
            if (!expTerms.isEmpty()) {
                sb.append("*");
            }
        }

        List<ExpTerm> sortedExpTerms = Poly.getSortedExpTerms(expTerms);
        for (int i = 0; i < sortedExpTerms.size(); i++) {
            if (i > 0) {
                sb.append("*");
            }
            sb.append(sortedExpTerms.get(i));
        }

        return sb.toString();
    }

}

