package scheduling;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import memory.*;

import static org.junit.jupiter.api.Assertions.*;

class TiredExecutorTest {

    /**
     * בדיקה 1: בדיקת שפיות בסיסית.
     * מוודאים ש-submitAll מריץ את כל המשימות והתוצאה הסופית נכונה.
     */
    @Test
    void testBasicSubmitAll() throws InterruptedException {
        int numThreads = 4;
        int numTasks = 100;
        TiredExecutor executor = new TiredExecutor(numThreads);
        AtomicInteger counter = new AtomicInteger(0);

        List<Runnable> tasks = new ArrayList<>();
        for (int i = 0; i < numTasks; i++) {
            tasks.add(counter::incrementAndGet);
        }

        executor.submitAll(tasks); // אמור לחסום עד סיום כל המשימות

        // וידוא שכל המשימות רצו
        assertEquals(numTasks, counter.get(), "Counter should match number of tasks");
        
        executor.shutdown();
    }

    /**
     * בדיקה 2: בדיקת חסימה (Blocking).
     * מוודאים שה-Thread הראשי אכן ממתין ב-submitAll עד שהמשימות הארוכות מסתיימות.
     */
    @Test
    void testSubmitAllWaitsForCompletion() throws InterruptedException {
        TiredExecutor executor = new TiredExecutor(2);
        long sleepTime = 500; // 0.5 שניות
        
        List<Runnable> tasks = new ArrayList<>();
        // יצירת משימה שלוקחת זמן
        tasks.add(() -> {
            try {
                Thread.sleep(sleepTime);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        long startTime = System.currentTimeMillis();
        executor.submitAll(tasks);
        long endTime = System.currentTimeMillis();

        // אם הפונקציה לא הייתה חוסמת, הזמן היה כמעט 0
        assertTrue((endTime - startTime) >= sleepTime, 
            "submitAll should block until tasks are done");
            
        executor.shutdown();
    }

    /**
     * בדיקה 3: בדיקת מקביליות (Parallelism).
     * אם יש 4 משימות שלוקחות 200ms כל אחת, ויש לנו 4 Threads,
     * הזמן הכולל צריך להיות סביב 200ms (מקביל) ולא 800ms (טורי).
     */
    @Test
    void testParallelExecution() throws InterruptedException {
        int numThreads = 4;
        TiredExecutor executor = new TiredExecutor(numThreads);
        
        int taskDuration = 300;
        List<Runnable> tasks = new ArrayList<>();
        
        // יצירת 4 משימות כבדות
        for (int i = 0; i < numThreads; i++) {
            tasks.add(() -> {
                try {
                    Thread.sleep(taskDuration);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        long startTime = System.currentTimeMillis();
        executor.submitAll(tasks);
        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;

        // אנחנו נותנים טווח ביטחון (buffer), אבל זה חייב להיות מהיר משמעותית מביצוע טורי
        long maxExpectedTimeIfParallel = taskDuration + 150; 
        
        assertTrue(totalTime < maxExpectedTimeIfParallel, 
            "Tasks should run in parallel. Took: " + totalTime + "ms");
            
        executor.shutdown();
    }

    /**
     * בדיקה 4: חלוקת עומסים (Load Balancing).
     * מוודאים שלא רק Thread אחד עובד קשה בעוד האחרים נחים.
     * מכיוון שהלוגיקה מבוססת Fatigue, אנחנו מצפים שכולם ישתתפו.
     */
    @Test
    void testLoadBalancing() throws InterruptedException {
        int numThreads = 3;
        int numTasks = 100; // הרבה משימות קטנות
        TiredExecutor executor = new TiredExecutor(numThreads);
        
        // שימוש ב-Set בטוח לשימוש מקבילי כדי לשמור את מזהי ה-Threads שעבדו
        Set<Long> threadIds = Collections.newSetFromMap(new ConcurrentHashMap<>());
        
        List<Runnable> tasks = new ArrayList<>();
        for (int i = 0; i < numTasks; i++) {
            tasks.add(() -> {
                try {
                    // סימולציה של עבודה קטנה כדי לתת ל-Fatigue להשתנות
                    Thread.sleep(5); 
                    threadIds.add(Thread.currentThread().getId());
                } catch (InterruptedException e) {}
            });
        }

        executor.submitAll(tasks);

        // אנחנו מצפים שלפחות 2 ת'רדים שונים השתתפו במאמץ (באידיאל כולם)
        assertTrue(threadIds.size() > 1, 
            "Work should be distributed among threads. Used threads: " + threadIds.size());
            
        System.out.println("Worker Report:\n" + executor.getWorkerReport());
        
        executor.shutdown();
    }
    
    /**
     * בדיקה 5: עומס גבוה (Stress Test).
     * בדיקה שאין Deadlock או איבוד משימות כשיש הרבה משימות מהירות.
     */
    @Test
    void testStressHighVolume() throws InterruptedException {
        TiredExecutor executor = new TiredExecutor(8);
        int numTasks = 5000;
        AtomicInteger counter = new AtomicInteger(0);
        
        List<Runnable> tasks = new ArrayList<>();
        for(int i=0; i<numTasks; i++) {
            tasks.add(counter::incrementAndGet);
        }
        
        executor.submitAll(tasks);
        
        assertEquals(numTasks, counter.get(), "Should process all 5000 tasks without dropping any");
        executor.shutdown();
    }
}