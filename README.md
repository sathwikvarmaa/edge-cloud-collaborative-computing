<<<<<<< HEAD
# iFogSim ↔ EdgeCloud Integration - Complete Setup

## 📋 Project Overview

This is a **fully integrated system** where:
- **iFogSim** generates IoT task traffic
- **EdgeCloud** receives and processes tasks via REST API
- **Web Dashboard** visualizes results in real-time

The system enables simulation-based performance analysis of edge/fog/cloud computing.

```
iFogSim (Task Generation) 
    ↓ HTTP POST
[50-1000 tasks in JSON]
    ↓
EdgeCloud API (Task Processing)
    ↓ DGEM Algorithm
[Placement Decision: Edge vs Cloud]
    ↓ Calculate Metrics
[Delay, Energy, Results]
    ↓
Web Dashboard (Visualization)
    ↓
http://localhost:8080
```

---

## 🗂️ Project Structure

```
c:\Major Project\
├── edgecloud/                              # EdgeCloud Spring Boot App
│   ├── src/
│   │   └── main/java/com/example/edgecloud/
│   │       ├── controller/SimulationController.java    ✨ MODIFIED
│   │       ├── model/TaskBatchRequest.java            ✨ NEW
│   │       ├── model/Task.java
│   │       ├── model/ResultEntity.java
│   │       └── service/
│   │           ├── SimulatorService.java
│   │           ├── IFogSimIntegrationService.java
│   │           └── IFogSimService.java
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   └── static/
│   │       ├── index.html
│   │       ├── script.js
│   │       └── style.css
│   ├── pom.xml
│   └── mvnw (Maven wrapper)
│
├── iFogSim-main/                           # iFogSim Simulation Framework
│   ├── src/
│   │   └── org/fog/simulator/
│   │       ├── EdgeCloudTaskGenerator.java        ✨ NEW
│   │       ├── EdgeCloudHttpClient.java           ✨ NEW
│   │       └── iFogSimEdgeCloudIntegration.java   ✨ NEW
│   ├── bin/
│   ├── src/ (original iFogSim code)
│   └── dataset/ (sample workloads)
│
├── QUICK_START.md                          ✨ NEW - Start here!
├── INTEGRATION_SUMMARY.md                  ✨ NEW - What was built
├── iFOGSIM_EDGECLOUD_INTEGRATION.md         ✨ NEW - Full documentation
├── TROUBLESHOOTING.md                      ✨ NEW - Solve issues
└── README.md                               ← You are here
```

---

## 🚀 Quick Start (5 Minutes)

### Step 1: Start EdgeCloud
```bash
# Terminal 1
cd "c:\Major Project\edgecloud"
mvnw spring-boot:run
```

**Expected Output:**
```
Started EdgeCloudDashboardApplication in X seconds
```

### Step 2: Run iFogSim Integration
```bash
# Terminal 2
cd "c:\Major Project\iFogSim-main\src"
javac org/fog/simulator/*.java
java org.fog.simulator.iFogSimEdgeCloudIntegration
```

**Expected Output:**
```
[iFogSim] EdgeCloud is available at http://localhost:8080
[iFogSim] Sending 50 tasks to EdgeCloud...
[iFogSim] Received response from EdgeCloud
=== Batch Processing Results ===
Total Tasks: 50
Type1 (Urgent): 15
Type2 (Normal): 35
Average Delay: 42.5 ms
Average Energy: 8.2 J
```

### Step 3: View Results
```
http://localhost:8080
```

**You should see:**
- Tasks appearing in the results table
- Charts updating with new data
- Edge server load indicators changing
- Statistics refreshing

---

## 📚 Documentation Guide

Read in this order:

1. **[QUICK_START.md](./QUICK_START.md)** ← Start here (5 min read)
   - Quick execution steps
   - Minimum viable examples
   - Fast verification

