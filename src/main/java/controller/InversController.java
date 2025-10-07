package controller;
import datatypes.Matrix;
import models.InverseMatrix.AdjointMatrix;
import models.InverseMatrix.AugmentedMethod;
import models.Determinan.*;
public class InversController {
    public Matrix calculateInverse(Matrix matrix, String method) {
        AdjointMatrix adjointMatrix = new AdjointMatrix();
        AugmentedMethod augmentedMethod = new AugmentedMethod();
        Determinan cariDeterminan = new Determinan();
        //Periksa apakah matriks bisa di-inverse atau tidak
        double det;
        if (cariDeterminan.determinanOBE(matrix) == 0 || cariDeterminan.cofactorExpansion(matrix) == 0) {
            System.out.println("Matriks tidak memiliki invers karena determinannya nol.");
            return null;
        }
        
        // Pilih metode berdasarkan input pengguna
        if (method.equals("Adjoint")) {
            return adjointMatrix.inverseMatrix(matrix);
        } else if (method.equals("Gauss-Jordan")) {
            return augmentedMethod.InverseMethod(matrix);
        }
        else {
            throw new IllegalArgumentException("Metode invers tidak dikenal: " + method);
        }
    }
}
