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