2. **[INTEGRATION_SUMMARY.md](./INTEGRATION_SUMMARY.md)** (15 min read)
   - What was created
   - Architecture overview
   - Data flow examples
   - File locations

3. **[iFOGSIM_EDGECLOUD_INTEGRATION.md](./iFOGSIM_EDGECLOUD_INTEGRATION.md)** (30 min read)
   - Complete API documentation
   - 5 integration scenarios with explanations
   - Configuration options
   - Performance tuning

4. **[TROUBLESHOOTING.md](./TROUBLESHOOTING.md)** (as needed)
   - Common issues & solutions
   - Diagnostic steps
   - Debug techniques

---

## 🎯 What Each Component Does

### iFogSim Components

#### EdgeCloudTaskGenerator
Generates realistic IoT traffic:
```java
EdgeCloudTaskGenerator gen = new EdgeCloudTaskGenerator();

// Simple batch
List<Map<String, Object>> tasks = gen.generateTaskBatch(50);

// Realistic with app types
List<Map<String, Object>> tasks = gen.generateRealisticWorkload(100);

// Single task
Map<String, Object> task = gen.generateSingleTask(1);
```

**Creates tasks with:**
- Type1 (30%) - Urgent, small, low deadline
- Type2 (70%) - Normal, larger, flexible deadline
- Properties: size, deadline, dataType, sourceDevice, application

#### EdgeCloudHttpClient
Sends tasks to EdgeCloud via HTTP:
```java
EdgeCloudHttpClient client = new EdgeCloudHttpClient("http://localhost:8080");

// Check health
if (client.isHealthy()) { ... }

// Wait for availability
client.waitForAvailability(30); // Up to 30 seconds

// Send batch
Map<String, Object> result = client.sendTaskBatch(tasks);

// Send single
Map<String, Object> result = client.sendSingleTask(task);

// Get topology
Map<String, Object> topology = client.getFogTopology();

// Compare algorithms
Map<String, Object> comparison = client.compareAlgorithms(100);
```

#### iFogSimEdgeCloudIntegration
Example application with 5 scenarios:
```java
iFogSimEdgeCloudIntegration integration = 
    new iFogSimEdgeCloudIntegration("http://localhost:8080");

// Scenario 1: Batch 50 tasks
integration.scenario1_SendTaskBatch();

// Scenario 2: Stream tasks continuously
integration.scenario2_StreamingTasks();

// Scenario 3: Compare algorithms
integration.scenario3_CompareAlgorithms();

// Scenario 4: Analyze topology
integration.scenario4_AnalyzeTopology();

// Scenario 5: Full simulation
integration.scenario5_FullSimulation();
```

### EdgeCloud Components

#### New API Endpoints
```
POST /api/process-tasks          ← Receive task batch from iFogSim
POST /api/process-task           ← Receive single task from iFogSim
GET  /api/simulate               ← Traditional DGEM (existing)
GET  /api/simulate-ifogsim       ← With realistic metrics (existing)
GET  /api/fog-topology           ← Infrastructure info (existing)
GET  /api/compare-algorithms     ← Algorithm comparison (existing)
GET  /api/results                ← Get all results (existing)
```

#### DGEM Algorithm
Task placement logic:
```
IF type == "Type1" (Urgent)
    THEN placement = nearest_edge
         delay = 10-30ms
         energy = 2-4J
ELSE type == "Type2" (Normal)
    THEN placement = cloud
         delay = 50-100ms
         energy = 5-8J
END
```

#### Web Dashboard
Visualization at `http://localhost:8080`:
- Real-time task distribution chart
- Edge server load indicators (7 servers)
- Cloud server load indicator
- Results table with task details
- Statistics summary

---

## 🔄 How It Works

### Complete Data Flow

**1. Task Generation (iFogSim)**
```json
{
  "id": 1,
  "type": "Type1",
  "size": 1.5,
  "deadline": 100,
  "sourceDevice": "iot-device-42",
  "dataType": "sensor-temperature"
}
```

