package GUI;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.application.Platform;
import java.io.PrintStream;
import javafx.scene.layout.VBox; 

// Import Controller dan Model (Asumsi file-file ini ada)
import controller.MatrixController;
import controller.InversController;
import controller.InterpolasiController;
import controller.RegresiController; // <-- BARU: Import Controller Regresi
import controller.MatrixModel;

// Import komponen modular
import GUI.MainLayout;
import GUI.CalculationPresenter;

public class MatrixCalculatorApp extends Application {

    private class ConsoleRedirector extends PrintStream {
        private MainLayout layout;

        public ConsoleRedirector(MainLayout layout) {
            super(System.out); 
            this.layout = layout;
        }

        @Override
        public void write(byte[] buf, int off, int len) {
            String text = new String(buf, off, len);
            
            Platform.runLater(() -> {
                if (this.layout != null) {
                    this.layout.appendToLog(text); 
                }
            });
        }
    }

    @Override
    public void start(Stage primaryStage) {
        
        MainLayout mainLayout = new MainLayout();
        
        // --- 2. Inisialisasi Presenter (Dependency Injection) ---
        CalculationPresenter presenter = new CalculationPresenter(
            mainLayout, 
            new MatrixController(new MatrixModel(1, 1)), 
            new InversController(),
            new InterpolasiController(),
            new RegresiController() // <-- INJECTION BARU
        );

        // 3. Hubungkan UI Events ke Presenter
        mainLayout.setPresenter(presenter);

        // 4. APLIKASIKAN REDIREKSI KONSOLE
        System.setOut(new ConsoleRedirector(mainLayout));
        System.out.println("Sistem Kalkulator Matriks dimulai...");
        
        presenter.updateView();

        Scene scene = new Scene(mainLayout.getLayoutContainer(), 900, 750); 
        primaryStage.setTitle("Kalkulator Matriks");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
