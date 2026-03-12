package oo.math;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Poly {

    private final Map<BigInteger, BigInteger> pureTerms;
    private final List<MixedTerm> mixedTerms;

    public Poly() {
        this.pureTerms = new TreeMap<>(Comparator.reverseOrder());
        this.mixedTerms = new ArrayList<>();
    }

    // 混合： coeff * x^power * exp(poly1)^exp1 * exp(poly2)^exp2 * ...
    public static class MixedTerm {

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

    }

    public static class ExpTerm {

        private String innerPoly;
        private BigInteger exponent;
        private boolean needsParentheses;

        public ExpTerm(String innerPoly, BigInteger exponent, boolean needsParentheses) {
            this.setInnerPoly(innerPoly);
            this.setExponent(exponent);
            this.setNeedsParentheses(needsParentheses);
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

    public void addMixedTerm(MixedTerm term) {
        for (MixedTerm mt : mixedTerms) {
            if (canMerge(mt, term)) {
                mt.setCoefficient(mt.getCoefficient().add(term.getCoefficient()));
                return;
            }
        }
        mixedTerms.add(term);
    }

    private boolean canMerge(MixedTerm a, MixedTerm b) {
        if (!a.getPower().equals(b.getPower())) {
            return false;
        }
        if (a.getExpFactors().size() != b.getExpFactors().size()) {
            return false;
        }

        // 对exp因子排序后比较
        List<ExpTerm> sortedA = new ArrayList<>(a.getExpFactors());
        List<ExpTerm> sortedB = new ArrayList<>(b.getExpFactors());
        sortedA.sort(Comparator.comparing(ExpTerm::getInnerPoly));
        sortedB.sort(Comparator.comparing(ExpTerm::getInnerPoly));

        // 检查exp因子是否相同
        for (int i = 0; i < sortedA.size(); i++) {
            ExpTerm et1 = sortedA.get(i);
            ExpTerm et2 = sortedB.get(i);
            if (!et1.getInnerPoly().equals(et2.getInnerPoly()) ||
                !et1.getExponent().equals(et2.getExponent())) {
                return false;
            }
        }
        return true;
    }

    // 添加exp项: coeff * exp(inner)^exp
    public void addExpTerm(Poly inner, BigInteger exp, BigInteger coeff, boolean needsParentheses) {
        String innerStr = inner.toString();
        // 创建一个只包含exp因子的混合项
        MixedTerm term = new MixedTerm(coeff, BigInteger.ZERO);
        term.addExpTerm(innerStr, exp, needsParentheses);
        addMixedTerm(term);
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
            newTerm.setCoefficient(newTerm.getCoefficient().multiply(scalar));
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
        for (Map.Entry<BigInteger, BigInteger> pureEntry : this.pureTerms.entrySet()) {
            for (MixedTerm mixedTerm : other.mixedTerms) {
                MixedTerm newTerm = new MixedTerm(
                    pureEntry.getValue().multiply(mixedTerm.getCoefficient()),
                    pureEntry.getKey().add(mixedTerm.getPower())
                );
                for (ExpTerm ef : mixedTerm.getExpFactors()) {
                    newTerm.getExpFactors().add(new ExpTerm(
                        ef.getInnerPoly(), ef.getExponent(), ef.isNeedsParentheses()
                    ));
                }
                result.addMixedTerm(newTerm);
            }
        }

        // 混合项 * 多项式
        for (MixedTerm mixedTerm : this.mixedTerms) {
            for (Map.Entry<BigInteger, BigInteger> pureEntry : other.pureTerms.entrySet()) {
                MixedTerm newTerm = new MixedTerm(
                    mixedTerm.getCoefficient().multiply(pureEntry.getValue()),
                    mixedTerm.getPower().add(pureEntry.getKey())
                );
                for (ExpTerm ef : mixedTerm.getExpFactors()) {
                    newTerm.getExpFactors().add(new ExpTerm(
                        ef.getInnerPoly(), ef.getExponent(), ef.isNeedsParentheses()
                    ));
                }
                result.addMixedTerm(newTerm);
            }
        }

        // 混合项 * 混合项
        for (MixedTerm term1 : this.mixedTerms) {
            for (MixedTerm term2 : other.mixedTerms) {
                MixedTerm newTerm = getMixedTerm(term1, term2);
                result.addMixedTerm(newTerm);
            }
        }

        return result;
    }

    private static MixedTerm getMixedTerm(MixedTerm term1, MixedTerm term2) {
        MixedTerm newTerm = new MixedTerm(
            term1.getCoefficient().multiply(term2.getCoefficient()),
            term1.getPower().add(term2.getPower())
        );
        for (ExpTerm ef : term1.getExpFactors()) {
            newTerm.addExpTerm(
                ef.getInnerPoly(),
                ef.getExponent(),
                ef.isNeedsParentheses()
            );
        }
        for (ExpTerm ef : term2.getExpFactors()) {
            newTerm.addExpTerm(
                ef.getInnerPoly(),
                ef.getExponent(),
                ef.isNeedsParentheses()
            );
        }
        return newTerm;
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
            MixedTerm term = mixedTerms.get(0);
            MixedTerm newTerm = new MixedTerm(
                term.getCoefficient().pow(n),
                term.getPower().multiply(BigInteger.valueOf(n))
            );
            for (ExpTerm ef : term.getExpFactors()) {
                newTerm.addExpTerm(
                    ef.getInnerPoly(),
                    ef.getExponent().multiply(BigInteger.valueOf(n)),
                    ef.isNeedsParentheses()
                );
            }
            Poly result = new Poly();
            result.mixedTerms.add(newTerm);
            return result;
        }

        // 一般情况，逐次相乘
        Poly result = Poly.one();
        for (int i = 0; i < n; i++) {
            result = result.multiply(this);
        }
        return result;
    }

    public boolean isPolynomial() {
        // 判断是否是多项式（有多个非零项）
        int nonZeroCount = 0;

        // 统计纯多项式项的非零项数
        for (Map.Entry<BigInteger, BigInteger> entry : pureTerms.entrySet()) {
            if (!entry.getValue().equals(BigInteger.ZERO)) {
                nonZeroCount++;
            }
        }

        // 统计混合项的非零项数
        for (MixedTerm term : mixedTerms) {
            if (!term.getCoefficient().equals(BigInteger.ZERO)) {
                nonZeroCount++;
            }
        }

        // 只有当有多于1个非零项时，才是多项式
        return nonZeroCount > 1;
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
            if (!entry.getValue().equals(BigInteger.ZERO)) {
                thisNonZero.put(entry.getKey(), entry.getValue());
            }
        }

        for (Map.Entry<BigInteger, BigInteger> entry : other.pureTerms.entrySet()) {
            if (!entry.getValue().equals(BigInteger.ZERO)) {
                otherNonZero.put(entry.getKey(), entry.getValue());
            }
        }

        if (!thisNonZero.equals(otherNonZero)) { return false; }

        // 比较混合项（需要忽略零系数项）
        List<MixedTerm> thisNonZeroMixed = new ArrayList<>();
        List<MixedTerm> otherNonZeroMixed = new ArrayList<>();

        for (MixedTerm term : this.mixedTerms) {
            if (!term.getCoefficient().equals(BigInteger.ZERO)) {
                thisNonZeroMixed.add(term);
            }
        }

        for (MixedTerm term : other.mixedTerms) {
            if (!term.getCoefficient().equals(BigInteger.ZERO)) {
                otherNonZeroMixed.add(term);
            }
        }

        if (thisNonZeroMixed.size() != otherNonZeroMixed.size()) { return false; }

        // 对混合项排序后比较
        thisNonZeroMixed.sort(Comparator.comparing(MixedTerm::getPower)
                                  .thenComparingInt(a -> a.getExpFactors().size()));

        otherNonZeroMixed.sort(Comparator.comparing(MixedTerm::getPower)
                                   .thenComparingInt(a -> a.getExpFactors().size()));

        for (int i = 0; i < thisNonZeroMixed.size(); i++) {
            if (!mixedTermEquals(thisNonZeroMixed.get(i), otherNonZeroMixed.get(i))) {
                return false;
            }
        }

        return true;
    }

    private boolean mixedTermEquals(MixedTerm a, MixedTerm b) {
        if (!a.getCoefficient().equals(b.getCoefficient())) { return false; }
        if (!a.getPower().equals(b.getPower())) { return false; }
        if (a.getExpFactors().size() != b.getExpFactors().size()) { return false; }

        // 对exp因子排序后比较
        List<ExpTerm> sortedA = new ArrayList<>(a.getExpFactors());
        List<ExpTerm> sortedB = new ArrayList<>(b.getExpFactors());
        sortedA.sort(Comparator.comparing(ExpTerm::getInnerPoly));
        sortedB.sort(Comparator.comparing(ExpTerm::getInnerPoly));

        for (int i = 0; i < sortedA.size(); i++) {
            ExpTerm ef1 = sortedA.get(i);
            ExpTerm ef2 = sortedB.get(i);
            if (!ef1.getInnerPoly().equals(ef2.getInnerPoly()) ||
                !ef1.getExponent().equals(ef2.getExponent())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        boolean first = true;

        // 收集所有非零纯多项式项
        List<Map.Entry<BigInteger, BigInteger>> nonZeroTerms = new ArrayList<>();
        for (Map.Entry<BigInteger, BigInteger> entry : pureTerms.entrySet()) {
            if (!entry.getValue().equals(BigInteger.ZERO)) {
                nonZeroTerms.add(entry);
            }
        }

        // 优化：如果第一项是负数，前提正项
        if (!nonZeroTerms.isEmpty() &&
            nonZeroTerms.get(0).getValue().compareTo(BigInteger.ZERO) < 0
        ) {
            for (int i = 1; i < nonZeroTerms.size(); i++) {
                if (nonZeroTerms.get(i).getValue().compareTo(BigInteger.ZERO) > 0) {
                    Map.Entry<BigInteger, BigInteger> temp = nonZeroTerms.get(0);
                    nonZeroTerms.set(0, nonZeroTerms.get(i));
                    nonZeroTerms.set(i, temp);
                    break;
                }
            }
        }

        // 输出纯多项式项
        for (Map.Entry<BigInteger, BigInteger> entry : nonZeroTerms) {
            BigInteger coeff = entry.getValue();
            BigInteger exp = entry.getKey();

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

        for (MixedTerm term : mixedTerms) {
            if (term.getCoefficient().equals(BigInteger.ZERO)) {
                continue;
            }

            if (!first && term.getCoefficient().compareTo(BigInteger.ZERO) > 0) {
                sb.append("+");
            }
            first = false;

            // 系数
            if (term.getCoefficient().equals(BigInteger.ONE.negate())) {
                sb.append("-");
            } else if (!term.getCoefficient().equals(BigInteger.ONE)) {
                sb.append(term.getCoefficient()).append("*");
            }

            // x^n
            if (!term.getPower().equals(BigInteger.ZERO)) {
                sb.append("x");
                if (!term.getPower().equals(BigInteger.ONE)) {
                    sb.append("^").append(term.getPower());
                }
                if (!term.getExpFactors().isEmpty()) {
                    sb.append("*");
                }
            }

            List<ExpTerm> sortedExpTerms = new ArrayList<>(term.getExpFactors());
            sortedExpTerms.sort(Comparator.comparing(ExpTerm::getInnerPoly));

            // exp
            for (int i = 0; i < sortedExpTerms.size(); i++) {
                if (i > 0) { sb.append("*"); }
                ExpTerm ef = sortedExpTerms.get(i);
                sb.append("exp(");
                if (ef.isNeedsParentheses()) {
                    sb.append("(").append(ef.getInnerPoly()).append(")");
                } else {
                    sb.append(ef.getInnerPoly());
                }
                sb.append(")");
                if (!ef.getExponent().equals(BigInteger.ONE)) {
                    sb.append("^").append(ef.getExponent());
                }
            }
        }

        return sb.length() == 0 ? "0" : sb.toString();
    }

}
