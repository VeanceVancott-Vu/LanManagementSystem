package org.example;

import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;
import org.example.SystemMonitor;
public class SystemMonitor {
    private SystemInfo si = new SystemInfo();
    private HardwareAbstractionLayer hal = si.getHardware();
    private CentralProcessor processor = hal.getProcessor();
    private GlobalMemory memory = hal.getMemory();
    private long[] oldTicks = new long[CentralProcessor.TickType.values().length];

    public org.example.SystemInfo getMetrics() {
        // Wait a moment to get a good CPU reading
        try { Thread.sleep(500); } catch (InterruptedException e) {}

        double cpuLoad = processor.getSystemCpuLoadBetweenTicks(oldTicks) * 100;
        oldTicks = processor.getSystemCpuLoadTicks(); // update for next call

        double totalRamGb = memory.getTotal() / (1024.0 * 1024.0 * 1024.0);
        double usedRamGb = (memory.getTotal() - memory.getAvailable()) / (1024.0 * 1024.0 * 1024.0);

        String os = si.getOperatingSystem().toString();
        String hostname = si.getOperatingSystem().getNetworkParams().getHostName();
        String ip = "127.0.0.1"; // Placeholder, get real IP

        // Note: Getting the *correct* local IP is complex.
        // For now, you can hardcode it or use:
        // ip = InetAddress.getLocalHost().getHostAddress();

        org.example.SystemInfo info = new org.example.SystemInfo();
        info.setIpAddress(ip);
        info.setHostName(hostname);
        info.setOsInfo(os);
        info.setCpuUsage(cpuLoad);
        info.setRamUsageGb(usedRamGb);
        info.setRamTotalGb(totalRamGb);
        return info;
    }
}
