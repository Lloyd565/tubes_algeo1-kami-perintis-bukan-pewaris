package controller;

import datatypes.Matrix;
import helpers.MonomialHelper;
import models.RegresiBerganda.PolynomialRegression;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;


public class RegresiController {
    MonomialHelper mh = new MonomialHelper();
    PolynomialRegression regresiModel = new PolynomialRegression();

    public Matrix buildMatrixX (Matrix M, int degree){
        // Logika tetap sama: membangun matriks X (basis polinomial)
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

    /** Inner class untuk menyimpan hasil perhitungan regresi */
    public class RegresiResult {
        public String equation;
        public List<int[]> basis;
        public double[] coefficients;
        public String[] variables;
    }

    /** Inner class untuk menyimpan data yang dibaca dari file input */
    public class FileData { // Diganti dari ParsedData
        public Matrix M;      // variabel independen
        public Matrix b;      // variabel dependen
        public int degree;    // derajat polinomial
    }
    
    // --- Metode Utama Perhitungan Regresi ---
    
    public RegresiResult calculateRegression(Matrix M, Matrix b, int degree) throws Exception {
        System.out.println("Tahap 1: Membangun Matriks Koefisien X (Basis Monomial)");
        Matrix X = buildMatrixX(M, degree);
        
        System.out.println("Tahap 2: Menghitung Matriks Solusi Koefisien 'a'");
        Matrix a = regresiModel.PolynomRegCoff(X, b);
        
        double[] coeffs = new double[a.rowEff];
        for (int i = 0; i < a.rowEff; i++) {
            coeffs[i] = a.matrix[i][0];
        }

        List<int[]> basis = mh.generateMonomials(M.colEff, degree);
        
        // Buat nama variabel: x1, x2, x3, ...
        String[] vars = IntStream.range(1, M.colEff + 1)
                            .mapToObj(i -> "x" + i)
                            .toArray(String[]::new);
        
        System.out.println("Tahap 3: Membangun Persamaan Regresi Polinomial");
        String equation = buildEquation(coeffs, basis, vars);
        
        RegresiResult result = new RegresiResult();
        result.equation = "y = " + equation;
        result.basis = basis;
        result.coefficients = coeffs;
        result.variables = vars;

        return result;
    }

    public double predict(RegresiResult result, double[] x) {
        System.out.println("Tahap 4: Melakukan Prediksi untuk input: " + Arrays.toString(x));
        return regresiModel.predict(result.coefficients, result.basis, x);
    }
    
    /** * Membaca dan mem-parsing data regresi dari file. 
     * @param filename Nama file input.
     * @return Objek FileData yang berisi matriks M, b, dan derajat polinomial.
     */
    public FileData parseFile(String filename) throws IOException {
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

        if (rows.isEmpty()) throw new IOException("File data kosong atau tidak valid.");

        int n = rows.size();
        int k = rows.get(0).length - 1; // k variabel independen, 1 variabel dependen

        Matrix M = new Matrix(n, k);
        Matrix b = new Matrix(n, 1);

        for (int i = 0; i < n; i++) {
            double[] row = rows.get(i);
            for (int j = 0; j < k; j++) {
                M.matrix[i][j] = row[j];
            }
            b.matrix[i][0] = row[k];
        }

        FileData result = new FileData();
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

            sb.append(String.format("%.4f", Math.abs(c))); // Akurasi 4 angka di persamaan

            int[] exp = basis.get(i);
            boolean isConstant = true;
            for (int j = 0; j < exp.length; j++) {
                if (exp[j] > 0) {
                    isConstant = false;
                    sb.append("*").append(vars[j]);
                    if (exp[j] > 1) sb.append("^").append(exp[j]);
                }
            }
            // Jika hanya koefisien konstan, tidak perlu "*x"
            if (i == 0 && isConstant && sb.length() > 0) {
                // Jangan lakukan apa-apa, biarkan hanya angka
            }
        }
        return sb.toString();
    }
}
