# Integration Troubleshooting Guide

## Quick Diagnostics

### Check 1: Is EdgeCloud Running?
```bash
# In PowerShell, test connectivity
(Test-NetConnection localhost -Port 8080).TcpTestSucceeded

# Or open in browser
http://localhost:8080
```
✅ Should return `True` or see EdgeCloud dashboard

If failed:
```bash
cd "c:\Major Project\edgecloud"
mvnw spring-boot:run
```

---

### Check 2: Is iFogSim Connected?
Look for in console output:
```
[iFogSim] EdgeCloud is available at http://localhost:8080
[iFogSim] Sending 50 tasks to EdgeCloud...
[iFogSim] Received response from EdgeCloud
```

Both messages must appear.

---

### Check 3: Are Results on Dashboard?
1. Go to `http://localhost:8080`
2. Look at "Results" table at bottom
3. Should see new tasks with IDs, types, placements

---

## Common Issues & Solutions

### ❌ Issue 1: "Connection refused" on iFogSim

**Error:**
```
java.net.ConnectException: Connection refused: connect
```

**Causes & Solutions:**

1. **EdgeCloud not running**
   ```bash
   # Check if process exists
   Get-Process | Select-String "java"
   
   # Start EdgeCloud
   cd "c:\Major Project\edgecloud"
   mvnw spring-boot:run
   ```

2. **Wrong port**
   ```bash
   # Check EdgeCloud config
   cat edgecloud/src/main/resources/application.properties
   # Should have: server.port=8080
   ```

3. **Wrong URL in code**
   ```java
   // In iFogSimEdgeCloudIntegration.java main():
   String edgeCloudUrl = "http://localhost:8080"; // ✅ Correct
   // NOT: "localhost:8080" or "127.0.0.1:8080"
   ```

4. **Firewall blocking**
   ```bash
   # Allow Java through firewall
   # Windows Firewall → Allow app → Check Java
   ```

**Verification:**
```bash
# Test connection manually
powershell -Command "(Test-NetConnection localhost -Port 8080).TcpTestSucceeded"
# Should return: True
```

---

### ❌ Issue 2: "ClassNotFoundException: org.json"

**Error:**
```
Exception in thread "main" java.lang.ClassNotFoundException: org.json.JSONObject
```

**Cause:** JSON library missing from classpath

**Solutions:**

1. **Download json library**
   ```bash
   # Option A: Maven (if you have maven)
   # Downloads to ~/.m2/repository/org/json/json/
   
   # Option B: Download manually
   # Go to: https://github.com/stleary/JSON-java
   # Download json-java-master.zip
   # Extract to project folder
   ```

2. **Compile with library in classpath**
   ```bash
   cd "c:\Major Project\iFogSim-main\src"
   
   # Option A: If you have json.jar file downloaded
   javac -cp ".;C:\path\to\json.jar" org/fog/simulator/*.java
   java -cp ".;C:\path\to\json.jar" org.fog.simulator.iFogSimEdgeCloudIntegration
   
   # Option B: Using Maven's json library
   javac -cp ".;%UserProfile%\.m2\repository\org\json\json\20231130\json-20231130.jar" org/fog/simulator/*.java
   ```

3. **Alternative: Install in your Java environment**
   ```bash
   # Copy json.jar to %JAVA_HOME%\lib\ext
   copy json.jar "%JAVA_HOME%\lib\ext\"
   ```

**Verification:**
```bash
java -cp ".:json.jar" org.json.JSONObject
# Should not throw error (or exit cleanly)
```

---

### ❌ Issue 3: Tasks Showing on Console but Not Dashboard

**Problem:** iFogSim shows tasks were sent, but they don't appear in web dashboard

**Causes & Solutions:**

1. **Browser not refreshed**
   ```
   Solution: Press F5 or Ctrl+R to hard refresh
   ```

2. **Using old browser window**
   ```
   Solution: Close and reopen http://localhost:8080
   ```

3. **Results not saved to database**
   ```
   Check EdgeCloud console for errors:
   - Look for "ERROR" messages
   - Check database logs
   ```

4. **Network issue between processes**
   ```bash
   # Test manually
   Invoke-WebRequest -Uri "http://localhost:8080/api/results" -Method GET
   
   # Should return JSON array of results
   ```

5. **EdgeCloud not processing requests**
   ```
   Check EdgeCloud logs for:
   [EdgeCloud] Received X tasks from iFogSim
   
   If not present: Network packets not arriving
   ```

