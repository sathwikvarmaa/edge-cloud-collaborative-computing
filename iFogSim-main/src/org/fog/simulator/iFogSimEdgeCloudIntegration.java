package org.fog.simulator;

import java.util.List;
import java.util.Map;

/**
 * Integration Example: iFogSim sends traffic to EdgeCloud
 * 
 * This example demonstrates how to:
 * 1. Generate realistic IoT tasks in iFogSim
 * 2. Send them to EdgeCloud via HTTP
 * 3. Process results and visualize in EdgeCloud dashboard
 * 
 * REQUIREMENTS:
 * - EdgeCloud must be running at http://localhost:8080
 * - JSON library (org.json) must be available in classpath
 */
public class iFogSimEdgeCloudIntegration {
    
    private EdgeCloudHttpClient httpClient;
    private EdgeCloudTaskGenerator taskGenerator;
    
    /**
     * Initialize integration with EdgeCloud server URL
     */
    public iFogSimEdgeCloudIntegration(String edgeCloudUrl) {
        this.httpClient = new EdgeCloudHttpClient(edgeCloudUrl);
        this.taskGenerator = new EdgeCloudTaskGenerator();
    }
    
    /**
     * Scenario 1: Send simulated IoT tasks to EdgeCloud for processing
     * Use case: iFogSim generates realistic workload → EdgeCloud processes with DGEM
     */
    public void scenario1_SendTaskBatch() {
        System.out.println("\n=== Scenario 1: Send Task Batch from iFogSim to EdgeCloud ===");
        
        // Step 1: Wait for EdgeCloud to be available
        if (!httpClient.waitForAvailability(30)) {
            System.err.println("EdgeCloud is not available. Make sure it's running on http://localhost:8080");
            return;
        }
        
        // Step 2: Generate realistic tasks from iFogSim
        int numTasks = 50;
        System.out.println("\nGenerating " + numTasks + " realistic IoT tasks...");
        List<Map<String, Object>> tasks = taskGenerator.generateRealisticWorkload(numTasks);
        
        // Step 3: Send tasks to EdgeCloud in a batch
        System.out.println("Sending task batch to EdgeCloud...");
        Map<String, Object> response = httpClient.sendTaskBatch(tasks);
        
        // Step 4: Display results
        if (response != null) {
            System.out.println("\n=== Batch Processing Results ===");
            System.out.println("Total Tasks: " + response.get("totalTasks"));
            System.out.println("Type1 (Urgent): " + response.get("type1Tasks"));
            System.out.println("Type2 (Normal): " + response.get("type2Tasks"));
            System.out.println("Average Delay: " + String.format("%.2f ms", response.get("avgDelay")));
            System.out.println("Average Energy: " + String.format("%.2f J", response.get("avgEnergy")));
            System.out.println("Status: " + response.get("status"));
        } else {
            System.err.println("Failed to send tasks to EdgeCloud");
        }
    }
    
