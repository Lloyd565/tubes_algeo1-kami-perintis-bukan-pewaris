package GUI;

import javafx.scene.layout.GridPane;
import java.util.Arrays;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

// Import Controller dan Model (Asumsi file-file ini ada)
import controller.MatrixController;
import controller.InversController;
import controller.InterpolasiController;
import controller.RegresiController; // <-- BARU
import controller.RegresiController.RegresiResult; // Import inner class result
import controller.MatrixModel;
import datatypes.Matrix;

// Tanggung Jawab: Menyimpan state (fitur/metode), mem-parsing input, memanggil
// Controllers/Models (Business Logic), dan mengarahkan View untuk menampilkan hasil.

public class CalculationPresenter {
    // --- STATE MANAGEMENT ---
    private String currentFeature = "Determinan";
    private String detMethod = "Kofaktor";
    private String invMethod = "Adjoint";
    private String interMethod = "Polinomial";

    // --- DEPENDENCIES (DI/INJECTION) ---
    private MainLayout view; 
    private MatrixController controllerMatrix; 
    private InversController controllerInverse;   
    private InterpolasiController interpolasiController; 
    private RegresiController regresiController; // <-- BARU

    public CalculationPresenter(
        MainLayout view, 
        MatrixController mc, 
        InversController ic, 
        InterpolasiController interpolasiC, 
        RegresiController rc // <-- BARU DI KONSTRUKTOR
        ) {
        this.view = view;
        this.controllerMatrix = mc;
        this.controllerInverse = ic;
        this.interpolasiController = interpolasiC;
        this.regresiController = rc; // <-- ASIGNMENT BARU
    }

    // --- STATE SETTERS ---
    public void setCurrentFeature(String feature) {
    this.currentFeature = feature;
    }
    public void setDetMethod(String method) { this.detMethod = method; }
    public void setInvMethod(String method) { this.invMethod = method; }
    public void setInterMethod(String method) { this.interMethod = method; }

    public void updateView() {
    view.updateView(currentFeature, detMethod, invMethod, interMethod);
    }

    // --- CORE LOGIC ---

