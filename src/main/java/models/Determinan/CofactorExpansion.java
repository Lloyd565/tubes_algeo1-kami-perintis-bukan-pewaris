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

    public Double cofactorOne (Matrix m, int row, int col){
        if (m.rowEff == 1 && m.colEff == 1){
            return 1.00 ;
        }
        else {
            Determinan det = new Determinan() ;
            Matrix minor = getMinor(m, row, col) ;
            Double detMinor = det.determinanOBE(minor) ;
            return Math.pow(-1, row + col) * detMinor ;
        }
    }
    
    public Double cofactorExpansion (Matrix m){
        Double det = 0.00 ;
        for (int j = 0 ; j < m.colEff ; j++){
            det += m.matrix[0][j] * cofactorOne(m, 0, j) ;
        }
        return det ;
    }

    public Matrix cofactorMatrix (Matrix m){
        Matrix cofactor = new Matrix (m.rowEff, m.colEff) ;
        for (int i = 0 ; i < m.rowEff ; i++){
            for (int j = 0 ; j < m.colEff ; j++){
                cofactor.matrix[i][j] = cofactorOne(m, i, j) ;
            }
        }
        return cofactor ;
    }
}