**Debug Steps:**
```bash
# 1. Check if EdgeCloud API responds
Invoke-WebRequest http://localhost:8080/api/simulate?tasks=5

# 2. Check if database has data
# Open http://localhost:8080/h2-console
# User: sa, Password: (blank)
# Query: SELECT * FROM result_entity

# 3. Check actual response from iFogSim
# Add debug print in iFogSimEdgeCloudIntegration.java:
System.out.println(response); // Print full response
```

---

### ❌ Issue 4: Very High Delay/Energy Numbers

**Problem:** Results show unrealistic values (e.g., delay = 999999ms)

**Causes:**

1. **Incorrect task size/deadline values**
   ```java
   // Check task generation
   delay = 10 + (size * 2) + Math.random() * 10;
   
   // If size is extremely large, delay will be too
   ```

2. **Wrong data type in response**
   ```java
   // Verify: getValue() returns Double, not String
   Double delay = (Double) result.get("delay");
   // NOT: Integer delay = (Integer) result.get("delay");
   ```

3. **Algorithm calculation error**
   ```
   Check SimulationController.processIndividualTask():
   - Type1: 10 + (size*2) + random(0-10) = 10-30ms ✅
   - Type2: 50 + (size*3) + random(0-20) = 50-100ms ✅
   ```

**Fix:**
```java
// In EdgeCloudTaskGenerator.generateTaskSize():
if ("Type1".equals(type)) {
    return 0.1 + (random.nextDouble() * 1.9); // 0.1 - 2.0 MB
} else {
    return 1.0 + (random.nextDouble() * 9.0); // 1.0 - 10.0 MB
}
```

---

### ❌ Issue 5: iFogSim Shows Timeout Error

**Error:**
```
java.net.SocketTimeoutException: Read timed out
```

**Causes:**

1. **EdgeCloud processing too slow**
   ```
   Solution: Process fewer tasks or wait longer
   // Increase timeout
   client.setReadTimeout(20000); // 20 seconds
   ```

2. **Network congestion**
   ```
   Solution: Reduce batch size
   int numTasks = 50; // Instead of 1000
   ```

3. **EdgeCloud crash**
   ```
   Solution: Check EdgeCloud console for exceptions
   Restart: mvnw spring-boot:run
   ```

**Fix:**
```java
EdgeCloudHttpClient client = new EdgeCloudHttpClient(url);
client.setConnectionTimeout(10000);  // 10 seconds
client.setReadTimeout(30000);        // 30 seconds
```

---

### ❌ Issue 6: Port 8080 Already in Use

**Error:**
```
Address [localhost:8080] is already in use
```

**Solutions:**

1. **Kill existing process**
   ```bash
   # Find Java process on Port 8080
   netstat -ano | findstr :8080
   
   # Kill it (replace PID with actual process ID)
   taskkill /PID <PID> /F
   
   # Restart EdgeCloud
   mvnw spring-boot:run
   ```

2. **Change port**
   ```properties
   # In application.properties
   server.port=8081
   
   # Update iFogSim code
   String url = "http://localhost:8081";
   ```

3. **Check what's using it**
   ```bash
   Get-Process -Id (Get-NetTCPConnection -LocalPort 8080).OwningProcess
   ```

---

### ❌ Issue 7: Tasks Processed Incorrectly (Wrong Placement)

**Problem:** Type1 tasks going to cloud instead of edge

**Cause:** Bug in DGEM algorithm

**Check:**
```java
// In SimulationController.processIndividualTask()
if ("Type1".equals(type)) {
    placement = "edge-" + (1 + (hashCode() % 7));  // ✅ Should go to edge
    delay = 10 + (size * 2) + Math.random() * 10;  // ✅ 10-30ms
} else {
    placement = "cloud";                            // ✅ Type2 to cloud
    delay = 50 + (size * 3) + Math.random() * 20;  // ✅ 50-100ms
}
```

**Verify placement:**
```bash
# Check response JSON
# Type1 should have: "placement": "edge-X"
# Type2 should have: "placement": "cloud"

# Check dashboard
# Type1: Yellow boxes on edge servers
# Type2: Red boxes on cloud
```

---

### ❌ Issue 8: Zero Tasks in Dashboard

**Problem:** Batch sent successfully but 0% appear in dashboard

**Check these:**

1. **Task parsing**
   ```java
   // Verify TaskBatchRequest is receiving all tasks
   @PostMapping("/api/process-tasks")
   public ResponseEntity<Map<String, Object>> processTasks(
       @RequestBody TaskBatchRequest request) {
       System.out.println("Received: " + request.getTasks().size()); // Add this
   ```

2. **Database save**
   ```java
   // Check if save succeeded
   resultRepository.save(entity);
   System.out.println("Saved: " + entity.getId()); // Add this
   ```

