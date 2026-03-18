package oo.math;

public interface Arithmetic<Obj, Pow> {

    Obj multiply(Obj other);

    Obj pow(Pow pow);

    Obj add(Obj other);

    Obj copy();

}
