package org.fog.simulator;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * HTTP Client for sending iFogSim-generated tasks to EdgeCloud Dashboard
 * Establishes communication between iFogSim and EdgeCloud REST API
 * Uses standard Java HttpURLConnection (no external JSON library needed)
 */
public class EdgeCloudHttpClient {
    
    private String edgeCloudUrl;
    private int connectionTimeout = 5000; // 5 seconds
    private int readTimeout = 10000;      // 10 seconds
    
    /**
     * Initialize HTTP client with EdgeCloud server URL
     * @param edgeCloudUrl Base URL of EdgeCloud (e.g., http://localhost:8080)
     */
    public EdgeCloudHttpClient(String edgeCloudUrl) {
        this.edgeCloudUrl = edgeCloudUrl.replaceAll("/$", ""); // Remove trailing slash
    }
    
    /**
     * Send a batch of tasks to EdgeCloud for processing
     * @param tasks List of task maps to send
     * @return Response from EdgeCloud containing results
     */
    public Map<String, Object> sendTaskBatch(List<Map<String, Object>> tasks) {
        try {
            String endpoint = "/api/process-tasks";
            String url = edgeCloudUrl + endpoint;
            
            System.out.println("[iFogSim] Sending " + tasks.size() + " tasks to EdgeCloud at " + url);
            
            HttpURLConnection connection = createConnection(url, "POST");
            
            // Prepare JSON payload manually
            String jsonTasks = mapToJson(tasks);
            String payload = "{\"tasks\":" + jsonTasks + ",\"simulationId\":\"" + 
                             System.currentTimeMillis() + "\",\"source\":\"iFogSim\"}";
            
            // Send request
            String response = sendRequest(connection, payload);
            
            System.out.println("[iFogSim] Received response from EdgeCloud");
            return parseSimpleJsonResponse(response);
            
        } catch (Exception e) {
            System.err.println("[iFogSim] Error sending tasks to EdgeCloud: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Send a single task and get immediate result
     * @param task Task to process
     * @return Processing result
     */
    public Map<String, Object> sendSingleTask(Map<String, Object> task) {
        try {
            String endpoint = "/api/process-task";
            String url = edgeCloudUrl + endpoint;
            
            HttpURLConnection connection = createConnection(url, "POST");
            String payload = mapObjectToJson(task);
            
            String response = sendRequest(connection, payload);
            return parseSimpleJsonResponse(response);
            
        } catch (Exception e) {
            System.err.println("[iFogSim] Error sending single task: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Run simulation with specified number of tasks
     * @param numTasks Number of tasks to simulate
     * @return Simulation results from EdgeCloud
     */
    public Map<String, Object> runSimulation(int numTasks) {
        try {
            String endpoint = "/api/simulate?tasks=" + numTasks;
            String url = edgeCloudUrl + endpoint;
            
            System.out.println("[iFogSim] Running simulation with " + numTasks + " tasks");
            
            HttpURLConnection connection = createConnection(url, "GET");
            String response = readResponse(connection);
            
            return parseJsonResponse(response);
            
        } catch (Exception e) {
            System.err.println("[iFogSim] Error running simulation: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Run iFogSim-enhanced simulation (with realistic metrics)
     * @param numTasks Number of tasks to simulate
     * @return Simulation results with iFogSim metrics
     */
    public Map<String, Object> runIFogSimSimulation(int numTasks) {
        try {
            String endpoint = "/api/simulate-ifogsim?tasks=" + numTasks + "&useIFogSimMetrics=true";
            String url = edgeCloudUrl + endpoint;
            
            System.out.println("[iFogSim] Running iFogSim-enhanced simulation");
            
            HttpURLConnection connection = createConnection(url, "GET");
            String response = readResponse(connection);
            
            return parseJsonResponse(response);
            
        } catch (Exception e) {
            System.err.println("[iFogSim] Error running iFogSim simulation: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Get fog topology information from EdgeCloud
     * @return Topology data
     */
    public Map<String, Object> getFogTopology() {
        try {
            String endpoint = "/api/fog-topology";
            String url = edgeCloudUrl + endpoint;
            
            System.out.println("[iFogSim] Retrieving fog topology from EdgeCloud");
            
            HttpURLConnection connection = createConnection(url, "GET");
            String response = readResponse(connection);
            
            return parseJsonResponse(response);
            
        } catch (Exception e) {
            System.err.println("[iFogSim] Error getting topology: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Compare DGEM vs iFogSim algorithms
     * @param numTasks Number of tasks for comparison
     * @return Comparison results
     */
    public Map<String, Object> compareAlgorithms(int numTasks) {
        try {
            String endpoint = "/api/compare-algorithms?tasks=" + numTasks;
            String url = edgeCloudUrl + endpoint;
            
            System.out.println("[iFogSim] Comparing algorithms");
            
            HttpURLConnection connection = createConnection(url, "GET");
            String response = readResponse(connection);
            
            return parseJsonResponse(response);
            
        } catch (Exception e) {
            System.err.println("[iFogSim] Error comparing algorithms: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Check if EdgeCloud is running and healthy
     * @return true if EdgeCloud is reachable
     */
    public boolean isHealthy() {
        try {
            String url = edgeCloudUrl + "/api/simulate?tasks=1";
            HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(2000);
            
            int responseCode = connection.getResponseCode();
            return responseCode >= 200 && responseCode < 300;
            
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Wait for EdgeCloud to become available
     * @param maxWaitSeconds Maximum seconds to wait
     * @return true if EdgeCloud became available
     */
    public boolean waitForAvailability(int maxWaitSeconds) {
        long endTime = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(maxWaitSeconds);
        
        while (System.currentTimeMillis() < endTime) {
            if (isHealthy()) {
                System.out.println("[iFogSim] EdgeCloud is available at " + edgeCloudUrl);
                return true;
            }
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        
        System.err.println("[iFogSim] EdgeCloud is not available after " + maxWaitSeconds + " seconds");
        return false;
    }
    
    // ============ Helper Methods ============
    
    private HttpURLConnection createConnection(String urlStr, String method) throws IOException {
        URL url = new URL(urlStr);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod(method);
        connection.setConnectTimeout(connectionTimeout);
        connection.setReadTimeout(readTimeout);
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Accept", "application/json");
        return connection;
    }
    
    private String sendRequest(HttpURLConnection connection, String body) throws IOException {
        connection.setDoOutput(true);
        
        try (OutputStream os = connection.getOutputStream()) {
            byte[] input = body.getBytes("utf-8");
            os.write(input, 0, input.length);
        }
        
        return readResponse(connection);
    }
    
    private String readResponse(HttpURLConnection connection) throws IOException {
        int responseCode = connection.getResponseCode();
        
        if (responseCode < 200 || responseCode >= 300) {
            System.err.println("[iFogSim] HTTP Error: " + responseCode);
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(connection.getErrorStream()))) {
                return br.lines().reduce("", (a, b) -> a + b);
            }
        }
        
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(connection.getInputStream()))) {
            return br.lines().reduce("", (a, b) -> a + b);
        }
    }
    
    private Map<String, Object> parseJsonResponse(String jsonStr) {
        try {
            return parseSimpleJsonResponse(jsonStr);
        } catch (Exception e) {
            System.err.println("[iFogSim] Error parsing JSON response: " + e.getMessage());
            return null;
        }
    }
    
    private Map<String, Object> parseSimpleJsonResponse(String jsonStr) {
        try {
            // Simple JSON parsing without external library
            Map<String, Object> result = new java.util.HashMap<>();
            
            // Parse basic fields
            if (jsonStr.contains("\"totalTasks\":")) {
                result.put("totalTasks", extractNumber(jsonStr, "\"totalTasks\":"));
            }
            if (jsonStr.contains("\"type1Tasks\":")) {
                result.put("type1Tasks", extractNumber(jsonStr, "\"type1Tasks\":"));
            }
            if (jsonStr.contains("\"type2Tasks\":")) {
                result.put("type2Tasks", extractNumber(jsonStr, "\"type2Tasks\":"));
            }
            if (jsonStr.contains("\"avgDelay\":")) {
                result.put("avgDelay", extractDouble(jsonStr, "\"avgDelay\":"));
            }
            if (jsonStr.contains("\"avgEnergy\":")) {
                result.put("avgEnergy", extractDouble(jsonStr, "\"avgEnergy\":"));
            }
            if (jsonStr.contains("\"status\":")) {
                result.put("status", extractString(jsonStr, "\"status\":"));
            }
            
            result.put("rawResponse", jsonStr);
            return result;
        } catch (Exception e) {
            System.err.println("[iFogSim] Error parsing: " + e.getMessage());
            return new java.util.HashMap<>();
        }
    }
    
    private Double extractDouble(String json, String key) {
        try {
            int idx = json.indexOf(key) + key.length();
            int end = json.indexOf(",", idx);
            if (end == -1) end = json.indexOf("}", idx);
            String num = json.substring(idx, end).trim();
            return Double.parseDouble(num);
        } catch (Exception e) {
            return 0.0;
        }
    }
    
    private Integer extractNumber(String json, String key) {
        try {
            int idx = json.indexOf(key) + key.length();
            int end = json.indexOf(",", idx);
            if (end == -1) end = json.indexOf("}", idx);
            String num = json.substring(idx, end).trim();
            return Integer.parseInt(num);
        } catch (Exception e) {
            return 0;
        }
    }
    
    private String extractString(String json, String key) {
        try {
            int idx = json.indexOf(key) + key.length();
            int start = json.indexOf("\"", idx) + 1;
            int end = json.indexOf("\"", start);
            return json.substring(start, end);
        } catch (Exception e) {
            return "";
        }
    }
    
    private String mapToJson(List<Map<String, Object>> tasks) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < tasks.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(mapObjectToJson(tasks.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }
    
    private String mapObjectToJson(Map<String, Object> map) {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!first) sb.append(",");
            first = false;
            
            sb.append("\"").append(entry.getKey()).append("\":");
            Object value = entry.getValue();
            
            if (value == null) {
                sb.append("null");
            } else if (value instanceof String) {
                sb.append("\"").append(value).append("\"");
            } else if (value instanceof Number) {
                sb.append(value);
            } else if (value instanceof Boolean) {
                sb.append(value);
            } else {
                sb.append("\"").append(value.toString()).append("\"");
            }
        }
        sb.append("}");
        return sb.toString();
    }
    
    public void setConnectionTimeout(int timeoutMs) {
        this.connectionTimeout = timeoutMs;
    }
    
    public void setReadTimeout(int timeoutMs) {
        this.readTimeout = timeoutMs;
    }
}
