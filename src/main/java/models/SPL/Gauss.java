package models.SPL;
import datatypes.Matrix;
import datatypes.Operators;
import helpers.OBE;
import helpers.FormatOBEGauss;

public class Gauss {
    
    public FormatOBEGauss forwardElimination(Matrix matrix) {
        Operators op = new Operators();
        OBE obe = new OBE();
        Matrix res = op.copyMatrix(matrix);
        int countSwitch = 0;
        final double EPSILON = 1e-9;
        
        int i = 0; // Column index
        int k;// Row index

        while (i < res.rowEff && i < res.colEff) {  // Iterate through columns
            // Pivoting Parsial
            int rowMax = i;
            double maxEl = Math.abs(res.matrix[i][i]);
            for (k = i + 1; k < res.rowEff; k++) {
                if (Math.abs(res.matrix[k][i]) > maxEl) {
                    maxEl = Math.abs(res.matrix[k][i]);
                    rowMax = k;
                }
            }

            if (Math.abs(res.matrix[rowMax][i]) < EPSILON) {
                // No pivot in this column, move to the next
                i++;
                continue;
            }

            if (rowMax != i) {
                res = obe.swapRows(res, i, rowMax);
                System.out.println("Menukar baris " + (i + 1) + " dengan baris " + (rowMax + 1));
                res.writeMatrix(res);
                countSwitch++;
            }

            // Eliminasi ke Bawah
            for (k = i + 1; k < res.rowEff; k++) {
                double factor = res.matrix[k][i] / res.matrix[i][i];
                res = obe.subMultiplyRow(res, k, i, factor);
                System.out.printf("Mengurangi baris %d dengan baris %d dikali %.3f\n", k + 1, i + 1, factor);
                res.writeMatrix(res);
            }
            i++; // Move to the next column
        }
        return new FormatOBEGauss(res, null, countSwitch, 0);
    }
    
    //Metode helper untuk mengembalikan Matriks REF
    public Matrix getREFMatrix(Matrix matrix) {
        return forwardElimination(matrix).getHasilMatrix();
    }
    
    private double[] backwardSubstitution(Matrix matrix) {
        Matrix res = matrix;
        double[] solutions = new double[res.rowEff];
        final double EPSILON = 1e-9;
        
        for (int i = res.rowEff - 1; i >= 0; i--) {
            if (Math.abs(res.matrix[i][i]) < EPSILON) {
                 throw new IllegalArgumentException("Pivot nol terdeteksi di backward substitution.");
            }
            
            solutions[i] = res.matrix[i][res.colEff - 1];
            for (int j = i + 1; j < res.colEff - 1; j++) {
                solutions[i] -= res.matrix[i][j] * solutions[j];
            }
            solutions[i] /= res.matrix[i][i];
        }
        return solutions;
    }

    // gaussMethod mengembalikan double[]
    public double[] gaussMethod(Matrix matrix) {
        Matrix res = getREFMatrix(matrix);
        return backwardSubstitution(res);
    } 
}