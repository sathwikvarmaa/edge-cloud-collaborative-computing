package com.example.edgecloud.service;

import com.example.edgecloud.model.Task;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Service that wraps iFogSim functionality to provide realistic fog/edge/cloud simulation data
 */
@Service
public class IFogSimService {

    // Simulated iFogSim metrics based on device types
    private static class DeviceMetrics {
        double processingPower; // MIPS
        int ram; // MB
        double uplinkBandwidth; // Mbps
        double downlinkBandwidth; // Mbps
        double baseLatency; // ms
        double energyIdle; // watts
        double energyBusy; // watts
        
        DeviceMetrics(double mips, int ram, double upBw, double downBw, 
                     double latency, double idlePower, double busyPower) {
            this.processingPower = mips;
            this.ram = ram;
            this.uplinkBandwidth = upBw;
            this.downlinkBandwidth = downBw;
            this.baseLatency = latency;
            this.energyIdle = idlePower;
            this.energyBusy = busyPower;
        }
    }
    
    // Device profiles based on iFogSim simulation standards
    private final Map<String, DeviceMetrics> deviceProfiles;
    
    public IFogSimService() {
        deviceProfiles = new HashMap<>();
        // Cloud datacenter
        deviceProfiles.put("cloud", new DeviceMetrics(
            44800, 40000, 100, 10000, 100, 16*83.25, 16*103
        ));
        // Proxy server
        deviceProfiles.put("proxy", new DeviceMetrics(
            2800, 4000, 10000, 10000, 50, 83.4333, 107.339
        ));
        // Edge gateway/router
        deviceProfiles.put("edge", new DeviceMetrics(
            2800, 4000, 10000, 10000, 2, 83.4333, 107.339
        ));
        // Fog device (smart camera, IoT gateway)
        deviceProfiles.put("fog", new DeviceMetrics(
            500, 1000, 10000, 10000, 1, 82.44, 87.53
        ));
    }
    
    /**
     * Simulates processing a task on a specific device type using iFogSim parameters
     */
    public Map<String, Object> simulateTaskProcessing(Task task, String deviceType, double currentLoad) {
        DeviceMetrics metrics = deviceProfiles.getOrDefault(deviceType, deviceProfiles.get("edge"));
        
        Map<String, Object> result = new HashMap<>();
        
        // Calculate processing delay based on task size and device MIPS
        double processingDelay = (task.getSize() / metrics.processingPower) * (1 + currentLoad);
        
        // Network transmission delay for remote devices
        double networkDelay = 0;
        if ("cloud".equals(deviceType)) {
            networkDelay = metrics.baseLatency + (task.getSize() / metrics.uplinkBandwidth);
        } else if ("proxy".equals(deviceType) || "edge".equals(deviceType)) {
            networkDelay = metrics.baseLatency + (task.getSize() / metrics.uplinkBandwidth) * 0.5;
        }
        
        double totalDelay = processingDelay + networkDelay;
        
        // Calculate energy consumption based on processing time and load
        double energyConsumption = metrics.energyIdle + 
            (metrics.energyBusy - metrics.energyIdle) * Math.min(1.0, currentLoad + 0.3);
        
        // Normalize energy to a reasonable scale
        energyConsumption = energyConsumption * (processingDelay / 1000.0);
        
        result.put("delay", totalDelay);
        result.put("energy", energyConsumption);
        result.put("deviceType", deviceType);
        result.put("processingDelay", processingDelay);
        result.put("networkDelay", networkDelay);
        result.put("deviceMips", metrics.processingPower);
        result.put("deviceLoad", currentLoad);
        
        return result;
    }
    
    /**
     * Get realistic fog topology metrics for edge and cloud devices
     */
    public Map<String, Object> getFogTopologyMetrics() {
        Map<String, Object> topology = new HashMap<>();
        
        List<Map<String, Object>> devices = new ArrayList<>();
        
        // Add cloud device
        devices.add(Map.of(
            "name", "Cloud Datacenter",
            "type", "cloud",
            "mips", deviceProfiles.get("cloud").processingPower,
            "latency", deviceProfiles.get("cloud").baseLatency,
            "level", 0
        ));
        
        // Add proxy server
        devices.add(Map.of(
            "name", "Proxy Server",
            "type", "proxy",
            "mips", deviceProfiles.get("proxy").processingPower,
            "latency", deviceProfiles.get("proxy").baseLatency,
            "level", 1
        ));
        
        // Add edge gateways
        for (int i = 0; i < 3; i++) {
            devices.add(Map.of(
                "name", "Edge Gateway " + (i+1),
                "type", "edge",
                "mips", deviceProfiles.get("edge").processingPower,
                "latency", deviceProfiles.get("edge").baseLatency,
                "level", 2
            ));
        }
        
        // Add fog devices
        for (int i = 0; i < 5; i++) {
            devices.add(Map.of(
                "name", "Fog Device " + (i+1),
                "type", "fog",
                "mips", deviceProfiles.get("fog").processingPower,
                "latency", deviceProfiles.get("fog").baseLatency,
                "level", 3
            ));
        }
        
        topology.put("devices", devices);
        topology.put("totalDevices", devices.size());
        
        return topology;
    }
    
    /**
     * Determine optimal placement using iFogSim-inspired heuristics
     */
    public String determineOptimalPlacement(Task task, double edgeLoad, double cloudLoad) {
        // Use iFogSim-style placement logic
        // Low latency tasks prefer fog/edge, high computation tasks prefer cloud
        
        boolean isLatencySensitive = task.getDeadline() < 300;
        boolean isComputeIntensive = task.getSize() > 120;
        
        if (isLatencySensitive && edgeLoad < 0.7) {
            return "fog";
        } else if (isLatencySensitive && edgeLoad < 0.85) {
            return "edge";
        } else if (isComputeIntensive && cloudLoad < 0.8) {
            return "cloud";
        } else if (edgeLoad < cloudLoad) {
            return "edge";
        } else {
            return "cloud";
        }
    }
    
    /**
     * Simulate network latency between different layers
     */
    public double getNetworkLatency(String sourceType, String destType) {
        if (sourceType.equals(destType)) return 1.0;
        
        // Latency matrix based on iFogSim hierarchy
        Map<String, Map<String, Double>> latencyMatrix = Map.of(
            "fog", Map.of("fog", 1.0, "edge", 2.0, "proxy", 50.0, "cloud", 100.0),
            "edge", Map.of("fog", 2.0, "edge", 2.0, "proxy", 50.0, "cloud", 100.0),
            "proxy", Map.of("fog", 50.0, "edge", 50.0, "proxy", 10.0, "cloud", 100.0),
            "cloud", Map.of("fog", 100.0, "edge", 100.0, "proxy", 100.0, "cloud", 5.0)
        );
        
        return latencyMatrix.getOrDefault(sourceType, Map.of())
                           .getOrDefault(destType, 50.0);
    }
}
