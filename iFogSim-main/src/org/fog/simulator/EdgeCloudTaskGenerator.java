package org.fog.simulator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.HashMap;
import java.util.Map;

/**
 * Generates realistic IoT tasks for sending to EdgeCloud dashboard
 * Creates Type1 (urgent) and Type2 (normal) tasks based on iFogSim parameters
 */
public class EdgeCloudTaskGenerator {
    
    private Random random;
    private static final double TYPE1_PROBABILITY = 0.3; // 30% urgent tasks
    
    public EdgeCloudTaskGenerator() {
        this.random = new Random();
    }
    
    /**
     * Generate a batch of tasks with realistic iFogSim characteristics
     * @param numTasks Number of tasks to generate
     * @return List of task maps ready to send to EdgeCloud API
     */
    public List<Map<String, Object>> generateTaskBatch(int numTasks) {
        List<Map<String, Object>> tasks = new ArrayList<>();
        
        for (int i = 1; i <= numTasks; i++) {
            Map<String, Object> task = generateSingleTask(i);
            tasks.add(task);
        }
        
        return tasks;
    }
    
    /**
     * Generate a single task
     * @param taskId Unique task identifier
     * @return Task as a Map with properties
     */
    public Map<String, Object> generateSingleTask(int taskId) {
        Map<String, Object> task = new HashMap<>();
        
        // Assign task type (Type1=Urgent or Type2=Normal)
        String type = (random.nextDouble() < TYPE1_PROBABILITY) ? "Type1" : "Type2";
        
        // Generate size (in MB) - IoT devices typically send small payloads
        double size = generateTaskSize(type);
        
        // Generate deadline (in milliseconds)
        double deadline = generateDeadline(type);
        
        // Add task properties
        task.put("id", taskId);
        task.put("type", type);
        task.put("size", size);
        task.put("deadline", deadline);
        task.put("timestamp", System.currentTimeMillis());
        task.put("sourceDevice", generateSourceDevice());
        task.put("dataType", generateDataType());
        
        return task;
    }
    
    /**
     * Generate task size based on type
     * Type1 (urgent): Smaller tasks for quick response
     * Type2 (normal): Can be larger batched data
     */
    private double generateTaskSize(String type) {
        if ("Type1".equals(type)) {
            // Urgent tasks: 0.1 - 2 MB
            return 0.1 + (random.nextDouble() * 1.9);
        } else {
            // Normal tasks: 1 - 10 MB
            return 1.0 + (random.nextDouble() * 9.0);
        }
    }
    
    /**
     * Generate deadline based on task type
     * Type1: Short deadline (strict)
     * Type2: Long deadline (flexible)
     */
    private double generateDeadline(String type) {
        if ("Type1".equals(type)) {
            // Urgent: 50-200ms deadline
            return 50 + (random.nextDouble() * 150);
        } else {
            // Normal: 500-2000ms deadline
            return 500 + (random.nextDouble() * 1500);
        }
    }
    
    /**
     * Generate source IoT device identifier
     */
    private String generateSourceDevice() {
        int deviceId = 1 + random.nextInt(100); // Simulate 100 IoT devices
        return "iot-device-" + deviceId;
    }
    
    /**
     * Generate data type from sensor/IoT
     */
    private String generateDataType() {
        String[] dataTypes = {
            "sensor-temperature",
            "sensor-humidity", 
            "sensor-pressure",
            "video-stream",
            "audio-stream",
            "gps-location",
            "activity-log",
            "health-metrics"
        };
        return dataTypes[random.nextInt(dataTypes.length)];
    }
    
    /**
     * Generate tasks with iFogSim workload characteristics
     * Includes multiple applications and varying loads
     */
    public List<Map<String, Object>> generateRealisticWorkload(int numTasks) {
        List<Map<String, Object>> tasks = new ArrayList<>();
        
        // Simulate different application types with different characteristics
        String[] applications = {"surveillance", "healthcare", "smart-city", "gaming", "agriculture"};
        
        for (int i = 1; i <= numTasks; i++) {
            Map<String, Object> task = new HashMap<>();
            
            String appType = applications[random.nextInt(applications.length)];
            String type = (random.nextDouble() < TYPE1_PROBABILITY) ? "Type1" : "Type2";
            
            task.put("id", i);
            task.put("type", type);
            task.put("application", appType);
            task.put("size", generateTaskSize(type));
            task.put("deadline", generateDeadline(type));
            task.put("cpuRequired", random.nextInt(100) + 10); // 10-110 MIPS
            task.put("memoryRequired", random.nextInt(500) + 256); // 256-756 MB
            task.put("timestamp", System.currentTimeMillis());
            task.put("sourceDevice", generateSourceDevice());
            task.put("dataType", generateDataType());
            
            tasks.add(task);
        }
        
        return tasks;
    }
    
    /**
     * Main method for testing task generation
     */
    public static void main(String[] args) {
        EdgeCloudTaskGenerator generator = new EdgeCloudTaskGenerator();
        
        System.out.println("=== Generated Task Batch ===");
        List<Map<String, Object>> tasks = generator.generateTaskBatch(10);
        
        for (Map<String, Object> task : tasks) {
            System.out.println(task);
        }
        
        System.out.println("\n=== Realistic Workload ===");
        List<Map<String, Object>> workload = generator.generateRealisticWorkload(5);
        for (Map<String, Object> task : workload) {
            System.out.println(task);
        }
    }
}
