package GUI;

import javafx.application.Platform;
import javafx.scene.layout.GridPane;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.DoubleStream;

// Import Controller dan Model 
import controller.MatrixController;
import controller.InversController;
import controller.InterpolasiController;
import controller.RegresiController; 
import controller.RegresiController.RegresiResult; 
import controller.SPLController; 
import controller.SPLController.SPLSolution; 
import controller.MatrixModel;
import datatypes.Matrix;

public class CalculationPresenter {
    // Usestate (anjay)
    private String currentFeature = "Determinan";
    private String detMethod = "Kofaktor";
    private String invMethod = "Adjoint";
    private String interMethod = "Polinomial";
    private String splMethod = "Gauss"; 

    // Dependecysss
    private final MainLayout view; 
    private MatrixController controllerMatrix; // TIDAK final (akan di-reassign)
    private final InversController controllerInverse;
    private final InterpolasiController interpolasiController; 
    private final RegresiController regresiController; 
    private final SPLController splController; 

    public CalculationPresenter(
        MainLayout view, 
        MatrixController mc, 
        InversController ic, 
        InterpolasiController interpolasiC, 
        RegresiController rc, 
        SPLController sc
    ) {
        this.view = view;
        this.controllerMatrix = mc;
        this.controllerInverse = ic;
        this.interpolasiController = interpolasiC;
        this.regresiController = rc;
        this.splController = sc;
    }

    // Settersss
    public void setCurrentFeature(String feature) { this.currentFeature = feature; }
    public void setDetMethod(String method) { this.detMethod = method; }
    public void setInvMethod(String method) { this.invMethod = method; }
    public void setInterMethod(String method) { this.interMethod = method; }
    public void setSPLMethod(String method) { this.splMethod = method; }

    public void updateView() {
        //Memanggil metode publik di View
        view.updateView(currentFeature, detMethod, invMethod, interMethod, splMethod);
    }
    
