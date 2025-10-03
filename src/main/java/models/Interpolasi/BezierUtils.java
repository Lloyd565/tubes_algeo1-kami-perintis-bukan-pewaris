package models.Interpolasi;

import datatypes.Matrix;

public class BezierUtils {

    public static Matrix[] computeControlPoints(Matrix S) {
        int N = S.rowEff;
        if (S.colEff != 2) throw new IllegalArgumentException("Matrix S harus berukuran N x 2.");
        if (N < 2) throw new IllegalArgumentException("Minimal N = 2.");

        int n = N - 1; // jlh segmen
        Matrix first = new Matrix(n, 2);
        Matrix second = new Matrix(n, 2);
        Matrix B = new Matrix(N, 2);

        double[] sX = new double[N];
        double[] sY = new double[N];
        for (int i = 0; i < N; i++) {
            sX[i] = S.matrix[i][0];
            sY[i] = S.matrix[i][1];
        }

        // N == 2
        if (N == 2) {
            B.matrix[0][0] = sX[0]; B.matrix[0][1] = sY[0];
            B.matrix[1][0] = sX[1]; B.matrix[1][1] = sY[1];

            first.matrix[0][0] = (2 * sX[0] + sX[1]) / 3.0;
            first.matrix[0][1] = (2 * sY[0] + sY[1]) / 3.0;

            second.matrix[0][0] = (sX[0] + 2 * sX[1]) / 3.0;
            second.matrix[0][1] = (sY[0] + 2 * sY[1]) / 3.0;

            return new Matrix[]{first, second, B};
        }

        // CARI b1..b{n-1}
        int m = n - 1;
        double[] a = new double[m];
        double[] bdiag = new double[m];
        double[] c = new double[m];
        double[] rhsX = new double[m];
        double[] rhsY = new double[m];

        for (int i = 0; i < m; i++) {
            int k = i + 1;
            a[i] = (i == 0) ? 0.0 : 1.0;
            bdiag[i] = 4.0;
            c[i] = (i == m - 1) ? 0.0 : 1.0;

            double rx = 6.0 * sX[k];
            double ry = 6.0 * sY[k];
            if (k == 1) {
                rx -= sX[0];
                ry -= sY[0];
            }
            if (k == n - 1) {
                rx -= sX[n];
                ry -= sY[n];
            }
            rhsX[i] = rx;
            rhsY[i] = ry;
        }

        // Solve tridiagonal utk X & Y
        double[] solX = solveTridiagonal(a, bdiag, c, rhsX);
        double[] solY = solveTridiagonal(a, bdiag, c, rhsY);

        // Isi B
        B.matrix[0][0] = sX[0]; B.matrix[0][1] = sY[0];
        for (int i = 1; i <= n - 1; i++) {
            B.matrix[i][0] = solX[i - 1];
            B.matrix[i][1] = solY[i - 1];
        }
        B.matrix[n][0] = sX[n]; B.matrix[n][1] = sY[n];

        // P{k-1} & Qk tiap segmen=
        for (int k = 1; k <= n; k++) {
            int seg = k - 1;
            double bx_prev_x = B.matrix[k - 1][0];
            double bx_prev_y = B.matrix[k - 1][1];
            double bx_x = B.matrix[k][0];
            double bx_y = B.matrix[k][1];

            double dx = bx_x - bx_prev_x;
            double dy = bx_y - bx_prev_y;

            first.matrix[seg][0] = bx_prev_x + (1.0 / 3.0) * dx;   // P{k-1}
            first.matrix[seg][1] = bx_prev_y + (1.0 / 3.0) * dy;

            second.matrix[seg][0] = bx_prev_x + (2.0 / 3.0) * dx;  // Qk
            second.matrix[seg][1] = bx_prev_y + (2.0 / 3.0) * dy;
        }

        return new Matrix[]{first, second, B};
    }


    private static double[] solveTridiagonal(double[] a, double[] b, double[] c, double[] d) {
        int n = d.length;
        if (n == 0) return new double[0];
        double[] cp = new double[n];
        double[] dp = new double[n];
        double[] x = new double[n];

        cp[0] = (n > 1) ? c[0] / b[0] : 0.0;
        dp[0] = d[0] / b[0];

        for (int i = 1; i < n; i++) {
            double denom = b[i] - a[i] * cp[i - 1];
            if (Math.abs(denom) < 1e-15) {
                throw new ArithmeticException("Denominator dekat nol saat eliminasi tridiagonal (sistem singular atau ill-conditioned).");
            }
            cp[i] = (i < n - 1) ? c[i] / denom : 0.0;
            dp[i] = (d[i] - a[i] * dp[i - 1]) / denom;
        }

        x[n - 1] = dp[n - 1];
        for (int i = n - 2; i >= 0; i--) {
            x[i] = dp[i] - cp[i] * x[i + 1];
        }
        return x;
    }
}