**2. HTTP Transmission (iFogSim → EdgeCloud)**
```
POST /api/process-tasks
Content-Type: application/json
{
  "tasks": [...50 tasks...],
  "simulationId": "1707441234567",
  "source": "iFogSim"
}
```

**3. Processing (EdgeCloud)**
```
DGEM Algorithm:
- Type1 → Edge (nearest)
- Type2 → Cloud
- Calculate delay & energy
- Save to H2 database
```

**4. Response (EdgeCloud → iFogSim)**
```json
{
  "totalTasks": 50,
  "type1Tasks": 15,
  "type2Tasks": 35,
  "avgDelay": 42.5,
  "avgEnergy": 8.2,
  "results": [
    {
      "id": 1,
      "type": "Type1",
      "placement": "edge-3",
      "delay": 25.4,
      "energy": 3.2
    },
    ...
  ]
}
```

**5. Visualization (Web Dashboard)**
- Charts update with new data
- Load bars show distribution
- Results table populated
- Statistics refreshed

---

## ✨ Key Features

### 1. One-Way Traffic Flow
- iFogSim generates tasks
- Sends to EdgeCloud via HTTP
- Gets results back
- No database sync needed
- Clean separation of concerns

### 2. Realistic Task Generation
- Multiple application types (surveillance, healthcare, smart-city)
- Type1/Type2 split (30%/70%)
- Varied sizes and deadlines
- Rich task properties

### 3. DGEM Algorithm
- Type1 → Ultra-low latency edge placement
- Type2 → Cloud processing
- Automatic load balancing
- Delay & energy calculation

### 4. Real-Time Visualization
- Live task distribution chart
- Per-server load indicators
- Animated task movement
- Statistics table

### 5. Easy Integration
- HTTP/JSON protocol
- No special libraries required (just JSON)
- Firewall-friendly
- Cross-platform compatible

---

## 🔧 Configuration

### iFogSim Configuration

**In EdgeCloudTaskGenerator.java:**
```java
private static final double TYPE1_PROBABILITY = 0.3; // 30% urgent

// Task sizes (MB)
Type1: 0.1 - 2.0 MB
Type2: 1.0 - 10.0 MB

// Deadlines (ms)
Type1: 50 - 200 ms
Type2: 500 - 2000 ms
```

**In iFogSimEdgeCloudIntegration.java:**
```java
int numTasks = 50;  // Change to desired count
EdgeCloudHttpClient client = ...
client.setConnectionTimeout(5000);
client.setReadTimeout(10000);
```

### EdgeCloud Configuration

**In application.properties:**
```properties
server.port=8080
spring.datasource.url=jdbc:h2:mem:edgecloud
spring.jpa.hibernate.ddl-auto=update
```

**In SimulationController.java:**
```java
private static final int NUM_EDGE_SERVERS = 7;  // Change edge count
```

---

## 📊 Expected Performance

Running 50 tasks:

| Metric | Expected Range |
|--------|-----------------|
| Total Execution | 1-2 seconds |
| Type1 Tasks | 10-20 (30%) |
| Type2 Tasks | 30-40 (70%) |
| Type1 Avg Delay | 20-30 ms |
| Type2 Avg Delay | 70-100 ms |
| Type1 Avg Energy | 2-4 J |
| Type2 Avg Energy | 5-8 J |
| Success Rate | 95%+ |

---

## 🐛 Troubleshooting Quick Links

### Common Issues
- **Connection refused** → Check EdgeCloud is running
- **ClassNotFoundException** → Add JSON library to classpath
- **Tasks not showing** → Browser might be cached, press F5
- **Port 8080 in use** → Kill existing Java process or change port
- **Timeout errors** → Increase timeout values or reduce batch size

See **[TROUBLESHOOTING.md](./TROUBLESHOOTING.md)** for detailed solutions.

