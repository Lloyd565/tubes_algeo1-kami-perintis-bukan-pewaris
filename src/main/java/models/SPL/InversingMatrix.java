package models.SPL;

import datatypes.*;
import models.InverseMatrix.AugmentedMethod;
import models.Determinan.Determinan;

public class InversingMatrix {
    Operators op = new Operators();
    AugmentedMethod inv = new AugmentedMethod();

    public Matrix InversingMethod(Matrix M)
    {
        Matrix M1 = op.removeLastColumn(M);
        Matrix M2 = op.getLastColumn(M);
        
        if (!M1.isMatrixSquare(M1))
        {
            System.out.println("ERROR: Matriks koefisien harus persegi (n×n) untuk metode invers.");
            System.out.println("Matriks saat ini: " + M1.rowEff + "×" + M1.colEff);
            return null;
        }

        Determinan det = new Determinan();
        double detValue = det.cofactorExpansion(M1);
        
        if (Math.abs(detValue) < 1e-12)
        {
            System.out.println("ERROR: Matriks singular (det = 0), tidak dapat diinvers.");
            System.out.println("SPL tidak memiliki solusi unik.");
            return null;
        }
        
        Matrix inverseM1 = inv.InverseMatrix(M1);
        if (inverseM1 == null)
        {
            System.out.println("ERROR: Gagal menghitung invers matriks.");
            return null;
        }
        
        Matrix solution = op.multiplyMatrix(inverseM1, M2);
        return solution;
    }
}

// public class InversingMatrix {
//     Operators op = new Operators();
//     AugmentedMethod inv = new AugmentedMethod();
//     GaussJordan gj = new GaussJordan();

//     public Matrix InversingMethod (Matrix M)
//     {
//         M.writeMatrix(M);
//         Matrix M1 = op.removeLastColumn(M);
//         Matrix M2 = op.getLastColumn(M);
//         if (M1.rowEff != M1.colEff)
//         {
//             System.out.println("Matriks perlu " + (M1.colEff - 1) + "persamaan untuk dapat dicari solusinya");
//         }
//         else if (!M1.isMatrixSquare(M1))
//         {
//             M2.writeMatrix(M2);
//             M1.writeMatrix(M1);
//             System.out.println("Tidak dapat memakai metode ini karena matriks bukan matriks persegi");
//         }
//         else
//         {
//             M1 = inv.InverseMatrix(M1);
//             M2 = op.multiplyMatrix(M1, M2);
//         }

//         return M2;
//     }
// }