    public void handleCalculate() {
    view.clearLog(); 
    String selectedMethod = getSelectedMethod();

    System.out.println("==================================================");
    System.out.println("Mulai perhitungan: " + currentFeature + " (" + selectedMethod + ")");

    double[][] data;
    Matrix inputMatrix = null;
    int degree = -1; // Default untuk Regresi

    try {
    // 1. PARSING INPUT & VALIDASI DASAR
    data = parseMatrixInput(view.getMatrixInputText());
    int rowEff = data.length;
    int colEff = data[0].length;

    // Untuk operasi matriks normal, kita buat inputMatrix
    if (!currentFeature.equals("Regresi")) {
        MatrixModel model = new MatrixModel(rowEff, colEff);
        model.setMatrixData(data); 
        inputMatrix = new Matrix(rowEff, colEff);
        inputMatrix.matrix = data;
        controllerMatrix.model = model; 
    }

    System.out.println("Input Data: "+ "\n" + Arrays.deepToString(data).replace("],", "]\n"));
    System.out.println("Dimensi: " + rowEff + "x" + colEff);

    String resultTitle = currentFeature;

    // 2. LOGIKA PERHITUNGAN
    switch (currentFeature) {
        case "Determinan":
            // ... (Logika Determinan sama) ...
            if (rowEff != colEff) {
                System.out.println("Gagal: Determinan hanya untuk matriks persegi.");
                view.showErrorDialog("Error Dimensi", "Determinan hanya untuk matriks persegi."); return;
            }
            double det = controllerMatrix.calculateDeterminant(inputMatrix, selectedMethod);
            
            GridPane detResult = view.createSingleResultGrid("Nilai Determinan", det);
            view.displayResult(detResult, resultTitle + " (" + selectedMethod + ")");
            break;

        case "Invers":
            // ... (Logika Invers sama) ...
            if (rowEff != colEff) {
                System.out.println("Gagal: Invers hanya untuk matriks persegi.");
                view.showErrorDialog("Error Dimensi", "Invers hanya untuk matriks persegi."); 
                return; 
            }
            System.out.println("Memeriksa determinan matriks menggunakan metode OBE...");
            double detMatrix = controllerMatrix.calculateDeterminant(inputMatrix, "OBE"); 
            System.out.printf("Determinan = %.4f\n", detMatrix);
            
            final double EPSILON = 1e-9; 

            if (Math.abs(detMatrix) < EPSILON) {
                System.out.printf("Matriks tidak memiliki invers karena determinannya nol.\n");
                view.showErrorDialog("Error Invers", "Matriks tidak memiliki invers karena determinannya nol."); 
                return; 
            }
            
            System.out.printf("Determinan Matriks %.4f ≠ 0. Melanjutkan perhitungan invers.\n",detMatrix);
            Matrix inversResult = controllerInverse.calculateInverse(inputMatrix, selectedMethod);
            
            if (inversResult == null) {
                System.out.println("Perhitungan invers gagal (Mungkin masalah singularitas saat OBE).");
                view.showErrorDialog("Error Internal", "Perhitungan invers gagal. Cek log.");
                return;
            }
            
            GridPane invResult = view.createResultMatrixGrid(inversResult.matrix);
            view.displayResult(invResult, resultTitle + " (" + selectedMethod + ")");
            break;

        case "Interpolasi":
            // ... (Logika Interpolasi sama) ...
            if (colEff != 2) {
                System.out.println("Gagal: Interpolasi memerlukan matriks N x 2 (X dan Y).");
                view.showErrorDialog("Error Dimensi", "Interpolasi memerlukan matriks N x 2 (X dan Y)."); return;
            }
            
            double predictX = Double.NaN;
            
            if (!selectedMethod.equals("Bezier")) { 
                String xInputText = view.getPredictXInputText().trim();
                if (xInputText.isEmpty()) {
                    view.showErrorDialog("Input X Prediksi Kosong", "Masukkan nilai X yang ingin diprediksi.");
                    return;
                }
                try {
                    predictX = Double.parseDouble(xInputText);
                } catch (NumberFormatException e) {
                    throw new NumberFormatException("Input prediksi X harus berupa angka.");
                }
                System.out.println("Nilai X Prediksi: " + predictX);
            } else {
                System.out.println("Menghitung Titik Kontrol Bezier (tidak memerlukan X Prediksi).");
            }

            Matrix interpolasiResult = interpolasiController.calculateInterpolasi(inputMatrix, predictX);
            
            if (selectedMethod.equals("Bezier")) {
                GridPane bResult = view.createResultMatrixGrid(interpolasiResult.matrix);
                view.displayResult(bResult, resultTitle + " (Bezier - Titik Kontrol)");
            } else {
                double predictedY = interpolasiResult.matrix[0][1]; 
                GridPane simpleResultGrid = view.createSingleResultGrid(
                    "Hasil Prediksi Y untuk X=" + predictX, 
                    predictedY
                );
                
                view.displayResult(simpleResultGrid, resultTitle + " (" + selectedMethod + ")");
            }
            break;
            
        case "Regresi": // <-- BARU: REGRESI POLINOMIAL
            // 1. Validasi dimensi data (minimal 2 baris, minimal 2 kolom (X dan Y))
            if (rowEff < 2 || colEff < 2) {
                view.showErrorDialog("Error Dimensi", "Regresi memerlukan minimal 2 data point, dengan format (x1 x2 ... y).");
                return;
            }

            // 2. Ambil Derajat Polinomial
            String degreeText = view.getDegreeInputText().trim();
            if (degreeText.isEmpty()) {
                view.showErrorDialog("Input Derajat Kosong", "Masukkan Derajat Polinomial (misal: 1 atau 2).");
                return;
            }
            try {
                degree = Integer.parseInt(degreeText);
                if (degree < 1) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                view.showErrorDialog("Input Derajat Invalid", "Derajat harus bilangan bulat positif (>= 1).");
                return;
            }
            
            // 3. Pisahkan Matriks M (variabel independen) dan b (variabel dependen)
            int numVarX = colEff - 1; // Jumlah variabel X
            Matrix M = new Matrix(rowEff, numVarX);
            Matrix b = new Matrix(rowEff, 1);

            for (int i = 0; i < rowEff; i++) {
                for (int j = 0; j < numVarX; j++) {
                    M.matrix[i][j] = data[i][j];
                }
                b.matrix[i][0] = data[i][numVarX]; // Kolom terakhir adalah Y
            }
            
            // 4. Hitung Regresi dan Persamaan
            RegresiResult regResult = regresiController.calculateRegression(M, b, degree);
            
            // 5. Prediksi Nilai Y
            String predictXRegresiText = view.getPredictXRegresiInputText().trim();
            
            GridPane regresiResultGrid = new GridPane();
            regresiResultGrid.setVgap(10);
            regresiResultGrid.setPadding(new javafx.geometry.Insets(10));
            regresiResultGrid.setAlignment(javafx.geometry.Pos.CENTER);
            
            // Tampilkan Persamaan
            regresiResultGrid.add(new javafx.scene.control.Label("Persamaan Regresi (Derajat " + degree + "):"), 0, 0);
            regresiResultGrid.add(new javafx.scene.control.Label(regResult.equation), 0, 1);

            // Jika ada input prediksi, hitung
            if (!predictXRegresiText.isEmpty()) {
                double[] xPredict;
                try {
                    xPredict = DoubleStream.of(Arrays.stream(predictXRegresiText.split("\\s+"))
                        .filter(s -> !s.isEmpty())
                        .mapToDouble(Double::parseDouble).toArray()).toArray();
                } catch (NumberFormatException e) {
                    view.showErrorDialog("Input Prediksi Invalid", "Nilai X prediksi harus berupa angka.");
                    return;
                }
                
                if (xPredict.length != numVarX) {
                    view.showErrorDialog("Error Input Prediksi", "Jumlah nilai X prediksi (" + xPredict.length + ") tidak sesuai dengan jumlah variabel independen (" + numVarX + ").");
                    return;
                }
                
                double predictedY = regresiController.predict(regResult, xPredict);
                
                // Tampilkan Hasil Prediksi
                regresiResultGrid.add(new javafx.scene.control.Label("Hasil Prediksi:"), 0, 2);
                regresiResultGrid.add(view.createSingleResultGrid("Y Prediksi", predictedY), 0, 3);
            }
            
            view.displayResult(regresiResultGrid, resultTitle + " (Least Squares)");
            break;
            
        default:
            view.showErrorDialog("Error", "Operasi tidak dikenal."); return;
    }

    System.out.println("==================================================");
    System.out.println("Perhitungan Selesai.");

    } catch (NumberFormatException e) {
    view.showErrorDialog("Input Angka Invalid", e.getMessage());
    System.out.println("Error: " + e.getMessage());
    } catch (IllegalArgumentException e) {
    view.showErrorDialog("Error Input Matriks", e.getMessage());
    System.out.println("Error: " + e.getMessage());
    } catch (Exception e) {
    System.out.println("Gagal Menghitung: " + e.getMessage());
    e.printStackTrace(System.out); 
    view.showErrorDialog("Gagal Menghitung", "Gagal menghitung operasi " + currentFeature + ". Detail di Log Area.");
    }

    }

