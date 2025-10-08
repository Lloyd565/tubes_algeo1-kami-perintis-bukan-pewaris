package models.SPL;
import datatypes.Matrix;
import datatypes.Operators;
import helpers.OBE;
import helpers.FormatOBEGauss;

public class GaussJordan {
    public Matrix backwardElimination (Matrix matrix){
        Operators op = new Operators();
        OBE obe = new OBE();
        Matrix res = op.copyMatrix(matrix);

        for (int i = res.rowEff - 1; i >= 0 ; i--) {
            // Normalisasi agar lead 1
            double pivot = res.matrix[i][i];
            if (Math.abs(pivot) > 1e-9) {
                for (int j = 0; j < res.colEff; j++) {
                    res.matrix[i][j] /= pivot;
                }
            }

            // Eliminasi ke atas
            for (int k = i - 1; k >= 0; k--) {
                double factor = res.matrix[k][i];
                res = obe.subMultiplyRow(res, k, i, factor);
            }
        }
        return res;
    }

    public Matrix gaussJordanMethod (Matrix matrix){
        Gauss g = new Gauss();
        FormatOBEGauss hasilFormat = g.forwardElimination(matrix);
        Matrix res = hasilFormat.getHasilMatrix();
        res = backwardElimination(res);
        return res;
    }
}


// public class GaussJordan {
//     public Matrix backwardElimination (Matrix matrix){
//         Operators op = new Operators();
//         OBE obe = new OBE();
//         Matrix res = op.copyMatrix(matrix);
//         for (int i = res.rowEff - 1; i >= 0 ; i--) {
//             for (int k = i - 1; k >= 0; k--) {
//                 double factor = res.matrix[k][i] / res.matrix[i][i];
//                 res = obe.subMultiplyRow(res, k, i, factor);
//             }
//         }
//         return res;
//     }
//     public Matrix gaussJordanMethod (Matrix matrix){
//         Gauss g = new Gauss();
//         FormatOBEGauss hasilFormat = g.forwardElimination(matrix);
//         Matrix res = hasilFormat.getHasilMatrix();
//         res = backwardElimination(res);
//         res.writeMatrix(res);
//         return res;
//     }
// }
