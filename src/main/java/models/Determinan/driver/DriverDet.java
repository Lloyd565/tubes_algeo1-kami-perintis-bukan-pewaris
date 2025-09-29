package models.Determinan.driver;
import datatypes.Matrix;
import models.Determinan.Determinan;

public class DriverDet {
    public static void main(String[] args) {
        Determinan det = new Determinan();
        Matrix matrix = new Matrix(3,3 );
        matrix.matrix[0][0] = 1;
        matrix.matrix[0][1] = 2;
        matrix.matrix[0][2] = 5;

        matrix.matrix[1][0] = 2;
        matrix.matrix[1][1] = 4;
        matrix.matrix[1][2] = 8;

        matrix.matrix[2][0] = 3;
        matrix.matrix[2][1] = 6;
        matrix.matrix[2][2] = 9;

        double result = det.determinanOBE(matrix);
        System.out.println("Determinan Matriks: " + result);
    }
}