3. **Endpoint mapping**
   ```
   Verify: POST /api/process-tasks is mapped correctly
   Check: @PostMapping("/process-tasks") exact match
   ```

4. **JSON format**
   ```
   Verify: "tasks" field is array of objects
   Check: All required fields present
   ```

**Debug:**
```bash
# Test endpoint manually
$body = @{
    tasks = @(@{id=1; type="Type1"; size=1.5; deadline=100})
    simulationId = "test"
    source = "debug"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/process-tasks" `
    -Method POST -ContentType "application/json" -Body $body
```

---

## Performance Issues

### Slow Response (>5 seconds)

**Causes:**
- Too many tasks (>1000)
- Low system memory
- Disk I/O bottleneck

**Solutions:**
```bash
# Reduce batch size
int numTasks = 50;  # Instead of 500

# Increase Java heap
java -Xmx2G org.fog.simulator.iFogSimEdgeCloudIntegration

# Check system resources
Get-Process java | Select-Object WorkingSet, CPU
```

### Memory Leak

**Symptoms:**
- Memory usage keeps growing
- Eventually throws OutOfMemoryError

**Cause:** 
- Large result lists kept in memory
- Database connections not closed

**Solutions:**
```java
// Add request/response logging limit
List<Map<String, Object>> results = new ArrayList<>(maxSize);

// Clear old results periodically
resultRepository.deleteOldResults(olderThan30Days);

// Limit batch size
if (tasks.size() > 10000) {
    throw new IllegalArgumentException("Batch too large");
}
```

---

## Network Issues

### Slow Network

**Check bandwidth:**
```bash
# Simple request should be <100ms
Measure-Command {
    Invoke-WebRequest http://localhost:8080/api/simulate?tasks=1
}
```

### Intermittent Failures

**Solution:** Add retry logic
```java
int maxRetries = 3;
for (int i = 0; i < maxRetries; i++) {
    try {
        return client.sendTaskBatch(tasks);
    } catch (Exception e) {
        if (i == maxRetries - 1) throw e;
        Thread.sleep(1000);  // Wait 1 second, retry
    }
}
```

---

## Logging & Debugging

### Enable Debug Logging

**In EdgeCloud (application.properties):**
```properties
logging.level.root=DEBUG
logging.level.com.example.edgecloud=TRACE
```

**In iFogSim:**
```java
// Add to EdgeCloudHttpClient
System.out.println("[DEBUG] Sending: " + payload.toString());
System.out.println("[DEBUG] Response: " + response);
```

### Check Logs

**EdgeCloud Log:**
```bash
# Tail the console or redirect to file:
mvnw spring-boot:run > edgecloud.log 2>&1

# Monitor in real-time
Get-Content edgecloud.log -Tail 20 -Wait
```

**iFogSim Output:**
```bash
# Redirect to file
java -cp ... org.fog.simulator... > ifogsim.log 2>&1

# View errors only
Select-String "ERROR" ifogsim.log
```

---

## Database Issues

### Results Not Saving

**Check H2 Console:**
1. Navigate to [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
2. Default: 
   - User: `sa`
   - Password: (leave blank)
   - Saved settings: Generic H2 (Embedded)

3. Query:
   ```sql
   SELECT COUNT(*) FROM result_entity;
   SELECT * FROM result_entity LIMIT 10;
   ```

### Clear Database

```sql
-- In H2 Console
DELETE FROM result_entity;
-- OR
DROP TABLE result_entity;
-- Then restart EdgeCloud to recreate table
```

---

## Validation Checklist

Before declaring integration working:

- [ ] EdgeCloud starts without errors
- [ ] iFogSim connects on first try
- [ ] All 50 tasks are sent
- [ ] All 50 appear in dashboard results
- [ ] Type1 tasks > Type2 tasks (30% vs 70%)
- [ ] Type1 delay < Type2 delay (10-30ms vs 50-100ms)
- [ ] Type1 energy < Type2 energy
- [ ] No errors in either console
- [ ] Dashboard charts update
- [ ] Load bars show edge vs cloud distribution

---

## Getting Help

1. **Check actual error message** - copy full error text
2. **Check logs** - review console output before error
3. **Reproduce** - run Scenario 1 to isolate issue
4. **Verify prerequisites** - Java 17+, ports 8080 available
5. **Test components separately:**
   - EdgeCloud alone: `mvnw spring-boot:run`
   - iFogSim alone: test task generation
   - HTTP client alone: test connection

---

## Contact Support

If issue persists:
1. Check all solutions above
2. Run diagnostic script
3. Provide:
   - Full error message
   - Console output (last 50 lines)
   - System info (Java version, OS, memory)
   - Steps to reproduce

---

**Last Updated:** February 2026  
**Version:** 1.0
