package org.example;

import com.google.gson.Gson;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class Client {
    private static final String SERVER_IP = "127.0.0.1"; // <-- Change to your Server's IP
    private static final int SERVER_PORT = 9999;
    private static final String AUTH_KEY = "my_secret_key_123";
    private static Gson gson = new Gson();
    private static SystemMonitor monitor = new SystemMonitor();

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_IP, SERVER_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            System.out.println("Connected to server.");

            // 1. Send the Authentication Key first
            out.println(AUTH_KEY);

            // 2. Start the Command Listener Thread
            // This thread will just block and listen for messages
            new Thread(() -> {
                try {
                    String serverCommand;
                    while ((serverCommand = in.readLine()) != null) {
                        System.out.println("Received command: " + serverCommand);
                        handleCommand(serverCommand);
                    }
                } catch (Exception e) {
                    System.out.println("Server connection lost.");
                }
            }).start();

            // 3. Start the Info Sender Loop (on the main thread)
            // This thread will send data every 5 seconds
            while (true) {
                SystemInfo info = monitor.getMetrics();
                String jsonInfo = gson.toJson(info);
                out.println(jsonInfo); // Send info to server

                Thread.sleep(5000); // Send data every 5 seconds
            }

        } catch (Exception e) {
            e.printStackTrace();
            // Client will retry connection after a delay (not shown)
        }
    }

    private static void handleCommand(String jsonCommand) {
        // Here you would parse the JSON command, e.g., {"type":"command", "command":"shutdown"}
        // For simplicity, we assume the command is just a string.
        try {
            if (jsonCommand.equalsIgnoreCase("shutdown")) {
                Runtime.getRuntime().exec("shutdown -s -t 10"); // Windows
            } else if (jsonCommand.equalsIgnoreCase("restart")) {
                Runtime.getRuntime().exec("shutdown -r -t 10"); // Windows
            } else if (jsonCommand.equalsIgnoreCase("screenshot")) {
                // This is complex. See Phase 7.
                System.out.println("Screenshot command received.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}