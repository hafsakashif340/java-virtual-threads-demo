package com.example.virtualthreads;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * EchoClient.java
 * 
 * A simple TCP client that connects to the EchoServer.
 * This demonstrates how to interact with a server running virtual threads.
 * 
 * USAGE:
 * 1. First, start the EchoServer: mvn exec:java -Dexec.mainClass="com.example.virtualthreads.EchoServer"
 * 2. Then run this client: mvn exec:java -Dexec.mainClass="com.example.virtualthreads.EchoClient"
 * 3. Type messages and see them echoed back!
 * 
 * @author Virtual Threads Demo
 * @version 1.0
 */
public class EchoClient {

    // Server connection details
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 9999;

    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║              📱 ECHO CLIENT                               ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝\n");

        System.out.println("🔗 Connecting to " + SERVER_HOST + ":" + SERVER_PORT + "...\n");

        /*
         * Establish connection and I/O streams:
         * - Socket: the connection to the server
         * - PrintWriter: send messages to server
         * - BufferedReader (in): receive messages from server
         * - BufferedReader (userInput): read from keyboard
         */
        try (
            Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            BufferedReader userInput = new BufferedReader(new InputStreamReader(System.in));
        ) {
            System.out.println("✅ Connected to server!\n");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

            /*
             * Start a virtual thread to listen for server responses.
             * This allows us to receive messages while also typing.
             * 
             * This is a great example of using virtual threads in client code too!
             */
            Thread listenerThread = Thread.ofVirtual().start(() -> {
                try {
                    String serverResponse;
                    while ((serverResponse = in.readLine()) != null) {
                        System.out.println(serverResponse);
                    }
                } catch (IOException e) {
                    // Connection closed
                    System.out.println("\n🔌 Connection closed by server.");
                }
            });

            // Give the listener thread time to print the welcome message
            Thread.sleep(100);
            
            System.out.println("\n💬 Type your message (or 'quit' to exit):\n");

            // Main loop: read user input and send to server
            String userMessage;
            while ((userMessage = userInput.readLine()) != null) {
                // Send the message to the server
                out.println(userMessage);
                
                // If user typed quit, exit the loop
                if (userMessage.equalsIgnoreCase("quit")) {
                    Thread.sleep(100); // Wait for goodbye message
                    break;
                }
                
                // Small delay to let the echo response print before next prompt
                Thread.sleep(50);
            }

            System.out.println("\n👋 Disconnected from server. Goodbye!");
            
        } catch (IOException e) {
            System.err.println("❌ Connection error: " + e.getMessage());
            System.err.println("\n💡 Make sure the EchoServer is running first!");
            System.err.println("   Run: mvn exec:java -Dexec.mainClass=\"com.example.virtualthreads.EchoServer\"");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
