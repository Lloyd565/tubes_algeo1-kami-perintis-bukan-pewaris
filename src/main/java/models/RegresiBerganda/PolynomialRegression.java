package models.RegresiBerganda;

import datatypes.Matrix;
import datatypes.Operators;
import models.InverseMatrix.AdjointMatrix;
import java.util.*;

public class PolynomialRegression {
    private double[]coeffs;
    private List<int[]> basis;
    /*TO-DO LIST
     * CONTROLLER
     * - (1) Buat fungsi menerima titik sampel dan derajat pangkat sesuai dengan arahan di petunjuk yang menerima 
     * - (2) Buat fungsi yang memparsing pembacaan file/inputan user (yaitu fungsi (1)) menjadi matriks koefisien X dan matriks konstanta b 
     * - (3) Buat fungsi yang dapat membuat persamaan regresi dari matriks solusi koefisien a
     * 
     * MODELS
     * - (4) Buat fungsi yang dapat menghitung regresi y_t dari input-input nilai x_{t,1}, x_{t,2}, ..., x_{t,n} (tentunya sudah harus didapatkan koefisien a terlebih dahulu)
     */
    
    public double predict (double[] coeffs, List<int[]> basis, double[] x) {
        double res = 0.0;
        for (int i = 0; i < coeffs.length; i++) {
            double term = coeffs[i];
            int[] exp = basis.get(i);
            for (int j = 0; j < exp.length; j++) {
                if (exp[j] > 0) {
                    term *= Math.pow(x[j], exp[j]);
                }
            }
            res += term;
        }
        return res;
    }

    /* Polynomial Regression Coefficient
        * Menghitung koefisien regresi polinomial menggunakan metode least squares
     * @param X : Matriks nilai-nilai koefisien (X) berukuran n x p
     * @param b : Matriks nilai-nilai konstanta (b) berukuran p x 1
     * @return matriks solusi koefisien regresi (a) berukuran n x 1
     */
    public Matrix PolynomRegCoff(Matrix X, Matrix b){
        Operators op = new Operators();
        AdjointMatrix adj = new AdjointMatrix(); 

        Matrix Xt = op.transposeMatrix(X) ;
        Matrix XtX = op.multiplyMatrix(Xt, X) ;
        Matrix XtX_inv = adj.inverseMatrix(XtX) ;
        Matrix XtX_inv_Xt = op.multiplyMatrix(XtX_inv, Xt) ;
        Matrix a = op.multiplyMatrix(XtX_inv_Xt, b) ;

        return a ;
        
    }
}
