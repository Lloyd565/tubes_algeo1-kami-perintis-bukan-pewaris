package controller;
import java.util.Scanner;
import datatypes.Matrix;
import models.Interpolasi.BezierInterpolation;
import models.Interpolasi.Polinomial;

public class InterpolasiController {
    public Scanner input = new Scanner(System.in);
    public BezierInterpolation bi = new BezierInterpolation();

    /**
     * Menghitung interpolasi berdasarkan metode yang dipilih secara implisit oleh nilai predictX.
     * * @param points Matriks N x 2 yang berisi titik sampel (X, Y).
     * @param predictX Nilai X yang ingin diprediksi. Jika Double.NaN, diasumsikan metode Bezier dipilih.
     * @return Matriks hasil (koefisien + prediksi Y untuk Polinomial/Lagrange, atau Titik Kontrol untuk Bezier).
     */
    public Matrix calculateInterpolasi(Matrix points, double predictX) {
        // PERBAIKAN: Menggunakan Double.isNaN() untuk mendeteksi metode Bezier
        if (Double.isNaN(predictX)) {
            // Metode Bezier dipilih (Tidak memerlukan nilai X prediksi)
            System.out.println("Metode dipilih: Bezier (Menghitung Titik Kontrol)");
            
            // Panggil fungsi Bezier
            Matrix result = bi.getControlPoints(points);
            return result;
        } else {
            // Metode Polinomial/Lagrange dipilih (Memerlukan nilai X prediksi)
            System.out.println("Metode dipilih: Polinomial/Lagrange (dengan X Prediksi = " + predictX + ")");
            Polinomial polinomial = new Polinomial();
            
            // Panggil fungsi Polinomial
            Matrix result = polinomial.interpolasiPolinomial(points, predictX);
            return result;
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
