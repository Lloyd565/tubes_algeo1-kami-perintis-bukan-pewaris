package GUI;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import controller.InversController;
import controller.MatrixController;
import controller.MatrixModel;
import controller.InterpolasiController;
import datatypes.Matrix;

public class MatrixCalculatorApp extends Application {

    private MatrixModel model;
    private MatrixController controllerMatrix;
    private InversController controllerInverse;
    private InterpolasiController interpolasiController = new InterpolasiController();
    
    private TextField[][] matrixFields; 
    private Matrix resultMatrix;      

    // Tombol dan ChoiceBox Utama
    private Button calculateButton = new Button("Hitung Operasi"); 
    private Button startButton = new Button("Mulai Input Matriks");
    private Button backButton = new Button("Kembali ke Awal"); 
    private ChoiceBox<String> operationChoice = new ChoiceBox<>();
    
    // --- FIELDS TAMBAHAN ---
    private ChoiceBox<String> detMethodChoice = new ChoiceBox<>();
    private ChoiceBox<String> invMethodChoice = new ChoiceBox<>();
    private ChoiceBox<String> interMethodChoice = new ChoiceBox<>(); 
    
    private StackPane methodChoicePane = new StackPane(); 
    private Label predictXLabel = new Label("Nilai X Prediksi:");
    private TextField predictXInput = new TextField(); 

    // Input Dimensi
    private TextField rowInput = new TextField();
    private TextField colInput = new TextField(); 
    private Label colLabel = new Label("Masukkan jumlah kolom: "); // Dibuat field agar bisa disembunyikan
    // ------------------------------------------------

    private int rowEff = 0;
    private int colEff = 0;

    private GridPane grid;
    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        
        grid = new GridPane();
        grid.setVgap(10);
        grid.setHgap(10);
        grid.setAlignment(Pos.CENTER);

        // --- Inisialisasi ChoiceBox Metode ---
        detMethodChoice.getItems().addAll("Kofaktor", "OBE");
        detMethodChoice.setValue("Kofaktor");
        
        invMethodChoice.getItems().addAll("Adjoint", "Gauss-Jordan");
        invMethodChoice.setValue("Adjoint");
        
        interMethodChoice.getItems().addAll("Polinomial", "Lagrange", "Bezier");
        interMethodChoice.setValue("Polinomial");
        
        methodChoicePane.getChildren().addAll(detMethodChoice, invMethodChoice, interMethodChoice);
        
        // Atur style dan initial state
        rowInput.setPrefWidth(50);
        colInput.setPrefWidth(50);
        calculateButton.setPrefWidth(120); 
        predictXInput.setPrefWidth(50);
        
        // Listener untuk ChoiceBox Utama
        operationChoice.getItems().addAll("Determinan", "Invers", "Interpolasi");
        operationChoice.setValue("Determinan"); 
        
        operationChoice.setOnAction(e -> {
            String selected = operationChoice.getValue();
            updateMethodChoiceVisibility(selected);
            // KASUS BARU: Kontrol Input Kolom
            if (selected.equals("Interpolasi")) {
                colInput.setText("2"); // Set kolom menjadi 2
                colInput.setDisable(true);
            } else {
                colInput.setDisable(false);
                if (colInput.getText().equals("2")) { // Bersihkan jika sebelumnya di-set otomatis
                    colInput.setText(""); 
                }
            }
        });
        
        backButton.setOnAction(e -> setupInitialScene());
        startButton.setOnAction(e -> setupMatrixInputScene());

