package models.SPL;
import datatypes.Matrix;
import datatypes.Operators;
import helpers.OBE;
import helpers.FormatOBEGauss;

public class GaussJordan {
    
    // backwardElimination (RREF)
    public Matrix backwardElimination (Matrix matrix){
        Operators op = new Operators();
        OBE obe = new OBE();
        Matrix res = op.copyMatrix(matrix);
        final double EPSILON = 1e-9;
        
        for (int i = res.rowEff - 1; i >= 0 ; i--) {
            // Cek apakah ada pivot di baris ini
            if (Math.abs(res.matrix[i][i]) < EPSILON) { 
                continue; // Tidak ada pivot, lewati
            }
            
            //Normalisasi agar lead 1
            double pivot = res.matrix[i][i];
            System.out.printf("Mengalikan baris %d dengan %.3f\n", i + 1, 1.0 / pivot); 
            for (int j = i; j < res.colEff; j++) {
                res.matrix[i][j] /= pivot;
            }

            //Eliminasi ke atas
            for (int k = i - 1; k >= 0; k--) {
                double factor = res.matrix[k][i];
                res = obe.subMultiplyRow(res, k, i, factor);
                System.out.printf("Mengurangi baris %d dengan baris %d dikali %.3f\n", k + 1, i + 1, factor);
            }
        }
        return res; // Matriks dalam RREF
    }

    // gaussJordanMethod diubah return typenya menjadi Matrix (RREF)
    public Matrix gaussJordanMethod (Matrix matrix){
        Gauss g = new Gauss();
        // 1. Eliminasi Maju (ke bentuk REF)
        Matrix res = g.forwardElimination(matrix).getHasilMatrix();
        
        // 2. Eliminasi Mundur (ke bentuk RREF)
        return backwardElimination(res);
    }
}