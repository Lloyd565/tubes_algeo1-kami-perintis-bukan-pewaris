package models.Interpolasi;
import datatypes.Matrix;
import models.SPL.Gauss;

public class Polinomial {
    
    // Fungsi ini menghitung koefisien polinomial interpolasi
    public double[] getListKoefiesien(Matrix points){
        int n = points.rowEff;
        Matrix augmentedMatrix = new Matrix(n, n + 1);
        
        // 1. Membangun Matriks Augmentasi [A | B]
        // Baris i: [x_i^0, x_i^1, x_i^2, ..., x_i^(n-1) | y_i]
        for(int i = 0; i < n; i++){
            double x = points.matrix[i][0];
            double y = points.matrix[i][1];
            for(int j = 0; j < n; j++){
                // Kolom j (j=0 adalah x^0=1, j=1 adalah x^1, dst.)
                augmentedMatrix.matrix[i][j] = Math.pow(x, j);
            }
            // Kolom terakhir (n) adalah nilai y
            augmentedMatrix.matrix[i][n] = y;
        }
        
        // 2. Menyelesaikan SPL [A | B] menggunakan metode Gauss
        // Koefisien yang dikembalikan adalah [c0, c1, ..., c(n-1)]
        Gauss gauss = new Gauss();
        double[] coefficients = gauss.gaussMethod(augmentedMatrix);
        
        return coefficients;
    }
    
    
    // Fungsi interpolasiPolinomial yang sudah ada (diperbarui untuk menggunakan getListKoefiesien)
    public Matrix interpolasiPolinomial(Matrix points, Double predictX){
        int n = points.rowEff;
        
        // Menggunakan fungsi baru untuk mendapatkan koefisien
        double[] coefficients = getListKoefiesien(points); 
        
        // 1. Evaluasi nilai Y (hasil)
        double result = 0.0;
        for(int i = 0; i < n; i++){
            // result = c0*x^0 + c1*x^1 + ...
            result += coefficients[i] * Math.pow(predictX, i);
        }
        
        // 2. Menggabungkan koefisien dan hasil prediksi ke dalam Matrix output
        // Struktur Matrix output: 
        // Baris i, Kolom 0: Koefisien c_i
        // Baris 0, Kolom 1: Hasil prediksi Y
        
        // Buat matriks hasil yang berukuran n x 2
        Matrix resultMatrix = new Matrix(n, 2);
        
        for(int i = 0; i < n; i++) {
            // Kolom 0 menyimpan Koefisien c_i
            resultMatrix.matrix[i][0] = coefficients[i];
        }
        
        // Baris 0, Kolom 1 menyimpan hasil prediksi Y
        resultMatrix.matrix[0][1] = result;
        
        // Catatan: Baris-baris lain pada Kolom 1 tidak digunakan/dibiarkan 0.
        // Jika Anda ingin koefisien menjadi matriks kolom 1xN, Anda harus mengubah struktur ini.
        // Saat ini mengikuti struktur yang disiratkan di CalculationPresenter.java:
        // double predictedY = interpolasiResult.matrix[0][1];
        
        return resultMatrix;
    }
}