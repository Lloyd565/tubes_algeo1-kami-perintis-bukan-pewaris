package models.Interpolasi.driver;
import datatypes.Matrix;
import models.Interpolasi.Polinomial;
import controller.InterpolasiController;
public class driverPolinomial {
    public static void main(String[] args) {
        Polinomial polinomial = new Polinomial();
        Matrix points = new Matrix(4,2);
        points.matrix[0][0] = 1;
        points.matrix[0][1] = 1;

        points.matrix[1][0] = 2;
        points.matrix[1][1] = 4;

        points.matrix[2][0] = 3;
        points.matrix[2][1] = 9;

        points.matrix[3][0] = 4;
        points.matrix[3][1] = 16;

        double[] koef = polinomial.getListKoefiesien(points);
        for(int i = 0; i<koef.length;i++){
            System.out.println(koef[i]);
        }
        InterpolasiController c = new InterpolasiController();
        String eq = c.createPolynomialEquationString(koef);
        System.out.println(eq);
    }
}
