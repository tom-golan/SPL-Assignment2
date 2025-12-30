package scheduling;

import java.util.concurrent.PriorityBlockingQueue;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class TiredExecutor {

    private final TiredThread[] workers;
    private final PriorityBlockingQueue<TiredThread> idleMinHeap = new PriorityBlockingQueue<>();
    private final AtomicInteger inFlight = new AtomicInteger(0);

    public TiredExecutor(int numThreads) {
        // TODO
        workers = new TiredThread[numThreads];
        for (int i = 0; i < numThreads; i++) {
            workers[i] = new TiredThread(i, Math.random()+0.5);
            workers[i].start();
            this.idleMinHeap.add(workers[i]);
        }
    }

    public void submit(Runnable task) {
        // TODO
        try{
            TiredThread worker = this.idleMinHeap.take();
            this.inFlight.incrementAndGet();
            Runnable wrappedTask= ()->{
                try{
                    task.run();
                } 
                finally{
                    this.inFlight.decrementAndGet();
                    this.idleMinHeap.add(worker);
                }
            };
            worker.newTask(wrappedTask);
        } 
        catch(InterruptedException e){
            Thread.currentThread().interrupt();
        }
    }

    public void submitAll(Iterable<Runnable> tasks) {
        // TODO: submit tasks one by one and wait until all finish
        Object batchLock = new Object();
        AtomicInteger tasksRemaining = new AtomicInteger(0);
        for(Runnable task: tasks) {
            tasksRemaining.incrementAndGet();
            Runnable batchTask = ()-> {
                try{
                    task.run();
                } 
                finally{
                    tasksRemaining.decrementAndGet();
                    if (tasksRemaining.get() == 0){
                        synchronized(batchLock){
                            batchLock.notify();
                        }
                    }
                }
            };
            submit(batchTask);
        }
        synchronized (batchLock) {
            while(tasksRemaining.get() > 0){
                try{
                    batchLock.wait();
                }
                catch(InterruptedException e){
                    Thread.currentThread().interrupt();
                    break; 
                }
            }
        }
    }

    public void shutdown() throws InterruptedException {
        // TODO
        for(TiredThread worker : this.workers){
            worker.shutdown();
        }
        for(TiredThread worker: this.workers){
            worker.join();
        }
    }

    public synchronized String getWorkerReport() {
        String report = "";
        double totalFatigue = 0;
        for (TiredThread worker : workers) {
            double fatigue = worker.getFatigue();
            long workTime = worker.getTimeUsed();
            long idleTime = worker.getTimeIdle();
            totalFatigue += fatigue;
            report += "Worker "+ worker.getWorkerId() + ": ";
            report += "Fatigue=" + fatigue + ", ";
            report += "Work=" + workTime+ "ns, ";
            report += "Idle=" + idleTime+ "ns";
            report += "\n";
        }
        double averageFatigue = totalFatigue / workers.length;
        double sumOfSquaredDeviations = 0;
        for (TiredThread worker: workers) {
            double diff = worker.getFatigue() - averageFatigue;
            sumOfSquaredDeviations += diff* diff;
        }
        report += "\n"+"Average Fatigue: " + averageFatigue + "\n";
        report += "Fairness:" + sumOfSquaredDeviations;
        return report;
    }
}
