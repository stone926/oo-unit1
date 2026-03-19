package oo.item;

import oo.math.Poly;

import java.math.BigInteger;

public class FunctionRegistry {

    private Expression normalFunctionBody;
    private Expression recursiveBase0;
    private Expression recursiveBase1;
    private Expression recursiveTemplate;

    public void setNormalFunctionBody(Expression normalFunctionBody) {
        this.normalFunctionBody = normalFunctionBody;
    }

    public void setRecursiveFunction(
        Expression recursiveBase0,
        Expression recursiveBase1,
        Expression recursiveTemplate
    ) {
        this.recursiveBase0 = recursiveBase0;
        this.recursiveBase1 = recursiveBase1;
        this.recursiveTemplate = recursiveTemplate;
    }

    public Poly evaluateSimple(Poly argument) {
        if (normalFunctionBody == null) {
            throw new RuntimeException("Function f(x) is not defined");
        }
        return evaluateExpression(normalFunctionBody, argument, null);
    }

    public Poly evaluateRecursive(int index, Poly argument) {
        if (index < 0) {
            throw new RuntimeException("Recursive index must be non-negative");
        }
        if (recursiveBase0 == null || recursiveBase1 == null || recursiveTemplate == null) {
            throw new RuntimeException("Recursive function f{n}(x) is not defined");
        }
        if (index == 0) {
            return evaluateExpression(recursiveBase0, argument, 0);
        }
        if (index == 1) {
            return evaluateExpression(recursiveBase1, argument, 1);
        }
        return evaluateExpression(recursiveTemplate, argument, index);
    }

    private Poly evaluateExpression(Expression expression, Poly xSubstitution, Integer currentN) {
        Poly result = new Poly();
        for (Expression.Pair pair : expression.getPairs()) {
            Poly termPoly = Poly.one();
            for (Factor factor : pair.getTerm().getFactors()) {
                termPoly = termPoly.multiply(evaluateFactor(factor, xSubstitution, currentN));
            }
            BigInteger sign = BigInteger.ONE;
            if (pair.getSign() == Sign.MINUS) {
                sign = sign.negate();
            }
            if (pair.getTerm().getSign() == Sign.MINUS) {
                sign = sign.negate();
            }
            result = result.add(termPoly.multiplyByScalar(sign));
        }
        return result;
    }

    private Poly evaluateFactor(Factor factor, Poly xSubstitution, Integer currentN) {
        if (factor instanceof ConstFactor) {
            return Poly.constant(((ConstFactor) factor).getValue());
        }
        if (factor instanceof VarFactor) {
            VarFactor varFactor = (VarFactor) factor;
            if (varFactor.getVariable() == 'x') {
                return xSubstitution.pow(varFactor.getExponent().intValue());
            }
            return Poly.variable(varFactor.getVariable(), varFactor.getExponent());
        }
        if (factor instanceof ExpressionFactor) {
            ExpressionFactor expressionFactor = (ExpressionFactor) factor;
            return evaluateExpression(expressionFactor.getExpression(), xSubstitution, currentN)
                .pow(expressionFactor.getExponent().intValue());
        }
        if (factor instanceof ExpFactor) {
            ExpFactor expFactor = (ExpFactor) factor;
            Poly innerPoly = evaluateFactor(expFactor.getInnerFactor(), xSubstitution, currentN);
            return Poly.exp(innerPoly, expFactor.getExponent());
        }
        if (factor instanceof SelectionFactor) {
            SelectionFactor selectionFactor = (SelectionFactor) factor;
            Poly left = evaluateFactor(selectionFactor.getLeft(), xSubstitution, currentN);
            Poly right = evaluateFactor(selectionFactor.getRight(), xSubstitution, currentN);
            if (left.equals(right)) {
                return evaluateFactor(selectionFactor.getOnTrue(), xSubstitution, currentN);
            }
            return evaluateFactor(selectionFactor.getOnFalse(), xSubstitution, currentN);
        }
        if (factor instanceof DerivativeFactor) {
            DerivativeFactor derivativeFactor = (DerivativeFactor) factor;
            Poly inner = evaluateExpression(derivativeFactor.getExpression(), xSubstitution, currentN);
            if (derivativeFactor.getType() == DerivativeFactor.Type.DX) {
                return inner.partialDerivativeX();
            }
            if (derivativeFactor.getType() == DerivativeFactor.Type.DY) {
                return inner.partialDerivativeY();
            }
            return inner.partialDerivativeX().add(inner.partialDerivativeY());
        }
        if (factor instanceof FunctionCallFactor) {
            FunctionCallFactor callFactor = (FunctionCallFactor) factor;
            Poly arg = evaluateFactor(callFactor.getArgument(), xSubstitution, currentN);

            if (callFactor.getRelativeIndex() != FunctionCallFactor.RelativeIndex.NONE) {
                if (currentN == null) {
                    throw new RuntimeException("Relative recursive index is not available");
                }
                int targetIndex;
                if (callFactor.getRelativeIndex() == FunctionCallFactor.RelativeIndex.N) {
                    targetIndex = currentN;
                } else if (callFactor.getRelativeIndex() == FunctionCallFactor.RelativeIndex.N_MINUS_1) {
                    targetIndex = currentN - 1;
                } else {
                    targetIndex = currentN - 2;
                }
                return evaluateRecursive(targetIndex, arg);
            }

            if (callFactor.getFixedIndex() == null) {
                return evaluateSimple(arg);
            }
            return evaluateRecursive(callFactor.getFixedIndex(), arg);
        }

        return factor.toSimplifiedPoly();
    }

}