---

## 📖 Examples by Use Case

### Use Case 1: Batch Analysis
```java
// Process 100 tasks at once
EdgeCloudTaskGenerator gen = new EdgeCloudTaskGenerator();
List<Map<String, Object>> tasks = gen.generateRealisticWorkload(100);
EdgeCloudHttpClient client = new EdgeCloudHttpClient("http://localhost:8080");
Map<String, Object> result = client.sendTaskBatch(tasks);
System.out.println("Avg Delay: " + result.get("avgDelay"));
```

### Use Case 2: Real-Time Streaming
```java
// Send tasks continuously
EdgeCloudHttpClient client = new EdgeCloudHttpClient("http://localhost:8080");
while (true) {
    List<Map<String, Object>> tasks = gen.generateTaskBatch(10);
    client.sendTaskBatch(tasks);
    Thread.sleep(1000);  // Every second
}
```

### Use Case 3: Performance Comparison
```java
// Compare two algorithms
Map<String, Object> comparison = client.compareAlgorithms(100);
double dgemDelay = (double) comparison.get("dgem.delay");
double iFogSimDelay = (double) comparison.get("ifogsim.delay");
System.out.println("DGE Improvement: " + (dgemDelay - iFogSimDelay) + "ms");
```

### Use Case 4: Infrastructure Planning
```java
// Understand topology before deployment
Map<String, Object> topology = client.getFogTopology();
System.out.println(topology);
// Returns: edge server counts, cloud specs, network latencies
```

---

## 🎓 Learning Resources

1. **Architecture Understanding**
   - Read: INTEGRATION_SUMMARY.md Section: System Architecture
   - See: Component diagrams and data flow visualizations

2. **Implementation Details**
   - Read: iFOGSIM_EDGECLOUD_INTEGRATION.md Section: Technical Architecture
   - Reference: API Endpoints and Task Model

3. **Practical Examples**
   - File: src/org/fog/simulator/iFogSimEdgeCloudIntegration.java
   - 5 complete working scenarios with comments

4. **Performance Tuning**
   - Read: iFOGSIM_EDGECLOUD_INTEGRATION.md Section: Configuration
   - Adjust task sizes, Type1/Type2 ratio, edge count, etc.

---

## ✅ Verification Checklist

- [ ] Java 17+ installed
- [ ] EdgeCloud can start without errors
- [ ] Port 8080 is available
- [ ] iFogSim code compiles
- [ ] Tasks are generated
- [ ] Tasks are sent to EdgeCloud
- [ ] Results appear on dashboard
- [ ] Type1 delay < Type2 delay
- [ ] Edge placement for Type1, Cloud for Type2
- [ ] No errors in either console

---

## 🔄 Next Steps

### Immediate (Now)
1. ✅ Read QUICK_START.md (5 minutes)
2. ✅ Run EdgeCloud (1 minute)
3. ✅ Run iFogSim (1 minute)
4. ✅ Verify results on dashboard (1 minute)

### Short Term (Today)
1. Read INTEGRATION_SUMMARY.md
2. Try different scenarios (1-5)
3. Adjust task generation parameters
4. Monitor performance metrics

### Medium Term (This Week)
1. Read complete iFOGSIM_EDGECLOUD_INTEGRATION.md
2. Customize for your workload
3. Test with larger datasets (500+ tasks)
4. Integrate with real iFogSim simulations

### Long Term (Ongoing)
1. Monitor system performance
2. Tune DGEM algorithm
3. Add analytics/reporting
4. Scale to multiple edge nodes
5. Integrate with your applications

---

## 🎯 Success Criteria

After setup, you should see:
- ✅ EdgeCloud running on http://localhost:8080
- ✅ iFogSim sending 50 tasks
- ✅ Dashboard showing 50 tasks processed
- ✅ Type1 tasks on edge servers
- ✅ Type2 tasks on cloud
- ✅ Realistic delay/energy metrics
- ✅ No errors in console
- ✅ Charts updating in real-time

