package helpers;
import java.util.List;
import datatypes.Matrix; 


public class FormatOBEGauss {
    
    private final Matrix outputMatrix;
    private final double[] multiplierList;
    private final int countSwitch;
    private final int countMultiply;

    public FormatOBEGauss(Matrix outputMatrix, double[] multiplierList, int countSwitch, int countMultiply) {
        this.outputMatrix = outputMatrix;
        this.multiplierList = multiplierList;
        this.countSwitch = countSwitch;
        this.countMultiply = countMultiply;
    }


    public Matrix getHasilMatrix() {
        return outputMatrix;
    }

    public double[] getMultiplierList() {
        return multiplierList;
    }

    public int getCountSwitch() {
        return countSwitch;
    }

    public int getCountMultiply() {
        return countMultiply;
    }
}