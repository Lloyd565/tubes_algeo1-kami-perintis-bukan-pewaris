package driver;

import controller.SPLController;
import datatypes.Matrix;

public class driverSPL {
    public static void main(String[] args) {
        Matrix augmented = new Matrix(3, 4);
        augmented.matrix = new double[][] {
            {2, 1, -1, 8},
            {-3, -1, 2, -11},
            {-2, 1, 2, -3}
        };

        SPLController controller = new SPLController();

        System.out.println("=== Metode Gauss ===");
        controller.solveSPL(augmented, 1);

        System.out.println("\n=== Metode Gauss-Jordan ===");
        controller.solveSPL(augmented, 2);

        System.out.println("\n=== Metode Cramer ===");
        controller.solveSPL(augmented, 3);

        System.out.println("\n=== Metode Invers ===");
        controller.solveSPL(augmented, 4);
    }
}