    // --- UTILITY KHUSUS LOGIKA ---

    private String getSelectedMethod() {
    if (currentFeature.equals("Determinan")) return detMethod;
    if (currentFeature.equals("Invers")) return invMethod;
    return interMethod;
    }

    // Pindah dari App (Sekarang menjadi tanggung jawab Presenter untuk memvalidasi data)
    private double[][] parseMatrixInput(String text) throws NumberFormatException, IllegalArgumentException {
    String cleanedText = text.trim();
    if (cleanedText.isEmpty()) {
    throw new IllegalArgumentException("Input matriks tidak boleh kosong.");
    }

    String[] rows = cleanedText.split("\\n");
    rows = java.util.Arrays.stream(rows).filter(s -> !s.trim().isEmpty()).toArray(String[]::new);

    if (rows.length == 0) throw new IllegalArgumentException("Input matriks tidak valid atau kosong.");

    int numRows = rows.length;
    int numCols = -1;

    double[][] matrixData = new double[numRows][];

    for (int i = 0; i < numRows; i++) {
        String[] elements = rows[i].trim().split("\\s+");
        
        // Filter out empty strings that might result from extra spaces
        elements = java.util.Arrays.stream(elements).filter(s -> !s.isEmpty()).toArray(String[]::new);

        if (numCols == -1) {
            numCols = elements.length;
            if (numCols == 0) {
                throw new IllegalArgumentException("Baris pertama kosong. Matriks tidak valid.");
            }
            matrixData[i] = new double[numCols];
        } else if (elements.length != numCols) {
            throw new IllegalArgumentException("Jumlah kolom tidak konsisten antar baris. Baris " + (i + 1) + " memiliki " + elements.length + " kolom, seharusnya " + numCols + ".");
        } else {
            matrixData[i] = new double[numCols];
        }
        
        for (int j = 0; j < numCols; j++) {
            // Parsing elemen ke double
            try {
                matrixData[i][j] = Double.parseDouble(elements[j]);
            } catch (NumberFormatException e) {
                throw new NumberFormatException("Elemen matriks di baris " + (i+1) + " kolom " + (j+1) + " ('" + elements[j] + "') bukan angka yang valid.");
            }
        
        }
    }
    return matrixData;

    }
}