# Java Virtual Threads Demo 🚀

A comprehensive demonstration of **Java Virtual Threads** (Project Loom) - the modern way to handle massive concurrency with minimal resources.

## 📋 Prerequisites

- **Java 21+** (Virtual Threads are a preview feature in Java 19-20, stable in Java 21+)
- **Maven 3.6+**
- Verify your versions:
  ```bash
  java --version
  mvn --version
  ```

## 🗂️ Project Structure

```
java-virtual-threads-demo/
├── pom.xml
├── README.md
└── src/main/java/com/example/virtualthreads/
    ├── ExecutorExample.java      # Basic executor pattern
    ├── EchoServer.java           # Concurrent echo server
    ├── EchoClient.java           # Client to test the server
    └── StressTest.java           # 10,000 virtual threads stress test
```

## 🎯 What Are Virtual Threads?

Virtual Threads are **lightweight threads** managed by the JVM, not the operating system.

| Traditional Threads | Virtual Threads |
|---------------------|-----------------|
| 1 thread ≈ 1MB RAM  | 1 thread ≈ few KB |
| OS-managed (expensive) | JVM-managed (cheap) |
| ~10,000 max practical | Millions possible |
| Blocking = waste | Blocking = efficient |

## 🚀 How to Run

### 1. Compile All Examples
```bash
mvn compile
```

### 2. Run the Executor Example
```bash
mvn exec:java -Dexec.mainClass="com.example.virtualthreads.ExecutorExample"
```
**Expected Output:**
```
🚀 Starting Virtual Thread Executor Demo...
Running task in virtual thread: #1
Running task in virtual thread: #2
Running task in virtual thread: #3
✅ All tasks completed successfully!
```

### 3. Run the Stress Test (10,000 threads!)
```bash
mvn exec:java -Dexec.mainClass="com.example.virtualthreads.StressTest"
```
**Expected Output:**
```
🔥 Launching 10,000 virtual threads...
✓ Finished 1,000 tasks...
✓ Finished 2,000 tasks...
...
🎉 SUCCESS: Handled 10,000 virtual threads effortlessly!
⏱️  Total time: ~1 second
```

### 4. Run the Echo Server + Client

**Terminal 1 (Start Server):**
```bash
mvn exec:java -Dexec.mainClass="com.example.virtualthreads.EchoServer"
```

**Terminal 2 (Run Client):**
```bash
mvn exec:java -Dexec.mainClass="com.example.virtualthreads.EchoClient"
```

Type messages and see them echoed back!

## 💡 Key Concepts Explained

### The Executor Pattern
```java
try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
    Future<?> future = executor.submit(() -> doWork());
    future.get(); // Wait for completion
}
```
- Creates a new virtual thread for **every task**
- `try-with-resources` ensures cleanup
- `future.get()` blocks until the task completes

### Why Virtual Threads Are Revolutionary
```java
// OLD WAY: This would crash with 10,000 OS threads
ExecutorService old = Executors.newFixedThreadPool(10000); // 💥 OOM!

// NEW WAY: This works beautifully
ExecutorService modern = Executors.newVirtualThreadPerTaskExecutor(); // ✅
```

## 📚 Learn More

- [JEP 444: Virtual Threads](https://openjdk.org/jeps/444)
- [Oracle Virtual Threads Guide](https://docs.oracle.com/en/java/javase/21/core/virtual-threads.html)

## 📝 License

MIT License - Feel free to use this code for learning and projects!
