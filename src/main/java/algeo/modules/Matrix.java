package algeo.modules;

import java.util.Scanner;

public class Matrix {
    public Scanner input = new Scanner(System.in);
    public int rowEff;
    public int colEff;
    public double [] [] matrix;

    /*Konstruktor*/
    public Matrix (int mRow, int nCol)
    {
        this.rowEff = mRow;
        this.colEff = nCol;
        this.matrix = new double[mRow][nCol];
    }

    public Matrix()
    {
        // Membuat matriks berukuran 100 x 100 (masih tentatif)
        this.matrix = new double[100][100];
        this.rowEff = 0;
        this.colEff = 0;
    }

    private boolean isValidRowInput(String[] rowElmts, int nCol)
    {
        if (rowElmts.length != nCol)
        {
            System.out.println("Jumlah bilangan tidak sesuai banyak kolom, masukkan " + nCol + " buah bilangan.");
            return false;
        }

        try
        {
            for (String element : rowElmts)
            {
                Double.parseDouble(element);
            }
        }

        catch (NumberFormatException e)
        {
            System.out.println("Terdapat input yang tidak valid, mohon ulangi input.");
            return false;
        }

        return true;
    }

    /* IO */
    public void readMatrix(int mRow, int nCol)
    {
        // Membaca matriks dari input keyboard user
        this.rowEff = mRow;
        this.colEff = nCol;

        for (int row = 0; row < mRow; row++)
        {
            boolean valid = false;
            do
            {
                String line = input.nextLine();
                String[] rowElmts = line.split(" ");

                if (isValidRowInput(rowElmts, this.colEff))
                {
                    for (int col = 0; col < this.colEff; col++)
                    {
                        this.matrix[row][col] = Double.parseDouble(rowElmts[col]);
                    }
                    valid = true;
                }
            }
            while (!valid);
        }
    }

    public void writeMatrix(Matrix M)
    {
        for (int i = 0; i < M.rowEff; i++)
        {
            for (int j = 0; j < M.colEff; j++)
            {
                System.out.print(M.matrix [i][j]);
                System.out.print(" ");
            }
            System.out.println();
        }
    }

    /*Predicate*/
    public Boolean isMatrixSquare(Matrix M)
    {
        return M.colEff == M.rowEff;
    }

    public Boolean isMatrixIdentity(Matrix M)
    {
        if (!isMatrixSquare(M))
        {
            return false;
        }
        else
        {
            for (int i = 0; i < M.rowEff; i++)
            {
                for (int j = 0; j < M.colEff; j++)
                {
                    if (i == j && M.matrix [i][j] != 1)
                    {
                        return false;
                    }
                    else if (i != j && M.matrix [i][j] != 0)
                    {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}


