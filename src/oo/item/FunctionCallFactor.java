package oo.item;

import oo.math.Poly;

import java.math.BigInteger;

public class FunctionCallFactor implements Factor {

    private Factor argument;
    private Expression functionBody;

    public FunctionCallFactor(Factor argument, Expression functionBody) {
        this.argument = argument;
        this.functionBody = functionBody;
    }

    @Override
    public Poly toSimplifiedPoly() {
        if (functionBody == null) {
            throw new RuntimeException("Function not defined");
        }
        Poly argPoly = argument.toSimplifiedPoly();
        return substituteAndSimplify(functionBody, argPoly);
    }

    private Poly substituteAndSimplify(Expression expr, Poly substitution) {
        Poly result = new Poly();
        for (Expression.Pair pair : expr.getPairs()) {
            Poly termPoly = substituteInTerm(pair, substitution);
            result = result.add(termPoly);
        }
        return result;
    }

    private Poly substituteInTerm(Expression.Pair pair, Poly substitution) {
        Poly termPoly = Poly.one();
        for (Factor factor : pair.getTerm().getFactors()) {
            Poly factorPoly = substituteInFactor(factor, substitution);
            termPoly = termPoly.multiply(factorPoly);
        }
        BigInteger sign = BigInteger.ONE;
        if (pair.getSign() == Sign.MINUS) {
            sign = sign.negate();
        }
        if (pair.getTerm().getSign() == Sign.MINUS) {
            sign = sign.negate();
        }
        return termPoly.multiplyByScalar(sign);
    }

    private Poly substituteInFactor(Factor factor, Poly substitution) {
        if (factor instanceof VarFactor) {
            VarFactor vf = (VarFactor) factor;
            return substitution.power(vf.getExponent().intValue());
        } else if (factor instanceof ExpressionFactor) {
            ExpressionFactor ef = (ExpressionFactor) factor;
            Poly innerPoly = substituteAndSimplify(ef.getExpression(), substitution);
            return innerPoly.power(ef.getExponent().intValue());
        } else if (factor instanceof ExpFactor) {
            ExpFactor ef = (ExpFactor) factor;
            // 需要在exp的内部因子中替换x
            Poly innerPoly = substituteInFactor(ef.getInnerFactor(), substitution);

            // 特殊情况 exp(0) = 1
            if (innerPoly.toString().equals("0")) {
                return Poly.one();
            }

            boolean needsParentheses = innerPoly.isPolynomial();
            Poly result = new Poly();
            result.addExpTerm(innerPoly, ef.getExponent(), BigInteger.ONE, needsParentheses);
            return result.power(1); // 这里已经包含了指数
        } else {
            return factor.toSimplifiedPoly();
        }
    }

}
