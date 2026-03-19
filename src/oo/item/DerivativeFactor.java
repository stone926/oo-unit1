package oo.item;

import oo.math.Poly;

public class DerivativeFactor implements Factor {

    public enum Type {
        DX,
        DY,
        GRAD
    }

    private final Type type;
    private final Expression expression;

    public DerivativeFactor(Type type, Expression expression) {
        this.type = type;
        this.expression = expression;
    }

    public Type getType() {
        return type;
    }

    public Expression getExpression() {
        return expression;
    }

    @Override
    public Poly toSimplifiedPoly() {
        Poly inner = expression.toPoly();
        if (type == Type.DX) {
            return inner.partialDerivativeX();
        }
        if (type == Type.DY) {
            return inner.partialDerivativeY();
        }
        return inner.partialDerivativeX().add(inner.partialDerivativeY());
    }

}
