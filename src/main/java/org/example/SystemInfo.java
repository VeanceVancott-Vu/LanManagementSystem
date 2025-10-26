package org.example;

public class SystemInfo {
   private   String ipAddress;
    private  String hostName;
    private String osInfo;
    private double  cpuUsage;
    private double ramUsageGb;
    private  double ramTotalGb;

    @Override
    public String toString() {
        return "SystemInfo{" +
                "ipAddress='" + ipAddress + '\'' +
                ", hostName='" + hostName + '\'' +
                ", osInfo='" + osInfo + '\'' +
                ", cpuUsage=" + cpuUsage +
                ", ramUsageGb=" + ramUsageGb +
                ", ramTotalGb=" + ramTotalGb +
                '}';
    }

    public SystemInfo() {
    }

    public SystemInfo(String ipAddress, String hostName, String osInfo, double cpuUsage, double ramUsageGb, double ramTotalGb) {
        this.ipAddress = ipAddress;
        this.hostName = hostName;
        this.osInfo = osInfo;
        this.cpuUsage = cpuUsage;
        this.ramUsageGb = ramUsageGb;
        this.ramTotalGb = ramTotalGb;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getHostName() {
        return hostName;
    }

    public void setHostName(String hostName) {
        this.hostName = hostName;
    }

    public String getOsInfo() {
        return osInfo;
    }

    public void setOsInfo(String osInfo) {
        this.osInfo = osInfo;
    }

    public double getCpuUsage() {
        return cpuUsage;
    }

    public void setCpuUsage(double cpuUsage) {
        this.cpuUsage = cpuUsage;
    }

    public double getRamUsageGb() {
        return ramUsageGb;
    }

    public void setRamUsageGb(double ramUsageGb) {
        this.ramUsageGb = ramUsageGb;
    }

    public double getRamTotalGb() {
        return ramTotalGb;
    }

    public void setRamTotalGb(double ramTotalGb) {
        this.ramTotalGb = ramTotalGb;
    }
}
