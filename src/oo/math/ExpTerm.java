package oo.math;

import java.math.BigInteger;

public class ExpTerm implements Arithmetic<ExpTerm, BigInteger> {

    private final Poly inner;

    public ExpTerm(Poly inner) {
        this.inner = inner;
    }

    @Override
    public ExpTerm copy() {
        return new ExpTerm(inner.copy());
    }

    public Poly getInner() {
        return inner;
    }

    /**
     * 指数项相乘：exp(poly1) * exp(poly2) = exp(poly1 + poly2)
     *
     * @param expTerm 相乘的expTerm
     * @return 乘积的新ExpTerm
     */
    @Override
    public ExpTerm multiply(ExpTerm expTerm) {
        if (expTerm == null) {
            return copy();
        }
        return new ExpTerm(inner.add(expTerm.inner));
    }

    /**
     * 指数项幂：exp(poly)^pow = exp(poly * pow)
     *
     * @param power 乘方次数
     * @return 乘方后的新ExpTerm
     */
    @Override
    public ExpTerm pow(BigInteger power) {
        return new ExpTerm(inner.multiply(Poly.constant(power)));
    }

    @Override
    public ExpTerm add(ExpTerm other) {
        throw new ArithmeticException("ExpTerm does not support addition");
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
        return this.inner.equals(other.inner);
    }

    @Override
    public int hashCode() {
        return inner.hashCode();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("exp(");
        if (inner.needParentheses()) {
            sb.append("(").append(inner).append(")");
        } else {
            sb.append(inner);
        }
        sb.append(")");
        return sb.toString();
    }

}
