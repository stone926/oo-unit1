package oo.item;

import oo.math.Poly;

import java.math.BigInteger;

// TODO: f(x) 调用时替换有问题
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
            // Substitute x inside exp inner factor
            Poly innerPoly = substituteInFactor(ef.getInnerFactor(), substitution);

            // Special case: exp(0) = 1
            if (innerPoly.isZero()) {
                return Poly.one();
            }

            Poly result = new Poly();
            result.addExpTerm(innerPoly, ef.getExponent(), BigInteger.ONE);
            return result.power(1); // already includes exponent
        } else {
            return factor.toSimplifiedPoly();
        }
    }

}
