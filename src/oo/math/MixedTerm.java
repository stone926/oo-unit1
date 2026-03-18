package oo.math;

import java.math.BigInteger;

// 混合： coeff * x^pow * exp(poly)
// TODO: 去掉expTerms的List，直接全部乘到一起
public class MixedTerm implements Arithmetic<MixedTerm, Integer> {

    private BigInteger coeff;
    private final BigInteger power;
    private final ExpTerm expTerm;

    public MixedTerm(BigInteger coeff, BigInteger power, ExpTerm expTerm) {
        this.coeff = coeff;
        this.power = power;
        this.expTerm = expTerm;
    }

    public MixedTerm copy() {
        return new MixedTerm(coeff, power, expTerm == null ? null : expTerm.copy());
    }

    /**
     * 构造一个纯exp项的混合项： coeff * exp(poly)^exponent
     *
     * @param coeff    exp项的系数
     * @param inner    exp项的指数
     * @param exponent exp项的乘方次数
     * @return 乘方运算过后的新混合项
     */
    public static MixedTerm expOnly(BigInteger coeff, Poly inner, BigInteger exponent) {
        return new MixedTerm(coeff, BigInteger.ZERO, new ExpTerm(inner).pow(exponent));
    }

    /**
     * coeff1 * x^power1 * exp(poly) * (coeff2 * x^power2) =
     * (coeff1 * coeff2) * x^(power1 + power2) * exp(poly)
     *
     * @param coeff x的系数
     * @param power x的指数
     * @return 相乘后的新混合项
     */
    public MixedTerm multiplyByPureTerm(BigInteger coeff, BigInteger power) {
        return new MixedTerm(
            this.coeff.multiply(coeff), // 系数相乘
            this.power.add(power),      // 指数相加
            this.expTerm
        );
    }

    public MixedTerm multiplyByScalar(BigInteger scalar) {
        return new MixedTerm(
            this.coeff.multiply(scalar),
            this.power,
            this.expTerm
        );
    }

    /**
     * (coeff1 * x^power1 * exp(poly1)) * (coeff2 * x^power2 * exp(poly2))，
     * coeff相乘，power相加，exp相乘（poly相加）
     *
     * @param other 相乘的混合项
     * @return 相乘后的新混合项
     */
    public MixedTerm multiply(MixedTerm other) {
        if (other == null) {
            return copy();
        }
        return new MixedTerm(
            coeff.multiply(other.coeff),
            power.add(other.power),
            expTerm == null ? null : expTerm.multiply(other.expTerm)
        );
    }

    /**
     * (coeff * x^pow * exp(poly))^n，coeff^n，pow*n，exp^n（poly*n）
     *
     * @param n 乘方次数
     * @return 乘方后的新混合项
     */
    public MixedTerm pow(Integer n) {
        return new MixedTerm(
            coeff.pow(n),
            power.multiply(BigInteger.valueOf(n)),
            expTerm == null ? null : expTerm.pow(BigInteger.valueOf(n))
        );
    }

    @Override
    public MixedTerm add(MixedTerm other) {
        if (!this.structureEquals(other)) {
            throw new ArithmeticException("Cannot add MixedTerms with different structures");
        }
        return new MixedTerm(
            coeff.add(other.coeff), power,
            expTerm == null ? null : expTerm.copy()
        );
    }

    /**
     * 判断是否没有exp项
     *
     * @return 若没有exp，返回true，否则false
     */
    public boolean isPure() {
        return expTerm == null;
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

    public ExpTerm getExpTerm() {
        return expTerm;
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
        return this.structureEquals(other) && expTerm.equals(other.expTerm);
    }

    /**
     * 判断结构是否相同：power和expTerm相同（coeff可以不同）
     *
     * @param other 要比较结构的对象
     * @return 非coeff部分是否相同
     */
    public boolean structureEquals(MixedTerm other) {
        if (other == null) {
            return false;
        }
        if (this == other) {
            return true;
        }
        if (!this.power.equals(other.power)) {
            return false;
        }
        if (this.expTerm == null && other.expTerm == null) {
            return true;
        }
        if (this.expTerm == null || other.expTerm == null) {
            return false;
        }
        return this.expTerm.equals(other.expTerm);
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

    private String buildOptimizedExpString() {
        return expTerm == null ? "" : expTerm.toString();
    }

}
