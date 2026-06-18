package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

public class MathLogic {

    public static List<Equation> getEquations() {
        List<Equation> equations = new ArrayList<>();

        equations.add(new Equation(
                "y' = x + y",
                (x, y) -> x + y,
                (x, x0, y0) -> (y0 + x0 + 1) * Math.exp(x - x0) - x - 1
        ));

        equations.add(new Equation(
                "y' = -y",
                (x, y) -> -y,
                (x, x0, y0) -> y0 * Math.exp(-(x - x0))
        ));

        equations.add(new Equation(
                "y' = x^2 - 2y",
                (x, y) -> x * x - 2 * y,
                (x, x0, y0) -> (y0 - x0 * x0 / 2.0 + x0 / 2.0 - 0.25) *
                        Math.exp(-2 * (x - x0)) + x * x / 2.0 - x / 2.0 + 0.25
        ));

        equations.add(new Equation(
                "y' = -y + sin(x)",
                (x, y) -> -y + Math.sin(x),
                (x, x0, y0) -> (y0 - 0.5 * Math.sin(x0) + 0.5 * Math.cos(x0)) *
                        Math.exp(-(x - x0)) + 0.5 * Math.sin(x) - 0.5 * Math.cos(x)
        ));

        return equations;
    }

    public static List<Point> exactSolution(Equation eq, double x0, double y0,
                                            double xn, double h) {
        List<Point> result = new ArrayList<>();
        double x = x0;
        while (x < xn + 1e-9) {
            result.add(new Point(x, eq.getExact().apply(x, x0, y0)));
            x += h;
        }
        return result;
    }

    public static List<Point> eulerImproved(BiFunction<Double, Double, Double> f,
                                            double x0, double y0, double xn, double h) {
        List<Point> result = new ArrayList<>();
        result.add(new Point(x0, y0));
        double x = x0;
        double y = y0;
        while (x < xn - 1e-9) {
            double yTilde = y + h * f.apply(x, y);
            double yNext = y + (h / 2.0) * (f.apply(x, y) + f.apply(x + h, yTilde));
            x += h;
            y = yNext;
            result.add(new Point(x, y));
        }
        return result;
    }

    public static List<Point> rungeKutta4(BiFunction<Double, Double, Double> f,
                                          double x0, double y0, double xn, double h) {
        List<Point> result = new ArrayList<>();
        result.add(new Point(x0, y0));
        double x = x0;
        double y = y0;
        while (x < xn - 1e-9) {
            double k1 = h * f.apply(x, y);
            double k2 = h * f.apply(x + h / 2.0, y + k1 / 2.0);
            double k3 = h * f.apply(x + h / 2.0, y + k2 / 2.0);
            double k4 = h * f.apply(x + h, y + k3);
            double yNext = y + (k1 + 2 * k2 + 2 * k3 + k4) / 6.0;
            x += h;
            y = yNext;
            result.add(new Point(x, y));
        }
        return result;
    }

    public static List<Point> milne(BiFunction<Double, Double, Double> f,
                                    double x0, double y0, double xn, double h, double eps) {
        List<Point> rkPoints = rungeKutta4(f, x0, y0, x0 + 3 * h, h);
        List<Double> xVals = new ArrayList<>();
        List<Double> yVals = new ArrayList<>();

        for (Point p : rkPoints) {
            xVals.add(p.getX());
            yVals.add(p.getY());
        }

        while (xVals.get(xVals.size() - 1) < xn - 1e-9) {
            int n = xVals.size();

            double fm2 = f.apply(xVals.get(n - 3), yVals.get(n - 3));
            double fm1 = f.apply(xVals.get(n - 2), yVals.get(n - 2));
            double f0 = f.apply(xVals.get(n - 1), yVals.get(n - 1));

            double yPred = yVals.get(n - 4) + (4 * h / 3.0) * (2 * fm2 - fm1 + 2 * f0);

            double xNext = xVals.get(xVals.size() - 1) + h;
            double yCorrPrev = yPred;
            double yCorr = yVals.get(n - 2) + (h / 3.0) * (fm1 + 4 * f0 + f.apply(xNext, yPred));

            int iters = 0;
            while (Math.abs(yCorr - yCorrPrev) > eps && iters < 10) {
                yCorrPrev = yCorr;
                yCorr = yVals.get(n - 2) + (h / 3.0) * (fm1 + 4 * f0 + f.apply(xNext, yCorrPrev));
                ++iters;
            }

            xVals.add(xNext);
            yVals.add(yCorr);
        }

        List<Point> result = new ArrayList<>();
        for (int i = 0; i < xVals.size(); i++) {
            result.add(new Point(xVals.get(i), yVals.get(i)));
        }
        return result;
    }

    public static double calculateRungeError(List<Point> ptsH, List<Point> ptsH2, int order) {
        double denominator = Math.pow(2.0, order) - 1.0;
        Point lastH = ptsH.isEmpty() ? null : ptsH.get(ptsH.size() - 1);
        Point lastH2 = ptsH2.isEmpty() ? null : ptsH2.get(ptsH2.size() - 1);

        if (lastH == null || lastH2 == null) {
            return 0.0;
        }
        return Math.abs(lastH.getY() - lastH2.getY()) / denominator;
    }

    public static double calculateExactError(List<Point> approxPts, Equation eq,
                                             double x0, double y0) {
        if (approxPts.isEmpty()) {
            return Double.NaN;
        }

        double maxError = 0.0;
        for (Point p : approxPts) {
            double error = Math.abs(eq.getExact().apply(p.getX(), x0, y0) - p.getY());
            if (error > maxError) {
                maxError = error;
            }
        }
        return maxError;
    }
}