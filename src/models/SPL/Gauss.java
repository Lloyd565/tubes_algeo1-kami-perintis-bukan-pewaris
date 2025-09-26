package models.SPL;
import datatypes.Matrix;
import datatypes.Operators;
import java.util.Scanner;
import helpers.OBE;
import helpers.FormatOBEGauss;
public class Gauss {
    public FormatOBEGauss forwardElimination(Matrix matrix) {
        Operators op = new Operators();
        OBE obe = new OBE();
        Matrix res = op.copyMatrix(matrix);
        int countMultiply=0 ;
        int  countSwitch = 0 ;
        double[] multiplierList = new double[res.rowEff];
        res = obe.pivotZeroRows(res);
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
                countSwitch ++;
            }
            for (int k = i + 1;k< res.rowEff; k++){
                double factor = res.matrix[k][i] / res.matrix[i][i];
                res = obe.subMultiplyRow(res, k, i, factor);
            }
        }

        // Menjadikan leading 1
        for (int i = 0; i < res.rowEff; i++) {
            if (res.matrix[i][i] != 0) {
                double factor = 1 / res.matrix[i][i];
                res = obe.multiplyRowByConst(res, i, factor);
                multiplierList[countMultiply] = factor;
                countMultiply ++;
            }
        }
        return new FormatOBEGauss(res,multiplierList,countSwitch,countMultiply);
    }
    public double[] backwardSubstitution(Matrix matrix) {
        Operators op = new Operators();
        OBE obe = new OBE();
        Matrix res = op.copyMatrix(matrix);
        double[] solutions = new double[res.rowEff];
        for (int i = res.rowEff - 1; i >= 0; i--) {
            solutions[i] = res.matrix[i][res.colEff - 1];
            for (int j = i + 1; j < res.colEff - 1; j++) {
                solutions[i] -= res.matrix[i][j] * solutions[j];
            }
        }
        return solutions;
    }

    public double[] gaussMethod(Matrix matrix)  {
        Operators op = new Operators();
        OBE obe = new OBE();
        Matrix res = op.copyMatrix(matrix);
        double[] solutions = new double[res.rowEff];
        FormatOBEGauss hasil = forwardElimination(res);
        solutions = backwardSubstitution(hasil.getHasilMatrix());
        return solutions ;
    } 
}

