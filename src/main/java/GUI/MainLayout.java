package GUI;

import javafx.application.Platform;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// Import yang diperlukan untuk Presenter
import GUI.CalculationPresenter;

// Tanggung Jawab: Membuat semua komponen UI, menata layout, dan menyediakan
// titik kontak (setter/getter) bagi Presenter untuk memperbarui layar.

public class MainLayout {

// --- FIELDS UTAMA (Komponen UI) ---
private StackPane rootStack = new StackPane();
private GridPane initialGrid = new GridPane();
private TextArea matrixInputArea = new TextArea();
private TextField predictXInput = new TextField();
private TextArea logArea = new TextArea();
// --- BARU: INPUT REGRESI DEGREE ---
private TextField degreeInput = new TextField("1"); // Default degree 1
private Label degreeLabel = new Label("Derajat Polinomial:");
// --- BARU: INPUT NILAI X PREDIKSI REGRESI ---
private TextArea predictXRegresiInput = new TextArea();
private Label predictXRegresiLabel = new Label("Nilai X Prediksi (pisahkan dengan spasi):");


// --- Tombol & Label UI ---
private Button calculateButton = new Button("Hitung Operasi");
private Button detButton = new Button("Determinan");
private Button invButton = new Button("Invers");
private Button interButton = new Button("Interpolasi");
private Button regresiButton = new Button("Regresi"); // <-- BARU
private Button backButton = new Button("Kembali ke Awal");
private Label predictXLabel = new Label("Nilai X Prediksi:");

// Tombol Metode Horizontal
private HBox methodButtonBox = new HBox(10);
private Button btnKofaktor = new Button("Kofaktor");
private Button btnOBE = new Button("OBE");
private Button btnAdjoint = new Button("Adjoint");
private Button btnGaussJordan = new Button("Gauss-Jordan");
private Button btnPolinomial = new Button("Polinomial");
private Button btnLagrange = new Button("Lagrange");
private Button btnBezier = new Button("Bezier");


// Referensi ke Presenter (digunakan untuk memanggil logika ketika tombol diklik)
private CalculationPresenter presenter;

public MainLayout() {
    // Inisialisasi komponen dan layout
    setupMethodButtons();
    setupInitialScene();
    // Log Area tidak dapat diedit
    logArea.setEditable(false);
}

// Metode untuk mengaitkan Presenter
public void setPresenter(CalculationPresenter presenter) {
    this.presenter = presenter;

    // Bind Aksi Tombol ke metode Presenter
    calculateButton.setOnAction(e -> presenter.handleCalculate());
    backButton.setOnAction(e -> setupInitialScene()); // Kembali ke awal (View refresh)

    // Binding tombol fitur ke Presenter
    detButton.setOnAction(e -> { presenter.setCurrentFeature("Determinan"); presenter.updateView(); });
    invButton.setOnAction(e -> { presenter.setCurrentFeature("Invers"); presenter.updateView(); });
    interButton.setOnAction(e -> { presenter.setCurrentFeature("Interpolasi"); presenter.updateView(); });
    regresiButton.setOnAction(e -> { presenter.setCurrentFeature("Regresi"); presenter.updateView(); }); // <-- BARU

    // Binding tombol metode ke Presenter
    btnKofaktor.setOnAction(e -> { presenter.setDetMethod("Kofaktor"); presenter.updateView(); });
    btnOBE.setOnAction(e -> { presenter.setDetMethod("OBE"); presenter.updateView(); });
    btnAdjoint.setOnAction(e -> { presenter.setInvMethod("Adjoint"); presenter.updateView(); });
    btnGaussJordan.setOnAction(e -> { presenter.setInvMethod("Gauss-Jordan"); presenter.updateView(); });
    btnPolinomial.setOnAction(e -> { presenter.setInterMethod("Polinomial"); presenter.updateView(); });
    btnLagrange.setOnAction(e -> { presenter.setInterMethod("Lagrange"); presenter.updateView(); });
    btnBezier.setOnAction(e -> { presenter.setInterMethod("Bezier"); presenter.updateView(); });
}

// --- METODE UTAMA LAYOUT ---

private void setupMethodButtons() {
    methodButtonBox.getChildren().addAll(btnKofaktor, btnOBE, btnAdjoint, btnGaussJordan, btnPolinomial, btnLagrange, btnBezier);
}

// Metode yang membuat struktur awal (setupInitialScene di file lama)
public void setupInitialScene() { 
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
    regresiButton.setMaxWidth(Double.MAX_VALUE); // <-- BARU

    featureBox.getChildren().addAll(featureTitle, detButton, invButton, interButton, regresiButton); // <-- BARU
    initialGrid.add(featureBox, 0, 0, 1, 10); // Span lebih banyak baris
    GridPane.setVgrow(featureBox, Priority.ALWAYS);

    // --- Konten Kolom 2 (Judul, Metode Horizontal, Input, Hitung, LOG) ---
    int contentRow = 0;

    // Judul
    Label titleLabel = new Label("KALKULATOR MATRIKS");
    titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 18pt;");
    initialGrid.add(titleLabel, 1, contentRow); 
    GridPane.setHalignment(titleLabel, HPos.CENTER);
    GridPane.setMargin(titleLabel, new Insets(0, 0, 10, 0));
    contentRow++;

    // Area Metode (Horizontal) - Tidak ada metode sub-pilihan untuk Regresi
    Label methodTitle = new Label("Metode:");
    methodTitle.setStyle("-fx-font-weight: bold;");
    VBox methodContainer = new VBox(5);
    methodContainer.setAlignment(Pos.CENTER_LEFT);
    methodContainer.getChildren().addAll(methodTitle, methodButtonBox);
    GridPane.setMargin(methodContainer, new Insets(0, 0, 10, 0));
    initialGrid.add(methodContainer, 1, contentRow);
    contentRow++;

    // Input Derajat Polinomial (BARU)
    HBox degreeBox = new HBox(10);
    degreeBox.setAlignment(Pos.CENTER_LEFT);
    degreeInput.setPrefWidth(50);
    degreeBox.getChildren().addAll(degreeLabel, degreeInput);
    initialGrid.add(degreeBox, 1, contentRow);
    GridPane.setHalignment(degreeBox, HPos.LEFT);
    contentRow++;

    // Input Matriks Tunggal
    Label inputLabel = new Label("Input Data (x1 x2 ... y):");
    inputLabel.setStyle("-fx-font-weight: bold;");
    initialGrid.add(inputLabel, 1, contentRow); 
    GridPane.setHalignment(inputLabel, HPos.LEFT);
    contentRow++;

    // matrixInputArea (TextArea)
    matrixInputArea.setPromptText("Contoh: 1 2 100 [x1 x2 y]\n2 3 150\n3 4 200");
    matrixInputArea.setPrefHeight(100);
    matrixInputArea.setMaxWidth(Double.MAX_VALUE);
    initialGrid.add(matrixInputArea, 1, contentRow); 
    contentRow++;

    // Input Prediksi X (Untuk Interpolasi)
    HBox predictXInterpBox = new HBox(10);
    predictXInterpBox.setAlignment(Pos.CENTER_LEFT);
    predictXInput.setPrefWidth(80);
    predictXInterpBox.getChildren().addAll(predictXLabel, predictXInput);
    initialGrid.add(predictXInterpBox, 1, contentRow);
    GridPane.setHalignment(predictXInterpBox, HPos.LEFT);
    contentRow++;

    // Input Prediksi X Regresi (BARU)
    predictXRegresiInput.setPromptText("Masukkan nilai x1 x2 ... (pisahkan dengan spasi)");
    predictXRegresiInput.setPrefHeight(40);
    HBox predictXRegresiBox = new HBox(10);
    predictXRegresiBox.setAlignment(Pos.CENTER_LEFT);
    predictXRegresiBox.getChildren().addAll(predictXRegresiLabel, predictXRegresiInput);
    initialGrid.add(predictXRegresiBox, 1, contentRow, 1, 1);
    GridPane.setHalignment(predictXRegresiBox, HPos.LEFT);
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

    logArea.setPrefHeight(150);
    logArea.setMaxWidth(Double.MAX_VALUE);
    initialGrid.add(logArea, 1, contentRow); 
    GridPane.setVgrow(logArea, Priority.ALWAYS);
    contentRow++;

    rootStack.getChildren().clear();
    rootStack.getChildren().add(initialGrid);

    if (presenter != null) {
        presenter.updateView();
    }
} 

// Getter untuk layout utama
public StackPane getLayoutContainer() { return rootStack; }

// --- METODE UNTUK DIPANGGIL OLEH PRESENTER/APP ---

// 1. Dipanggil oleh ConsoleRedirector
public void appendToLog(String text) {
    Platform.runLater(() -> logArea.appendText(text)); 
}

// 2. Dipanggil oleh Presenter untuk memperbarui visibilitas UI
public void updateView(String currentFeature, String detMethod, String invMethod, String interMethod) {
    
    String selectedMethod = "";
    
    // 1. Mengatur Style Tombol Fitur (Sidebar)
    detButton.setStyle(currentFeature.equals("Determinan") ? "-fx-font-weight: bold; -fx-background-color: #ddd;" : "");
    invButton.setStyle(currentFeature.equals("Invers") ? "-fx-font-weight: bold; -fx-background-color: #ddd;" : "");
    interButton.setStyle(currentFeature.equals("Interpolasi") ? "-fx-font-weight: bold; -fx-background-color: #ddd;" : "");
    regresiButton.setStyle(currentFeature.equals("Regresi") ? "-fx-font-weight: bold; -fx-background-color: #ddd;" : ""); // <-- BARU

    // 2. Mengatur Style dan Visibilitas Tombol Metode (Horizontal)
    boolean showMethodButtons = !currentFeature.equals("Regresi"); // Regresi tidak punya sub-metode
    for (javafx.scene.Node node : methodButtonBox.getChildren()) {
        if (node instanceof Button btn) {
            String name = btn.getText();
            boolean selected = false;
            boolean visible = false;

            if (currentFeature.equals("Determinan")) {
                visible = name.equals("Kofaktor") || name.equals("OBE");
                if (visible && name.equals(detMethod)) { selected = true; selectedMethod = detMethod; }
            } else if (currentFeature.equals("Invers")) {
                visible = name.equals("Adjoint") || name.equals("Gauss-Jordan");
                if (visible && name.equals(invMethod)) { selected = true; selectedMethod = invMethod; }
            } else if (currentFeature.equals("Interpolasi")) {
                visible = name.equals("Polinomial") || name.equals("Lagrange") || name.equals("Bezier");
                if (visible && name.equals(interMethod)) { selected = true; selectedMethod = interMethod; }
            } else if (currentFeature.equals("Regresi")) {
                visible = false; // Sembunyikan semua sub-metode jika Regresi dipilih
            }

            btn.setVisible(visible);
            btn.setManaged(visible); 
            btn.setStyle(selected ? "-fx-font-weight: bold; -fx-background-color: #add8e6;" : "");
        }
    }
    
    // 3. Kontrol Visibilitas Input X Prediksi (Interpolasi)
    boolean showPredictXInterp = currentFeature.equals("Interpolasi") && !selectedMethod.equals("Bezier"); 
    predictXInput.setVisible(showPredictXInterp);
    predictXInput.setManaged(showPredictXInterp);
    predictXLabel.setVisible(showPredictXInterp);
    predictXLabel.setManaged(showPredictXInterp);

    // 4. Kontrol Visibilitas Input Regresi (Degree dan Prediksi X)
    boolean isRegresi = currentFeature.equals("Regresi");
    degreeInput.setVisible(isRegresi);
    degreeInput.setManaged(isRegresi);
    degreeLabel.setVisible(isRegresi);
    degreeLabel.setManaged(isRegresi);
    
    predictXRegresiInput.setVisible(isRegresi);
    predictXRegresiInput.setManaged(isRegresi);
    predictXRegresiLabel.setVisible(isRegresi);
    predictXRegresiLabel.setManaged(isRegresi);
    
    // Update Input Data Label
    Label inputLabel = (Label) initialGrid.getChildren().stream()
        .filter(node -> GridPane.getRowIndex(node) != null && GridPane.getRowIndex(node) == 3 && GridPane.getColumnIndex(node) == 1)
        .findFirst().orElse(null);

    if (inputLabel != null) {
        inputLabel.setText(isRegresi ? "Input Data (x1 x2 ... y):" : "Input Matriks (Spasi = Kolom, Enter = Baris):");
    }

}

// 3. Dipanggil oleh Presenter untuk menampilkan hasil (setupResultScene di file lama)
public void displayResult(GridPane resultContentGrid, String title) {
    // Hapus elemen hasil lama (jika ada) di baris setelah log area (row 8)
    initialGrid.getChildren().removeIf(node -> {
        Integer rowIndex = GridPane.getRowIndex(node);
        return rowIndex != null && rowIndex >= 9; // Dipindah ke baris 9 karena ada input baru
    });
    
    int row = 9; 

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

// 4. Utility: Membuat Grid Hasil Matriks
public GridPane createResultMatrixGrid(double[][] result) { 
    GridPane resultGrid = new GridPane();
    resultGrid.setVgap(5);
    resultGrid.setHgap(5);
    resultGrid.setAlignment(Pos.CENTER);
    resultGrid.setStyle("-fx-border-color: lightgray; -fx-padding: 10;"); 

    if (result == null || result.length == 0 || result[0].length == 0) {
        resultGrid.add(new Label("Hasil Matriks Kosong"), 0, 0);
        return resultGrid;
    }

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

// 5. Utility: Membuat Grid Hasil Skalar
public GridPane createSingleResultGrid(String title, double value) {
    GridPane resultGrid = new GridPane();
    resultGrid.setVgap(10);
    resultGrid.setHgap(10);
    resultGrid.setAlignment(Pos.CENTER);
    resultGrid.setStyle("-fx-border-color: lightgray; -fx-padding: 10;"); 
    
    resultGrid.add(new Label(title + ":"), 0, 0);
    resultGrid.add(new Label(String.format("%.4f", value)), 1, 0); 
    return resultGrid;
}

// 6. Utility: Menampilkan Dialog Error
public void showErrorDialog(String title, String message) { 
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

// --- GETTER UNTUK INPUT DATA ---
public String getMatrixInputText() { return matrixInputArea.getText(); }
public String getPredictXInputText() { return predictXInput.getText(); }

// --- GETTER BARU KHUSUS REGRESI ---
public String getDegreeInputText() { return degreeInput.getText(); }
public String getPredictXRegresiInputText() { return predictXRegresiInput.getText(); }

// --- CLEAR LOG ---
public void clearLog() { logArea.clear(); }

}
