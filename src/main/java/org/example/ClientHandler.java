package org.example;

import com.google.gson.Gson;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Map;
import org.example.DatabaseManager;

public class ClientHandler implements Runnable {
    private Socket clientSocket;
    private DatabaseManager dbManager;
    private Gson gson;
    private String clientIp;
    private PrintWriter out; // To send commands TO the client
    private Map<String, ClientHandler> activeHandlers; // Reference to the server's map

    public ClientHandler(Socket socket, DatabaseManager dbManager, Map<String, ClientHandler> activeHandlers) {
        this.clientSocket = socket;
        this.dbManager = dbManager;
        this.activeHandlers = activeHandlers;
        this.gson = new Gson();
        this.clientIp = clientSocket.getInetAddress().getHostAddress();
    }

    // This method allows the GUI to send a command
    public void sendCommand(String command) {
        if (out != null) {
            out.println(command);
        }
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {

            this.out = out; // Store the writer so sendCommand can use it

            // 1. Verify Authentication Key
            String authKey = in.readLine();
            if (!"my_secret_key_123".equals(authKey)) {
                System.out.println("Invalid auth key from " + clientIp);
                return; // Closes connection
            }

            // 2. Add self to the active handlers map
            // This lets the GUI find this specific handler
            activeHandlers.put(this.clientIp, this);
            System.out.println("Client authenticated: " + clientIp);

            // 3. Main listening loop
            String jsonInfo;
            while ((jsonInfo = in.readLine()) != null) {
                try {
                    // We received data. Parse it.
                    SystemInfo info = gson.fromJson(jsonInfo, SystemInfo.class);
                    info.setIpAddress(this.clientIp); // Trust the socket IP

                    // Update the database
                    dbManager.upsertMachineInfo(info);

                } catch (Exception e) {
                    System.out.println("Failed to parse JSON from " + clientIp + ": " + jsonInfo);
                }
            }
        } catch (Exception e) {
            System.out.println("Client " + clientIp + " disconnected.");
        } finally {
            // 4. Cleanup
            activeHandlers.remove(this.clientIp); // Remove from active list
            // You could also set status to "Offline" in the DB here
            try {
                clientSocket.close();
            } catch (Exception e) {}
        }
    }
}