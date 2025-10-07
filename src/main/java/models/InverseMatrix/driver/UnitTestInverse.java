package models.InverseMatrix.driver;
import datatypes.Matrix;
import models.InverseMatrix.AdjointMatrix;
import models.InverseMatrix.AugmentedMethod;

public class UnitTestInverse {
    public static void main (String[] args){
        Matrix matrix = new Matrix(3,3 );
        AdjointMatrix adj = new AdjointMatrix();
        AugmentedMethod aug = new AugmentedMethod();
        matrix.matrix[0][0] = 0;
        matrix.matrix[0][1] = 1;
        matrix.matrix[0][2] = 2;

        matrix.matrix[1][0] = 1;
        matrix.matrix[1][1] = 0;
        matrix.matrix[1][2] = 3;

        matrix.matrix[2][0] = 4;
        matrix.matrix[2][1] = 5;
        matrix.matrix[2][2] = 6;


        Matrix result = adj.adjointMatrix(matrix);
        result.writeMatrix(result);
        
        Matrix result2 = adj.inverseMatrix(matrix);
        result2.writeMatrix(result2);

        Matrix result3 = aug.InverseMatrix(matrix);
        result3.writeMatrix(result3);
    }
}
