package driver;

import controller.SPLController;
import controller.SPLController.SPLSolution;
import datatypes.Matrix;
import helpers.IOHelper;
import java.io.IOException;
import java.util.Scanner;

public class SPLmain {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        IOHelper io = new IOHelper();
        SPLController controller = new SPLController();

        try {
            // 1️⃣ Baca matriks dari file
            Matrix augmented = IOHelper.inputMatrixFromFile();
            System.out.println("\nMatriks augmented berhasil dibaca:");
            augmented.writeMatrix(augmented); // pastikan Matrix punya displayMatrix()

            // 2️⃣ Pilih metode penyelesaian
            System.out.println("\nPilih metode penyelesaian SPL:");
            System.out.println("1. Gauss Elimination");
            System.out.println("2. Gauss-Jordan Elimination");
            System.out.println("3. Cramer’s Rule");
            System.out.println("4. Inverse Matrix");
            System.out.print("Masukkan pilihan: ");
            int method = sc.nextInt();

            // 3️⃣ Proses SPL menggunakan controller
            SPLSolution result = controller.solveSPL(augmented, method);

            // 4️⃣ Tampilkan hasil
            System.out.println("\n=== HASIL SOLUSI SPL ===");
            System.out.println("Tipe solusi: " + result.solutionType);
            System.out.println("Metode digunakan: " + result.methodUsed);
            System.out.println();

            if (result.type == 1) {
                // Solusi tunggal
                for (int i = 0; i < result.singleSolution.length; i++) {
                    System.out.printf("x%d = %.3f%n", i + 1, result.singleSolution[i]);
                }
            } else if (result.type == 2) {
                // Solusi tak hingga
                for (String sol : result.parametricSolutions) {
                    System.out.println(sol);
                }
            } else {
                System.out.println("Tidak ada solusi untuk SPL ini.");
            }

        } catch (IOException e) {
            System.out.println("Terjadi kesalahan membaca file: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Kesalahan input: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Kesalahan tidak terduga: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
