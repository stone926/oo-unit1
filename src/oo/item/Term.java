package oo.item;

import java.util.ArrayList;
import java.util.List;

public class Term {

    private Sign sign;
    private final List<Factor> factors = new ArrayList<>();

    public Term(Sign sign) {
        this.sign = sign;
    }

    public Sign getSign() {
        return sign;
    }

    public void setSign(Sign sign) {
        this.sign = sign;
    }

    public void addFactor(Factor factor) {
        factors.add(factor);
    }

    public List<Factor> getFactors() {
        return factors;
    }

}
