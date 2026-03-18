package oo.math;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Poly {

    // map: exponent -> coefficient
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

    public void addPureTerm(BigInteger exponent, BigInteger coefficient) {
        pureTerms.put(exponent, pureTerms.getOrDefault(exponent, BigInteger.ZERO).add(coefficient));
    }

    private static boolean isNonZero(BigInteger coefficient) {
        return !coefficient.equals(BigInteger.ZERO);
    }

    private List<Map.Entry<BigInteger, BigInteger>> getNonZeroPureTerms() {
        List<Map.Entry<BigInteger, BigInteger>> nonZeroPure = new ArrayList<>();
        for (Map.Entry<BigInteger, BigInteger> entry : pureTerms.entrySet()) {
            if (isNonZero(entry.getValue())) {
                nonZeroPure.add(entry);
            }
        }
        return nonZeroPure;
    }

    private List<MixedTerm> getNonZeroMixedTerms() {
        List<MixedTerm> nonZeroMixed = new ArrayList<>();
        for (MixedTerm term : mixedTerms) {
            if (isNonZero(term.getCoeff())) {
                nonZeroMixed.add(term);
            }
        }
        return nonZeroMixed;
    }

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

    public void addMixedTerm(MixedTerm term) {
        if (term.isPure()) {
            addPureTerm(term.getPower(), term.getCoeff());
            return;
        }
        for (MixedTerm mt : mixedTerms) {
            if (mt.structureEquals(term)) {
                mt.setCoeff(mt.getCoeff().add(term.getCoeff()));
                return;
            }
        }
        mixedTerms.add(term);
    }

    // 添加exp项: coeff * exp(inner)^exp
    public void addExpTerm(Poly inner, BigInteger exp, BigInteger coeff) {
        addMixedTerm(MixedTerm.expOnlyTerm(
            coeff,
            inner,
            exp
        ));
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

        for (Map.Entry<BigInteger, BigInteger> entry : pureTerms.entrySet()) {
            result.pureTerms.put(entry.getKey(), entry.getValue().multiply(scalar));
        }

        for (MixedTerm term : mixedTerms) {
            MixedTerm newTerm = term.copy();
            newTerm.setCoeff(newTerm.getCoeff().multiply(scalar));
            result.mixedTerms.add(newTerm);
        }

        return result;
    }

    public Poly multiply(Poly other) {
        Poly result = new Poly();

        // 纯多项式 * 纯多项式
        for (Map.Entry<BigInteger, BigInteger> e1 : this.pureTerms.entrySet()) {
            for (Map.Entry<BigInteger, BigInteger> e2 : other.pureTerms.entrySet()) {
                BigInteger exp = e1.getKey().add(e2.getKey());
                BigInteger coeff = e1.getValue().multiply(e2.getValue());
                result.addPureTerm(exp, coeff);
            }
        }

        // 多项式 * 混合项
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

    public Poly power(int n) {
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

    @Override
    public boolean equals(Object obj) {
        if (this == obj) { return true; }
        if (!(obj instanceof Poly)) { return false; }
        Poly other = (Poly) obj;

        // 比较纯多项式项（只比较非零项）
        Map<BigInteger, BigInteger> thisNonZero = new HashMap<>();
        Map<BigInteger, BigInteger> otherNonZero = new HashMap<>();

        for (Map.Entry<BigInteger, BigInteger> entry : this.pureTerms.entrySet()) {
            if (isNonZero(entry.getValue())) {
                thisNonZero.put(entry.getKey(), entry.getValue());
            }
        }

        for (Map.Entry<BigInteger, BigInteger> entry : other.pureTerms.entrySet()) {
            if (isNonZero(entry.getValue())) {
                otherNonZero.put(entry.getKey(), entry.getValue());
            }
        }

        if (!thisNonZero.equals(otherNonZero)) {
            return false;
        }

        // 比较混合项
        List<MixedTerm> thisNonZeroMixed = this.getNonZeroMixedTerms();
        List<MixedTerm> otherNonZeroMixed = other.getNonZeroMixedTerms();

        if (thisNonZeroMixed.size() != otherNonZeroMixed.size()) {
            return false;
        }

        // 对混合项排序后比较
        Comparator<MixedTerm> mixedTermComparator = Comparator
            .comparing(MixedTerm::getPower)
            .thenComparingInt(MixedTerm::getExpTermCount);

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
        List<Map.Entry<BigInteger, BigInteger>> nonZeroPureTerms = getNonZeroPureTerms();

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
