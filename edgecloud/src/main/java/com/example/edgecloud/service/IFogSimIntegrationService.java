package com.example.edgecloud.service;

import com.example.edgecloud.logic.DGEMAlgorithm;
import com.example.edgecloud.logic.IoTDevice;
import com.example.edgecloud.model.ResultEntity;
import com.example.edgecloud.model.Task;
import com.example.edgecloud.repository.ResultRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Integration service that combines DGEM algorithm with iFogSim realistic metrics
 * This provides real-world fog computing simulation data to the dashboard
 */
@Service
public class IFogSimIntegrationService {

    @Autowired
    private IFogSimService iFogSimService;
    
    @Autowired
    private ResultRepository resultRepository;
    
    /**
     * Run DGEM simulation enhanced with iFogSim realistic metrics
     */
    public Map<String, Object> runDGEMWithIFogSim(int numTasks, boolean useIFogSimMetrics) {
        Random rand = new Random();
        int NUM_EDGE_SERVERS = 7;
        
        double totalDelay = 0.0;
        double totalEnergy = 0.0;
        List<Map<String, Object>> tasksResultList = new ArrayList<>();
        
        // Generate tasks using existing IoT device logic
        List<Task> tasks = IoTDevice.generateTasks(numTasks);
        
        // Track device loads for realistic simulation with multiple edges
        Map<String, Double> deviceLoads = new HashMap<>();
        for (int i = 0; i < NUM_EDGE_SERVERS; i++) {
            deviceLoads.put("edge-" + (i + 1), 0.0);
        }
        deviceLoads.put("cloud", 0.0);
        
        for (Task t : tasks) {
            String placementDecision;
            
            // Type1 (urgent) -> Always to nearest (least loaded) edge
            // Type2 (non-urgent) -> Always to cloud
            if ("Type1".equalsIgnoreCase(t.getType())) {
                // Type1: Go to nearest (least loaded) edge
                placementDecision = findLeastLoadedEdge(deviceLoads, NUM_EDGE_SERVERS);
            } else {
                // Type2: Go to cloud
                placementDecision = "cloud";
            }
            
            // Calculate metrics using iFogSim realistic parameters
            Map<String, Object> metrics;
            if (useIFogSimMetrics) {
                double currentLoad = deviceLoads.get(placementDecision);
                String deviceType = placementDecision.startsWith("edge") ? "edge" : placementDecision;
                metrics = iFogSimService.simulateTaskProcessing(t, deviceType, currentLoad);
            } else {
                // Fallback to simple calculation
                metrics = calculateSimpleMetrics(t, placementDecision, 0.5, 0.5);
            }
            
            double delay = (double) metrics.get("delay");
            double energy = (double) metrics.get("energy");
            
            // Update device loads
            deviceLoads.put(placementDecision, 
                Math.min(1.0, deviceLoads.get(placementDecision) + 0.05));
            
            // Store result in database
            ResultEntity entity = new ResultEntity(
                t.getId(), 
                t.getType(), 
                placementDecision, 
                delay, 
                energy
            );
            resultRepository.save(entity);
            
            totalDelay += delay;
            totalEnergy += energy;
            
            // Build result map
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("taskId", t.getId());
            result.put("type", t.getType());
            result.put("location", placementDecision);
            result.put("delay", delay);
            result.put("energy", energy);
            
            // Add iFogSim-specific metrics if available
            if (useIFogSimMetrics) {
                result.put("processingDelay", metrics.get("processingDelay"));
                result.put("networkDelay", metrics.get("networkDelay"));
                result.put("deviceMips", metrics.get("deviceMips"));
                result.put("deviceLoad", metrics.get("deviceLoad"));
            }
            
            tasksResultList.add(result);
        }
        
        // Build summary response
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("avgDelay", numTasks == 0 ? 0 : totalDelay / numTasks);
        summary.put("avgEnergy", numTasks == 0 ? 0 : totalEnergy / numTasks);
        summary.put("tasks", tasksResultList);
        summary.put("useIFogSimMetrics", useIFogSimMetrics);
        summary.put("totalTasks", numTasks);
        summary.put("deviceLoads", deviceLoads);
        
        // Add device distribution statistics
        Map<String, Long> locationCounts = new HashMap<>();
        for (Map<String, Object> taskResult : tasksResultList) {
            String location = (String) taskResult.get("location");
            locationCounts.put(location, locationCounts.getOrDefault(location, 0L) + 1);
        }
        summary.put("deviceDistribution", locationCounts);
        
        return summary;
    }
    
    private String findLeastLoadedEdge(Map<String, Double> deviceLoads, int numEdges) {
        String leastLoaded = "edge-1";
        double minLoad = Double.MAX_VALUE;
        for (int i = 1; i <= numEdges; i++) {
            String edgeKey = "edge-" + i;
            double load = deviceLoads.get(edgeKey);
            if (load < minLoad) {
                minLoad = load;
                leastLoaded = edgeKey;
            }
        }
        return leastLoaded;
    }
    
    /**
     * Simple metrics calculation for fallback (without iFogSim)
     */
    private Map<String, Object> calculateSimpleMetrics(Task task, String location, 
                                                       double edgeLoad, double cloudLoad) {
        Map<String, Object> metrics = new HashMap<>();
        
        double delay, energy;
        if ("edge".equalsIgnoreCase(location)) {
            delay = task.getSize() / 3.0;
            energy = 5.5;
        } else {
            delay = 120.0 + task.getSize() / 12.0;
            energy = 1.5;
        }
        
        metrics.put("delay", delay);
        metrics.put("energy", energy);
        metrics.put("deviceType", location);
        metrics.put("processingDelay", delay);
        metrics.put("networkDelay", 0.0);
        metrics.put("deviceMips", 0.0);
        metrics.put("deviceLoad", 0.0);
        
        return metrics;
    }
    
    /**
     * Get fog topology information from iFogSim
     */
    public Map<String, Object> getFogTopology() {
        return iFogSimService.getFogTopologyMetrics();
    }
    
    /**
     * Compare DGEM vs iFogSim-enhanced performance
     */
    public Map<String, Object> compareAlgorithms(int numTasks) {
        Map<String, Object> comparison = new HashMap<>();
        
        // Run both simulations
        Map<String, Object> dgemResults = runDGEMWithIFogSim(numTasks, false);
        Map<String, Object> iFogSimResults = runDGEMWithIFogSim(numTasks, true);
        
        comparison.put("traditional_DGEM", Map.of(
            "avgDelay", dgemResults.get("avgDelay"),
            "avgEnergy", dgemResults.get("avgEnergy"),
            "distribution", dgemResults.get("deviceDistribution")
        ));
        
        comparison.put("iFogSim_enhanced", Map.of(
            "avgDelay", iFogSimResults.get("avgDelay"),
            "avgEnergy", iFogSimResults.get("avgEnergy"),
            "distribution", iFogSimResults.get("deviceDistribution")
        ));
        
        // Calculate improvement
        double delayImprovement = ((double) dgemResults.get("avgDelay") - 
                                   (double) iFogSimResults.get("avgDelay")) / 
                                   (double) dgemResults.get("avgDelay") * 100;
        
        double energyImprovement = ((double) dgemResults.get("avgEnergy") - 
                                    (double) iFogSimResults.get("avgEnergy")) / 
                                    (double) dgemResults.get("avgEnergy") * 100;
        
        comparison.put("improvements", Map.of(
            "delayReduction", String.format("%.2f%%", delayImprovement),
            "energySaving", String.format("%.2f%%", energyImprovement)
        ));
        
        return comparison;
    }
}
