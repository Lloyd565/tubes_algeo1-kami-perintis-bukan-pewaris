package models.InverseMatrix;
import datatypes.Matrix;
import datatypes.Operators;
import models.Determinan.CofactorExpansion;
import models.Determinan.Determinan ;


public class AdjointMatrix {
    /*
    INVERSE MATRIX 
    inverseMatrix(m) mengembalikan matriks balikan dari m, dengan m adalah matriks persegi
    Prekondisi: m adalah matriks persegi dan determinan(m) != 0
     */
    public Matrix adjointMatrix(Matrix m){
        CofactorExpansion cofactorExpansion = new CofactorExpansion();
        Operators op = new Operators();
        Matrix adjoint = cofactorExpansion.cofactorMatrix(m);
        adjoint = op.transposeMatrix(adjoint);
        return adjoint;
    }

    public Matrix inverseMatrix (Matrix m){
        Determinan determinan = new Determinan() ; 
        Operators op = new Operators() ;
        Matrix adjoint = adjointMatrix(m) ;
        Double det = determinan.cofactorExpansion(m) ;
        Matrix inverse = op.multiplyMatrixByX(adjoint, 1/det) ;

        op.errorRounding(inverse);
        return inverse ;
    }
}
