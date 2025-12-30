import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import memory.*;

import static org.junit.jupiter.api.Assertions.*;

public class SharedVectorTest {

    private SharedVector rowVec;
    private SharedVector colVec;
    private final double DELTA = 0.0001;

    @BeforeEach
    public void setUp() {
        double[] data1 = {1.0, 2.0, 3.0};
        rowVec = new SharedVector(data1, VectorOrientation.ROW_MAJOR);

        double[] data2 = {4.0, 5.0, 6.0};
        colVec = new SharedVector(data2, VectorOrientation.COLUMN_MAJOR);
    }

    @Test
    public void testConstructionAndAccess() {
        assertEquals(3, rowVec.length(), "Vector length should be 3");
        assertEquals(VectorOrientation.ROW_MAJOR, rowVec.getOrientation(), "Initial orientation should be ROW_MAJOR");
        assertEquals(1.0, rowVec.get(0), DELTA, "Element at index 0 is incorrect");
        assertEquals(3.0, rowVec.get(2), DELTA, "Element at index 2 is incorrect");
    }

    @Test
    public void testTranspose() {
        // שינוי משורה לעמודה
        rowVec.transpose();
        assertEquals(VectorOrientation.COLUMN_MAJOR, rowVec.getOrientation(), "Orientation should be COLUMN after transpose");
        
        // שינוי חזרה מעמודה לשורה
        rowVec.transpose();
        assertEquals(VectorOrientation.ROW_MAJOR, rowVec.getOrientation(), "Orientation should be ROW after second transpose");
    }

    @Test
    public void testNegate() {
        // הופך [1, 2, 3] ל- [-1, -2, -3]
        rowVec.negate();
        assertEquals(-1.0, rowVec.get(0), DELTA);
        assertEquals(-2.0, rowVec.get(1), DELTA);
        assertEquals(-3.0, rowVec.get(2), DELTA);
    }

    @Test
    public void testAdd() {
        double[] data = {10.0, 20.0, 30.0};
        SharedVector other = new SharedVector(data, VectorOrientation.ROW_MAJOR);
        
        // [1,2,3] + [10,20,30] = [11,22,33]
        rowVec.add(other);
        
        assertEquals(11.0, rowVec.get(0), DELTA);
        assertEquals(22.0, rowVec.get(1), DELTA);
        assertEquals(33.0, rowVec.get(2), DELTA);
    }

    @Test
    public void testAddMismatchDimensions() {
        double[] data = {1.0, 2.0}; // אורך 2 במקום 3
        SharedVector other = new SharedVector(data, VectorOrientation.ROW_MAJOR);
        
        // מוודא שנזרקת שגיאה על אי-התאמה באורך
        assertThrows(IllegalArgumentException.class, () -> {
            rowVec.add(other);
        }, "Should throw exception when adding vectors of different lengths");
    }

    @Test
    public void testAddMismatchOrientation() {
        // ניסיון לחבר שורה עם עמודה
        assertThrows(IllegalArgumentException.class, () -> {
            rowVec.add(colVec);
        }, "Should throw exception when adding vectors with different orientations");
    }

    @Test
    public void testDotProduct() {
        // חישוב מכפלה סקלרית:
        // [1, 2, 3] . [4, 5, 6] = 1*4 + 2*5 + 3*6 = 4 + 10 + 18 = 32
        double result = rowVec.dot(colVec);
        assertEquals(32.0, result, DELTA);
    }
    
    @Test
    public void testDotProductPrecision() {
        // בדיקה זו קריטית: מוודאת שהמשתנה sum בתוך dot הוא double ולא int
        SharedVector v1 = new SharedVector(new double[]{0.5, 0.5}, VectorOrientation.ROW_MAJOR);
        SharedVector v2 = new SharedVector(new double[]{0.5, 0.5}, VectorOrientation.COLUMN_MAJOR);
        
        // 0.25 + 0.25 = 0.5
        double result = v1.dot(v2);
        assertEquals(0.5, result, DELTA, "Result should be double precision (check if 'sum' variable is int instead of double)");
    }

    @Test
    public void testDotProductIllegalOrientation() {
        // ניסיון לעשות Dot Product בין שתי שורות (אסור, חייב שורה כפול עמודה)
        SharedVector otherRow = new SharedVector(new double[]{1,1,1}, VectorOrientation.ROW_MAJOR);
        assertThrows(IllegalArgumentException.class, () -> {
            rowVec.dot(otherRow);
        }, "Should throw exception for Row-Row dot product");
    }
}