package oo.math;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * pureTerms: map(exp -> coeff)，表示不含exp的、只由形如a*x^n的项构成的多项式
 * mixedTerm: coeff * x^pow * exp(poly)，其中exp(poly)可以是纯exp项，也可以是混合项
 */
public class Poly implements Arithmetic<Poly, Integer> {

    private final Map<BigInteger, BigInteger> pureTerms;
    private final List<MixedTerm> mixedTerms;

    public Poly() {
        this.pureTerms = new TreeMap<>(Comparator.reverseOrder());
        this.mixedTerms = new ArrayList<>();
    }

    public static Poly constant(BigInteger value) {
        Poly poly = new Poly();
        poly.pureTerms.put(BigInteger.ZERO, value);
        return poly;
    }

    public static Poly variable(BigInteger exponent) {
        Poly poly = new Poly();
        poly.pureTerms.put(exponent, BigInteger.ONE);
        return poly;
    }

    public static Poly one() {
        return constant(BigInteger.ONE);
    }

    /**
     * 与形如coeff*x^exponent的纯单项式相加，其中coeff和exponent可以为0，
     * 如果可以合并同类项，则合并，否则创建新项
     *
     * @param exponent 纯单项式的指数
     * @param coeff    纯单项式的系数
     */
    public void addPureTerm(BigInteger exponent, BigInteger coeff) {
        if (coeff.equals(BigInteger.ZERO)) {
            return;
        }
        pureTerms.put(exponent, pureTerms.getOrDefault(exponent, BigInteger.ZERO).add(coeff));
    }

    private static boolean isNonZero(BigInteger coefficient) {
        return !coefficient.equals(BigInteger.ZERO);
    }

    /**
     * 获得所有非零纯项（即系数非零）
     *
     * @return 所有非零纯项
     */
    private Map<BigInteger, BigInteger> getNonZeroPureTerms() {
        Map<BigInteger, BigInteger> nonZeroPure = new TreeMap<>(Comparator.reverseOrder());
        for (Map.Entry<BigInteger, BigInteger> entry : pureTerms.entrySet()) {
            if (isNonZero(entry.getValue())) {
                nonZeroPure.put(entry.getKey(), entry.getValue());
            }
        }
        return nonZeroPure;
    }

    /**
     * 获得所有非零混合项（即系数非零）
     *
     * @return 所有非零混合项
     */
    private List<MixedTerm> getNonZeroMixedTerms() {
        List<MixedTerm> nonZeroMixed = new ArrayList<>();
        for (MixedTerm term : mixedTerms) {
            if (isNonZero(term.getCoeff())) {
                nonZeroMixed.add(term);
            }
        }
        return nonZeroMixed;
    }

    /**
     * 获得非零纯项与非零混合项总数
     *
     * @return 非零纯项与非零混合项总数
     */
    private int countNonZeroTerms() {
        int count = 0;
        for (Map.Entry<BigInteger, BigInteger> entry : pureTerms.entrySet()) {
            if (isNonZero(entry.getValue())) {
                count++;
            }
        }
        for (MixedTerm term : mixedTerms) {
            if (isNonZero(term.getCoeff())) {
                count++;
            }
        }
        return count;
    }

    /**
     * 与混合项相加，
     * 如果该项是纯项，则调用addPureTerm方法，否则检查是否可以与现有混合项合并，
     * 可以合并则合并，否则添加为新项
     *
     * @param term 相加的混合项
     */
    public void addMixedTerm(MixedTerm term) {
        if (term.isPure()) {
            addPureTerm(term.getPower(), term.getCoeff());
            return;
        }
        for (int i = 0; i < mixedTerms.size(); i++) {
            MixedTerm mt = mixedTerms.get(i);
            if (mt.structureEquals(term)) {
                mixedTerms.remove(i);
                mixedTerms.add(mt.add(term));
                return;
            }
        }
        mixedTerms.add(term);
    }

    /**
     * 与纯exp项相加: coeff * exp(inner)^exponent
     *
     * @param coeff    exp的系数
     * @param inner    exp的指数
     * @param exponent exp的乘方次数
     */
    public void addExpTerm(BigInteger coeff, Poly inner, BigInteger exponent) {
        addMixedTerm(MixedTerm.expOnly(coeff, inner, exponent));
    }

    public Poly add(Poly other) {
        Poly result = new Poly();

        // 合并多项式项
        result.pureTerms.putAll(this.pureTerms);
        for (Map.Entry<BigInteger, BigInteger> entry : other.pureTerms.entrySet()) {
            result.addPureTerm(entry.getKey(), entry.getValue());
        }

        // 合并混合项
        for (MixedTerm term : this.mixedTerms) {
            result.addMixedTerm(term.copy());
        }
        for (MixedTerm term : other.mixedTerms) {
            result.addMixedTerm(term.copy());
        }

        return result;
    }

