package oo.item;

import oo.math.Poly;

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

    private Poly evaluateExpression(Expression expression, Poly substitution, Integer currentN) {
        Poly result = new Poly();
        for (Expression.Pair pair : expression.getPairs()) {
            Poly termPoly = Poly.one();
            for (Factor factor : pair.getTerm().getFactors()) {
                termPoly = termPoly.multiply(evaluateFactor(factor, substitution, currentN));
            }
            result = result.add(termPoly.multiplyByScalar(pair.getFinalSign()));
        }
        return result;
    }

    private Poly evaluateFactor(Factor factor, Poly substitution, Integer currentN) {
        if (factor instanceof ConstFactor) {
            return evaluateConstFactor((ConstFactor) factor);
        }
        if (factor instanceof VarFactor) {
            return evaluateVarFactor((VarFactor) factor, substitution);
        }
        if (factor instanceof ExpressionFactor) {
            return evaluateExpressionFactor((ExpressionFactor) factor, substitution, currentN);
        }
        if (factor instanceof ExpFactor) {
            return evaluateExpFactor((ExpFactor) factor, substitution, currentN);
        }
        if (factor instanceof SelectionFactor) {
            return evaluateSelectionFactor((SelectionFactor) factor, substitution, currentN);
        }
        if (factor instanceof DerivativeFactor) {
            return evaluateDerivativeFactor((DerivativeFactor) factor, substitution, currentN);
        }
        if (factor instanceof FunctionCallFactor) {
            return evaluateFunctionCallFactor((FunctionCallFactor) factor, substitution, currentN);
        }

        return factor.toSimplifiedPoly();
    }

    private Poly evaluateConstFactor(ConstFactor factor) {
        return Poly.constant(factor.getValue());
    }

    private Poly evaluateVarFactor(VarFactor factor, Poly substitution) {
        if (factor.getVariable() == 'x') {
            return substitution.pow(factor.getExponent().intValue());
        }
        return Poly.variable(factor.getVariable(), factor.getExponent());
    }

    private Poly evaluateExpressionFactor(
        ExpressionFactor factor,
        Poly substitution,
        Integer currentN
    ) {
        return evaluateExpression(factor.getExpression(), substitution, currentN)
            .pow(factor.getExponent().intValue());
    }

    private Poly evaluateExpFactor(ExpFactor factor, Poly substitution, Integer currentN) {
        Poly innerPoly = evaluateFactor(factor.getInnerFactor(), substitution, currentN);
        return Poly.exp(innerPoly, factor.getExponent());
    }

    private Poly evaluateSelectionFactor(
        SelectionFactor factor,
        Poly substitution,
        Integer currentN
    ) {
        Poly left = evaluateFactor(factor.getLeft(), substitution, currentN);
        Poly right = evaluateFactor(factor.getRight(), substitution, currentN);
        if (left.equals(right)) {
            return evaluateFactor(factor.getOnTrue(), substitution, currentN);
        }
        return evaluateFactor(factor.getOnFalse(), substitution, currentN);
    }

    private Poly evaluateDerivativeFactor(
        DerivativeFactor factor,
        Poly substitution,
        Integer currentN
    ) {
        Poly inner = evaluateExpression(factor.getExpression(), substitution, currentN);
        if (factor.getType() == DerivativeFactor.Type.DX) {
            return inner.partialDerivativeX();
        }
        if (factor.getType() == DerivativeFactor.Type.DY) {
            return inner.partialDerivativeY();
        }
        return inner.partialDerivativeX().add(inner.partialDerivativeY());
    }

    private Poly evaluateFunctionCallFactor(
        FunctionCallFactor factor,
        Poly substitution,
        Integer currentN
    ) {
        Poly arg = evaluateFactor(factor.getArgument(), substitution, currentN);
        if (factor.getRelativeIndex() != FunctionCallFactor.RelativeIndex.NONE) {
            int targetIndex = resolveRelativeTargetIndex(factor.getRelativeIndex(), currentN);
            return evaluateRecursive(targetIndex, arg);
        }
        if (factor.getFixedIndex() == null) {
            return evaluateSimple(arg);
        }
        return evaluateRecursive(factor.getFixedIndex(), arg);
    }

    private int resolveRelativeTargetIndex(
        FunctionCallFactor.RelativeIndex relativeIndex,
        Integer currentN
    ) {
        if (currentN == null) {
            throw new RuntimeException("Relative recursive index is not available");
        }
        if (relativeIndex == FunctionCallFactor.RelativeIndex.N) {
            return currentN;
        }
        if (relativeIndex == FunctionCallFactor.RelativeIndex.N_MINUS_1) {
            return currentN - 1;
        }
        return currentN - 2;
    }

}
