package org.example;

import java.util.function.BiFunction;

public class Equation {
    private final String name;
    private final BiFunction<Double, Double, Double> f;
    private final TriFunction<Double, Double, Double, Double> exact;

    public Equation(String name,
                    BiFunction<Double, Double, Double> f,
                    TriFunction<Double, Double, Double, Double> exact) {
        this.name = name;
        this.f = f;
        this.exact = exact;
    }

    public String getName() {
        return name;
    }

    public BiFunction<Double, Double, Double> getF() {
        return f;
    }

    public TriFunction<Double, Double, Double, Double> getExact() {
        return exact;
    }
}