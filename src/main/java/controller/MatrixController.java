package controller;
import javafx.scene.control.TextField;
import datatypes.Matrix;
import models.Determinan.CofactorExpansion;
import models.Determinan.Determinan;

public class MatrixController {
    private MatrixModel model;
    private CofactorExpansion caraKofaktor = new CofactorExpansion();
    // OBE
    private Determinan caraOBE = new Determinan();

    public MatrixController(MatrixModel model) {
        this.model = model;
    }

    // Membaca input dari GUI dan mengonversinya menjadi matriks
    public void updateMatrixFromTextFields(TextField[][] matrixFields) {
        model.setMatrixFromTextFields(matrixFields); // Mengupdate matriks di model berdasarkan input dari TextField
    }

    // Mendapatkan matriks dari model
    public double[][] getMatrix() {
        return model.getMatrix();
    }

    // Menghitung determinan matriks
    public double calculateDeterminant(Matrix matrix, String method) {
        // Kasus menggunakan OBE
        if (method.equals("OBE")) {
            return caraOBE.determinanOBE(matrix);
        }
        // Kasus menggunakan ekspansi kofaktor
        else if (method.equals("Kofaktor")) {
            return caraKofaktor.cofactorExpansion(matrix);
        } 
        else {
            throw new IllegalArgumentException("Metode determinan tidak dikenal: " + method);
        }
    }

    private double[][] getMinor(double[][] matrix, int row, int col) {
        double[][] minor = new double[matrix.length - 1][matrix[0].length - 1];
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[0].length; j++) {
                if (i != row && j != col) {
                    minor[i < row ? i : i - 1][j < col ? j : j - 1] = matrix[i][j];
                }
            }
        }
        return minor;
    }

}
