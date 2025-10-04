package controller;
import datatypes.Matrix;
import models.InverseMatrix.AdjointMatrix;
import models.InverseMatrix.AugmentedMethod;
public class InversController {
    public Matrix calculateInverse(Matrix matrix, String method) {
        AdjointMatrix adjointMatrix = new AdjointMatrix();
            AugmentedMethod augmentedMethod = new AugmentedMethod();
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
