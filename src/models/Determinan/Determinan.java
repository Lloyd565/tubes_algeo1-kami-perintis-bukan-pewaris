package models.Determinan;
import datatypes.Matrix;
import helpers.FormatOBEGauss;
import models.SPL.Gauss;
public class Determinan {
    public double determinanOBE (Matrix matrix) {
        Gauss gauss = new Gauss();
        FormatOBEGauss hasilFormat = new FormatOBEGauss(matrix, new double[matrix.rowEff], 0,0);
        hasilFormat = gauss.forwardElimination(matrix);
        double divider;
        double sign;
        // Menghitung determinan dari matriks segitiga atas
        if (hasilFormat.getCountMultiply() == 0) {
            divider = 1;
        }
        else {
            divider = 1;
            for (int i = 0; i < hasilFormat.getCountMultiply(); i++) {
                divider *= hasilFormat.getMultiplierList()[i];
            }
        }

        if  (hasilFormat.getCountSwitch() % 2 == 0) {
            sign = 1;
        }
        else {
            sign = -1;
        }
        // Matriks yang sudah selalu punya leading 1
        double det = 1;
        det = det * sign / divider;

        return det;
    }
}
