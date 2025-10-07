package GUI;

import javafx.application.Application;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextArea;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.HBox; 
import javafx.scene.layout.VBox; 
import javafx.stage.Stage;
import javafx.application.Platform;

import java.io.PrintStream;
import java.util.Arrays;
// Import Controller dan Model (Asumsi file-file ini ada)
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
    
    // --- FIELDS UTAMA ---
    private Matrix resultMatrix; 
    private StackPane rootStack; 
    private GridPane initialGrid; 
    
    // Tombol Global
    private Button calculateButton = new Button("Hitung Operasi"); 
    private Button backButton = new Button("Kembali ke Awal"); 
    
    // --- FIELDS KHUSUS SINGLE-PAGE ---
    private TextArea matrixInputArea = new TextArea(); 
    private Label predictXLabel = new Label("Nilai X Prediksi:");
    private TextField predictXInput = new TextField(); 
    private TextArea logArea = new TextArea(); // KOMPONEN BARU UNTUK LOG
    
    // Tombol Fitur (Untuk Layout Vertikal)
    private Button detButton = new Button("Determinan");
    private Button invButton = new Button("Invers");
    private Button interButton = new Button("Interpolasi");
    
    // Status Pilihan Metode (Menggantikan ChoiceBox sebagai penyimpan status)
    private String currentFeature = "Determinan"; 
    private String detMethod = "Kofaktor";
    private String invMethod = "Adjoint";
    private String interMethod = "Polinomial"; // Default Polinomial
    private HBox methodButtonBox = new HBox(10); 

    private Stage primaryStage;

    // ===================================================================
    // KELAS UNTUK REDIREKSI KONSOLE
    // ===================================================================
    private class ConsoleRedirector extends PrintStream {
        private TextArea output;

        public ConsoleRedirector(TextArea output) {
            // Memastikan output stream asli tetap dipanggil (System.out)
            super(System.out); 
            this.output = output;
        }

        @Override
        public void write(byte[] buf, int off, int len) {
            String text = new String(buf, off, len);
            
            // Pembaruan UI HARUS di JavaFX Application Thread
            Platform.runLater(() -> {
                // Menghindari duplikasi output ke konsol asli
                // super.write(buf, off, len); 
                output.appendText(text);
            });
        }
    }
    // ===================================================================

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        
        rootStack = new StackPane();
        initialGrid = new GridPane();
        
        // >>> APLIKASIKAN REDIREKSI KONSOLE DI SINI <<<
        System.setOut(new ConsoleRedirector(logArea));
        System.out.println("Sistem Kalkulator Matriks dimulai...");
        
        setupMethodButtons(); 
        
        // Event listeners untuk tombol fitur
        detButton.setOnAction(e -> { currentFeature = "Determinan"; updateView(); });
        invButton.setOnAction(e -> { currentFeature = "Invers"; updateView(); });
        interButton.setOnAction(e -> { currentFeature = "Interpolasi"; updateView(); });
        
        backButton.setOnAction(e -> setupInitialScene()); 
        calculateButton.setOnAction(e -> handleCalculate()); 

        setupInitialScene();
    }
    
    // Metode setupMethodButtons diadaptasi untuk mengatur status string
    private void setupMethodButtons() {
        // Det Tombol
        Button btnKofaktor = new Button("Kofaktor");
        Button btnOBE = new Button("OBE");
        btnKofaktor.setOnAction(e -> { detMethod = "Kofaktor"; updateView(); });
        btnOBE.setOnAction(e -> { detMethod = "OBE"; updateView(); });
        
        // Inv Tombol
        Button btnAdjoint = new Button("Adjoint");
        Button btnGaussJordan = new Button("Gauss-Jordan");
        btnAdjoint.setOnAction(e -> { invMethod = "Adjoint"; updateView(); });
        btnGaussJordan.setOnAction(e -> { invMethod = "Gauss-Jordan"; updateView(); });
        
        // Inter Tombol (Menambahkan Lagrange)
        Button btnPolinomial = new Button("Polinomial");
        Button btnLagrange = new Button("Lagrange"); // Ditambahkan
        Button btnBezier = new Button("Bezier");
        btnPolinomial.setOnAction(e -> { interMethod = "Polinomial"; updateView(); });
        btnLagrange.setOnAction(e -> { interMethod = "Lagrange"; updateView(); }); // Ditambahkan Aksi
        btnBezier.setOnAction(e -> { interMethod = "Bezier"; updateView(); });
        
        methodButtonBox.getChildren().addAll(btnKofaktor, btnOBE, btnAdjoint, btnGaussJordan, btnPolinomial, btnLagrange, btnBezier);
    }

    private String getSelectedMethod() {
        if (currentFeature.equals("Determinan")) return detMethod;
        if (currentFeature.equals("Invers")) return invMethod;
        return interMethod;
    }
    
    private void updateView() {
        String selectedMethod = getSelectedMethod();

        // 1. Mengatur Style Tombol Fitur (Sidebar)
        detButton.setStyle(currentFeature.equals("Determinan") ? "-fx-font-weight: bold; -fx-background-color: #ddd;" : "");
        invButton.setStyle(currentFeature.equals("Invers") ? "-fx-font-weight: bold; -fx-background-color: #ddd;" : "");
        interButton.setStyle(currentFeature.equals("Interpolasi") ? "-fx-font-weight: bold; -fx-background-color: #ddd;" : "");

        // 2. Mengatur Style dan Visibilitas Tombol Metode (Horizontal)
        for (javafx.scene.Node node : methodButtonBox.getChildren()) {
            if (node instanceof Button btn) {
                String name = btn.getText();
                boolean selected = false;
                boolean visible = false;

                if (currentFeature.equals("Determinan")) {
                    visible = name.equals("Kofaktor") || name.equals("OBE");
                    if (visible && name.equals(detMethod)) selected = true;
                } else if (currentFeature.equals("Invers")) {
                    visible = name.equals("Adjoint") || name.equals("Gauss-Jordan");
                    if (visible && name.equals(invMethod)) selected = true;
                } else if (currentFeature.equals("Interpolasi")) {
                    visible = name.equals("Polinomial") || name.equals("Lagrange") || name.equals("Bezier");
                    if (visible && name.equals(interMethod)) selected = true;
                }
                
                btn.setVisible(visible);
                btn.setManaged(visible); // Mengontrol ruang dalam HBox
                btn.setStyle(selected ? "-fx-font-weight: bold; -fx-background-color: #add8e6;" : "");
            }
        }
        
        // 3. Kontrol Visibilitas Input X Prediksi
        boolean showPredictX = currentFeature.equals("Interpolasi") && 
                               !selectedMethod.equals("Bezier"); // Kunci untuk Bezier
        predictXInput.setVisible(showPredictX);
        predictXInput.setManaged(showPredictX);
        predictXLabel.setVisible(showPredictX);
        predictXLabel.setManaged(showPredictX);
    }
    
    private void createAndShowScene() {
        if (primaryStage.getScene() == null) {
            Scene scene = new Scene(rootStack, 900, 750); // LEBAR DITAMBAH UNTUK LOG
            primaryStage.setTitle("Kalkulator Matriks (Mode Single Input)");
            primaryStage.setScene(scene);
        }
        primaryStage.show();
    }
    
    private void setupInitialScene() {
        initialGrid.setVgap(15);
        initialGrid.setHgap(20);
        initialGrid.setAlignment(Pos.TOP_LEFT);
        initialGrid.setPadding(new Insets(20));
        initialGrid.getChildren().clear(); 
        
        // --- Setup Grid Kontainer Utama (2 Kolom: Fitur | Konten) ---
        ColumnConstraints colFeature = new ColumnConstraints();
        colFeature.setPrefWidth(150); 
        ColumnConstraints colContent = new ColumnConstraints();
        colContent.setHgrow(Priority.ALWAYS); 
        
        initialGrid.getColumnConstraints().clear();
        initialGrid.getColumnConstraints().addAll(colFeature, colContent); 

        // --- Konten Kolom 1 (Fitur Vertikal: Sidebar) ---
        VBox featureBox = new VBox(10);
        featureBox.setPadding(new Insets(10));
        featureBox.setStyle("-fx-border-color: lightgray; -fx-background-color: #f4f4f4;");

        Label featureTitle = new Label("Fitur:");
        featureTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14pt;");
        
        detButton.setMaxWidth(Double.MAX_VALUE);
        invButton.setMaxWidth(Double.MAX_VALUE);
        interButton.setMaxWidth(Double.MAX_VALUE);
        
        featureBox.getChildren().addAll(featureTitle, detButton, invButton, interButton);
        initialGrid.add(featureBox, 0, 0, 1, 8); // Span lebih banyak baris
        GridPane.setVgrow(featureBox, Priority.ALWAYS); // Biar sidebar ikut memanjang

        // --- Konten Kolom 2 (Judul, Metode Horizontal, Input, Hitung, LOG) ---
        int contentRow = 0;

        // Judul
        Label titleLabel = new Label("KALKULATOR MATRIKS");
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 18pt;");
        initialGrid.add(titleLabel, 1, contentRow); 
        GridPane.setHalignment(titleLabel, HPos.CENTER);
        GridPane.setMargin(titleLabel, new Insets(0, 0, 10, 0));
        contentRow++;
        
        // Area Metode (Horizontal)
        Label methodTitle = new Label("Metode:");
        methodTitle.setStyle("-fx-font-weight: bold;");
        VBox methodContainer = new VBox(5);
        methodContainer.setAlignment(Pos.CENTER_LEFT);
        methodContainer.getChildren().addAll(methodTitle, methodButtonBox);
        GridPane.setMargin(methodContainer, new Insets(0, 0, 10, 0));
        initialGrid.add(methodContainer, 1, contentRow);
        contentRow++;

        // Input Matriks Tunggal
        Label inputLabel = new Label("Input Matriks (Spasi = Kolom, Enter = Baris):");
        inputLabel.setStyle("-fx-font-weight: bold;");
        initialGrid.add(inputLabel, 1, contentRow); 
        GridPane.setHalignment(inputLabel, HPos.LEFT);
        contentRow++;

        // matrixInputArea (TextArea)
        matrixInputArea.setPromptText("Contoh: 1 2 3 [spasi kolom]\n4 5 6 [enter baris]");
        matrixInputArea.setPrefHeight(100);
        matrixInputArea.setMaxWidth(Double.MAX_VALUE);
        initialGrid.add(matrixInputArea, 1, contentRow); 
        contentRow++;

        // Input Prediksi X
        HBox predictXBox = new HBox(10);
        predictXBox.setAlignment(Pos.CENTER_LEFT);
        predictXInput.setPrefWidth(80);
        predictXBox.getChildren().addAll(predictXLabel, predictXInput);
        initialGrid.add(predictXBox, 1, contentRow);
        GridPane.setHalignment(predictXBox, HPos.LEFT);
        contentRow++;

        // Tombol Hitung
        GridPane.setMargin(calculateButton, new Insets(20, 0, 0, 0));
        initialGrid.add(calculateButton, 1, contentRow); 
        GridPane.setHalignment(calculateButton, HPos.CENTER); 
        contentRow++;
        
        // AREA LOG BARU
        Label logLabel = new Label("Log Langkah-Langkah Perhitungan:");
        logLabel.setStyle("-fx-font-weight: bold;");
        initialGrid.add(logLabel, 1, contentRow); 
        contentRow++;
        
        logArea.setEditable(false); 
        logArea.setPrefHeight(150);
        logArea.setMaxWidth(Double.MAX_VALUE);
        initialGrid.add(logArea, 1, contentRow); 
        GridPane.setVgrow(logArea, Priority.ALWAYS); // Biar log area memanjang
        contentRow++;

        updateView(); 
        
        rootStack.getChildren().add(initialGrid); 
        createAndShowScene();
    }
    
    // 4. Setup Tampilan Hasil (Menambahkan hasil di bawah Log Area)
    private void setupResultScene(GridPane resultContentGrid, String title) {
        // Hapus elemen hasil lama (jika ada) di baris setelah log area (row 8)
        initialGrid.getChildren().removeIf(node -> {
            Integer rowIndex = GridPane.getRowIndex(node);
            return rowIndex != null && rowIndex >= 8; 
        });
        
        int row = 8; // Baris setelah log area

        Label titleLabel = new Label("Hasil Operasi: " + title);
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14pt;");
        initialGrid.add(titleLabel, 1, row);
        GridPane.setHalignment(titleLabel, HPos.CENTER);
        row++;
        
        GridPane.setMargin(resultContentGrid, new Insets(10, 0, 10, 0));
        initialGrid.add(resultContentGrid, 1, row); 
        GridPane.setHalignment(resultContentGrid, HPos.CENTER);
        row++;
        
        GridPane.setMargin(backButton, new Insets(10, 0, 0, 0));
        initialGrid.add(backButton, 1, row);
        GridPane.setHalignment(backButton, HPos.CENTER);
    }

    // 5. Utility untuk Hasil (Tanpa perubahan)
    private GridPane createSingleResultGrid(String title, double value) {
        GridPane resultGrid = new GridPane();
        resultGrid.setVgap(10);
        resultGrid.setHgap(10);
        resultGrid.setAlignment(Pos.CENTER);
        resultGrid.setStyle("-fx-border-color: lightgray; -fx-padding: 10;"); 
        
        resultGrid.add(new Label(title + ":"), 0, 0);
        resultGrid.add(new Label(String.format("%.4f", value)), 1, 0); 
        return resultGrid;
    }
    
    private GridPane createResultMatrixGrid(double[][] result) {
        GridPane resultGrid = new GridPane();
        resultGrid.setVgap(5);
        resultGrid.setHgap(5);
        resultGrid.setAlignment(Pos.CENTER);
        resultGrid.setStyle("-fx-border-color: lightgray; -fx-padding: 10;"); 

        if (result.length == 0 || result[0].length == 0) return resultGrid;
        
        int cols = result[0].length; 

        for (int j = 0; j < cols; j++) {
            ColumnConstraints colConstraints = new ColumnConstraints();
            colConstraints.setPrefWidth(70.0); 
            resultGrid.getColumnConstraints().add(colConstraints);
        }

        for (int i = 0; i < result.length; i++) {
            for (int j = 0; j < cols; j++) {
                Label resultLabel = new Label(String.format("%.4f", result[i][j]));
                resultLabel.setAlignment(Pos.CENTER); 
                resultLabel.setMaxWidth(Double.MAX_VALUE); 
                
                resultGrid.add(resultLabel, j, i);
            }
        }
        return resultGrid;
    }


    // 6. Logika Perhitungan (Revisi minor untuk Interpolasi)
    private void handleCalculate() {
        logArea.clear(); // HAPUS LOG LAMA SEBELUM PERHITUNGAN BARU DIMULAI
        
        String selectedOperation = currentFeature; 
        String selectedMethod = getSelectedMethod();
        
        System.out.println("==================================================");
        System.out.println("Mulai perhitungan: " + selectedOperation + " (" + selectedMethod + ")");

        double[][] data;
        Matrix inputMatrix;
        try {
            data = parseMatrixInput(matrixInputArea.getText()); 
            int rowEff = data.length;
            int colEff = data[0].length;
            
            model = new MatrixModel(rowEff, colEff);
            model.setMatrixData(data); 
            inputMatrix = new Matrix(rowEff, colEff);
            inputMatrix.matrix = data;
            
            // Inisialisasi ulang Controller
            controllerMatrix = new MatrixController(model); 
            controllerInverse = new InversController();

        } catch (NumberFormatException e) {
            System.out.println("Error: Input Angka Invalid. Pastikan semua elemen matriks diisi dengan angka.");
            showErrorDialog("Input Angka Invalid", "Pastikan semua elemen matriks diisi dengan angka.");
            return;
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            showErrorDialog("Error Input Matriks", e.getMessage());
            return;
        }
        
        System.out.println("Input Matriks: "+ "\n" + Arrays.deepToString(data).replace("],", "]\n"));
        System.out.println("Dimensi: " + data.length + "x" + data[0].length);

        String resultTitle = selectedOperation;

        try {
            switch (selectedOperation) {
                case "Determinan":
                    if (data.length != data[0].length) {
                        System.out.println("Gagal: Determinan hanya untuk matriks persegi.");
                        showErrorDialog("Error Dimensi", "Determinan hanya untuk matriks persegi."); return;
                    }
                    double det = controllerMatrix.calculateDeterminant(inputMatrix, selectedMethod);
                    
                    GridPane detResult = createSingleResultGrid("Nilai Determinan", det);
                    setupResultScene(detResult, resultTitle + " (" + selectedMethod + ")");
                    return;

                case "Invers":
                    if (data.length != data[0].length) {
                        System.out.println("Gagal: Invers hanya untuk matriks persegi.");
                        showErrorDialog("Error Dimensi", "Invers hanya untuk matriks persegi."); 
                        return; // Hentikan: Dimensi salah
                    }
                    System.out.println("Memeriksa determinan matriks menggunakan metode OBE...");
                    double detMatrix = controllerMatrix.calculateDeterminant(inputMatrix, "OBE"); 
                    System.out.printf("Determinan = %.4f",detMatrix);
                    final double EPSILON = 1e-9; // Digunakan untuk membandingkan angka floating point dengan nol

                    // 2. Periksa apakah determinan nol
                    if (Math.abs(detMatrix) < EPSILON) {
                        System.out.printf("Matriks tidak memiliki invers karena determinannya nol\n");
                        showErrorDialog("Error Invers", "Matriks tidak memiliki invers karena determinannya nol."); 
                        return; 
                    }
                    
                    System.out.printf("Determinan Matriks %.4f ≠ 0. Melanjutkan perhitungan invers.\n",detMatrix);
                    Matrix inversResult = controllerInverse.calculateInverse(inputMatrix, selectedMethod);
                    
                    // Perlu pengecekan hasil null dari controller (jika controller tidak melempar exception)
                    if (inversResult == null) {
                        System.out.println("Perhitungan invers gagal di tingkat controller (Mungkin ada masalah internal model).");
                        showErrorDialog("Error Internal", "Perhitungan invers gagal. Cek log.");
                        return;
                    }
                    
                    GridPane invResult = createResultMatrixGrid(inversResult.matrix);
                    setupResultScene(invResult, resultTitle + " (" + selectedMethod + ")");
                    break;

                case "Interpolasi":
                    if (data[0].length != 2) {
                        System.out.println("Gagal: Interpolasi memerlukan matriks N x 2 (X dan Y).");
                        showErrorDialog("Error Dimensi", "Interpolasi memerlukan matriks N x 2 (X dan Y)."); return;
                    }
                    
                    double predictX = Double.NaN;
                    // Logika untuk Interpolasi Non-Bezier (Polinomial, Lagrange)
                    if (!selectedMethod.equals("Bezier")) { 
                        if (predictXInput.getText().trim().isEmpty()) {
                            showErrorDialog("Input X Prediksi Kosong", "Masukkan nilai X yang ingin diprediksi.");
                            return;
                        }
                        predictX = Double.parseDouble(predictXInput.getText());
                        System.out.println("Nilai X Prediksi: " + predictX);
                    } else {
                        System.out.println("Menghitung Titik Kontrol Bezier (tidak memerlukan X Prediksi).");
                    }

                    // Diasumsikan controller.calculateInterpolasi menerima NaN atau nilai valid
                    Matrix interpolasiResult = interpolasiController.calculateInterpolasi(inputMatrix, predictX);
                    
                    // --- PENANGANAN BEZIER ---
                    if (selectedMethod.equals("Bezier")) {
                        // Bezier menghasilkan matriks Titik Kontrol
                        GridPane bResult = createResultMatrixGrid(interpolasiResult.matrix);
                        setupResultScene(bResult, resultTitle + " (Bezier - Titik Kontrol)");
                    } 
                    // --- PENANGANAN POLINOMIAL / LAGRANGE ---
                    else {
                        // Polinomial/Lagrange menghasilkan matriks [Koefisien] dan prediksi Y
                        // Hasil dari controller diasumsikan berisi koefisien di kolom 0, dan prediksi Y di result.matrix[0][1]
                        Matrix koefisienMatrix = interpolasiResult; 
                        double predictedY = interpolasiResult.matrix[0][1]; 
                        GridPane mainResultGrid = new GridPane();
                        mainResultGrid.setVgap(10);
                        mainResultGrid.setPadding(new Insets(10));
                        mainResultGrid.setAlignment(Pos.CENTER);
                        
                        // Menampilkan Koefisien
                        mainResultGrid.add(new Label("Koefisien Polinomial:"), 0, 0);
                        mainResultGrid.add(createResultMatrixGrid(koefisienMatrix.matrix), 0, 1);
                        
                        // Menampilkan Prediksi Y
                        mainResultGrid.add(new Label("Hasil Prediksi:"), 0, 2);
                        mainResultGrid.add(createSingleResultGrid("Y untuk X=" + predictX, predictedY), 0, 3);
                        setupResultScene(mainResultGrid, resultTitle + " (" + selectedMethod + ")");
                    }
                    break;
                    
                default:
                    showErrorDialog("Error", "Operasi tidak dikenal."); return;
            }
            System.out.println("==================================================");
            System.out.println("Perhitungan Selesai.");
        } catch (NumberFormatException e) {
             System.out.println("Error: Input prediksi X harus berupa angka.");
             showErrorDialog("Input Angka Invalid", "Error: Input prediksi X harus berupa angka.");
        } catch (Exception e) {
            System.out.println("Gagal Menghitung: " + e.getMessage());
            e.printStackTrace(System.out); // Cetak stack trace ke log area
            showErrorDialog("Gagal Menghitung", "Gagal menghitung operasi " + selectedOperation + ". Detail di Log Area.");
        }
    }
    
    // Utility Parsing Matriks (Tanpa perubahan)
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
            
            if (numCols == -1) {
                numCols = elements.length;
                matrixData[i] = new double[numCols];
            } else if (elements.length != numCols) {
                throw new IllegalArgumentException("Jumlah kolom tidak konsisten antar baris. Baris " + (i + 1) + " memiliki " + elements.length + " kolom, seharusnya " + numCols + ".");
            } else {
                matrixData[i] = new double[numCols];
            }
            
            for (int j = 0; j < numCols; j++) {
                // Tambahkan penanganan untuk string kosong jika split menghasilkan lebih dari yang diharapkan
                if(elements[j].isEmpty()) {
                     throw new NumberFormatException("Elemen matriks kosong atau terdapat spasi berlebih.");
                }
                matrixData[i][j] = Double.parseDouble(elements[j]);
            }
        }
        return matrixData;
    }

    // Utility Error Handling (Tanpa perubahan)
    private void showErrorDialog(String title, String message) {
        Stage errorStage = new Stage();
        VBox errorLayout = new VBox(15, new Label(message), new Button("OK"));
        errorLayout.setAlignment(Pos.CENTER);
        errorLayout.setPadding(new Insets(20));
        
        Button okButton = (Button) errorLayout.getChildren().get(1);
        okButton.setOnAction(e -> errorStage.close());
        
        errorStage.setTitle(title);
        errorStage.setScene(new Scene(errorLayout, 350, 150));
        errorStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
