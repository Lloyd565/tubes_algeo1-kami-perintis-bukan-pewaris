package models.InverseMatrix;

import datatypes.*;
import models.SPL.GaussJordan;

public class AugmentedMethod {
    Operators op = new Operators();
    GaussJordan gj = new GaussJordan();

    public Matrix makeLeftIdentity (Matrix red) {
        int n = red.rowEff;
        int m = red.colEff;
        Matrix normalized = new Matrix(n, m);

        for (int i = 0; i < n; i++) {
            double pivot = red.matrix[i][i];
            // Matriks singular
            if (Math.abs(pivot) < 1e-12) {
                System.out.println("Matriks singular, tidak dapat diinvers.");
                return null;
            }

            for (int j = 0; j < m; j++) {
                normalized.matrix[i][j] = red.matrix[i][j] / pivot;
            }
        }
    return normalized;
}

    public Matrix InverseMatrix(Matrix M) {
        int m = M.rowEff;
        Matrix augmented = new Matrix(m, 2*m);
        Matrix identity = op.makeIdentityMatrix(m);

        // Bentuk [A | I]
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < m; j++) {
                augmented.matrix[i][j] = M.matrix[i][j];
                augmented.matrix[i][j + m] = identity.matrix[i][j];
            }
        }

        Matrix reduced = gj.gaussJordanMethod(augmented);

        Matrix normalized = makeLeftIdentity(reduced);
        if (normalized == null) {
            return null;
        }

        Matrix inverse = new Matrix(m, m);
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < m; j++) {
                inverse.matrix[i][j] = normalized.matrix[i][j + m];
            }
        }

        op.errorRounding(inverse);
        return inverse;
    }

}
