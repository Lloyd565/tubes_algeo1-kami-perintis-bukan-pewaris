package models.SPL;
import datatypes.Matrix;
import datatypes.Operators;
import helpers.OBE;
import helpers.FormatOBEGauss;

public class GaussJordan {
    public Matrix backwardElimination(Matrix matrix) {
        Operators op = new Operators();
        OBE obe = new OBE();
        Matrix res = op.copyMatrix(matrix);

        for (int i = res.rowEff - 1; i >= 0; i--) {
            int pivotCol = -1;
            for (int j = 0; j < res.colEff - 1; j++) {
                if (Math.abs(res.matrix[i][j]) > 1e-10) {
                    pivotCol = j;
                    break;
                }
            }
            
            if (pivotCol == -1) continue;
            
            // Normalisasi pivot = 1
            double pivot = res.matrix[i][pivotCol];
            System.out.printf("Mengalikan baris %d dengan %.3f (pivot di kolom %d)\n", 
                            i+1, 1.0/pivot, pivotCol);
            
            if (Math.abs(pivot) > 1e-10) {
                for (int j = 0; j < res.colEff; j++) {
                    res.matrix[i][j] /= pivot;
                }
            }

            //Eliminasi ke atas
            for (int k = i - 1; k >= 0; k--) {
                double factor = res.matrix[k][pivotCol];
                if (Math.abs(factor) > 1e-10) {
                    res = obe.subMultiplyRow(res, k, i, factor);
                    System.out.printf("Mengurangi baris %d dengan baris %d dikali %.3f\n", 
                                    k+1, i+1, factor);
                }
            }
        }
        return res; // Matriks dalam RREF
    }

    public Matrix gaussJordanMethod(Matrix matrix) {
        Gauss g = new Gauss();
        // 1. Eliminasi Maju (ke bentuk REF)
        Matrix res = g.forwardElimination(matrix).getHasilMatrix();
        
        // 2. Eliminasi Mundur (ke bentuk RREF)
        return backwardElimination(res);
    }
}