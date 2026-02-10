# iFogSim ↔ EdgeCloud Integration - Quick Setup

## 🚀 Quick Start (5 minutes)

### Step 1: Start EdgeCloud (Terminal 1)
```bash
cd "c:\Major Project\edgecloud"
mvnw spring-boot:run
```
✅ Wait for: `Started EdgeCloudDashboardApplication`

### Step 2: Run iFogSim Integration (Terminal 2)

First, obtain the JSON library:
```bash
# If you have Maven installed:
cd "c:\Major Project\iFogSim-main\src"
# The org.json library comes with most Java IDEs

# Or download json-java-master.zip and extract to your project
```

Then compile and run:
```bash
cd "c:\Major Project\iFogSim-main\src"
javac org/fog/simulator/*.java
java org.fog.simulator.iFogSimEdgeCloudIntegration
```

### Step 3: View Results
Open browser:
```
http://localhost:8080
```

You should see tasks being processed in real-time!

---

## 📊 Data Flow

```
┌─────────────────┐
│  iFogSim        │
│  Task Generator │
└────────┬────────┘
         │ 1. Generate 50 tasks
         │    (Type1: Urgent, Type2: Normal)
         │
         ▼
┌─────────────────────────┐
│ EdgeCloudHttpClient     │
│ HTTP POST               │
│ /api/process-tasks      │
└────────┬────────────────┘
         │ 2. Send as JSON batch
         │
         ▼
┌──────────────────────────┐
│ EdgeCloud API            │
│ - DGEM Algorithm         │
│ - Calculate delay        │
│ - Calculate energy       │
└────────┬─────────────────┘
         │ 3. Return results
         │
         ▼
┌──────────────────────────┐
│ Web Dashboard            │
│ http://localhost:8080    │
│ - Visualizations         │
│ - Load charts            │
│ - Statistics             │
└──────────────────────────┘
```

---

## 🔧 What Was Created

### In iFogSim
1. **EdgeCloudTaskGenerator.java** - Generates realistic IoT tasks
   ```java
   generator.generateRealisticWorkload(100) // 100 tasks
   ```

2. **EdgeCloudHttpClient.java** - Sends tasks via HTTP
   ```java
   client.sendTaskBatch(tasks) // POST /api/process-tasks
   ```

3. **iFogSimEdgeCloudIntegration.java** - Integration examples
   ```java
   integration.scenario1_SendTaskBatch() // Run scenario
   ```

### In EdgeCloud
- **TaskBatchRequest.java** - Model for receiving task batches
- **Updated SimulationController.java** - New endpoints:
  - `POST /api/process-tasks` - Process batch of tasks
  - `POST /api/process-task` - Process single task

---

## 📋 API Endpoints

### Send Tasks (from iFogSim to EdgeCloud)

**POST** `/api/process-tasks`
```json
{
  "tasks": [
    {
      "id": 1,
      "type": "Type1",
      "size": 1.5,
      "deadline": 100,
      "sourceDevice": "iot-device-1"
    }
  ],
  "simulationId": "sim-12345",
  "source": "iFogSim"
}
```

**Response:**
```json
{
  "totalTasks": 50,
  "type1Tasks": 15,
  "type2Tasks": 35,
  "avgDelay": 42.5,
  "avgEnergy": 8.2,
  "status": "completed"
}
```

---

## 💡 Task Types

| Type | Purpose | Placement | Latency |
|------|---------|-----------|---------|
| **Type1** | Urgent (video, alerts) | Nearest Edge | 10-30ms |
| **Type2** | Normal (analytics) | Cloud | 50-100ms |

---

## ⚙️ Scenarios Included

Edit `iFogSimEdgeCloudIntegration.java` in the `main()` method:

1. **Scenario 1** - Batch task processing (50 tasks)
2. **Scenario 2** - Real-time streaming (continuous)
3. **Scenario 3** - Algorithm comparison (DGEM vs iFogSim)
4. **Scenario 4** - Topology analysis (infrastructure info)
5. **Scenario 5** - Full simulation (100 tasks with metrics)

**Uncomment desired scenarios:**
```java
integration.scenario1_SendTaskBatch();      // Enabled
// integration.scenario2_StreamingTasks();  // Disabled
// integration.scenario3_CompareAlgorithms(); 
```

---

## 🔍 Monitoring

### EdgeCloud Console Output
```
[EdgeCloud] Received 50 tasks from iFogSim
Total Tasks: 50
Type1 (Urgent): 15
Type2 (Normal): 35
Average Delay: 42.5 ms
Average Energy: 8.2 J
```

### iFogSim Console Output
```
[iFogSim] Sending 50 tasks to EdgeCloud at http://localhost:8080
[iFogSim] Received response from EdgeCloud
=== Batch Processing Results ===
Total Tasks: 50
...
```

### Browser Dashboard
- See tasks being distributed to edge/cloud
- View real-time load charts
- Monitor response times

---

## ✅ Verification Checklist

- [ ] EdgeCloud started successfully
- [ ] iFogSim integration compiled without errors
- [ ] Tasks are being sent (check console)
- [ ] Results appear on dashboard
- [ ] Delay and energy metrics are displayed

---

## 🐛 Troubleshooting

### Issue: "Connection refused"
**Solution:** 
```bash
# Check EdgeCloud is running
http://localhost:8080
# If not, restart it
```

### Issue: "ClassNotFoundException: org.json"
**Solution:**
```bash
# Download json library
# Or use: javac -cp ".;json.jar" org/fog/simulator/*.java
```

### Issue: Tasks not showing on dashboard
**Solution:**
1. Refresh browser page
2. Check EdgeCloud logs for errors
3. Verify POST requests are being sent

---

## 📈 Performance Tips

- **Adjust batch size** for your system:
  ```java
  List<Map<String, Object>> tasks = generator.generateTaskBatch(100); // Change 100
  ```

- **Monitor latency**:
  - Type1 should be 10-30ms (edge)
  - Type2 should be 50-100ms (cloud)

- **Check energy efficiency**:
  - Lower is better
  - Type1 uses less energy

---

## 📚 Documentation

- **Full Guide:** `c:\Major Project\iFOGSIM_EDGECLOUD_INTEGRATION.md`
- **Original EdgeCloud:** `c:\Major Project\edgecloud\IFOGSIM_INTEGRATION.md`

---

## 🎯 Next Steps

1. Run the quick start above
2. View results on dashboard
3. Modify tasks to match your workload
4. Integrate with real iFogSim simulations
5. Analyze performance metrics

---

**Status:** ✅ Ready to Use  
**Version:** 1.0  
**Date:** February 2026
