package helpers;

import datatypes.Matrix;
import datatypes.Operators;

public class OBE {
    Operators op = new Operators();

    public Matrix swapRows (Matrix M, int row1, int row2)
    {
        Matrix res = op.copyMatrix(M);

        double[] temp = res.matrix[row1];
        res.matrix[row1] = res.matrix[row2];
        res.matrix[row2] = temp;

        return res;
    }

    public Matrix multiplyRowByConst (Matrix M, int row, double x)
    {
        Matrix res = op.copyMatrix(M);

        for (int j = 0; j < res.colEff; j++)
        {
            res.matrix[row][j] *= x;
        }

        return res;
    }

    public Matrix subMultiplyRow (Matrix M, int row1, int row2, double x)
    {
        Matrix res = op.copyMatrix(M);

        for (int j = 0; j < res.colEff; j++)
        {
            res.matrix[row1][j] -= res.matrix[row2][j] * x;
        }
        return res;
    }

    // public Matrix pivotZeroRows (Matrix M)
    // {
    //     Matrix res = op.copyMatrix(M);
    //     boolean swap;
    //     int col = 0;
    //     int lenNonZero = 0;
    //     int rowSearch = 0;
    //     while ((lenNonZero < res.rowEff) && (col < res.colEff))
    //     {
    //         swap = false;
    //         if (res.matrix[rowSearch][col] == 0)
    //         {
    //             rowSearch = lenNonZero + 1;
    //             while ((rowSearch < res.rowEff) && (!swap))
    //             {
    //                 if (res.matrix[rowSearch][col] == 0)
    //                 {
    //                     rowSearch++;
    //                 }
    //                 else
    //                 {
    //                     swap = true;
    //                     res = swapRows(res, rowSearch, lenNonZero);
    //                     lenNonZero++;
    //                 }
    //             }
    //             if (!swap)
    //             {
    //                 col++;
    //             }
    //         }
    //         else
    //         {
    //             lenNonZero++;
    //         }
    //     }

    //     return res;
    // }

   public Matrix pivotZeroRows(Matrix M) {
       Matrix res = op.copyMatrix(M);

       int row = 0;
       for (int col = 0; col < res.colEff && row < res.rowEff; col++) {
           if (res.matrix[row][col] == 0) {
               for (int r = row + 1; r < res.rowEff; r++) {
                   if (res.matrix[r][col] != 0) {
                       res = swapRows(res, row, r);
                       break;
                   }
               }
           }

           if (res.matrix[row][col] != 0) {
               row++;
           }
       }

       return res;
   }
}
