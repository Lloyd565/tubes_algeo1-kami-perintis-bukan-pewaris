package controller;

import datatypes.Matrix;
import helpers.MonomialHelper;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class RegresiController {
    MonomialHelper mh = new MonomialHelper();

    public Matrix buildMatrixX (Matrix M, int degree){
        int n = M.rowEff;
        int k = M.colEff;

        List<int[]> exps = mh.generateMonomials(k, degree);
        int p = exps.size();

        Matrix X = new Matrix(n,p);

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < p; j++) {
                int[] e = exps.get(j);
                double val = 1.0;
                for (int l = 0; l < k; l++){
                    val *= Math.pow(M.matrix[i][l], e[l]);
                }
                X.matrix[i][j] = val;
            }
        }
        return X;
    }

    public class ParsedData {
        public Matrix M;      // variabel independen
        public Matrix b;      // variabel dependen
        public int degree;    // derajat polinomial
    }

    public ParsedData parseFile(String filename) throws IOException {
        List<double[]> rows = new ArrayList<>();
        int degree = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split("\\s+");

                // cek apakah ini baris terakhir (derajat m)
                if (parts.length == 1) {
                    degree = Integer.parseInt(parts[0]);
                } else {
                    double[] nums = Arrays.stream(parts).mapToDouble(Double::parseDouble).toArray();
                    rows.add(nums);
                }
            }
        }

        int n = rows.size();
        int k = rows.get(0).length - 1;

        Matrix M = new Matrix(n, k);
        Matrix b = new Matrix(n, 1);

        for (int i = 0; i < n; i++) {
            double[] row = rows.get(i);
            for (int j = 0; j < k; j++) {
                M.matrix[i][j] = row[j];
            }
            b.matrix[i][0] = row[k];
        }

        ParsedData result = new ParsedData();
        result.M = M;
        result.b = b;
        result.degree = degree;
        return result;
    }

    public String buildEquation(double[] coeffs, List<int[]> basis, String[] vars) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < coeffs.length; i++) {
            double c = coeffs[i];
            if (Math.abs(c) < 1e-9) continue; // skip klo coeff 0

            if (sb.length() > 0) {
                sb.append(c >= 0 ? " + " : " - ");
            } else {
                if (c < 0) sb.append("-");
            }

            sb.append(String.format("%.3f", Math.abs(c)));

            int[] exp = basis.get(i);
            for (int j = 0; j < exp.length; j++) {
                if (exp[j] > 0) {
                    sb.append("*").append(vars[j]);
                    if (exp[j] > 1) sb.append("^").append(exp[j]);
                }
            }
        }
        return sb.toString();
    }
}
