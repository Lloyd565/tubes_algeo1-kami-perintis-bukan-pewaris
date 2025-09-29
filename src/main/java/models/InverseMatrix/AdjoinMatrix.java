package models.InverseMatrix;
import datatypes.Matrix;
import datatypes.Operators;
import models.Determinan.CofactorExpansion;

public class AdjoinMatrix {
    /*
    INVERSE MATRIX 
    inverseMatrix(m) mengembalikan matriks balikan dari m, dengan m adalah matriks persegi
    Prekondisi: m adalah matriks persegi dan determinan(m) != 0
     */
    public Matrix adjointMatrix(Matrix m){
        CofactorExpansion cofactorExpansion = new CofactorExpansion();
        Operators op = new Operators();
        Matrix adjoint = cofactorExpansion.cofactorExpansion(m);
        adjoint = op.transposeMatrix(adjoint);
        return adjoint;
    }
    
}
