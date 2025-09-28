package models.SPL.driver;
import datatypes.Matrix;
import models.SPL.GaussJordan;
public class DriverGaussJordan {
    public static void main(String[] args) {
        GaussJordan gj = new GaussJordan();
        Matrix matrix = new Matrix(3, 4);
        matrix.matrix[0][0] = 2;
        matrix.matrix[0][1] = 1;
        matrix.matrix[0][2] = -1;
        matrix.matrix[0][3] = 8;
        matrix.matrix[1][0] = -3;
        matrix.matrix[1][1] = -1;
        matrix.matrix[1][2] = 2;
        matrix.matrix[1][3] = -11;
        matrix.matrix[2][0] = -2;
        matrix.matrix[2][1] = 1;
        matrix.matrix[2][2] = 2;
        matrix.matrix[2][3] = -3;
        Matrix result = gj.gaussJordanMethod(matrix);
        System.out.println("Hasil Eliminasi Gauss-Jordan:");
        for (int i = 0; i < result.rowEff; i++) {
            for (int j = 0; j < result.colEff; j++) {
                System.out.print(result.matrix[i][j] + " ");
            }
            System.out.println();
        }
    }
}