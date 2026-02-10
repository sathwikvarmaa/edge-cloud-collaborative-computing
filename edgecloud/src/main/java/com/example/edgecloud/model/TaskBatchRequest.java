package com.example.edgecloud.model;

import java.util.List;
import java.util.Map;

/**
 * Request model for receiving task batches from iFogSim
 */
public class TaskBatchRequest {
    private List<Map<String, Object>> tasks;
    private String simulationId;
    private String source;
    
    public TaskBatchRequest() {}
    
    public TaskBatchRequest(List<Map<String, Object>> tasks, String simulationId, String source) {
        this.tasks = tasks;
        this.simulationId = simulationId;
        this.source = source;
    }
    
    public List<Map<String, Object>> getTasks() {
        return tasks;
    }
    
    public void setTasks(List<Map<String, Object>> tasks) {
        this.tasks = tasks;
    }
    
    public String getSimulationId() {
        return simulationId;
    }
    
    public void setSimulationId(String simulationId) {
        this.simulationId = simulationId;
    }
    
    public String getSource() {
        return source;
    }
    
    public void setSource(String source) {
        this.source = source;
    }
}
