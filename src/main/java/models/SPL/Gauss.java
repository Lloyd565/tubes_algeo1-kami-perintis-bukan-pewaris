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
        int countMultiply=0 ;
        int countSwitch = 0 ;
        double[] multiplierList = new double[res.rowEff];
        for (int i = 0; i < res.rowEff ; i++) {
            int rowMax = i;
            double maxEl = Math.abs(res.matrix[i][i]);
            for (int k = i + 1; k < res.rowEff; k++) {
                if(Math.abs(res.matrix[k][i]) > maxEl) {
                maxEl = Math.abs(res.matrix[k][i]);
                rowMax = k;
                }
            }
            if (rowMax != i) {
                res = obe.swapRows(res, i, rowMax);
                System.out.println("Menukar baris " + (i+1) + " dengan baris " + (rowMax+1));
                matrix.writeMatrix(res);
                countSwitch ++;
            }
            if (res.matrix[i][i] == 0) {
                continue;
            }
            for (int k = i + 1;k< res.rowEff; k++){
                double factor = res.matrix[k][i] / res.matrix[i][i];
                res = obe.subMultiplyRow(res, k, i, factor);
                System.out.printf("Mengurangi baris %d dengan baris %d dikali %.3f\n", k+1, i+1, factor);
                matrix.writeMatrix(res);
            }
        }
        return new FormatOBEGauss(res,multiplierList,countSwitch,countMultiply);
    }
    public double[] backwardSubstitution(Matrix matrix) {
        Operators op = new Operators();
        Matrix res = op.copyMatrix(matrix);
        double[] solutions = new double[res.rowEff];
        for (int i = res.rowEff - 1; i >= 0; i--) {
            solutions[i] = res.matrix[i][res.colEff - 1];
            for (int j = i + 1; j < res.colEff - 1; j++) {
                solutions[i] -= res.matrix[i][j] * solutions[j];
            }
            solutions[i] /= res.matrix[i][i];
        }
        return solutions;
    }

    public double[] gaussMethod(Matrix matrix)  {
        Operators op = new Operators();
        Matrix res = op.copyMatrix(matrix);
        double[] solutions = new double[res.rowEff];
        FormatOBEGauss hasil = forwardElimination(res);
        solutions = backwardSubstitution(hasil.getHasilMatrix());
        return solutions ;
    } 
}

