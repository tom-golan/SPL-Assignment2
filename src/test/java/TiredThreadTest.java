import scheduling.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;


class TiredThreadTest {

    @Test
    void testFatigueCalculation() throws InterruptedException {
        // יוצרים עובד עם פקטור עייפות 2.0
        TiredThread worker = new TiredThread(1, 2.0);
        worker.start();

        CountDownLatch latch = new CountDownLatch(1);

        // שולחים משימה שרצה כ-100 מילי-שניות
        worker.newTask(() -> {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) { }
            latch.countDown();
        });

        // מחכים שהמשימה תסתיים
        assertTrue(latch.await(2, TimeUnit.SECONDS), "Task timed out");

        // בדיקה 1: זמן עבודה צריך להיות גדול מ-0
        long usedTime = worker.getTimeUsed();
        assertTrue(usedTime > 0, "Time used should be greater than 0");

        // בדיקה 2: העייפות צריכה להיות בדיוק: זמן * פקטור
        // אנחנו מאפשרים סטייה קטנה (Delta) בגלל חישובי נקודה צפה
        assertEquals(usedTime * 2.0, worker.getFatigue(), 0.001);

        worker.shutdown();
    }

    @Test
    void testResilienceToCrashes() throws InterruptedException {
        TiredThread worker = new TiredThread(1, 1.0);
        worker.start();

        CountDownLatch latch = new CountDownLatch(1);

        // 1. שולחים משימה שמתרסקת בכוונה
        worker.newTask(() -> {
            throw new RuntimeException("Boom!");
        });

        // 2. שולחים משימה תקינה מיד אחריה
        worker.newTask(() -> {
            latch.countDown(); // אם הגענו לפה, העובד שרד!
        });

        // אם העובד מת בגלל השגיאה הראשונה, ה-Latch הזה ייתקע לנצח
        boolean success = latch.await(2, TimeUnit.SECONDS);
        assertTrue(success, "Worker should survive tasks that throw exceptions");

        worker.shutdown();
    }
}