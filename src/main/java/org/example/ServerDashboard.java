package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class ServerDashboard extends JFrame {
    private DatabaseManager dbManager;
    private Map<String, ClientHandler> activeHandlers;
    private DefaultTableModel tableModel;
    private JTable machineTable;

    public ServerDashboard(DatabaseManager dbManager, Map<String, ClientHandler> activeHandlers) {
        this.dbManager = dbManager;
        this.activeHandlers = activeHandlers;

        setTitle("LAN Management Dashboard");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 1. Setup the table
        String[] columnNames = {"IP", "Hostname", "OS", "CPU %", "RAM (Used/Total) GB", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0);
        machineTable = new JTable(tableModel);
        add(new JScrollPane(machineTable), BorderLayout.CENTER);

        // 2. Setup the control panel with buttons
        JPanel controlPanel = new JPanel();
        JButton shutdownBtn = new JButton("Shutdown");
        JButton restartBtn = new JButton("Restart");
        JButton screenshotBtn = new JButton("Screenshot");

        controlPanel.add(shutdownBtn);
        controlPanel.add(restartBtn);
        controlPanel.add(screenshotBtn);
        add(controlPanel, BorderLayout.SOUTH);

        // 3. Add Button Actions (using the activeHandlers map)
        shutdownBtn.addActionListener(e -> sendCommandToSelected("shutdown"));
        restartBtn.addActionListener(e -> sendCommandToSelected("restart"));
        screenshotBtn.addActionListener(e -> sendCommandToSelected("screenshot"));

        // 4. Start a Swing Timer to refresh the table
        // This timer will run on the Swing EDT (Event Dispatch Thread)
        // It will call our refreshTableData() method every 3 seconds.
        Timer timer = new Timer(3000, e -> refreshTableData());
        timer.start();
    }

    private void refreshTableData() {
        // This runs on the Swing thread

        // You need to write this method in DatabaseManager
        // It should run "SELECT * FROM machines" and return a List
        List<SystemInfo> machines = dbManager.getAllMachines(); // <-- Implement this

        // Clear the table
        tableModel.setRowCount(0);

        // Repopulate the table
        for (SystemInfo info : machines) {
            // You might need to add a "status" check here
            // e.g., if (last_seen < 30 seconds ago) status = "Online"

            tableModel.addRow(new Object[]{
                    info.getIpAddress(),
                    info.getHostName(),
                    info.getOsInfo(),
                    String.format("%.2f", info.getCpuUsage()),
                    String.format("%.2f / %.2f", info.getRamUsageGb(), info.getRamTotalGb()),
                    "Online" // Replace with real status
            });
        }
    }

    private void sendCommandToSelected(String command) {
        int selectedRow = machineTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a machine first.");
            return;
        }

        // Get the IP from the first column of the selected row
        String ip = (String) tableModel.getValueAt(selectedRow, 0);

        // Find the handler for that IP
        ClientHandler handler = activeHandlers.get(ip);

        if (handler != null) {
            handler.sendCommand(command); // Send the command!
        } else {
            JOptionPane.showMessageDialog(this, "Machine is offline or not responding.");
        }
    }
}