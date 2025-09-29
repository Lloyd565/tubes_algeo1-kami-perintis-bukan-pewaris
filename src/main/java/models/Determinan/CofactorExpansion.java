package models.Determinan;
import datatypes.Matrix;

public class CofactorExpansion {
    public Matrix getMinor (Matrix m, int row, int col){
        Matrix minor = new Matrix (m.rowEff - 1, m.colEff - 1) ;
        int r = 0 ; 
        for (int i = 0 ; i < m.rowEff ; i++){
            if (i == row) continue ;
            int c = 0 ;
            for (int j = 0 ; j < m.colEff ; j++){
                if (j == col) continue ;
                minor.matrix[r][c] = m.matrix[i][j] ;
                c++ ;
            }
            r++ ;
        }
        return minor ;
    }
}
