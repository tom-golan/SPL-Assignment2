import scheduling.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

class TiredExecutorTest {

    @Test
    void testSubmitAllWaitsForCompletion() throws InterruptedException {
        int numThreads = 3;
        int numTasks = 10;
        TiredExecutor executor = new TiredExecutor(numThreads);

        AtomicInteger counter = new AtomicInteger(0);
        List<Runnable> tasks = new ArrayList<>();

        // יצירת 10 משימות שכל אחת לוקחת קצת זמן
        for (int i = 0; i < numTasks; i++) {
            tasks.add(() -> {
                try {
                    Thread.sleep(50); // סימולציה של עבודה
                    counter.incrementAndGet();
                } catch (InterruptedException e) { }
            });
        }

        long start = System.currentTimeMillis();
        
        // הפעולה הזו אמורה לחסום את הטסט עד שכל ה-10 יסיימו
        executor.submitAll(tasks);
        
        long end = System.currentTimeMillis();

        // בדיקה 1: כל המשימות בוצעו
        assertEquals(10, counter.get(), "All tasks should have been executed");

        // בדיקה 2: לוודא שזה רץ במקביל (בערך)
        // אם זה היה טורי: 10 * 50ms = 500ms.
        // עם 3 תהליכונים זה אמור לקחת סביב 200ms.
        // נבדוק שזה לקח פחות מ-450ms (סימן שזה רץ במקביל)
        assertTrue((end - start) < (numTasks * 50), "Tasks should run in parallel");

        executor.shutdown();
    }

    @Test
    void testLoadBalancing() throws InterruptedException {
        // בודקים שהמערכת באמת משתמשת בכל העובדים ולא רק באחד
        TiredExecutor executor = new TiredExecutor(3);
        AtomicInteger counter = new AtomicInteger(0);
        
        List<Runnable> tasks = new ArrayList<>();
        // ניצור מספיק משימות כדי להעמיס על כולם
        for(int i=0; i<50; i++) {
            tasks.add(() -> {
                try { Thread.sleep(10); } catch (Exception e) {}
            });
        }
        
        executor.submitAll(tasks);

        String report = executor.getWorkerReport();
        System.out.println(report); // להדפסה כדי לראות בעין

        // בדיקה שהדוח לא ריק ושכל ה-ID מופיעים בו (כלומר כולם נוצרו)
        assertTrue(report.contains("Worker 0"));
        assertTrue(report.contains("Worker 1"));
        assertTrue(report.contains("Worker 2"));
        
        executor.shutdown();
    }
}