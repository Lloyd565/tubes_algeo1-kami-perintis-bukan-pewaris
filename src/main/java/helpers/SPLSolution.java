package helpers;

import datatypes.*;

public class SPLSolution {
    Operators op = new Operators();

    public Boolean isHomogen (Matrix M) {
        Matrix lastCol = op.getLastColumn(M);
        return (M.isMatrixZero(lastCol));
    }

}
