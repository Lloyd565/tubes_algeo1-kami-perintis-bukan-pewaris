package models.RegresiBerganda;

import datatypes.Matrix;
import datatypes.Operators;
import models.InverseMatrix.AdjointMatrix;


public class PolynomialRegression {
    /* FUNGSI UTAMA
     * @param X : Matriks nilai-nilai koefisien (X) berukuran n x p
     * @param b : Matriks nilai-nilai konstanta (b) berukuran p x 1
     * @return matriks solusi koefisien regresi (a) berukuran n x 1
     */
    public Matrix PolynomRegSolution(Matrix X, Matrix b){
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
