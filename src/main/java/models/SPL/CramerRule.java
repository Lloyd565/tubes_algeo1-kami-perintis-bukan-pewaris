package models.SPL;
import datatypes.Matrix;
import models.Determinan.Determinan;

public class CramerRule {

/* Matriks Konstanta
Deskripsi : Mengambil kolom terakhir dari matriks augmented A (matriks konstanta b)
- Input: matriks augmented A
- Output: sebuah matriks baru berukuran n x 1 yang berisi kolom konstanta b
 */

    public Matrix constantMatrix(Matrix m){
        Matrix result = new Matrix (m.rowEff, 1) ;
        for (int i = 0 ; i < m.rowEff; i++){
            result.matrix[i][0] = m.matrix[i][m.colEff - 1];
        }
        return result ;
    }


/* Switch Kolom
Deskrispi : Penggantian kolom ke-i dari matriks A dengan matriks konstanta b (yang berurukuran n x 1)
- Input: matriks A, matriks b, indeks kolom yang akan diganti (i)
- Output: sebuah matriks baru hasil penggantian kolom ke-i dari A dengan b
 */
    public Matrix switchColumn(Matrix m, Matrix n, int column_m){
        Matrix result = new Matrix (m.rowEff, m.colEff);
        for (int i = 0 ; i < m.rowEff; i++){
            for (int j = 0 ; j < m.colEff; j++){
                if (j == column_m){
                    result.matrix[i][j] = n.matrix[i][0];
                } else{
                    result.matrix[i][j] = m.matrix[i][j];
                }
            }
        }
        return result ;
    }

    /* Determinan matriks A dengan penggantian matriks ke-i dengan matriks konstanta b 
    - Input: matriks augmented A dengan kolom terakhir berisi kolom konstanta
    - Output: sebuah matriks berukuran 1 x n dengan elemen berupa nilai variabel x1, x2, ..., xn
    */
    
    public Matrix cramerRule (Matrix m){
        Matrix result = new Matrix (m.rowEff, 1);
        Matrix spl = new Matrix (m.rowEff, m.colEff - 1);
        Matrix konstanta = constantMatrix(m);

        for (int i = 0 ; i< m.rowEff ; i++){
            for (int j = 0 ; j < m.colEff - 1 ; j++){
                spl.matrix[i][j] = m.matrix[i][j];
            }
        }

        for (int i = 0 ; i < m.rowEff ; i++){
            Determinan det = new Determinan() ;
            Matrix temp = switchColumn(m, konstanta, i);
            result.matrix[i][0] = det.determinanOBE(temp) / det.determinanOBE(spl);
        }
        return result ;
    }
}