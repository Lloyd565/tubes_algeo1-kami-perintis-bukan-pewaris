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

    // Menampilkan matriks
    public double[][] getMatrix() {
        return matrix.matrix;
    }
    public double setMatrixData(int i, int j, double value) {
        return matrix.matrix[i][j] = value;
    }
    public void setMatrixData(double[][] data) {
        this.rows = data.length;
        this.cols = data[0].length;
        this.matrix = new Matrix(this.rows, this.cols);
        this.matrix.matrix = data;
    }
}

