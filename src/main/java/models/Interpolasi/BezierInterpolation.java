package models.Interpolasi;

import datatypes.Matrix;
import datatypes.Operators;
import models.SPL.GaussJordan;

public class BezierInterpolation {
    public Operators op = new Operators();
    public GaussJordan gj = new GaussJordan();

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
                double valX = 6 * samples.matrix[1][0] - samples.matrix [0][0];
                double valY = 6 * samples.matrix[1][1] - samples.matrix[0][1];
                Sx.setElmt(i, 0, valX);
                Sy.setElmt(i, 0, valY);
            } else if (i == m - 1) {
                // baris terakhir: 6*s_{n-1} - s_n
                double valX = 6 * samples.matrix[n - 2][0] - samples.matrix[n - 1][0];
                double valY = 6 * samples.matrix[n - 2][1] - samples.matrix[n - 1][1];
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

        Matrix augX = op.mergeColumn(T, Sx);
        Matrix augY = op.mergeColumn(T, Sy);

        Matrix solX = gj.gaussJordanMethod(augX);
        Matrix solY = gj.gaussJordanMethod(augY);

        int m = T.getRowCount();
        Matrix B = new Matrix(m, 2);

        // Masukkan hasil ke matrix B
        for (int i = 0; i < m; i++) {
            double bx = solX.matrix[i][m];
            double by = solY.matrix[i][m];
            B.setElmt(i, 0, bx);
            B.setElmt(i, 1, by);
        }
        return B;
    }

}
