package controller;

import datatypes.*;
import helpers.RankHelper;
import models.SPL.*;

public class SPLController {
    RankHelper rh = new RankHelper();
    Gauss gauss = new Gauss();
    GaussJordan gj = new GaussJordan();
    CramerRule cramer = new CramerRule();
    InversingMatrix inv = new InversingMatrix();
    Operators op = new Operators();

    public void solveSPL(Matrix augmented, int method) {
        int type = rh.classifySolution(augmented);

        // -Jenis-jenis solusi
        if (type == 0) {
            System.out.println("Solusi tidak ada.");
            return;
        }

        if (type == 1) {
            System.out.println("Solusi tunggal:");
            double[] sol = null;

            switch (method) {
                case 1: // Gauss
                    sol = gauss.gaussMethod(augmented);
                    break;

                case 2: // Gauss-Jordan
                    Matrix reduced = gj.gaussJordanMethod(augmented);
                    int n = reduced.rowEff;
                    sol = new double[n];
                    for (int i = 0; i < n; i++) {
                        sol[i] = reduced.matrix[i][n];
                    }
                    break;

                case 3: // Cramer
                    Matrix res = cramer.cramerRule(augmented);
                    sol = new double[res.rowEff];
                    for (int i = 0; i < res.rowEff; i++) {
                        sol[i] = res.matrix[i][0];
                    }
                    break;

                case 4: // Invers
                    Matrix solMat = inv.InversingMethod(augmented);
                    sol = new double[solMat.rowEff];
                    for (int i = 0; i < solMat.rowEff; i++) {
                        sol[i] = solMat.matrix[i][0];
                    }
                    break;

                default:
                    System.out.println("Metode penyelesaian SPL tidak dikenali");
                    return;
            }

            // Cetak solusi tunggal
            for (int i = 0; i < sol.length; i++) {
                System.out.printf("x%d = %.3f%n", i + 1, sol[i]);
            }

        } else if (type == 2) {
            System.out.println("Tak hingga banyak solusi (parametrik):");
            if (method == 1 || method == 2) {
                printParametricSolution(augmented);
            }
            else {
                System.out.println("SPL memiliki tak hingga solusi, tidak dapat memakai metode ini");
            }
        }
    }

    // Cetak solusi parametrik untuk solusi tak hingga.
    // Menggunakan Gauss-Jordan elimination agar dalam bentuk eselon tereduksi.
    private void printParametricSolution(Matrix augmented) {
        Matrix reduced = gj.gaussJordanMethod(augmented);
        int rows = reduced.rowEff;
        int cols = reduced.colEff;
        int n = cols - 1;

        boolean[] pivot = new boolean[n];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < n; j++) {
                if (Math.abs(reduced.matrix[i][j]) > 1e-9) {
                    pivot[j] = true;
                    break;
                }
            }
        }

        // Variabel mulai dri s, t, u.. . Jika terlalu banyak dibuat jadi s1, s2, .. .
        String[] paramNames = new String[n];
        char base = 's';
        int paramIdx = 0;
        for (int i = 0; i < n; i++) {
            if (!pivot[i]) {
                if (paramIdx < 10)
                    paramNames[i] = String.valueOf((char) (base + paramIdx));
                else
                    paramNames[i] = "s" + (paramIdx + 1);
                paramIdx++;
            }
        }

        // Cetak solusi tiap variabel SPL
        for (int i = n - 1; i >= 0; i--) {
            if (!pivot[i]) {
                System.out.printf("x%d = %s%n", i + 1, paramNames[i]);
            } else {
                double constant = reduced.matrix[i][n];
                StringBuilder expr = new StringBuilder();

                if (Math.abs(constant) > 1e-9)
                    expr.append(String.format("%.3f", constant));

                for (int j = i + 1; j < n; j++) {
                    if (Math.abs(reduced.matrix[i][j]) > 1e-9) {
                        double coef = -reduced.matrix[i][j];
                        String var = paramNames[j];
                        if (var != null)
                            expr.append(String.format(" %+.3f*%s", coef, var));
                    }
                }

                if (expr.length() == 0){
                    expr.append("0");
                }

                System.out.printf("x%d = %s%n", i + 1, expr);
            }
        }
    }
}
