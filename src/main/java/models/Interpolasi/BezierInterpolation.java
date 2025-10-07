package models.Interpolasi;

import java.util.Scanner;
import datatypes.Matrix;
import datatypes.Operators;
import models.SPL.GaussJordan;
import models.InverseMatrix.AdjointMatrix;

public class BezierInterpolation {
    public Operators op = new Operators();
    public GaussJordan gj = new GaussJordan();
    public AdjointMatrix ad = new AdjointMatrix();
    public Scanner input = new Scanner(System.in);
    
    public Matrix[] buildBezierSPL(Matrix samples) {
        int n = samples.getRowCount();   // jumlah titik sampel
        int m = n - 1;                   // jumlah persamaan (b1..b_{n-1})

        // Matriks T (tridiagonal)
        Matrix T = new Matrix(m, m);
        for (int i = 0; i < m; i++) {
            if (i > 0) T.setElmt(i, i - 1, 1); 
            T.setElmt(i, i, 4);
            if (i < m - 1) T.setElmt(i, i + 1, 1);
        }

        //Pisah absis dan ordinat titik sampel
        Matrix Sx = new Matrix(m, 1);
        Matrix Sy = new Matrix(m, 1);

        for (int i = 0; i < m; i++) {
            if (i == 0) {
                double valX = (6 * samples.matrix[1][0]) - samples.matrix [0][0];
                double valY = (6 * samples.matrix[1][1]) - samples.matrix[0][1];
                Sx.setElmt(i, 0, valX);
                Sy.setElmt(i, 0, valY);
            } else if (i == m - 1) {
                // baris terakhir: 6*s_{n-1} - s_n
                double valX = (6 * samples.matrix[n - 2][0]) - samples.matrix[n - 1][0];
                double valY = (6 * samples.matrix[n - 2][1]) - samples.matrix[n - 1][1];
                Sx.setElmt(i, 0, valX);
                Sy.setElmt(i, 0, valY);
            } else {
                // baris tengah: 6*s_i
                double valX = 6 * samples.matrix[i + 1][0];
                double valY = 6 * samples.matrix[i + 1][1];
                Sx.setElmt(i, 0, valX);
                Sy.setElmt(i, 0, valY);
            }
        }

        return new Matrix[]{T, Sx, Sy};
    }

    public Matrix getControlPoints (Matrix samples) {
        //Membuat sistem persamaan untuk penyelesaian titik kontrol dengan Bezier
        Matrix[] BezierSPL = buildBezierSPL(samples);
        Matrix T = BezierSPL[0];
        Matrix Sx = BezierSPL[1];
        Matrix Sy = BezierSPL[2];
        Matrix Tinv = ad.inverseMatrix(T);
        Matrix Bx = op.multiplyMatrix(Tinv, Sx);
        Matrix By = op.multiplyMatrix(Tinv, Sy);
        Matrix B = op.mergeColumn(Bx, By);

        return B;
    }

    public Matrix inputSamples () {
        System.out.print("Masukkan jumlah titik sampel : ");
        int n = input.nextInt();

        System.out.println("Masukkan nilai basis dan ordinat tiap sampel (x y) : ");
        Matrix samples = new Matrix(n, 2);
        samples.readMatrix(n, 2);

        return samples;
    }

}
