package models.SPL.driver;
import datatypes.Matrix;
import models.SPL.CramerRule;
import models.SPL.GaussJordan; 
public class DriverGaussJordan {
    public static void main(String[] args) {
        GaussJordan gj = new GaussJordan();
        CramerRule cr = new CramerRule();
        Matrix matrix = new Matrix(3, 4);
        matrix.matrix[0][0] = -1;
        matrix.matrix[0][1] = 2;
        matrix.matrix[0][2] = -3;
        matrix.matrix[0][3] = 1;
        matrix.matrix[1][0] = 2;
        matrix.matrix[1][1] = 0;
        matrix.matrix[1][2] = 1;
        matrix.matrix[1][3] = 0;
        matrix.matrix[2][0] = 3;
        matrix.matrix[2][1] = -4;
        matrix.matrix[2][2] = 4;
        matrix.matrix[2][3] = 2;
        Matrix result = gj.gaussJordanMethod(matrix);
        System.out.println("Hasil Eliminasi Gauss-Jordan:");
        for (int i = 0; i < result.rowEff; i++) {
            for (int j = 0; j < result.colEff; j++) {
                System.out.print(result.matrix[i][j] + " ");
            }
            System.out.println();
        }
        Matrix result2 = cr.cramerRule(matrix) ;
        result.writeMatrix(result2);

    }
}