    public Poly multiplyByScalar(BigInteger scalar) {
        Poly result = new Poly();

        // 每个纯项乘常数
        for (Map.Entry<BigInteger, BigInteger> entry : pureTerms.entrySet()) {
            result.pureTerms.put(entry.getKey(), entry.getValue().multiply(scalar));
        }

        // 每个混合项乘常数
        for (MixedTerm term : mixedTerms) {
            result.mixedTerms.add(term.multiplyByScalar(scalar));
        }

        return result;
    }

    @Override
    public Poly multiply(Poly other) {
        Poly result = new Poly();

        // 纯多项式 * 纯多项式
        for (Map.Entry<BigInteger, BigInteger> e1 : this.pureTerms.entrySet()) {
            for (Map.Entry<BigInteger, BigInteger> e2 : other.pureTerms.entrySet()) {
                BigInteger exp = e1.getKey().add(e2.getKey()); // 指数相加
                BigInteger coeff = e1.getValue().multiply(e2.getValue()); // 系数相乘
                result.addPureTerm(exp, coeff);
            }
        }

        // 多项式 * 混合项
        // a*x^n * (coeff * x^pow * exp(poly)) = (a*coeff) * x^(n+pow) * exp(poly)，
        for (Map.Entry<BigInteger, BigInteger> pureTerm : this.pureTerms.entrySet()) {
            for (MixedTerm mixedTerm : other.mixedTerms) {
                result.addMixedTerm(
                    mixedTerm.multiplyByPureTerm(pureTerm.getValue(), pureTerm.getKey())
                );
            }
        }

        // 混合项 * 多项式
        for (MixedTerm mixedTerm : this.mixedTerms) {
            for (Map.Entry<BigInteger, BigInteger> pureEntry : other.pureTerms.entrySet()) {
                result.addMixedTerm(
                    mixedTerm.multiplyByPureTerm(pureEntry.getValue(), pureEntry.getKey())
                );
            }
        }

        // 混合项 * 混合项
        for (MixedTerm term1 : this.mixedTerms) {
            for (MixedTerm term2 : other.mixedTerms) {
                result.addMixedTerm(term1.multiply(term2));
            }
        }

        return result;
    }

    @Override
    public Poly pow(Integer n) {
        if (n == 0) { return Poly.one(); }
        if (n == 1) { return this; }

        // 单项式（只有一个非零项）直接算
        int nonZeroPureCount = 0;
        Map.Entry<BigInteger, BigInteger> singlePureTerm = null;
        for (Map.Entry<BigInteger, BigInteger> entry : pureTerms.entrySet()) {
            if (!entry.getValue().equals(BigInteger.ZERO)) {
                nonZeroPureCount++;
                singlePureTerm = entry;
            }
        }

        // 只有一个多项式项，没有混合项
        if (nonZeroPureCount == 1 && mixedTerms.isEmpty()) {
            Poly result = new Poly();
            BigInteger newExp = singlePureTerm.getKey().multiply(BigInteger.valueOf(n));
            BigInteger newCoeff = singlePureTerm.getValue().pow(n);
            result.addPureTerm(newExp, newCoeff);
            return result;
        }

        // 没有多项式项，只有一个混合项
        if (pureTerms.isEmpty() && mixedTerms.size() == 1) {
            Poly result = new Poly();
            result.mixedTerms.add(mixedTerms.get(0).pow(n));
            return result;
        }

        // 一般情况，逐次相乘
        Poly result = Poly.one();
        for (int i = 0; i < n; i++) {
            result = result.multiply(this);
        }
        return result;
    }

    /**
     * 多项式或唯一a*x^n (a≠1, n≠0)时有括号，
     * 仅有一个x和exp混合项时有括号，
     * 纯数、纯exp、纯x^n无括号
     *
     * @return 当该Poly处于exp之中时，若应该外加括号，返回true，否则false
     */
    public boolean needParentheses() {
        int cnt = countNonZeroTerms();
        return cnt > 1 ||
            (cnt == 1 &&
                !pureTerms.isEmpty() &&
                pureTerms.entrySet().stream().allMatch(
                    e -> !e.getKey().equals(BigInteger.ZERO)
                        && !e.getValue().equals(BigInteger.ONE))
            ) ||
            (cnt == 1 && mixedTerms.size() == 1 && !mixedTerms.get(0).getPower().equals(BigInteger.ZERO));
    }

    public boolean isZero() {
        return countNonZeroTerms() == 0;
    }

    public BigInteger gcdOfCoefficients() {
        BigInteger gcd = BigInteger.ZERO;
        for (Map.Entry<BigInteger, BigInteger> entry : pureTerms.entrySet()) {
            if (isNonZero(entry.getValue())) {
                BigInteger abs = entry.getValue().abs();
                gcd = gcd.equals(BigInteger.ZERO) ? abs : gcd.gcd(abs);
            }
        }
        for (MixedTerm term : mixedTerms) {
            if (isNonZero(term.getCoeff())) {
                BigInteger abs = term.getCoeff().abs();
                gcd = gcd.equals(BigInteger.ZERO) ? abs : gcd.gcd(abs);
            }
        }
        return gcd.equals(BigInteger.ZERO) ? BigInteger.ONE : gcd;
    }

