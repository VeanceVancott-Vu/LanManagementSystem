package org.example;

import org.example.ClientHandler;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.swing.SwingUtilities;
import org.example.DatabaseManager;
import org.example.ServerDashboard;

public class Server {
    private static final int PORT = 9999;
    private static DatabaseManager dbManager = new DatabaseManager();

    // This map is CRITICAL. It holds all active client threads.
    // It must be "thread-safe," so we use ConcurrentHashMap.
    private static Map<String, ClientHandler> activeHandlers = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        // 1. Launch the GUI
        // We pass the map of handlers to the GUI so its buttons can work
        SwingUtilities.invokeLater(() -> {
            new ServerDashboard(dbManager, activeHandlers).setVisible(true);
        });

        // 2. Start the connection listener
        // Use a "Thread Pool" to manage threads efficiently
        ExecutorService pool = Executors.newCachedThreadPool();
        System.out.println("Server starting on port " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                // Wait for a new client to connect
                Socket clientSocket = serverSocket.accept();

                // When one connects, create a new ClientHandler task
                // and give it to the thread pool to run.
                pool.execute(new ClientHandler(clientSocket, dbManager, activeHandlers));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}