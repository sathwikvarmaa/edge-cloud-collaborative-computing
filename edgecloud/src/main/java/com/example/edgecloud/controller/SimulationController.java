package com.example.edgecloud.controller;

import com.example.edgecloud.model.ResultEntity;
import com.example.edgecloud.model.TaskBatchRequest;
import com.example.edgecloud.service.IFogSimIntegrationService;
import com.example.edgecloud.service.SimulatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class SimulationController {

    @Autowired
    private SimulatorService simulatorService;
    
    @Autowired
    private IFogSimIntegrationService iFogSimIntegrationService;

    
    @GetMapping("/simulate")
    public Map<String, Object> runSimulation(@RequestParam(defaultValue = "100") int tasks) {
        return simulatorService.runDGEM(tasks);
    }

    @GetMapping("/results")
    public List<ResultEntity> getResults() {
        return simulatorService.getAllResults();
    }
    
    /**
     * Run simulation with iFogSim realistic metrics
     */
    @GetMapping("/simulate-ifogsim")
    public Map<String, Object> runIFogSimSimulation(
            @RequestParam(defaultValue = "100") int tasks,
            @RequestParam(defaultValue = "true") boolean useIFogSimMetrics) {
        return iFogSimIntegrationService.runDGEMWithIFogSim(tasks, useIFogSimMetrics);
    }
    
    /**
     * Get fog topology information
     */
    @GetMapping("/fog-topology")
    public Map<String, Object> getFogTopology() {
        return iFogSimIntegrationService.getFogTopology();
    }
    
    /**
     * Compare traditional DGEM vs iFogSim-enhanced performance
     */
    @GetMapping("/compare-algorithms")
    public Map<String, Object> compareAlgorithms(@RequestParam(defaultValue = "100") int tasks) {
        return iFogSimIntegrationService.compareAlgorithms(tasks);
    }
    
    /**
     * Receive and process a batch of tasks from iFogSim
     * Endpoint: POST /api/process-tasks
     * 
     * @param request TaskBatchRequest containing tasks array
     * @return Processing results for all tasks
     */
    @PostMapping("/process-tasks")
    public ResponseEntity<Map<String, Object>> processTasks(@RequestBody TaskBatchRequest request) {
        try {
            System.out.println("[EdgeCloud] Received " + request.getTasks().size() + 
                             " tasks from " + request.getSource());
            
            List<Map<String, Object>> tasks = request.getTasks();
            Map<String, Object> response = new HashMap<>();
            List<Map<String, Object>> results = new ArrayList<>();
            
            double totalDelay = 0;
            double totalEnergy = 0;
            int type1Count = 0;
            int type2Count = 0;
            
            // Process each task using DGEM algorithm
            for (Map<String, Object> task : tasks) {
                Map<String, Object> result = processIndividualTask(task);
                results.add(result);
                
                totalDelay += (double) result.get("delay");
                totalEnergy += (double) result.get("energy");
                
                String type = (String) result.get("type");
                if ("Type1".equals(type)) {
                    type1Count++;
                } else {
                    type2Count++;
                }
            }
            
            // Prepare summary response
            response.put("simulationId", request.getSimulationId());
            response.put("source", request.getSource());
            response.put("totalTasks", tasks.size());
            response.put("type1Tasks", type1Count);
            response.put("type2Tasks", type2Count);
            response.put("avgDelay", tasks.isEmpty() ? 0 : totalDelay / tasks.size());
            response.put("avgEnergy", tasks.isEmpty() ? 0 : totalEnergy / tasks.size());
            response.put("results", results);
            response.put("status", "completed");
            response.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
    
    /**
     * Process a single task from iFogSim
     * Endpoint: POST /api/process-task
     * 
     * @param task Single task map
     * @return Processing result
     */
    @PostMapping("/process-task")
    public ResponseEntity<Map<String, Object>> processSingleTask(@RequestBody Map<String, Object> task) {
        try {
            Map<String, Object> result = processIndividualTask(task);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
    
    /**
     * Internal method to process a single task using DGEM algorithm
     */
    private Map<String, Object> processIndividualTask(Map<String, Object> task) {
        Map<String, Object> result = new HashMap<>(task);
        
        String type = (String) task.get("type");
        
        // Extract task properties
        Integer taskId = (Integer) task.get("id");
        Double size = (Double) task.get("size");
        Double deadline = (Double) task.get("deadline");
        
        if (size == null) size = 2.0;
        if (deadline == null) deadline = 100.0;
        
        String placement;
        double delay;
        double energy;
        
        // DGEM Decision Rule:
        // Type1 (Urgent) → Nearest (least loaded) edge
        // Type2 (Normal) → Cloud
        if ("Type1".equals(type)) {
            placement = "edge-" + (1 + (hashCode() % 7)); // Pseudo-random edge assignment
            
            // Edge processing: Lower delay, moderate energy
            delay = 10 + (size * 2) + Math.random() * 10;
            energy = size * 0.5 + Math.random() * 2;
            
        } else {
            placement = "cloud";
            
            // Cloud processing: Higher latency, higher energy
            delay = 50 + (size * 3) + Math.random() * 20;
            energy = size * 1.5 + Math.random() * 5;
        }
        
        result.put("placement", placement);
        result.put("location", placement);
        result.put("delay", delay);
        result.put("energy", energy);
        result.put("processedAt", System.currentTimeMillis());
        result.put("deadlinesMet", delay <= deadline);
        
        return result;
    }
}

