import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import memory.*;

import static org.junit.jupiter.api.Assertions.*;

public class SharedMatrixTest {

    private SharedMatrix matrix;
    private final double DELTA = 0.0001;

    @BeforeEach
    public void setUp() {
        // יצירת מטריצה בסיסית 2x3
        // [1, 2, 3]
        // [4, 5, 6]
        double[][] data = {
            {1.0, 2.0, 3.0},
            {4.0, 5.0, 6.0}
        };
        matrix = new SharedMatrix(data);
    }

    @Test
    public void testConstructionRowMajor() {
        assertEquals(2, matrix.length(), "Should have 2 rows stored");
        // בקונסטרקטור רגיל, הוקטורים מאוחסנים כשורות (ROW_MAJOR)
        assertEquals(VectorOrientation.ROW_MAJOR, matrix.getOrientation());
        
        SharedVector row1 = matrix.get(0);
        assertEquals(1.0, row1.get(0), DELTA);
        assertEquals(3.0, row1.get(2), DELTA);
    }

    @Test
    public void testLoadColumnMajor() {
        double[][] data = {
            {1.0, 2.0},
            {3.0, 4.0},
            {5.0, 6.0}
        }; 
        // קלט: 3 שורות, 2 עמודות.
        // בטעינת Column Major, המטריצה תשמור 2 וקטורים (עמודות), כל אחד באורך 3.
        
        matrix.loadColumnMajor(data);
        
        assertEquals(2, matrix.length(), "Should store 2 column vectors");
        assertEquals(VectorOrientation.COLUMN_MAJOR, matrix.getOrientation());
        
        // בדיקת העמודה הראשונה: {1, 3, 5}
        SharedVector col1 = matrix.get(0);
        assertEquals(1.0, col1.get(0), DELTA);
        assertEquals(3.0, col1.get(1), DELTA);
        assertEquals(5.0, col1.get(2), DELTA);
    }

    @Test
    public void testReadRowMajor() {
        // בודק שהפונקציה מחזירה ייצוג נכון של המטריצה כמערך דו-ממדי
        double[][] result = matrix.readRowMajor();
        
        assertEquals(2, result.length);    // 2 rows
        assertEquals(3, result[0].length); // 3 cols
        
        assertEquals(1.0, result[0][0], DELTA);
        assertEquals(6.0, result[1][2], DELTA);
    }
    
    @Test
    public void testReadRowMajorFromColumnStorage() {
        // טוענים כעמודות, אבל קוראים כשורה. זה בודק את הלוגיקה המורכבת ב-readRowMajor
        double[][] data = {
            {1.0, 2.0},
            {3.0, 4.0}
        };
        matrix.loadColumnMajor(data);
        
        double[][] result = matrix.readRowMajor();
        assertEquals(1.0, result[0][0], DELTA);
        assertEquals(2.0, result[0][1], DELTA);
        assertEquals(3.0, result[1][0], DELTA);
    }

    @Test
    public void testVectorMatrixMultiplication() {
        // בדיקת אינטגרציה: הכפלת וקטור במטריצה (vecMatMul)
        
        // 1. יצירת וקטור שורה: [1, 2]
        SharedVector v = new SharedVector(new double[]{1.0, 2.0}, VectorOrientation.ROW_MAJOR);
        
        // 2. יצירת מטריצה שהיא Column Major (חובה בשביל הכפל)
        // המטריצה תהיה:
        // [1, 2, 3]
        // [4, 5, 6]
        // נטען אותה כך שהיא תורכב מוקטורי עמודות כדי שפעולת ה-dot תעבוד
        double[][] matData = {
            {1.0, 2.0, 3.0},
            {4.0, 5.0, 6.0}
        };
        matrix.loadColumnMajor(matData); 
        
        // החישוב הצפוי:
        // [1, 2] * [1, 4] = 9
        // [1, 2] * [2, 5] = 12
        // [1, 2] * [3, 6] = 15
        
        v.vecMatMul(matrix);
        
        assertEquals(3, v.length(), "Result vector should be length 3");
        assertEquals(9.0, v.get(0), DELTA);
        assertEquals(12.0, v.get(1), DELTA);
        assertEquals(15.0, v.get(2), DELTA);
    }
}