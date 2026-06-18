package org.example;

public class ResultRow {
    private final double x;
    private final double exact;
    private final double euler;
    private final double rk4;
    private final double milne;

    public ResultRow(double x, double exact, double euler, double rk4, double milne) {
        this.x = x;
        this.exact = exact;
        this.euler = euler;
        this.rk4 = rk4;
        this.milne = milne;
    }

    public double getX() { return x; }
    public double getExact() { return exact; }
    public double getEuler() { return euler; }
    public double getRk4() { return rk4; }
    public double getMilne() { return milne; }
}