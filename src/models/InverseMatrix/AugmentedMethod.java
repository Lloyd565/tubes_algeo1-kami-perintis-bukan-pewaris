package models.InverseMatrix;

import datatypes.*;
import models.SPL.GaussJordan;

public class AugmentedMethod {
    Operators op = new Operators();
    GaussJordan gj = new GaussJordan();

    public Matrix InverseMethod (Matrix M)
    {
        int m = M.rowEff;
        Matrix augmented = new Matrix(m, 2*m);
        Matrix identity = op.makeIdentityMatrix(m);

        for (int i = 0; i < m; i++)
        {
            for (int j = 0; j < m; j++)
            {
                augmented.matrix[i][j] = M.matrix[i][j];
                augmented.matrix[i][j + m] = identity.matrix[i][j];
            }
        }

        Matrix reduced = gj.gaussJordanMethod(augmented);
        Matrix inverse = new Matrix(m,m);
        for (int i = 0; i < m; i++)
        {
            for (int j = 0; j < m; j++)
            {
                inverse.matrix[i][j] = reduced.matrix[i][j+m];
            }
        }
        op.errorRounding(inverse);
        return inverse;
    }
}
