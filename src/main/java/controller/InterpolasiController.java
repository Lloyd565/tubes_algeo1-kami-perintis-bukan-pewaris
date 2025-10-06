package controller;

import java.util.Scanner;
import GUI.MatrixCalculatorApp;
import datatypes.Matrix;
import models.Interpolasi.BezierInterpolation;
import models.Interpolasi.Polinomial;

public class InterpolasiController {
    public Scanner input = new Scanner(System.in);
    public BezierInterpolation bi = new BezierInterpolation();

    public Matrix[]  calculateInterpolasi(Matrix points, double predictX) {
        Polinomial polinomial = new Polinomial();
        // Pilih metode berdasarkan input pengguna
        if (predictX != Double.NaN) {
            Matrix[] result = polinomial.interpolasiPolinomial(points, predictX);
            return result;
        } else if (predictX == Double.NaN) { {
            Matrix[] result = bi.getControlPoints(points);
            return result;
            }
        }
        else {
            throw new IllegalArgumentException("Metode interpolasi tidak dikenal.");
        }
    }

    // Buat menampung titik data
    public Matrix inputSamples () {
        System.out.print("Masukkan jumlah titik sampel : ");
        int n = input.nextInt();

        System.out.println("Masukkan nilai basis dan ordinat tiap sampel (x y) : ");
        Matrix samples = new Matrix(n, 2);
        samples.readMatrix(n, 2);

        return samples;
    }
}