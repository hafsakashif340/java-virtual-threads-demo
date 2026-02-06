package com.example.virtualthreads;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.ArrayList;
import java.util.List;

/**
 * ExecutorExample.java
 * 
 * Demonstrates the "Manager" approach to Virtual Threads using ExecutorService.
 * This is the modern, recommended way to handle concurrent tasks in Java 21+.
 * 
 * KEY CONCEPTS:
 * 1. ExecutorService acts as a "task manager" that handles thread lifecycle
 * 2. newVirtualThreadPerTaskExecutor() creates a new virtual thread for EACH task
 * 3. Virtual threads are extremely lightweight (~few KB vs ~1MB for OS threads)
 * 4. try-with-resources ensures proper cleanup when done
 * 
 * @author Virtual Threads Demo
 * @version 1.0
 */
public class ExecutorExample {

    public static void main(String[] args) {
        System.out.println("🚀 Starting Virtual Thread Executor Demo...\n");

        // ═══════════════════════════════════════════════════════════════════
        // EXAMPLE 1: Simple Single Task
        // ═══════════════════════════════════════════════════════════════════
        System.out.println("━━━ Example 1: Single Task ━━━");
        
        /*
         * The try-with-resources block creates an ExecutorService that:
         * - Spawns a brand-new virtual thread for every submitted task
         * - Automatically shuts down when the block exits
         * - Waits for all tasks to complete before closing
         */
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            
            // Submit a task - this immediately creates a virtual thread
            Future<?> future = executor.submit(() -> {
                System.out.println("  → Running in virtual thread: " + Thread.currentThread());
                System.out.println("  → Is virtual? " + Thread.currentThread().isVirtual());
            });

            // future.get() blocks until the task completes
            // This is like saying "wait here until done"
            future.get();
            
            System.out.println("  ✅ Task completed!\n");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        // At this point, the executor is automatically shut down

        // ═══════════════════════════════════════════════════════════════════
        // EXAMPLE 2: Multiple Concurrent Tasks
        // ═══════════════════════════════════════════════════════════════════
        System.out.println("━━━ Example 2: Multiple Concurrent Tasks ━━━");
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            
            // Store all futures so we can wait for them
            List<Future<?>> futures = new ArrayList<>();
            
            // Submit 5 tasks - each gets its own virtual thread
            for (int i = 1; i <= 5; i++) {
                final int taskNumber = i;
                
                Future<?> future = executor.submit(() -> {
                    // Simulate some work
                    String threadName = Thread.currentThread().toString();
                    System.out.println("  → Task #" + taskNumber + " started on " + threadName);
                    
                    try {
                        // Simulate I/O or network call (500ms)
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    
                    System.out.println("  ✓ Task #" + taskNumber + " completed!");
                });
                
                futures.add(future);
            }
            
            // Wait for ALL tasks to complete
            System.out.println("\n  ⏳ Waiting for all tasks...\n");
            for (Future<?> future : futures) {
                future.get();
            }
            
            System.out.println("\n  ✅ All 5 tasks completed successfully!");
            
        } catch (Exception e) {
            e.printStackTrace();
        }

        // ═══════════════════════════════════════════════════════════════════
        // EXAMPLE 3: Returning Values from Tasks
        // ═══════════════════════════════════════════════════════════════════
        System.out.println("\n━━━ Example 3: Tasks with Return Values ━━━");
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            
            // submit() with Callable returns a Future<T> with the result
            Future<String> future1 = executor.submit(() -> {
                Thread.sleep(200);
                return "Hello from Task 1!";
            });
            
            Future<Integer> future2 = executor.submit(() -> {
                Thread.sleep(300);
                return 42; // The answer to everything
            });
            
            // Get the results (blocks until complete)
            String result1 = future1.get();
            Integer result2 = future2.get();
            
            System.out.println("  → Result 1: " + result1);
            System.out.println("  → Result 2: " + result2);
            System.out.println("  ✅ Got all results!");
            
        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("\n🎉 Demo completed successfully!");
    }
}
