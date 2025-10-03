package models.Interpolasi.driver;

import datatypes.Matrix;
import models.Interpolasi.BezierUtils;


public class driverBezierInterpolation {
    public static void main(String[] args) {
        Matrix S = new Matrix();
        System.out.print("Masukkan jumlah titik sampel (N >= 2): ");
        int N = S.input.nextInt();
        S.input.nextLine();
        System.out.println("Masukkan " + N + " titik (x y) per baris:");
        S.readMatrix(N, 2);

        Matrix[] results = BezierUtils.computeControlPoints(S);
        Matrix first = results[0];
        Matrix second = results[1];
        Matrix B = results[2];

        int n = N - 1;
        System.out.println("\n=== Kontrol global B0..Bn ===");
        for (int i = 0; i < B.rowEff; i++) {
            System.out.printf("B[%d] = (%.6f, %.6f)\n", i, B.matrix[i][0], B.matrix[i][1]);
        }

        System.out.println("\n=== Kontrol setiap segmen (S[i] -> S[i+1]) ===");
        for (int seg = 0; seg < n; seg++) {
            System.out.printf("Segmen %d : S[%d]=(%.6f,%.6f)  P_%d=(%.6f,%.6f)  Q_%d=(%.6f,%.6f)  S[%d]=(%.6f,%.6f)\n",
                    seg,
                    seg, S.matrix[seg][0], S.matrix[seg][1],
                    seg, first.matrix[seg][0], first.matrix[seg][1],
                    seg+1, second.matrix[seg][0], second.matrix[seg][1],
                    seg+1, S.matrix[seg+1][0], S.matrix[seg+1][1]
            );
        }

        // Verifikasi: S_k == (Q_k + P_k)/2 untuk k=1..n-1
        System.out.println("\n=== Verifikasi interpolasi: S_k vs midpoint (Q_k + P_k)/2 ===");
        double maxErr = 0.0;
        for (int k = 1; k <= n - 1; k++) {
            double px = first.matrix[k][0], py = first.matrix[k][1];
            double qx = second.matrix[k - 1][0], qy = second.matrix[k - 1][1];
            double mx = 0.5 * (px + qx), my = 0.5 * (py + qy);
            double sx = S.matrix[k][0], sy = S.matrix[k][1];
            double err = Math.hypot(mx - sx, my - sy);
            if (err > maxErr) maxErr = err;
            System.out.printf("S[%d] vs midpoint error = %.12f\n", k, err);
        }
        System.out.printf("Max error = %.12f\n", maxErr);
    }
}
