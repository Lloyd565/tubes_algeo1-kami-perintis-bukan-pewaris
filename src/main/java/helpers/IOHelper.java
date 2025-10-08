package helpers;

public class IOHelper {
    
    public Double parseToDouble(String fInput) throws NumberFormatException {
        // input dengan tanda koma
        fInput = fInput.replace(",", ".");
        // untuk input berbentuk pecahan
        if (fInput.contains("/")) {
            String[] parts = fInput.split("/");
            if (parts.length != 2) {
                throw new NumberFormatException("Format pecahan tidak valid: " + fInput);
            }
            double numerator = Double.parseDouble(parts[0]);
            double denominator = Double.parseDouble(parts[1]);
            if (denominator == 0) {
                throw new NumberFormatException("Penyebut tidak boleh nol: " + fInput);
            }

            return numerator / denominator;
        }
        return Double.parseDouble(fInput);
    }
}