---

## 📞 Support Resources

1. **Getting Started** → Read QUICK_START.md
2. **Understand Architecture** → Read INTEGRATION_SUMMARY.md
3. **Full Documentation** → Read iFOGSIM_EDGECLOUD_INTEGRATION.md
4. **Solve Problems** → Read TROUBLESHOOTING.md
5. **See Code** → Browse component files

---

## 📋 File Structure Summary

```
Created Files (7):
✨ iFogSim/src/org/fog/simulator/EdgeCloudTaskGenerator.java
✨ iFogSim/src/org/fog/simulator/EdgeCloudHttpClient.java
✨ iFogSim/src/org/fog/simulator/iFogSimEdgeCloudIntegration.java
✨ EdgeCloud/src/main/java/.../model/TaskBatchRequest.java
✨ EdgeCloud/src/main/java/.../controller/SimulationController.java (MODIFIED)
✨ QUICK_START.md
✨ INTEGRATION_SUMMARY.md

Documentation (3):
✨ iFOGSIM_EDGECLOUD_INTEGRATION.md (550 lines)
✨ TROUBLESHOOTING.md (350 lines)
✨ README.md (this file)

Total: 10 files, ~2000 lines of code & documentation
```

---

## 🚀 Start Now

```bash
# Terminal 1
cd "c:\Major Project\edgecloud"
mvnw spring-boot:run

# Terminal 2
cd "c:\Major Project\iFogSim-main\src"
javac org/fog/simulator/*.java
java org.fog.simulator.iFogSimEdgeCloudIntegration

# Browser
http://localhost:8080
```

**Done! 🎉** Your integration is working!

---

**Project Status:** ✅ Complete and Ready  
**Version:** 1.0  
**Last Updated:** February 2026  
**Next Document to Read:** [QUICK_START.md](./QUICK_START.md)
=======
# 🔐 File and Text Encryption & Decryption Web App

This mini project is a secure, user-friendly **web application** for encrypting and decrypting both files and text. It implements **AES-256 encryption** for file protection and supports multiple classical ciphers for text security. Designed with privacy in mind, it ensures that no data is shared or stored externally.

## 🚀 Features

### 📁 File Encryption & Decryption
- **AES-256 (Advanced Encryption Standard)**
- Secure client-side encryption/decryption
- Drag-and-drop support for easy file handling
- No server upload — fully browser-based

### 📝 Text Encryption & Decryption
Supports four classical cryptographic algorithms:
- 🔑 **Vigenère Cipher**
- 💡 **Vernam Cipher**
- 🧮 **Hill Cipher**
- 🕵️‍♂️ **Playfair Cipher**

Each cipher includes:
- User-friendly UI to enter text and keys
- Instant encryption and decryption results
- Error checking for invalid inputs

## 🛠️ Tech Stack

- **Frontend**: HTML5, CSS3 (Dark Mode Styling), JavaScript
- **Crypto**: 
  - AES-256 via Web Crypto API
  - Classical cipher algorithms implemented in JavaScript
- **UX**: Intuitive and minimal UI with drag-and-drop file support


## 📂 Folder Structure

```plaintext
/
├── index.html                # Home page
├── aes.html                  # File encryption/decryption page
├── vigenere.html             # Vigenère cipher page
├── vernam.html               # Vernam cipher page
├── hill.html                 # Hill cipher page
├── playfair.html             # Playfair cipher page
├── js/
│   ├── aes.js                # AES-256 logic
│   ├── vigenere.js           # Vigenère logic
│   ├── vernam.js             # Vernam logic
│   ├── hill.js               # Hill logic
│   ├── playfair.js           # Playfair logic
├── css/
│   └── style.css             # Global dark theme styles
>>>>>>> d27ebe5d2a565d6f0b7f7b4d128ba12dc60ac70d