        // Mulai dengan tampilan awal
        setupInitialScene();
    }
    
    // --- Bagian 1: Setup Tampilan Awal (Input Dimensi) ---
    private void setupInitialScene() {
        grid.getChildren().clear();
        grid.getColumnConstraints().clear();

        // Mengatur ulang visibilitas default
        updateMethodChoiceVisibility(operationChoice.getValue());
        
        // Menambahkan input dimensi dan ChoiceBox ke GridPane
        int row = 0;
        grid.add(new Label("Masukkan jumlah baris: "), 0, row); 
        grid.add(rowInput, 1, row); row++;
        
        grid.add(colLabel, 0, row); // Menggunakan colLabel (field)
        grid.add(colInput, 1, row); row++;
        
        grid.add(new Label("Pilih Operasi:"), 0, row); 
        grid.add(operationChoice, 1, row); row++;
        
        grid.add(new Label("Pilih Metode:"), 0, row);
        grid.add(methodChoicePane, 1, row); 
        
        grid.add(predictXLabel, 0, row + 1);
        grid.add(predictXInput, 1, row + 1); row++; 
        
        grid.add(startButton, 0, row, 2, 1); 

        // Panggil listener untuk mengatur visibilitas awal (Interpolasi = 2 Kolom)
        operationChoice.getOnAction().handle(null);

        // Atur kembali Scene
        createAndShowScene();

        // Tambahkan Constraint untuk layout awal
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPrefWidth(120);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPrefWidth(100);
        grid.getColumnConstraints().addAll(col1, col2);
    }
    
    // --- Bagian 2: Setup Tampilan Input Matriks ---
    private void setupMatrixInputScene() {
        try {
            rowEff = Integer.parseInt(rowInput.getText());
            String selectedOperation = operationChoice.getValue();

            // KASUS BARU: Jika Interpolasi, paksa colEff = 2
            if (selectedOperation.equals("Interpolasi")) {
                colEff = 2;
            } else {
                colEff = Integer.parseInt(colInput.getText());
            }

            // Inisialisasi Controller
            model = new MatrixModel(rowEff, colEff);
            controllerMatrix = new MatrixController(model);
            controllerInverse = new InversController();
            matrixFields = new TextField[rowEff][colEff];
            resultMatrix = new Matrix(rowEff, colEff); 

            // --- Membersihkan Grid dan Menyiapkan Input Matriks ---
            grid.getChildren().clear(); 
            grid.getColumnConstraints().clear(); 

            // Menambahkan ColumnConstraints untuk lebar matriks yang seragam
            for (int col = 0; col < colEff; col++) {
                ColumnConstraints colConstraints = new ColumnConstraints();
                colConstraints.setPrefWidth(60); 
                grid.getColumnConstraints().add(colConstraints); 
            }
            
            // Menambahkan input matriks 
            addMatrixInputFields(grid, 0, 0, "Masukkan Data Matriks", rowEff, colEff);
            
            // Menambahkan ChoiceBox Operasi, Metode, dan Input Prediksi di bawah matriks
            int currentGridRow = rowEff + 1;
            
            grid.add(new Label("Operasi:"), 0, currentGridRow);
            grid.add(operationChoice, 1, currentGridRow); currentGridRow++;
            
            grid.add(new Label("Metode:"), 0, currentGridRow);
            grid.add(methodChoicePane, 1, currentGridRow); currentGridRow++;
            
            grid.add(predictXLabel, 0, currentGridRow);
            grid.add(predictXInput, 1, currentGridRow); currentGridRow++;

            grid.add(calculateButton, 0, currentGridRow, colEff, 1); currentGridRow++;
            grid.add(backButton, 0, currentGridRow, colEff, 1); 

            // Pastikan visibilitas diatur kembali
            updateMethodChoiceVisibility(operationChoice.getValue());
            
            // Event untuk tombol Hitung Operasi
            calculateButton.setOnAction(ev -> handleCalculate());

            createAndShowScene();

        } catch (NumberFormatException ex) {
            System.out.println("Input tidak valid. Pastikan Baris dan Kolom diisi dengan angka: " + ex.getMessage());
        } catch (Exception ex) {
            System.out.println("Terjadi kesalahan: " + ex.getMessage());
        }
    }

    // --- Bagian 3: Kontrol Visibilitas ---
    private void updateMethodChoiceVisibility(String selected) {
        boolean isDet = selected.equals("Determinan");
        boolean isInv = selected.equals("Invers");
        boolean isInter = selected.equals("Interpolasi");
        
        detMethodChoice.setVisible(isDet);
        invMethodChoice.setVisible(isInv);
        interMethodChoice.setVisible(isInter);
        
        // Logika Visibilitas predictXInput
        predictXInput.setVisible(isInter);
        predictXLabel.setVisible(isInter);
        
        // KASUS TAMBAHAN: Kontrol Label Kolom di tampilan awal
        if (grid.getChildren().contains(colInput)) { // Hanya di tampilan awal
            colInput.setVisible(!isInter);
            colLabel.setVisible(!isInter);
        }
    }
    
    // --- Bagian 4: Utility Scene ---
    private void createAndShowScene() {
        if (primaryStage.getScene() == null) {
            Scene scene = new Scene(grid, 500, 500);
            primaryStage.setTitle("Kalkulator Matriks");
            primaryStage.setScene(scene);
        } else {
            primaryStage.getScene().setRoot(grid);
        }
        primaryStage.show();
    }
    
    // ... (handleCalculate, addMatrixInputFields, displayResultMatrix, displaySingleResult tetap sama)
    
    // Metode handleCalculate, addMatrixInputFields, displayResultMatrix, displaySingleResult
    // disisipkan di bawah agar kode lengkap.

    private void handleCalculate() {
        String selectedOperation = operationChoice.getValue();
        
        controllerMatrix.updateMatrixFromTextFields(matrixFields);
        resultMatrix.matrix = controllerMatrix.getMatrix(); 

        double[][] calculationResult = null;
        String resultTitle = selectedOperation;

        try {
            switch (selectedOperation) {
                case "Determinan":
                    if (rowEff != colEff) {
                        System.out.println("Determinan hanya untuk matriks persegi."); return;
                    }
                    String detMethod = detMethodChoice.getValue();
                    double det = controllerMatrix.calculateDeterminant(resultMatrix, detMethod);
                    displaySingleResult(resultTitle + " (" + detMethod + ")", det);
                    return;

                case "Invers":
                    if (rowEff != colEff) {
                        System.out.println("Invers hanya untuk matriks persegi."); return;
                    }
                    String invMethod = invMethodChoice.getValue();
                    Matrix inversResult = controllerInverse.calculateInverse(resultMatrix, invMethod);
                    calculationResult = inversResult.matrix;
                    displayResultMatrix(calculationResult, resultTitle + " (" + invMethod + ")");
                    break;

                case "Interpolasi":
                    String interMethod = interMethodChoice.getValue();
                    
                    if (interMethod.equals("Bezier")) {
                        Matrix[] bezierResult = interpolasiController.calculateInterpolasi(resultMatrix, Double.NaN);
                        displayResultMatrix(bezierResult[0].matrix, resultTitle + " (Bezier)");
                    } else {
                        double predictX = Double.parseDouble(predictXInput.getText());
                        Matrix[] interpolasiResult = interpolasiController.calculateInterpolasi(resultMatrix, predictX);
                        
                        Matrix koefisienMatrix = interpolasiResult[0]; 
                        double predictedY = interpolasiResult[1].matrix[0][0]; 
                        
                        displayResultMatrix(koefisienMatrix.matrix, resultTitle + " Koefisien (" + interMethod + ")");
                        displaySingleResult("Hasil Prediksi Y untuk X=" + predictX, predictedY);
                    }
                    break;
                    
                default:
                    System.out.println("Operasi tidak dikenal."); return;
            }
        } catch (NumberFormatException e) {
             System.out.println("Error: Input prediksi X harus berupa angka.");
        } catch (Exception e) {
            System.out.println("Gagal menghitung operasi " + selectedOperation + ": " + e.getMessage());
        }
    }
    
    private void addMatrixInputFields(GridPane grid, int startRow, int startCol, String label, int rows, int cols) {
        Label matrixLabel = new Label(label);
        grid.add(matrixLabel, startCol, startRow, 2, 1); 

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                TextField textField = new TextField();
                textField.setPrefWidth(50); 
                textField.setMaxWidth(50);   
                textField.setAlignment(Pos.CENTER);
                
                matrixFields[i][j] = textField; 
                grid.add(textField, j + startCol, i + startRow + 1); 
            } 
        }
    }

    private void displayResultMatrix(double[][] result, String title) {
        Stage resultStage = new Stage();
        GridPane resultGrid = new GridPane();
        resultGrid.setVgap(10);
        resultGrid.setHgap(10);
        resultGrid.setAlignment(Pos.CENTER);

        int cols = result[0].length; 
        resultGrid.add(new Label("Hasil " + title + ":"), 0, 0, cols, 1); 

        for (int j = 0; j < cols; j++) {
            ColumnConstraints colConstraints = new ColumnConstraints();
            colConstraints.setPrefWidth(70.0); 
            resultGrid.getColumnConstraints().add(colConstraints);
        }

        for (int i = 0; i < result.length; i++) {
            for (int j = 0; j < cols; j++) {
                Label resultLabel = new Label(String.format("%.4f", result[i][j]));
                resultLabel.setAlignment(Pos.CENTER_RIGHT); 
                resultLabel.setMaxWidth(Double.MAX_VALUE); 
                
                resultGrid.add(resultLabel, j, i + 1);
            }
        }

        Scene resultScene = new Scene(resultGrid, 300, 200);
        resultStage.setTitle("Hasil Operasi");
        resultStage.setScene(resultScene);
        resultStage.sizeToScene();
        resultStage.show();
    }
    
    private void displaySingleResult(String title, double value) {
        Stage resultStage = new Stage();
        GridPane resultGrid = new GridPane();
        resultGrid.setVgap(10);
        resultGrid.setHgap(10);
        resultGrid.setAlignment(Pos.CENTER);
        
        resultGrid.add(new Label("Hasil " + title + ":"), 0, 0);
        resultGrid.add(new Label(String.format("%.4f", value)), 1, 0); 
        
        Scene resultScene = new Scene(resultGrid, 250, 100);
        resultStage.setTitle("Hasil " + title);
        resultStage.setScene(resultScene);
        resultStage.sizeToScene();
        resultStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}