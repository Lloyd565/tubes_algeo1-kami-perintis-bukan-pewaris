package models.InverseMatrix;

import datatypes.*;
import models.SPL.GaussJordan;

public class AugmentedMethod {
    Operators op = new Operators();
    GaussJordan gj = new GaussJordan();

    public Matrix makeLeftIdentity (Matrix red) {
        System.out.println("Normalisasi Matriks (Membuat Diagonal Kiri menjadi 1).");
        int n = red.rowEff;
        int m = red.colEff;
        Matrix normalized = new Matrix(n, m);

        for (int i = 0; i < n; i++) {
            double pivot = red.matrix[i][i];
            
            // Cek Singularitas 
            if (Math.abs(pivot) < 1e-12) {
                System.out.println("ERROR: Elemen diagonal A[" + (i+1) + "][" + (i+1) + "] adalah nol.");
                System.out.println("Matriks koefisien singular, invers tidak ada.");
                return null;
            }

            // Normalisasi Baris
            System.out.printf("-> Normalisasi Baris %d: Dibagi dengan pivot (%.3f).\n", i + 1, pivot);
            for (int j = 0; j < m; j++) {
                normalized.matrix[i][j] = red.matrix[i][j] / pivot;
            }
        }
    System.out.println("Normalisasi Selesai");
    return normalized;
}

    public Matrix InverseMatrix(Matrix M) {
        System.out.println("Memulai Perhitungan Invers Matriks A menggunakan Metode Matriks Augmentasi [A | I].");

        int m = M.rowEff;
        Matrix augmented = new Matrix(m, 2*m);
        
        // Asumsi op.makeIdentityMatrix tidak mencetak log yang terlalu banyak
        Matrix identity = op.makeIdentityMatrix(m);

        // 1. Bentuk [A | I]
        System.out.println("Membangun Matriks Augmentasi [A | I].");
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < m; j++) {
                augmented.matrix[i][j] = M.matrix[i][j];
                augmented.matrix[i][j + m] = identity.matrix[i][j];
            }
        }
        System.out.printf("Matriks Augmentasi awal: %d x %d.\n", m, 2*m);

        //Terapkan Eliminasi Gauss-Jordan
        System.out.println("Mereduksi [A | I] menjadi [I | A_inv] menggunakan Eliminasi Gauss-Jordan.");
        Matrix reduced = gj.gaussJordanMethod(augmented);

        //Normalisasi (Membuat I yang sempurna)
        Matrix normalized = makeLeftIdentity(reduced);
        if (normalized == null) {
            return null;
        }

        //Ekstrak Matriks Invers
        System.out.println("Mengekstrak bagian kanan (Invers A) dari Matriks [I | A_inv].");
        Matrix inverse = new Matrix(m, m);
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < m; j++) {
                inverse.matrix[i][j] = normalized.matrix[i][j + m];
            }
        }

        //Pembulatan dan Hasil Akhir
        op.errorRounding(inverse);
        return inverse;
    }

}