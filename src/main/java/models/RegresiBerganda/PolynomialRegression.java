package models.RegresiBerganda;

import datatypes.Matrix;
import datatypes.Operators;
import models.InverseMatrix.AdjointMatrix;
import java.util.*;

public class PolynomialRegression {
    
    public double predict (double[] coeffs, List<int[]> basis, double[] x) {
        System.out.println("==================================================");
        System.out.printf("Memulai Prediksi Y untuk X = %s\n", Arrays.toString(x));
        
        double res = 0.0;
        for (int i = 0; i < coeffs.length; i++) {
            double term = coeffs[i];
            int[] exp = basis.get(i);
            
            // Catat istilah awal (koefisien)
            System.out.printf("-> Term %d (Koefisien a%d = %.3f): ", i, i, coeffs[i]);

            // Hitung basis (X^p)
            StringBuilder basisString = new StringBuilder();
            for (int j = 0; j < exp.length; j++) {
                if (exp[j] > 0) {
                    double xVal = x[j];
                    term *= Math.pow(xVal, exp[j]);
                    basisString.append(String.format("(%.3f)^%d * ", xVal, exp[j]));
                }
            }
            
            // Menghapus " * " terakhir jika ada basis selain konstanta
            String finalBasis = basisString.length() > 0 ? basisString.substring(0, basisString.length() - 3) : "1";
            
            System.out.printf("%.3f * (%s) = %.3f\n", coeffs[i], finalBasis, term);
            
            res += term;
        }
        
        System.out.printf("Hasil Prediksi Y (Total) = %.3f\n", res);
        return res;
    }

    /* Polynomial Regression Coefficient
     * Menghitung koefisien regresi polinomial menggunakan metode least squares (a = (X^T * X)^-1 * X^T * b)
     */
    public Matrix PolynomRegCoff(Matrix X, Matrix b){
        System.out.println("Memulai Perhitungan Koefisien Regresi Polinomial (Metode Least Squares).");
        System.out.printf("Matriks Koefisien X: %dx%d. Matriks Hasil b: %dx%d.\n", X.rowEff, X.colEff, b.rowEff, b.colEff);

        Operators op = new Operators();
        AdjointMatrix adj = new AdjointMatrix(); 

        //Hitung X^T
        System.out.println("Menghitung Transpose Matriks X (X^T).");
        Matrix Xt = op.transposeMatrix(X) ;
        
        //Hitung X^T * X
        System.out.println("Menghitung X^T * X.");
        Matrix XtX = op.multiplyMatrix(Xt, X) ;
        
        //Hitung (X^T * X)^-1
        System.out.println("Menghitung Invers Matriks (X^T * X)^-1.");
        // Asumsi adj.inverseMatrix mencetak lognya sendiri
        Matrix XtX_inv = adj.inverseMatrix(XtX) ;
        
        if (XtX_inv == null) {
            System.out.println("ERROR: Matriks (X^T * X) singular. Regresi tidak dapat diselesaikan.");
            return null;
        }
        
        //Hitung (X^T * X)^-1 * X^T
        System.out.println("Menghitung (X^T * X)^-1 * X^T.");
        Matrix XtX_inv_Xt = op.multiplyMatrix(XtX_inv, Xt) ;
        
        //Hitung a = (X^T * X)^-1 * X^T * b
        System.out.println("Menghitung Koefisien Regresi Akhir a = [ (X^T * X)^-1 * X^T ] * b.");
        Matrix a = op.multiplyMatrix(XtX_inv_Xt, b) ;
        

        return a ;
    }
}