package com.example.virtualthreads;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * StressTest.java
 * 
 * Demonstrates the incredible scalability of Virtual Threads by launching
 * 10,000 concurrent threads - something that would crash with traditional threads!
 * 
 * WHY THIS WORKS:
 * ┌─────────────────────────────────────────────────────────────────────┐
 * │ Traditional Threads (OS Threads)                                    │
 * │ - Each thread uses ~1MB of stack memory                            │
 * │ - 10,000 threads = 10GB RAM just for stacks!                       │
 * │ - OS scheduler becomes overwhelmed                                  │
 * │ - Result: OutOfMemoryError or system crash                         │
 * └─────────────────────────────────────────────────────────────────────┘
 * 
 * ┌─────────────────────────────────────────────────────────────────────┐
 * │ Virtual Threads (JVM Managed)                                       │
 * │ - Each uses only a few KB of memory                                │
 * │ - 10,000 threads = only ~50-100MB total                            │
 * │ - JVM efficiently multiplexes onto few OS threads                  │
 * │ - Result: Runs smoothly in about 1 second!                         │
 * └─────────────────────────────────────────────────────────────────────┘
 * 
 * @author Virtual Threads Demo
 * @version 1.0
 */
public class StressTest {

    // Number of virtual threads to create
    private static final int THREAD_COUNT = 10_000;
    
    // How long each thread "works" (simulates I/O wait)
    private static final int SLEEP_DURATION_MS = 1000;
    
    // Progress reporting interval
    private static final int REPORT_INTERVAL = 1_000;

    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║       🔥 VIRTUAL THREADS STRESS TEST 🔥                   ║");
        System.out.println("║       Launching " + String.format("%,d", THREAD_COUNT) + " concurrent virtual threads!            ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝\n");

        // Thread-safe counter to track completed tasks
        // AtomicInteger ensures accurate counting across threads
        final AtomicInteger completedCount = new AtomicInteger(0);
        
        // Record start time for benchmarking
        long startTime = System.currentTimeMillis();

        System.out.println("⏱️  Starting timer...\n");

        /*
         * Create an ExecutorService that spawns a new virtual thread for each task.
         * 
         * The try-with-resources block does TWO important things:
         * 1. Creates the executor at the start
         * 2. Calls executor.close() at the end, which:
         *    - Stops accepting new tasks
         *    - WAITS for all submitted tasks to complete
         *    - Then shuts down
         */
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            
            // Submit 10,000 tasks - each one gets its own virtual thread
            for (int i = 0; i < THREAD_COUNT; i++) {
                
                executor.submit(() -> {
                    try {
                        /*
                         * Thread.sleep() is the key here!
                         * 
                         * With OS threads: sleeping wastes the entire thread
                         * With Virtual threads: the JVM "parks" this virtual thread
                         * and reuses the underlying OS thread for other work!
                         * 
                         * This is why virtual threads excel at I/O-bound tasks.
                         */
                        Thread.sleep(SLEEP_DURATION_MS);
                        
                        // Atomically increment the counter and get new value
                        int current = completedCount.incrementAndGet();
                        
                        // Report progress every 1,000 completions
                        if (current % REPORT_INTERVAL == 0) {
                            System.out.println("  ✓ Finished " + String.format("%,d", current) + " tasks...");
                        }
                        
                    } catch (InterruptedException e) {
                        // Restore interrupt status and exit gracefully
                        Thread.currentThread().interrupt();
                    }
                });
            }
            
            System.out.println("📤 All " + String.format("%,d", THREAD_COUNT) + " tasks submitted!");
            System.out.println("⏳ Waiting for completion...\n");
            
        } // executor.close() is called here - waits for all tasks!

        // Calculate elapsed time
        long endTime = System.currentTimeMillis();
        long elapsedMs = endTime - startTime;
        double elapsedSeconds = elapsedMs / 1000.0;

        // Print results
        System.out.println("\n╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║                    📊 RESULTS                              ║");
        System.out.println("╠═══════════════════════════════════════════════════════════╣");
        System.out.printf("║  Total threads launched:  %,10d                       ║%n", THREAD_COUNT);
        System.out.printf("║  Tasks completed:         %,10d                       ║%n", completedCount.get());
        System.out.printf("║  Total time:              %10.2f seconds              ║%n", elapsedSeconds);
        System.out.printf("║  Theoretical minimum:     %10.2f seconds              ║%n", SLEEP_DURATION_MS / 1000.0);
        System.out.println("╚═══════════════════════════════════════════════════════════╝");
        
        System.out.println("\n🎉 SUCCESS: Handled " + String.format("%,d", THREAD_COUNT) + " virtual threads effortlessly!");
        
        // Explain why this worked
        System.out.println("\n💡 WHY THIS WORKED:");
        System.out.println("   • Virtual threads use only ~1KB each (vs ~1MB for OS threads)");
        System.out.println("   • " + String.format("%,d", THREAD_COUNT) + " virtual threads ≈ " + 
                          (THREAD_COUNT / 1000) + "MB RAM (vs " + (THREAD_COUNT / 1000) + "GB for OS threads!)");
        System.out.println("   • The JVM efficiently scheduled all threads on a few CPU cores");
        System.out.println("   • Blocking operations (sleep) didn't waste resources");
    }
}
