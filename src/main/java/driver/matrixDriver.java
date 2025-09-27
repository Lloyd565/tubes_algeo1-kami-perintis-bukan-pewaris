package driver;

import java.util.Scanner;

import datatypes.Matrix;

public class matrixDriver {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Input ukuran matriks
        System.out.print("Masukkan jumlah baris: ");
        int mRow = sc.nextInt();
        System.out.print("Masukkan jumlah kolom: ");
        int nCol = sc.nextInt();
        sc.nextLine(); // flush newline biar input matrix tidak loncat

        // Buat matriks
        Matrix M = new Matrix(mRow, nCol);

        System.out.println("Masukkan elemen matriks (dipisahkan spasi, baris per baris):");
        M.readMatrix(mRow, nCol);

        System.out.println("\nMatriks yang dimasukkan:");
        M.writeMatrix(M);

        // Test isMatrixSquare
        if (M.isMatrixSquare(M)) {
            System.out.println("\nMatriks adalah persegi (square matrix).");
        } else {
            System.out.println("\nMatriks bukan persegi (square matrix).");
        }

        // Test isMatrixIdentity
        if (M.isMatrixIdentity(M)) {
            System.out.println("Matriks adalah matriks identitas.");
        } else {
            System.out.println("Matriks bukan matriks identitas.");
        }   

        sc.close();
    }
}