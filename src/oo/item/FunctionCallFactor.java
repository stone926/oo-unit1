package oo.item;

import oo.math.Poly;

public class FunctionCallFactor implements Factor {

    public enum RelativeIndex {
        NONE,
        N,
        N_MINUS_1,
        N_MINUS_2
    }

    private final Factor argument;
    private final FunctionRegistry functionRegistry;
    private final Integer fixedIndex;
    private final RelativeIndex relativeIndex;

    public FunctionCallFactor(
        Factor argument,
        FunctionRegistry functionRegistry,
        Integer fixedIndex,
        RelativeIndex relativeIndex
    ) {
        this.argument = argument;
        this.functionRegistry = functionRegistry;
        this.fixedIndex = fixedIndex;
        this.relativeIndex = relativeIndex;
    }

    public Factor getArgument() {
        return argument;
    }

    public Integer getFixedIndex() {
        return fixedIndex;
    }

    public RelativeIndex getRelativeIndex() {
        return relativeIndex;
    }

    @Override
    public Poly toSimplifiedPoly() {
        if (functionRegistry == null) {
            throw new RuntimeException("Function not defined");
        }
        Poly argPoly = argument.toSimplifiedPoly();
        if (relativeIndex != RelativeIndex.NONE) {
            throw new RuntimeException("Relative recursive index cannot be evaluated directly");
        }
        if (fixedIndex == null) {
            return functionRegistry.evaluateSimple(argPoly);
        }
        return functionRegistry.evaluateRecursive(fixedIndex, argPoly);
    }

}
