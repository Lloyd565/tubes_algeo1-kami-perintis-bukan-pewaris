package models.Determinan.driver;
import datatypes.Matrix;
import models.Determinan.Determinan;

public class DriverDet {
    public static void main(String[] args) {
        Determinan det = new Determinan();
        Matrix matrix = new Matrix(4,4);
        matrix.matrix[0][0] = 3;
        matrix.matrix[0][1] = 1;
        matrix.matrix[0][2] = 2;
        matrix.matrix[0][3] = 0;

        matrix.matrix[1][0] = 0;
        matrix.matrix[1][1] = 4;
        matrix.matrix[1][2] = 1;
        matrix.matrix[1][3] = 5;

        matrix.matrix[2][0] = 2;
        matrix.matrix[2][1] = 0;
        matrix.matrix[2][2] = 3;
        matrix.matrix[2][3] = 1;

        matrix.matrix[3][0] = 1;
        matrix.matrix[3][1] = 2;
        matrix.matrix[3][2] = 0;
        matrix.matrix[3][3] = 2;
        double result = det.determinanOBE(matrix);
        System.out.println("Determinan Matriks: " + result);
    }
}