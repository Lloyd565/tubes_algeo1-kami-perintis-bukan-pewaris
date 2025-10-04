package controller;
import javafx.scene.control.TextField;
import datatypes.Matrix;

public class MatrixModel {

    private Matrix matrix;
    private int rows;
    private int cols;
    // Constructor untuk membuat matriks kosong dengan ukuran tertentu
    public MatrixModel(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.matrix = new Matrix(rows, cols);
    }

    // Mengonversi input dari TextField menjadi matriks
    public void setMatrixFromTextFields(TextField[][] matrixFields) {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                String text = matrixFields[i][j].getText().trim(); // Ambil teks dan hilangkan spasi

                try {
                    if (text.isEmpty()) {
                        matrix.matrix[i][j] = 0; // Jika input kosong, set ke 0
                    } else {
                        matrix.matrix[i][j] = Double.parseDouble(text); 
                    }
                } catch (NumberFormatException e) {
                    // Jika input tidak valid, set ke 0
                    matrix.matrix[i][j] = 0;
                }
            }
        }
    }

    // Menampilkan matriks
    public double[][] getMatrix() {
        return matrix.matrix;
    }
}

