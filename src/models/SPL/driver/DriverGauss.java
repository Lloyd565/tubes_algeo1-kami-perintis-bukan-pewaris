package models.SPL.driver;
import datatypes.Matrix;
import models.SPL.Gauss;
public class DriverGauss {
    public static void main(String[] args) {
        Gauss g = new Gauss();
        Matrix m = new Matrix(3,4);
        m.matrix[0][0] = 0;
        m.matrix[0][1] = 2;
        m.matrix[0][2] = 1;
        m.matrix[0][3] = 4;
        m.matrix[1][0] = 1;
        m.matrix[1][1] = -1;
        m.matrix[1][2] = 2;
        m.matrix[1][3] = 2;
        m.matrix[2][0] = 3;
        m.matrix[2][1] = 3;
        m.matrix[2][2] = 1;
        m.matrix[2][3] = 1;
        double[] solutions = g.gaussMethod(m);
        for(int i= 0;i<m.rowEff;i++){
            System.out.println(solutions[i]);
        }
    }
    
}
