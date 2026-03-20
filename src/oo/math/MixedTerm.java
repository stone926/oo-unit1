package oo.math;

import java.math.BigInteger;
import java.util.Objects;

// coeff * x^powerX * y^powerY * exp(poly)
public class MixedTerm implements Arithmetic<MixedTerm, Integer> {

    private final BigInteger coeff;
    private final BigInteger powerX;
    private final BigInteger powerY;
    private final Poly expInner;

    public MixedTerm(BigInteger coeff, BigInteger powerX, BigInteger powerY, Poly expInner) {
        this.coeff = coeff;
        this.powerX = powerX;
        this.powerY = powerY;
        this.expInner = expInner == null ? null : expInner.copy();
    }

    public static MixedTerm pure(BigInteger coeff, BigInteger powerX, BigInteger powerY) {
        return new MixedTerm(coeff, powerX, powerY, null);
    }

    public static MixedTerm expOnly(BigInteger coeff, Poly inner, BigInteger exponent) {
        Poly scaledInner = inner.multiply(Poly.constant(exponent));
        return new MixedTerm(coeff, BigInteger.ZERO, BigInteger.ZERO, scaledInner);
    }

    public MixedTerm multiplyByPureTerm(BigInteger pureCoeff, BigInteger pureXPower, BigInteger pureYPower) {
        return new MixedTerm(
            coeff.multiply(pureCoeff),
            powerX.add(pureXPower),
            powerY.add(pureYPower),
            expInner
        );
    }

    public MixedTerm multiplyByScalar(BigInteger scalar) {
        return new MixedTerm(
            coeff.multiply(scalar), powerX, powerY, expInner
        );
    }

    @Override
    public MixedTerm multiply(MixedTerm other) {
        if (other == null) {
            return copy();
        }
        Poly nextExpInner = mergeExpInner(expInner, other.expInner);
        return new MixedTerm(
            coeff.multiply(other.coeff),
            powerX.add(other.powerX),
            powerY.add(other.powerY),
            nextExpInner
        );
    }

    @Override
    public MixedTerm pow(Integer n) {
        BigInteger bigN = BigInteger.valueOf(n);
        return new MixedTerm(
            coeff.pow(n),
            powerX.multiply(bigN),
            powerY.multiply(bigN),
            expInner == null ? null : expInner.multiply(Poly.constant(bigN))
        );
    }

    @Override
    public MixedTerm add(MixedTerm other) {
        if (!structureEquals(other)) {
            throw new ArithmeticException("Cannot add MixedTerms with different structures");
        }
        return new MixedTerm(
            coeff.add(other.coeff),
            powerX,
            powerY,
            expInner
        );
    }

    public boolean hasExpTerm() {
        return expInner != null;
    }

    @Override
    public MixedTerm copy() {
        return new MixedTerm(coeff, powerX, powerY, expInner);
    }

    public boolean structureEquals(MixedTerm other) {
        if (other == null) {
            return false;
        }
        if (!powerX.equals(other.powerX) || !powerY.equals(other.powerY)) {
            return false;
        }
        if (expInner == null && other.expInner == null) {
            return true;
        }
        if (expInner == null || other.expInner == null) {
            return false;
        }
        return expInner.equals(other.expInner);
    }

    private Poly mergeExpInner(Poly left, Poly right) {
        if (left == null && right == null) {
            return null;
        }
        if (left == null) {
            return right.copy();
        }
        if (right == null) {
            return left.copy();
        }
        return left.add(right);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        boolean hasVarOrExp =
            !powerX.equals(BigInteger.ZERO) || !powerY.equals(BigInteger.ZERO) || expInner != null;

        if (coeff.signum() < 0) {
            sb.append("-");
        }
        BigInteger absCoeff = coeff.abs();
        boolean printCoeff = !absCoeff.equals(BigInteger.ONE) || !hasVarOrExp;
        if (printCoeff) {
            sb.append(absCoeff);
        }

        String partX = buildVariablePart("x", powerX);
        String partY = buildVariablePart("y", powerY);
        String expPart = expInner == null ? "" : buildExpPart();

        if (!partX.isEmpty()) {
            appendFactor(sb, partX);
        }
        if (!partY.isEmpty()) {
            appendFactor(sb, partY);
        }
        if (!expPart.isEmpty()) {
            appendFactor(sb, expPart);
        }

        return sb.toString();
    }

    private String buildVariablePart(String variable, BigInteger power) {
        if (power.equals(BigInteger.ZERO)) {
            return "";
        }
        if (power.equals(BigInteger.ONE)) {
            return variable;
        }
        return variable + "^" + power;
    }

    private String buildExpPart() {
        StringBuilder sb = new StringBuilder();
        sb.append("exp(");
        if (expInner.needParentheses()) {
            sb.append("(").append(expInner).append(")");
        } else {
            sb.append(expInner);
        }
        sb.append(")");
        return sb.toString();
    }

    private void appendFactor(StringBuilder sb, String factor) {
        if (factor.isEmpty()) {
            return;
        }
        if (sb.length() == 0 || "-".contentEquals(sb)) {
            sb.append(factor);
            return;
        }
        sb.append("*").append(factor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(coeff, powerX, powerY, expInner);
    }

    public BigInteger getCoeff() {
        return coeff;
    }

    public BigInteger getPowerX() {
        return powerX;
    }

    public BigInteger getPowerY() {
        return powerY;
    }

    public Poly getExpInner() {
        return expInner;
    }

    public String getExpPartString() {
        return expInner == null ? "" : buildExpPart();
    }

}
