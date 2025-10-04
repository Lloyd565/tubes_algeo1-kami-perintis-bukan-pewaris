package controller;
import GUI.MatrixCalculatorApp;
import datatypes.Matrix;
import models.Interpolasi.BezierUtils;
import models.Interpolasi.Polinomial;

public class InterpolasiController {
    public Matrix[]  calculateInterpolasi(Matrix points, double predictX) {
        Polinomial polinomial = new Polinomial();
        // Pilih metode berdasarkan input pengguna
        if (predictX != Double.NaN) {
            Matrix[] result = polinomial.interpolasiPolinomial(points, predictX);
            return result;
        } else if (predictX == Double.NaN) { {
            Matrix[] result = BezierUtils.computeControlPoints(points);
            return result;
            }
        }
        else {
            throw new IllegalArgumentException("Metode interpolasi tidak dikenal.");
        }
    }
}