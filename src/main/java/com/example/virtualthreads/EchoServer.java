package com.example.virtualthreads;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * EchoServer.java
 * 
 * A simple TCP Echo Server that demonstrates how Virtual Threads handle
 * thousands of concurrent client connections effortlessly.
 * 
 * HOW IT WORKS:
 * ┌─────────────────────────────────────────────────────────────────────┐
 * │                         ECHO SERVER FLOW                            │
 * │                                                                     │
 * │   Main Thread (Receptionist)                                        │
 * │   ┌─────────────────────────────┐                                  │
 * │   │ while(true) {              │                                   │
 * │   │   client = accept();  ◄────┼──── Client connects               │
 * │   │   startVirtualThread(); ───┼──► Spawn handler                  │
 * │   │   // immediately loop back │                                   │
 * │   │ }                          │                                   │
 * │   └─────────────────────────────┘                                  │
 * │                                                                     │
 * │   Virtual Thread (Personal Assistant for EACH client)              │
 * │   ┌─────────────────────────────┐                                  │
 * │   │ while(message = read()) {  │                                   │
 * │   │   print(message);          │  ◄── Read from client            │
 * │   │   send(message);           │  ──► Echo back to client         │
 * │   │ }                          │                                   │
 * │   │ // client disconnected     │                                   │
 * │   └─────────────────────────────┘                                  │
 * └─────────────────────────────────────────────────────────────────────┘
 * 
 * WHY VIRTUAL THREADS ARE PERFECT HERE:
 * - Each client connection involves a lot of WAITING (I/O bound)
 * - With OS threads: 10,000 clients = 10,000 threads = 10GB RAM
 * - With Virtual threads: 10,000 clients = minimal overhead
 * 
 * @author Virtual Threads Demo
 * @version 1.0
 */
public class EchoServer {

    // Port number to listen on
    private static final int PORT = 9999;
    
    // Counter for connected clients (thread-safe)
    private static final AtomicInteger clientCounter = new AtomicInteger(0);
    private static final AtomicInteger activeConnections = new AtomicInteger(0);

    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║          🌐 VIRTUAL THREAD ECHO SERVER 🌐                 ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝\n");

        /*
         * ServerSocket is our "phone line" - it listens for incoming connections.
         * try-with-resources ensures the socket is properly closed on exit.
         */
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            
            System.out.println("✅ Server started successfully!");
            System.out.println("📡 Listening on port " + PORT);
            System.out.println("🔗 Connect using: telnet localhost " + PORT);
            System.out.println("   Or run: mvn exec:java -Dexec.mainClass=\"com.example.virtualthreads.EchoClient\"\n");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            System.out.println("Press Ctrl+C to stop the server\n");

            // Infinite loop - server runs forever
            while (true) {
                
                /*
                 * serverSocket.accept() BLOCKS until a client connects.
                 * When a client connects, it returns a Socket for that connection.
                 */
                Socket clientSocket = serverSocket.accept();
                
                // Assign a unique ID to this client
                int clientId = clientCounter.incrementAndGet();
                activeConnections.incrementAndGet();
                
                String clientAddress = clientSocket.getInetAddress().getHostAddress();
                System.out.println("📥 Client #" + clientId + " connected from " + clientAddress);
                System.out.println("   Active connections: " + activeConnections.get());

                /*
                 * HERE IS THE MAGIC! ✨
                 * 
                 * Thread.ofVirtual().start() creates a new VIRTUAL thread.
                 * 
                 * This is like hiring a temporary assistant specifically for THIS client.
                 * The assistant handles all communication with this one client.
                 * 
                 * Because it's a virtual thread:
                 * - It uses almost no memory
                 * - The main loop IMMEDIATELY continues to accept the next client
                 * - We can have thousands of these running simultaneously
                 */
                Thread.ofVirtual().start(() -> handleClient(clientSocket, clientId));
                
                /*
                 * IMPORTANT: The loop continues HERE immediately!
                 * We don't wait for the client to finish.
                 * The virtual thread handles the client in the background.
                 */
            }
            
        } catch (IOException e) {
            System.err.println("❌ Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Handles communication with a single client.
     * This method runs in its own virtual thread.
     * 
     * @param clientSocket The socket connected to the client
     * @param clientId     Unique identifier for this client
     */
    private static void handleClient(Socket clientSocket, int clientId) {
        // Log which thread is handling this client
        System.out.println("   🧵 Client #" + clientId + " handled by: " + Thread.currentThread());
        
        /*
         * Set up I/O streams for communication:
         * - PrintWriter: sends messages TO the client
         * - BufferedReader: receives messages FROM the client
         * 
         * try-with-resources ensures streams are closed when done.
         */
        try (
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        ) {
            // Send welcome message to client
            out.println("╔═══════════════════════════════════════════╗");
            out.println("║  Welcome to the Virtual Thread Echo Server!");
            out.println("║  You are Client #" + clientId);
            out.println("║  Type anything and I'll echo it back!");
            out.println("║  Type 'quit' to disconnect.");
            out.println("╚═══════════════════════════════════════════╝");

            String inputLine;
            
            /*
             * Read messages in a loop until:
             * - Client disconnects (readLine returns null)
             * - Client types "quit"
             */
            while ((inputLine = in.readLine()) != null) {
                // Check for quit command
                if (inputLine.equalsIgnoreCase("quit")) {
                    out.println("👋 Goodbye! Thanks for connecting.");
                    break;
                }
                
                // Log the message on the server
                System.out.println("   📨 Client #" + clientId + " says: " + inputLine);
                
                // Echo it back with a prefix
                out.println("ECHO> " + inputLine);
            }
            
        } catch (IOException e) {
            System.err.println("   ⚠️  Error with Client #" + clientId + ": " + e.getMessage());
        } finally {
            // Clean up
            try {
                clientSocket.close();
            } catch (IOException e) {
                // Ignore close errors
            }
            
            int remaining = activeConnections.decrementAndGet();
            System.out.println("📤 Client #" + clientId + " disconnected. Active: " + remaining);
        }
        
        /*
         * When this method returns, the virtual thread simply disappears.
         * No cleanup needed - the JVM handles it automatically!
         */
    }
}
