package models.Determinan.driver;
import datatypes.Matrix;
import models.Determinan.Determinan;

public class DriverDet {
    public static void main(String[] args) {
        Determinan det = new Determinan();
        Matrix matrix = new Matrix(3, 4);
        matrix.matrix[0][0] = 4;
        matrix.matrix[0][1] = 3;
        matrix.matrix[0][2] = 2;
        matrix.matrix[0][3] = 1;
        matrix.matrix[1][0] = 3;
        matrix.matrix[1][1] = 2;
        matrix.matrix[1][2] = 1;
        matrix.matrix[1][3] = 0;
        matrix.matrix[2][0] = 2;
        matrix.matrix[2][1] = 1;
        matrix.matrix[2][2] = 0;
        matrix.matrix[2][3] = 0;
        double result = det.determinanOBE(matrix);
        System.out.println("Determinan Matriks: " + result);
    }
}
