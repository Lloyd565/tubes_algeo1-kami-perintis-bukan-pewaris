package models.Interpolasi;
import datatypes.Matrix;
import models.SPL.Gauss;
public class Polinomial {
    public Matrix interpolasiPolinomial(Matrix points, Double predictX){
        int n = points.rowEff;
        Matrix augmentedMatrix = new Matrix(n, n + 1);
        for(int i = 0; i < n;i++){
            double x = points.matrix[i][0];
            double y = points.matrix[i][1];
            for(int j = 0; j < n; j++){
                augmentedMatrix.matrix[i][j] = Math.pow(x, j);
            }
            augmentedMatrix.matrix[i][n] = y;
            System.out.print("Baris " + i + ": ");
            for(int j = 0; j < n + 1; j++){
                System.out.print(augmentedMatrix.matrix[i][j] + " ");
            }
            System.out.println();
        }
        Gauss gauss = new Gauss();
        double[] coefficients = gauss.gaussMethod(augmentedMatrix);
        double result = 0.0;
        for(int i = 0; i < n; i++){
            result += coefficients[i] * Math.pow(predictX, i);
        }
        Matrix resultMatrix = new Matrix(1,2);
        resultMatrix.matrix[0][0] = predictX;
        resultMatrix.matrix[0][1]= result;
        return resultMatrix;
    }
    
}
