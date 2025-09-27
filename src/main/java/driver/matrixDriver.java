package driver;

import java.util.Scanner;

import datatypes.Matrix;

public class matrixDriver {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int pilihan  ;
        // Pilihan Fitur
        do { 
            System.out.println("Silahkan pilih fitur yang ingin anda gunakan!") ;
            System.out.println("1. Sistem Persamaan Linear") ;
            System.out.println("2. Determinan") ;
            System.out.println("3. Matriks Balikan") ;
            System.out.println("4. Interpolasi");
            System.out.println("5. Regresi Polinomial") ;
            System.out.println("6. Keluar Program") ;
            
            System.out.print("Pilihan Program: ") ;
            pilihan = sc.nextInt() ;

            switch (pilihan) {
                case 1 :
                    System.out.println("SISTEM PERSAMAAN LINEAR") ;
                    break ;
                case 2 :
                    System.out.println("DETERMINAN") ;
                    break ;
                case 3 : 
                    System.out.println("MATRIKS BALIKAN") ;
                    break ;
                case 4 :
                    System.out.println("INTERPOLASI") ;
                    break ;
                case 5 :
                    System.out.println("REGRESI POLINOMIAL") ;
                    break ;
                default:
                     System.out.println("Pilihan tidak valid!");
            }
            System.out.println(); // kasih spasi biar rapi
        } while (pilihan != 6);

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