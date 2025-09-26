package datatypes;

public class Operators {
    /*Operators for matrix*/
    public Matrix multiplyMatrixByX (Matrix M, double x)
    {
        Matrix res = new Matrix(M.rowEff, M.colEff);

        for (int i = 0; i < M.rowEff ; i++)
        {
            for (int j = 0; j < M.colEff; j++)
            {
                res.matrix[i][j] = M.matrix[i][j] * x;
            }
        }

        return res;
    }

    public Matrix multiplyMatrix (Matrix M1, Matrix M2)
    {
        Matrix res = new Matrix(M1.rowEff, M2.colEff);

        for (int i = 0; i < M1.rowEff ; i++)
        {
            for (int j = 0; j < M2.colEff; j++)
            {
                for (int k = 0; k < M1.colEff; k++)
                {
                    res.matrix[i][j] = res.matrix[i][j] + (M1.matrix[i][k] * M2.matrix[k][j]);
                }
            }
        }

        return res;
    }

    public Matrix transposeMatrix (Matrix M)
    {
        Matrix res = new Matrix(M.colEff, M.colEff);

        for (int i = 0; i < M.rowEff ; i++)
        {
            for (int j = 0; j < M.colEff; j++)
            {
                res.matrix[i][j] = M.matrix[j][i];
            }
        }

        return res;
    }

    public Matrix copyMatrix(Matrix M)
    {
        Matrix res = new Matrix(M.rowEff, M.colEff);

        for (int i = 0; i < M.rowEff ; i++)
        {
            for (int j = 0; j < M.colEff; j++)
            {
                res.matrix[i][j] = M.matrix[i][j];
            }
        }

        return res;
    }

    public void errorRounding(Matrix M){
        for (int i =0; i < M.rowEff; i++)
        {
            for (int j = 0; j < M.colEff; j++)
            {
                if (M.matrix[i][j] > 0.99999999999 && M.matrix[i][j] < 1.00000000001)
                {
                    M.matrix[i][j] = 1;
                }
                else if (M.matrix[i][j] > -0.00000000001 && M.matrix[i][j] < 0.00000000001)
                {
                    M.matrix[i][j] = 0;
                }
            }
        }
    }
}
