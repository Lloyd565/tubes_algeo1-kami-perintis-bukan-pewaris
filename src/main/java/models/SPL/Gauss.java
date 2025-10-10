package models.SPL;
import datatypes.Matrix;
import datatypes.Operators;
import helpers.OBE;
import helpers.FormatOBEGauss;

public class Gauss {
    
    public FormatOBEGauss forwardElimination(Matrix matrix) {
        Operators op = new Operators();
        OBE obe = new OBE();
        Matrix res = op.copyMatrix(matrix);
        int countMultiply = 0;
        int countSwitch = 0;
        double[] multiplierList = new double[res.rowEff];
        
        int currentRow = 0; // Track baris pivot saat ini
        
        // Loop melalui KOLOM, bukan baris (ini yang penting!)
        for (int col = 0; col < res.colEff - 1 && currentRow < res.rowEff; col++) {
            
            // Cari baris dengan elemen terbesar di kolom ini (partial pivoting)
            int rowMax = currentRow;
            double maxEl = Math.abs(res.matrix[currentRow][col]);
            
            for (int k = currentRow + 1; k < res.rowEff; k++) {
                if (Math.abs(res.matrix[k][col]) > maxEl) {
                    maxEl = Math.abs(res.matrix[k][col]);
                    rowMax = k;
                }
            }
            
            // Jika kolom ini semua nol (atau sangat kecil), skip (variabel bebas)
            if (Math.abs(maxEl) < 1e-10) {
                System.out.println("Kolom " + col + " tidak memiliki pivot (variabel bebas)");
                continue; // Pindah ke kolom berikutnya tanpa increment currentRow
            }
            
            // Swap rows jika perlu
            if (rowMax != currentRow) {
                res = obe.swapRows(res, currentRow, rowMax);
                System.out.println("Menukar baris " + currentRow + " dengan baris " + rowMax);
                countSwitch++;
            }
            
            // Eliminasi baris di bawah pivot
            for (int k = currentRow + 1; k < res.rowEff; k++) {
                double factor = res.matrix[k][col] / res.matrix[currentRow][col];
                res = obe.subMultiplyRow(res, k, currentRow, factor);
                System.out.printf("Mengurangi baris %d dengan baris %d dikali %.3f\n", k+1, currentRow+1, factor);
                countMultiply++;
            }
            
            currentRow++; // Pindah ke baris berikutnya untuk pivot berikutnya
        }
        
        return new FormatOBEGauss(res, multiplierList, countSwitch, countMultiply);
    }
    
    public double[] backwardSubstitution(Matrix matrix) {
        Operators op = new Operators();
        Matrix res = op.copyMatrix(matrix);
        double[] solutions = new double[res.colEff - 1]; // Jumlah variabel
        
        // Identifikasi posisi pivot untuk setiap baris
        int[] pivotCols = new int[res.rowEff];
        for (int i = 0; i < res.rowEff; i++) {
            pivotCols[i] = -1; // Default: tidak ada pivot
            for (int j = 0; j < res.colEff - 1; j++) {
                if (Math.abs(res.matrix[i][j]) > 1e-10) {
                    pivotCols[i] = j;
                    break;
                }
            }
        }
        
        // Backward substitution dari bawah ke atas
        for (int i = res.rowEff - 1; i >= 0; i--) {
            int pivotCol = pivotCols[i];
            if (pivotCol == -1) continue; // Skip baris kosong
            
            solutions[pivotCol] = res.matrix[i][res.colEff - 1];
            
            // Kurangi dengan variabel yang sudah diketahui
            for (int j = pivotCol + 1; j < res.colEff - 1; j++) {
                solutions[pivotCol] -= res.matrix[i][j] * solutions[j];
            }
            
            solutions[pivotCol] /= res.matrix[i][pivotCol];
        }
        
        return solutions;
    }

    public double[] gaussMethod(Matrix matrix) {
        Operators op = new Operators();
        Matrix res = op.copyMatrix(matrix);
        double[] solutions = new double[res.colEff - 1];
        FormatOBEGauss hasil = forwardElimination(res);
        solutions = backwardSubstitution(hasil.getHasilMatrix());
        return solutions;
    } 
}