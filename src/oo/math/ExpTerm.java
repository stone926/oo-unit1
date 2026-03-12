package oo.math;

import java.math.BigInteger;

public class ExpTerm {

    private String innerPoly;
    private BigInteger exponent;
    private boolean needsParentheses;

    public ExpTerm(String innerPoly, BigInteger exponent, boolean needsParentheses) {
        this.setInnerPoly(innerPoly);
        this.setExponent(exponent);
        this.setNeedsParentheses(needsParentheses);
    }

    public ExpTerm copy() {
        return new ExpTerm(innerPoly, exponent, needsParentheses);
    }

    public String getInnerPoly() {
        return innerPoly;
    }

    public void setInnerPoly(String innerPoly) {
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

}

