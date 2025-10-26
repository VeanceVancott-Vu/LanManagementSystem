package org.example;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/lan_app";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "08112005";

    public Connection getConnection( ) throws SQLException
    {
        return DriverManager.getConnection(DB_URL,DB_USER,DB_PASS);
    }

    // insert of update new machines info
    public void upsertMachineInfo(SystemInfo info) {
        // This SQL command is the key:
        // It tries to INSERT. If a duplicate key (ip_address) is found,
        // it runs the UPDATE command instead.
        String sql = "INSERT INTO machines (ip_address, host_name, os_info, cpu_usage, ram_usage_gb, ram_total_gb, status, last_seen) " +
                "VALUES (?, ?, ?, ?, ?, ?, 'Online', CURRENT_TIMESTAMP) " +
                "ON DUPLICATE KEY UPDATE " +
                "host_name = VALUES(host_name), " +
                "os_info = VALUES(os_info), " +
                "cpu_usage = VALUES(cpu_usage), " +
                "ram_usage_gb = VALUES(ram_usage_gb), " +
                "ram_total_gb = VALUES(ram_total_gb), " +
                "status = 'Online', " +
                "last_seen = CURRENT_TIMESTAMP;";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, info.getIpAddress());
            pstmt.setString(2, info.getHostName());
            pstmt.setString(3, info.getOsInfo());
            pstmt.setDouble(4, info.getCpuUsage());
            pstmt.setDouble(5, info.getRamUsageGb());
            pstmt.setDouble(6, info.getRamTotalGb());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            // Handle exceptions (e.g., log to a file)
        }
    }


    /**
     * Retrieves a list of all machines from the database.
     * This is called by the ServerDashboard's refresh timer.
     *
     * @return A List of SystemInfo objects.
     */
    public List<SystemInfo> getAllMachines() {
        List<SystemInfo> machineList = new ArrayList<>();
        String sql = "SELECT ip_address, host_name, os_info, cpu_usage, ram_usage_gb, ram_total_gb, status, last_seen FROM machines";

        // We use try-with-resources to ensure the Connection, Statement,
        // and ResultSet are all closed automatically.
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            // Loop through each row in the result
            while (rs.next()) {
                SystemInfo info = new SystemInfo();

                // Populate the SystemInfo object from the database columns
                info.setIpAddress(rs.getString("ip_address"));
                info.setHostName(rs.getString("host_name"));
                info.setOsInfo(rs.getString("os_info"));
                info.setCpuUsage(rs.getDouble("cpu_usage"));
                info.setRamUsageGb(rs.getDouble("ram_usage_gb"));
                info.setRamTotalGb(rs.getDouble("ram_total_gb"));

                // You will also need 'status' and 'last_seen' in your SystemInfo
                // POJO if you want to use them in the GUI (e.g., to show "Offline")
                // info.setStatus(rs.getString("status"));
                // info.setLastSeen(rs.getTimestamp("last_seen"));

                machineList.add(info);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            // In a real app, you'd log this error
        }

        return machineList;
    }

}