    //Pindah ke Background Thread

    
    public void handleCalculate() {
        view.clearLog(); 
        
        // Memastikan perhitungan berat tidak memblokir GUI Thread (Kemarin error soalnya)
        new Thread(() -> {
            try {
                processCalculation();
            } catch (NumberFormatException e) {
                Platform.runLater(() -> view.showErrorDialog("Input Angka Invalid", e.getMessage()));
                System.out.println("Error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                Platform.runLater(() -> view.showErrorDialog("Error Input Matriks", e.getMessage()));
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Gagal Menghitung: " + e.getMessage());
                e.printStackTrace(System.out); 
                Platform.runLater(() -> view.showErrorDialog("Gagal Menghitung", "Gagal menghitung operasi " + currentFeature + ". Detail di Log Area."));
            }
        }).start();
    }

    private void processCalculation() throws Exception {
        String selectedOperation = currentFeature;
        String selectedMethod = getSelectedMethod();

        System.out.println("==================================================");
        System.out.println("Mulai perhitungan: " + selectedOperation + " (" + selectedMethod + ")");

        double[][] data = parseMatrixInput(view.getMatrixInputText());
        int rowEff = data.length;
        int colEff = data[0].length;
        
        Matrix inputMatrix = createInputMatrix(data, rowEff, colEff, selectedOperation);
        
        // RE-INITIALIZE CONTROLLER: Memperbaiki masalah state model/log
        if (selectedOperation.equals("Determinan") || selectedOperation.equals("Invers")) {
            MatrixModel model = new MatrixModel(rowEff, colEff);
            model.setMatrixData(data); 
            this.controllerMatrix = new MatrixController(model); 
        }

        System.out.println("Input Data: "+ "\n" + Arrays.deepToString(data).replace("],", "]\n"));
        System.out.println("Dimensi: " + rowEff + "x" + colEff);

        switch (selectedOperation) {
            case "Determinan":
                handleDeterminant(inputMatrix, selectedMethod, rowEff, colEff);
                break;
            case "Invers":
                handleInverse(inputMatrix, selectedMethod, rowEff, colEff);
                break;
            case "Interpolasi":
                handleInterpolation(inputMatrix, selectedMethod, colEff);
                break;
            case "Regresi": 
                handleRegresi(data, rowEff, colEff);
                break;
            case "SPL": 
                handleSPL(inputMatrix, selectedMethod, rowEff, colEff);
                break;
            default:
                Platform.runLater(() -> view.showErrorDialog("Error", "Operasi tidak dikenal.")); 
                break;
        }

        System.out.println("==================================================");
        System.out.println("Perhitungan Selesai.");
    }
    
    //Fungsi yang menerima inputan matrix
    private Matrix createInputMatrix(double[][] data, int rowEff, int colEff, String selectedOperation) throws IllegalArgumentException {
        if (selectedOperation.equals("Regresi")) return null;
        if (selectedOperation.equals("SPL") && colEff != rowEff + 1) {
            throw new IllegalArgumentException("Matriks Augmentasi SPL harus berukuran N x (N+1).");
        }
        Matrix inputMatrix = new Matrix(rowEff, colEff);
        inputMatrix.matrix = data;
        return inputMatrix;
    }

    // aplikasi handle eror perfitur
    private void handleDeterminant(Matrix inputMatrix, String selectedMethod, int rowEff, int colEff) {
        if (rowEff != colEff) {
            Platform.runLater(() -> view.showErrorDialog("Error Dimensi", "Determinan hanya untuk matriks persegi.")); return;
        }
        double det = controllerMatrix.calculateDeterminant(inputMatrix, selectedMethod);
        
        Platform.runLater(() -> {
            GridPane detResult = view.createSingleResultGrid("Nilai Determinan", det);
            view.setupResultScene(detResult, currentFeature + " (" + selectedMethod + ")");
        });
    }

    private void handleInverse(Matrix inputMatrix, String selectedMethod, int rowEff, int colEff) {
        if (rowEff != colEff) {
            Platform.runLater(() -> view.showErrorDialog("Error Dimensi", "Invers hanya untuk matriks persegi.")); return; 
        }
        System.out.println("Memeriksa determinan matriks menggunakan metode OBE...");
        double detMatrix = controllerMatrix.calculateDeterminant(inputMatrix, "OBE"); 
        final double EPSILON = 1e-9; 
        if (Math.abs(detMatrix) < EPSILON) {
            Platform.runLater(() -> view.showErrorDialog("Error Invers", "Matriks tidak memiliki invers karena determinannya nol.")); return; 
        }
        System.out.printf("Determinan Matriks %.3f ≠ 0. Melanjutkan perhitungan invers.\n", detMatrix);
        Matrix inversResult = controllerInverse.calculateInverse(inputMatrix, selectedMethod);
        
        if (inversResult == null) {
            Platform.runLater(() -> view.showErrorDialog("Error Internal", "Perhitungan invers gagal. Cek log.")); return;
        }
        
        Platform.runLater(() -> {
            GridPane invResult = view.createResultMatrixGrid(inversResult.matrix);
            view.setupResultScene(invResult, currentFeature + " (" + selectedMethod + ")");
        });
    }

    private void handleInterpolation(Matrix inputMatrix, String selectedMethod, int colEff) throws NumberFormatException, IllegalArgumentException {
        if (colEff != 2) {
            Platform.runLater(() -> view.showErrorDialog("Error Dimensi", "Interpolasi memerlukan matriks N x 2 (X dan Y).")); return;
        }
        final double predictX; 
        if (!selectedMethod.equals("Bezier")) { 
            String xInputText = view.getPredictXInputText().trim();
            if (xInputText.isEmpty()) throw new IllegalArgumentException("Masukkan nilai X yang ingin diprediksi.");
            predictX = Double.parseDouble(xInputText);
            System.out.println("Nilai X Prediksi: " + predictX);
        } else {
            predictX = Double.NaN; 
            System.out.println("Menghitung Titik Kontrol Bezier (tidak memerlukan X Prediksi).");
        }

        Matrix interpolasiResult = interpolasiController.calculateInterpolasi(inputMatrix, predictX);
        
        Platform.runLater(() -> {
            if (selectedMethod.equals("Bezier")) {
                GridPane bResult = view.createResultMatrixGrid(interpolasiResult.matrix);
                view.setupResultScene(bResult, currentFeature + " (Bezier - Titik Kontrol)");
            } else {
                double[] listKoef = interpolasiController.getKoefList(inputMatrix);
                String equation =interpolasiController.createPolynomialEquationString(listKoef); 
                
                // 2. Ambil hasil prediksi Y dari hasil (asumsi ada di [0][1] berdasarkan kode lama)
                double predictedY = interpolasiResult.matrix[0][1]; 
                
                GridPane mainResultGrid = new GridPane();
                
                // Persamaan interpolasi y(x)
                String pembuka = "Persamaan interpolasi y(x) dengan metode " + selectedMethod;
                String keyText = "Nilai Y untuk X=" + String.format("%.3f", predictX) + " adalah " +String.format("%.3f", predictedY);
                mainResultGrid.add(new javafx.scene.control.Label(pembuka), 0, 0);
                mainResultGrid.add(new javafx.scene.control.Label(equation), 0, 1);
                // Hasil evaluasi y(t) untuk x_t tertentu
                mainResultGrid.add(new javafx.scene.control.Label("Hasil Prediksi:"), 0, 2);
                
                // view.createSingleResultGrid untuk output prediksi dengan format yang diminta
                mainResultGrid.add(new javafx.scene.control.Label(keyText),0,3);
                
                view.setupResultScene(mainResultGrid, currentFeature + " (" + selectedMethod + ")");
            }
        });
    }

    private void handleRegresi(double[][] data, int rowEff, int colEff) throws NumberFormatException, IllegalArgumentException, Exception {
        if (rowEff < 2 || colEff < 2) throw new IllegalArgumentException("Regresi memerlukan minimal 2 data point, dengan format (x1 x2 ... y).");
        
        String degreeText = view.getDegreeInputText().trim();
        if (degreeText.isEmpty()) throw new IllegalArgumentException("Masukkan Derajat Polinomial (misal: 1 atau 2).");
        final int degree = Integer.parseInt(degreeText);
        if (degree < 1) throw new NumberFormatException("Derajat harus bilangan bulat positif (>= 1).");
        
        int numVarX = colEff - 1; 
        Matrix M = new Matrix(rowEff, numVarX);
        Matrix b = new Matrix(rowEff, 1);
        for (int i = 0; i < rowEff; i++) {
            for (int j = 0; j < numVarX; j++) { M.matrix[i][j] = data[i][j]; }
            b.matrix[i][0] = data[i][numVarX]; 
        }
        
        RegresiResult regResult = regresiController.calculateRegression(M, b, degree);
        
        String predictXRegresiText = view.getPredictXRegresiInputText().trim();
        final double[] xPredict = parseRegressionPredictX(predictXRegresiText, numVarX);
        final int finalDegree = degree;

        Platform.runLater(() -> {
            GridPane regresiResultGrid = createRegressionResultGrid(regResult, finalDegree, xPredict);
            view.setupResultScene(regresiResultGrid, currentFeature + " (Least Squares)");
        });
    }

    //Fungsi yang membuat grid baru khusus regresi
    private GridPane createRegressionResultGrid(RegresiResult regResult, int degree, double[] xPredict) {
        GridPane regresiResultGrid = new GridPane();
        regresiResultGrid.add(new javafx.scene.control.Label("Persamaan Regresi (Derajat " + degree + "):"), 0, 0);
        regresiResultGrid.add(new javafx.scene.control.Label(regResult.equation), 0, 1);

        if (xPredict != null) {
            double predictedY = regresiController.predict(regResult, xPredict);
            regresiResultGrid.add(new javafx.scene.control.Label("Hasil Prediksi:"), 0, 2);
            regresiResultGrid.add(view.createSingleResultGrid("Y Prediksi", predictedY), 0, 3);
        }
        return regresiResultGrid;
    }

    private void handleSPL(Matrix inputMatrix, String selectedMethod, int rowEff, int colEff) {
        int methodCode;
        methodCode = switch (selectedMethod) {
            case "Gauss" -> 1;
            case "Gauss-Jordan-SPL" -> 2;
            case "Cramer" -> 3;
            case "Invers" -> 4;
            default -> throw new IllegalArgumentException("Metode SPL tidak valid.");
        };

        SPLSolution splResult = splController.solveSPL(inputMatrix, methodCode);
        
        Platform.runLater(() -> {
            GridPane splResultGrid = createSPLResultGrid(splResult, selectedMethod);
            view.setupResultScene(splResultGrid, currentFeature + " (" + splResult.methodUsed + ")");
        });
    }

    private GridPane createSPLResultGrid(SPLSolution splResult, String selectedMethod) {
        GridPane splResultGrid = new GridPane();
        
        if (splResult.type == 1) {
            List<String> solutions = new ArrayList<>();
            for (int i = 0; i < splResult.singleSolution.length; i++) {
                solutions.add(String.format("x%d = %.3f", i + 1, splResult.singleSolution[i]));
            }
            splResultGrid = view.createSolutionGrid(splResult.solutionType + " (x1, x2, ...):", solutions);
        } else if (splResult.type == 2 && (selectedMethod.equals("Gauss") || selectedMethod.equals("Gauss-Jordan-SPL"))) {
            splResultGrid = view.createSolutionGrid(splResult.solutionType + " (Solusi Parametrik):", splResult.parametricSolutions);
        } else {
            splResultGrid.add(new javafx.scene.control.Label("Status:"), 0, 0);
            splResultGrid.add(new javafx.scene.control.Label(splResult.solutionType), 1, 0);
        }
        return splResultGrid;
    }

    // utilsss
    private String getSelectedMethod() {
        return switch (currentFeature) {
            case "Determinan" -> detMethod;
            case "Invers" -> invMethod;
            case "SPL" -> splMethod;
            default -> interMethod; 
        };
    }
    
    //Fungsi yang mengubah text menjadi matrix dengan menggunakan regex
    private double[][] parseMatrixInput(String text) throws NumberFormatException, IllegalArgumentException {
        String cleanedText = text.trim();
        if (cleanedText.isEmpty()) throw new IllegalArgumentException("Input matriks tidak boleh kosong.");
        String[] rows = cleanedText.split("\\n");
        rows = java.util.Arrays.stream(rows).filter(s -> !s.trim().isEmpty()).toArray(String[]::new);
        if (rows.length == 0) throw new IllegalArgumentException("Input matriks tidak valid atau kosong.");
        int numRows = rows.length; int numCols = -1;
        double[][] matrixData = new double[numRows][];

        for (int i = 0; i < numRows; i++) {
            String[] elements = rows[i].trim().split("\\s+");
            elements = java.util.Arrays.stream(elements).filter(s -> !s.isEmpty()).toArray(String[]::new);

            if (numCols == -1) {
                numCols = elements.length;
                if (numCols == 0) throw new IllegalArgumentException("Baris pertama kosong. Matriks tidak valid.");
                matrixData[i] = new double[numCols];
            } else if (elements.length != numCols) {
                throw new IllegalArgumentException("Jumlah kolom tidak konsisten antar baris. Baris " + (i + 1) + " memiliki " + elements.length + " kolom, seharusnya " + numCols + ".");
            } else {
                matrixData[i] = new double[numCols];
            }
            
            for (int j = 0; j < numCols; j++) {
                try {
                    matrixData[i][j] = Double.parseDouble(elements[j]);
                } catch (NumberFormatException e) {
                    throw new NumberFormatException("Elemen matriks di baris " + (i+1) + " kolom " + (j+1) + " ('" + elements[j] + "') bukan angka yang valid.");
                }
            }
        }
        return matrixData;
    }

    private double[] parseRegressionPredictX(String predictXRegresiText, int numVarX) throws NumberFormatException, IllegalArgumentException {
        if (predictXRegresiText.isEmpty()) return null;
        
        double[] xPredict = DoubleStream.of(Arrays.stream(predictXRegresiText.split("\\s+"))
                .filter(s -> !s.isEmpty())
                .mapToDouble(Double::parseDouble).toArray()).toArray();
        
        if (xPredict.length != numVarX) {
            throw new IllegalArgumentException("Jumlah nilai X prediksi (" + xPredict.length + ") tidak sesuai dengan jumlah variabel independen (" + numVarX + ").");
        }
        return xPredict;
    }
}