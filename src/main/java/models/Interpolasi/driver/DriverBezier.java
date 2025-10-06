package models.Interpolasi.driver;

import datatypes.Matrix;
import models.Interpolasi.BezierInterpolation;

public class DriverBezier {
    public static void main(String[] args) {
        BezierInterpolation bi = new BezierInterpolation();

        // Input titik sampel
        Matrix samples = bi.inputSamples();

        // Hitung titik kontrol
        Matrix controlPoints = bi.getControlPoints(samples);

        // Output hasil
        System.out.println("\n=== Titik Kontrol Bezier ===");
        for (int i = 0; i < controlPoints.getRowCount(); i++) {
            double x = controlPoints.matrix[i][0];
            double y = controlPoints.matrix[i][1];
            System.out.printf("B%d = (%.3f, %.3f)\n", i+1, x, y);
        }
    }
}
