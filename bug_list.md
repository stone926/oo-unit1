1. ~~Poly.toString exp(inner) inner为因子时，加括号错误~~
    修复方式：修改Poly.isPolynomial，当总项数大于1，或纯幂函数项只有一个，视为Polynomial
2. (未排查) FunctionCallFactor f(x) 调用时x替换有问题