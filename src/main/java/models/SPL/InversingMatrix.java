package models.SPL;

import datatypes.*;
import models.InverseMatrix.AugmentedMethod;
import models.SPL.GaussJordan;

public class InversingMatrix {
    Operators op = new Operators();
    AugmentedMethod inv = new AugmentedMethod();
    GaussJordan gj = new GaussJordan();

    public void InversingMethod (Matrix M)
    {
        Matrix M1 = op.removeLastColumn(M);
        Matrix M2 = op.getLastColumn(M);
        if (M1.rowEff != M1.colEff)
        {
            System.out.println("Matriks perlu " + M1.colEff + "persamaan untuk dapat dicari solusinya");
        }
        else if (M.isMatrixSquare(M))
        {
            System.out.println("Tidak dapat memakai metode ini karena matriks bukan matriks persegi");
        }
        else
        {
            M1 = inv.InverseMethod(M1);
            M2 = op.multiplyMatrix(M1, M2);

            System.out.println("Matriks Hasil: ");
            M2.writeMatrix(M2);
            System.out.println();
            System.out.println("Solusi SPL: ");
            for (int i = 0; i < M2.rowEff;i++){
                System.out.print("x" + (i+1) + "=" + M2.matrix[i][0]);
                System.out.println();
            }
        }
    }
}
