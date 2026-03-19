package oo.item;

import oo.math.Poly;

public class SelectionFactor implements Factor {

    private final Factor left;
    private final Factor right;
    private final Factor onTrue;
    private final Factor onFalse;

    public SelectionFactor(Factor left, Factor right, Factor onTrue, Factor onFalse) {
        this.left = left;
        this.right = right;
        this.onTrue = onTrue;
        this.onFalse = onFalse;
    }

    public Factor getLeft() {
        return left;
    }

    public Factor getRight() {
        return right;
    }

    public Factor getOnTrue() {
        return onTrue;
    }

    public Factor getOnFalse() {
        return onFalse;
    }

    @Override
    public Poly toSimplifiedPoly() {
        Poly poly1 = left.toSimplifiedPoly();
        Poly poly2 = right.toSimplifiedPoly();
        if (poly1.equals(poly2)) {
            return onTrue.toSimplifiedPoly();
        } else {
            return onFalse.toSimplifiedPoly();
        }
    }

}