    /**
     * Scenario 2: Continuous task streaming
     * Use case: Simulate real-time video surveillance or sensor streams
     */
    public void scenario2_StreamingTasks() {
        System.out.println("\n=== Scenario 2: Real-time Task Streaming ===");
        
        if (!httpClient.waitForAvailability(30)) {
            System.err.println("EdgeCloud is not available");
            return;
        }
        
        System.out.println("Streaming tasks in real-time (every 500ms)...\n");
        
        for (int batch = 1; batch <= 3; batch++) {
            System.out.println("--- Batch " + batch + " ---");
            
            // Generate a small batch
            List<Map<String, Object>> tasks = taskGenerator.generateTaskBatch(10);
            Map<String, Object> response = httpClient.sendTaskBatch(tasks);
            
            if (response != null) {
                System.out.println("Avg Delay: " + String.format("%.2f ms", response.get("avgDelay")));
                System.out.println("Avg Energy: " + String.format("%.2f J", response.get("avgEnergy")));
            }
            
            // Wait before next batch (simulating real-time streaming)
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
    
    /**
     * Scenario 3: Compare DGEM vs iFogSim-enhanced algorithms
     * Use case: Benchmark different placement algorithms
     */
    public void scenario3_CompareAlgorithms() {
        System.out.println("\n=== Scenario 3: Algorithm Comparison ===");
        
        if (!httpClient.waitForAvailability(30)) {
            System.err.println("EdgeCloud is not available");
            return;
        }
        
        int numTasks = 100;
        System.out.println("Comparing traditional DGEM vs iFogSim-enhanced with " + numTasks + " tasks\n");
        
        Map<String, Object> comparison = httpClient.compareAlgorithms(numTasks);
        
        if (comparison != null) {
            System.out.println("Comparison Results:");
            System.out.println(comparison);
        }
    }
    
    /**
     * Scenario 4: Retrieve and analyze fog topology
     * Use case: Understand the edge/fog/cloud infrastructure before sending tasks
     */
    public void scenario4_AnalyzeTopology() {
        System.out.println("\n=== Scenario 4: Fog Topology Analysis ===");
        
        if (!httpClient.waitForAvailability(30)) {
            System.err.println("EdgeCloud is not available");
            return;
        }
        
        System.out.println("Retrieving fog topology from EdgeCloud...\n");
        Map<String, Object> topology = httpClient.getFogTopology();
        
        if (topology != null) {
            System.out.println("Topology Information:");
            System.out.println(topology);
        }
    }
    
    /**
     * Scenario 5: Run full simulation with iFogSim metrics
     * Use case: Execute complete simulation with realistic parameters
     */
    public void scenario5_FullSimulation() {
        System.out.println("\n=== Scenario 5: Full iFogSim Simulation ===");
        
        if (!httpClient.waitForAvailability(30)) {
            System.err.println("EdgeCloud is not available");
            return;
        }
        
        int numTasks = 100;
        System.out.println("Running full iFogSim-enhanced simulation with " + numTasks + " tasks\n");
        
        Map<String, Object> results = httpClient.runIFogSimSimulation(numTasks);
        
        if (results != null) {
            System.out.println("Simulation Results:");
            System.out.println("- Average Delay: " + String.format("%.2f ms", results.get("avgDelay")));
            System.out.println("- Average Energy: " + String.format("%.2f J", results.get("avgEnergy")));
            System.out.println("- Status: " + results.get("status"));
        }
    }
    
    /**
     * Main execution: Run different scenarios
     */
    public static void main(String[] args) throws Exception {
        String edgeCloudUrl = "http://localhost:8080"; // Default URL
        
        // Allow URL override via command line
        if (args.length > 0) {
            edgeCloudUrl = args[0];
        }
        
        System.out.println("========================================");
        System.out.println("iFogSim ↔ EdgeCloud Integration");
        System.out.println("Connecting to: " + edgeCloudUrl);
        System.out.println("========================================");
        
        iFogSimEdgeCloudIntegration integration = new iFogSimEdgeCloudIntegration(edgeCloudUrl);
        
        try {
            // Run different scenarios
            // Uncomment the scenarios you want to test
            
            integration.scenario1_SendTaskBatch();      // Send task batch
            // integration.scenario2_StreamingTasks();  // Real-time streaming
            // integration.scenario3_CompareAlgorithms(); // Algorithm comparison
            // integration.scenario4_AnalyzeTopology();  // Topology analysis
            // integration.scenario5_FullSimulation();   // Full simulation
            
        } catch (Exception e) {
            System.err.println("Integration error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Usage Instructions
     */
    public static void printUsage() {
        System.out.println("""
            
            ========== iFogSim to EdgeCloud Integration ==========
            
            SETUP:
            1. Build and run EdgeCloud:
               cd "c:\\Major Project\\edgecloud"
               mvnw spring-boot:run
               
            2. Compile iFogSim with required libraries:
               - Add org.json library to classpath
               - Compile: javac -cp "path/to/json.jar" iFogSimEdgeCloudIntegration.java
               
            3. Run this integration:
               java -cp ".:path/to/json.jar" org.fog.simulator.iFogSimEdgeCloudIntegration
               
            FEATURES:
            - Scenario 1: Batch task processing
            - Scenario 2: Real-time task streaming
            - Scenario 3: Algorithm comparison
            - Scenario 4: Topology analysis
            - Scenario 5: Full iFogSim simulation
            
            The results will appear on the EdgeCloud dashboard at:
            http://localhost:8080
            
            =====================================================
            """);
    }
}
