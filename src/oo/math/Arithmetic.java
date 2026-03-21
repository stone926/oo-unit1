package oo.math;

public interface Arithmetic<T, U> {

    T multiply(T other);

    T pow(U pow);

    T add(T other);

    T copy();

}