    public Poly divideByScalar(BigInteger scalar) {
        Poly result = new Poly();
        for (Map.Entry<BigInteger, BigInteger> entry : pureTerms.entrySet()) {
            if (isNonZero(entry.getValue())) {
                result.addPureTerm(entry.getKey(), entry.getValue().divide(scalar));
            }
        }
        for (MixedTerm term : mixedTerms) {
            if (isNonZero(term.getCoeff())) {
                MixedTerm copy = term.copy();
                copy.setCoeff(copy.getCoeff().divide(scalar));
                result.addMixedTerm(copy);
            }
        }
        return result;
    }

    public Poly copy() {
        return this.multiplyByScalar(BigInteger.ONE);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) { return true; }
        if (!(obj instanceof Poly)) { return false; }
        Poly other = (Poly) obj;

        // 比较纯多项式项（只比较非零项）
        Map<BigInteger, BigInteger> thisNonZero = getNonZeroPureTerms();
        Map<BigInteger, BigInteger> otherNonZero = other.getNonZeroPureTerms();

        if (!thisNonZero.equals(otherNonZero)) {
            return false;
        }

        // 比较混合项
        List<MixedTerm> thisNonZeroMixed = getNonZeroMixedTerms();
        List<MixedTerm> otherNonZeroMixed = other.getNonZeroMixedTerms();

        if (thisNonZeroMixed.size() != otherNonZeroMixed.size()) {
            return false;
        }

        // 对混合项排序后比较
        Comparator<MixedTerm> mixedTermComparator = Comparator
            .comparing(MixedTerm::getPower)
            .thenComparing(MixedTerm::getCoeff)
            .thenComparing((a, b) -> {
                if (a.equals(b)) {
                    return 0;
                }
                ArrayList<Map.Entry<BigInteger, BigInteger>> pureTerms1 = new ArrayList<>(a.getExpTerm().getInner().getNonZeroPureTerms().entrySet());
                ArrayList<Map.Entry<BigInteger, BigInteger>> pureTerms2 = new ArrayList<>(b.getExpTerm().getInner().getNonZeroPureTerms().entrySet());
                for (int i = 0; i < pureTerms1.size(); i++) {
                    Map.Entry<BigInteger, BigInteger> term1 = pureTerms1.get(i);
                    Map.Entry<BigInteger, BigInteger> term2 = pureTerms2.get(i);
                    int cmp1 = term1.getKey().compareTo(term2.getKey());
                    if (cmp1 > 0) {
                        return 1;
                    } else if (cmp1 < 0) {
                        return -1;
                    } else {
                        int cmp2 = term1.getValue().compareTo(term2.getValue());
                        if (cmp2 != 0) {
                            return cmp2;
                        }
                    }
                }
                return 1;
            });

        thisNonZeroMixed.sort(mixedTermComparator);
        otherNonZeroMixed.sort(mixedTermComparator);

        for (int i = 0; i < thisNonZeroMixed.size(); i++) {
            if (!thisNonZeroMixed.get(i).equals(otherNonZeroMixed.get(i))) {
                return false;
            }
        }

        return true;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        List<Map.Entry<BigInteger, BigInteger>> nonZeroPureTerms =
            new ArrayList<>(getNonZeroPureTerms().entrySet());

        // 优化：如果第一项是负数，前提正项
        if (!nonZeroPureTerms.isEmpty() &&
            nonZeroPureTerms.get(0).getValue().compareTo(BigInteger.ZERO) < 0
        ) {
            for (int i = 1; i < nonZeroPureTerms.size(); i++) {
                if (nonZeroPureTerms.get(i).getValue().compareTo(BigInteger.ZERO) > 0) {
                    Map.Entry<BigInteger, BigInteger> temp = nonZeroPureTerms.get(0);
                    nonZeroPureTerms.set(0, nonZeroPureTerms.get(i));
                    nonZeroPureTerms.set(i, temp);
                    break;
                }
            }
        }

        // pure term
        for (Map.Entry<BigInteger, BigInteger> pureTerm : nonZeroPureTerms) {
            BigInteger coeff = pureTerm.getValue();
            BigInteger exp = pureTerm.getKey();

            if (!first && coeff.compareTo(BigInteger.ZERO) > 0) {
                sb.append("+");
            }
            first = false;

            if (exp.equals(BigInteger.ZERO)) {
                sb.append(coeff);
            } else {
                if (coeff.equals(BigInteger.ONE.negate())) {
                    sb.append("-");
                } else if (!coeff.equals(BigInteger.ONE)) {
                    sb.append(coeff).append("*");
                }
                sb.append("x");
                if (!exp.equals(BigInteger.ONE)) {
                    sb.append("^").append(exp);
                }
            }
        }

        // exp
        for (MixedTerm mixedTerm : mixedTerms) {
            if (!isNonZero(mixedTerm.getCoeff())) {
                continue;
            }
            if (!first && mixedTerm.getCoeff().compareTo(BigInteger.ZERO) > 0) {
                sb.append("+");
            }
            first = false;
            sb.append(mixedTerm);
        }

        return sb.length() == 0 ? "0" : sb.toString();
    }

}
