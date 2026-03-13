package oo.math;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ExpTerm {

    private Poly innerPoly;
    private BigInteger exponent;
    private boolean needsParentheses;

    public ExpTerm(Poly innerPoly, BigInteger exponent, boolean needsParentheses) {
        this.setInnerPoly(innerPoly);
        this.setExponent(exponent);
        this.setNeedsParentheses(needsParentheses);
    }

    public static List<ExpTerm> sortedCopy(List<ExpTerm> expTerms) {
        List<ExpTerm> sorted = new ArrayList<>(expTerms);
        sorted.sort(Comparator.comparing(et -> et.getInnerPoly().toString()));
        return sorted;
    }

    public Poly getInnerPoly() {
        return innerPoly;
    }

    public void setInnerPoly(Poly innerPoly) {
        this.innerPoly = innerPoly;
    }

    public BigInteger getExponent() {
        return exponent;
    }

    public void setExponent(BigInteger exponent) {
        this.exponent = exponent;
    }

    public boolean isNeedsParentheses() {
        return needsParentheses;
    }

    public void setNeedsParentheses(boolean needsParentheses) {
        this.needsParentheses = needsParentheses;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ExpTerm)) {
            return false;
        }
        ExpTerm other = (ExpTerm) obj;

        return this.innerPoly.equals(other.innerPoly) && this.exponent.equals(other.exponent);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("exp(");
        if (needsParentheses) {
            sb.append("(").append(innerPoly).append(")");
        } else {
            sb.append(innerPoly);
        }
        sb.append(")");
        if (!exponent.equals(BigInteger.ONE)) {
            sb.append("^").append(exponent);
        }
        return sb.toString();
    }

    public static String format(Poly inner, BigInteger exponent) {
        boolean needsParentheses = inner.isPolynomial();
        String innerStr = inner.toString();
        StringBuilder sb = new StringBuilder();
        sb.append("exp(");
        if (needsParentheses) {
            sb.append("(").append(innerStr).append(")");
        } else {
            sb.append(innerStr);
        }
        sb.append(")");
        if (!exponent.equals(BigInteger.ONE)) {
            sb.append("^").append(exponent);
        }
        return sb.toString();
    }

}

