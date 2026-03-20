package oo.math;

import java.math.BigInteger;
import java.util.Objects;

// coeff * x^powerX * y^powerY * exp(poly)
public class MixedTerm implements Arithmetic<MixedTerm, Integer> {

    private final BigInteger coeff;
    private final BigInteger powerX;
    private final BigInteger powerY;
    private final ExpTerm expTerm;

    public MixedTerm(BigInteger coeff, BigInteger powerX, BigInteger powerY, ExpTerm expTerm) {
        this.coeff = coeff;
        this.powerX = powerX;
        this.powerY = powerY;
        this.expTerm = expTerm;
    }

    public static MixedTerm pure(BigInteger coeff, BigInteger powerX, BigInteger powerY) {
        return new MixedTerm(coeff, powerX, powerY, null);
    }

    public static MixedTerm expOnly(BigInteger coeff, Poly inner, BigInteger exponent) {
        return new MixedTerm(coeff, BigInteger.ZERO, BigInteger.ZERO, new ExpTerm(inner).pow(exponent));
    }

    public MixedTerm multiplyByPureTerm(BigInteger pureCoeff, BigInteger pureXPower, BigInteger pureYPower) {
        return new MixedTerm(
            coeff.multiply(pureCoeff),
            powerX.add(pureXPower),
            powerY.add(pureYPower),
            expTerm == null ? null : expTerm.copy()
        );
    }

    public MixedTerm multiplyByScalar(BigInteger scalar) {
        return new MixedTerm(
            coeff.multiply(scalar), powerX, powerY, expTerm == null ? null : expTerm.copy()
        );
    }

    @Override
    public MixedTerm multiply(MixedTerm other) {
        if (other == null) {
            return copy();
        }
        ExpTerm nextExp = mergeExp(expTerm, other.expTerm);
        return new MixedTerm(
            coeff.multiply(other.coeff),
            powerX.add(other.powerX),
            powerY.add(other.powerY),
            nextExp
        );
    }

    @Override
    public MixedTerm pow(Integer n) {
        return new MixedTerm(
            coeff.pow(n),
            powerX.multiply(BigInteger.valueOf(n)),
            powerY.multiply(BigInteger.valueOf(n)),
            expTerm == null ? null : expTerm.pow(BigInteger.valueOf(n))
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
            expTerm == null ? null : expTerm.copy()
        );
    }

    public boolean hasExpTerm() {
        return expTerm != null;
    }

    @Override
    public MixedTerm copy() {
        return new MixedTerm(coeff, powerX, powerY, expTerm == null ? null : expTerm.copy());
    }

    public boolean structureEquals(MixedTerm other) {
        if (other == null) {
            return false;
        }
        if (!powerX.equals(other.powerX) || !powerY.equals(other.powerY)) {
            return false;
        }
        if (expTerm == null && other.expTerm == null) {
            return true;
        }
        if (expTerm == null || other.expTerm == null) {
            return false;
        }
        return expTerm.equals(other.expTerm);
    }

    private ExpTerm mergeExp(ExpTerm left, ExpTerm right) {
        if (left == null && right == null) {
            return null;
        }
        if (left == null) {
            return right.copy();
        }
        return left.multiply(right);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        boolean hasVarOrExp =
            !powerX.equals(BigInteger.ZERO) || !powerY.equals(BigInteger.ZERO) || expTerm != null;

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
        String expPart = expTerm == null ? "" : expTerm.toString();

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
        return Objects.hash(coeff, powerX, powerY, expTerm);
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

    public ExpTerm getExpTerm() {
        return expTerm;
    }

}
