package models.Determinan.driver;
import datatypes.Matrix;
import models.Determinan.CofactorExpansion;
import models.Determinan.Determinan;
public class DriverDet {
    public static void main(String[] args) {
        CofactorExpansion detCof = new CofactorExpansion();
        Determinan detOBE = new Determinan();

        Matrix matrix = new Matrix(5,5 );
        matrix.matrix[0][0] = 3;
        matrix.matrix[0][1] = 0;
        matrix.matrix[0][2] = 0;
        matrix.matrix[0][3] = 3;
        matrix.matrix[0][4] = 0;

        matrix.matrix[1][0] = -3;
        matrix.matrix[1][1] = 0;
        matrix.matrix[1][2] = -2;
        matrix.matrix[1][3] = 0;
        matrix.matrix[1][4] = 0;

        matrix.matrix[2][0] = 0;
        matrix.matrix[2][1] = -1;
        matrix.matrix[2][2] = 0;
        matrix.matrix[2][3] = 0;
        matrix.matrix[2][4] = -3;

        matrix.matrix[3][0] = 0;
        matrix.matrix[3][1] = 0;
        matrix.matrix[3][2] = 0;
        matrix.matrix[3][3] = 3;
        matrix.matrix[3][4] = 3;

        matrix.matrix[4][0] = 0;
        matrix.matrix[4][1] = -1;
        matrix.matrix[4][2] = 2;
        matrix.matrix[4][3] = 0;
        matrix.matrix[4][4] = 1;


        double result = detCof.cofactorExpansion(matrix);
        double resultOBE = detOBE.determinanOBE(matrix);
        System.out.println("Determinan Matriks (Dengan Ekspansi Kofaktor): " + result);
        System.out.println("Determinan Matriks (Dengan OBE): " + resultOBE);
    }
}