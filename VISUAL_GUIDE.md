# Visual Step-by-Step Guide

## 📊 Complete Flow Diagram

```
┌─────────────────────────────────────────────────────────────────────┐
│                     MANUAL EXECUTION FLOW                           │
└─────────────────────────────────────────────────────────────────────┘

STEP 1: PREPARE TERMINAL 1
═════════════════════════════════════════════════════════════════════
  Open NEW PowerShell Window
  │
  └─> cd "c:\Major Project\edgecloud"
  │
  └─> Remove-Item -Path target -Recurse -Force -ErrorAction SilentlyContinue
  │
  └─> Wait 2 seconds
  │
  └─> ✓ Ready for Step 2

STEP 2: START EDGECLOUD (Keep Terminal 1 Open)
═════════════════════════════════════════════════════════════════════
  ├─> .\mvnw spring-boot:run
  │
  ├─> [INFO] Scanning projects...
  ├─> [INFO] Building EdgeCloudDashboard
  ├─> [INFO] Downloading/resolving dependencies...
  ├─> [INFO] Compiling...
  │
  ├─> 🕐 WAIT 15-30 SECONDS
  │
  ├─> Tomcat started on port 8080
  ├─> Started EdgeCloudDashboardApplication in X.XXX seconds
  │
  ✓ EdgeCloud IS RUNNING - DO NOT CLOSE THIS TERMINAL
  ✓ Ready for Terminal 2


STEP 3: PREPARE TERMINAL 2
═════════════════════════════════════════════════════════════════════
  Open ANOTHER PowerShell Window (Keep Terminal 1 Open!)
  │
  └─> cd "c:\Major Project\iFogSim-main\src"
  │
  └─> Get-ChildItem -Recurse -Include "*.class" | Remove-Item -Force -ErrorAction SilentlyContinue
  │
  └─> ✓ Ready for Step 4

STEP 4: COMPILE IFOGSIM
═════════════════════════════════════════════════════════════════════
  ├─> javac org/fog/simulator/*.java
  │
  ├─> 🕐 WAIT 5-10 SECONDS (compiling)
  │
  ├─> [Creates .class files in folder]
  │
  └─> ✓ Compilation Complete - Ready for Step 5

STEP 5: RUN IFOGSIM - Send 50 Tasks to EdgeCloud
═════════════════════════════════════════════════════════════════════
  ├─> java org.fog.simulator.iFogSimEdgeCloudIntegration
  │
  ├─> Output:
  │   ========================================
  │   iFogSim ↔ EdgeCloud Integration
  │   Connecting to: http://localhost:8080
  │   ========================================
  │
  ├─> [iFogSim] EdgeCloud is available at http://localhost:8080
  ├─> Generating 50 realistic IoT tasks...
  ├─> Sending task batch to EdgeCloud...
  ├─> [iFogSim] Sending 50 tasks to EdgeCloud at http://localhost:8080/api/process-tasks
  │
  ├─> 🕐 WAIT 2-5 SECONDS (processing)
  │
  ├─> [iFogSim] Received response from EdgeCloud
  │
  ├─> === Batch Processing Results ===
  ├─> Total Tasks: 50
  ├─> Type1 (Urgent): 15-25
  ├─> Type2 (Normal): 25-35
  ├─> Average Delay: 40-60 ms
  ├─> Average Energy: 5-10 J
  ├─> Status: completed
  │
  └─> ✓ TASKS PROCESSED SUCCESSFULLY - Ready for Step 6

STEP 6: VIEW IN BROWSER
═════════════════════════════════════════════════════════════════════
  Open Web Browser (Chrome, Firefox, Edge, Safari)
  │
  └─> URL: http://localhost:8080
  │
  ├─> Page loads instantly
  │
  └─> You should see:
      ✓ Dashboard title: "Edge-Cloud DGEM Simulation"
      ✓ Network visualization with animated nodes
      ✓ Results table with 50 tasks
      ✓ Edge server load bars
      ✓ Cloud load bar
      ✓ Charts and statistics

═════════════════════════════════════════════════════════════════════
✅ INTEGRATION COMPLETE
═════════════════════════════════════════════════════════════════════
```

---

## 🔄 System State at Each Step

```
STEP 1: Just opened terminal
┌────────────────┐
│ Terminal 1     │  Idle
│ (EdgeCloud)    │
└────────────────┘

Terminal 2: Not opened yet


STEP 2: EdgeCloud starting
┌────────────────┐
│ Terminal 1     │  ← RUNNING: mvnw spring-boot:run
│ (EdgeCloud)    │     Compiling, downloading dependencies
└────────────────┘

Terminal 2: Not opened yet


STEP 3: Terminal 2 prepared
┌────────────────┐
│ Terminal 1     │  RUNNING (Spring Boot startup)
│ (EdgeCloud)    │
└────────────────┘

┌────────────────┐
│ Terminal 2     │  Ready (cd to src directory)
│ (iFogSim)      │
└────────────────┘


STEP 4: iFogSim compiling
┌────────────────┐
│ Terminal 1     │  RUNNING & READY (Started message shown)
│ (EdgeCloud)    │  Waiting on port 8080
└────────────────┘

┌────────────────┐
│ Terminal 2     │  ← RUNNING: javac compiling
│ (iFogSim)      │     Creating .class files
└────────────────┘


STEP 5: Tasks being processed
┌────────────────┐
│ Terminal 1     │  RUNNING & READY (Receiving incoming requests)
│ (EdgeCloud)    │  Processing 50 tasks with DGEM algorithm
└────────────────┘

┌────────────────┐
│ Terminal 2     │  ← RUNNING: java sending 50 tasks
│ (iFogSim)      │     Waiting for response, displaying results
└────────────────┘


STEP 6: Viewing results
┌────────────────┐
│ Terminal 1     │  RUNNING (can keep running)
│ (EdgeCloud)    │  API available at localhost:8080
└────────────────┘

┌────────────────┐
│ Terminal 2     │  COMPLETE (Command finished, can close)
│ (iFogSim)      │  Tasks all processed
└────────────────┘

┌────────────────┐
│ Browser        │  ← OPEN: http://localhost:8080
│ (Dashboard)    │     Shows results in real-time
└────────────────┘
```

---

## ⏱️ Timeline

```
Time    Terminal 1          Terminal 2          Browser
────    ──────────          ──────────          ───────

0:00    Open PowerShell
        cd edgecloud

0:05    Clean target
        .\mvnw start       (Start waiting)

0:10    Downloading deps
        
0:15    Compiling

0:20    Starting Tomcat

0:25    [READY]            Open PowerShell
                           cd src

0:30    Listening on 8080  ✓ Ready for javac
        
0:32                       javac compile

0:38                       [READY]

0:40                       java run
                           └─ Sending 50 tasks

0:42    [RECEIVING]        [PROCESSING]
        Processing...      
                           └─ Getting response

0:45    [PROCESSING]       ✓ Results shown
        
0:48    ✓ Ready            ✓ Complete          Open browser
                                               
0:50                                          http://localhost:8080
                                               
0:51                                          ✓ Dashboard displays
```

---

## 🎯 What to Watch For

### Terminal 1 (EdgeCloud)

**You should see these phases:**

```
Phase 1: Downloading (First run only)
│
├── [INFO] Downloading org/springframework/boot/spring-boot/3.5.7/...
├── [INFO] Downloading org/springframework/boot/spring-boot-starter/3.5.7/...
└── ... (many library downloads)

Phase 2: Compiling
│
├── [INFO] Compiling 13 source files with javac
└── (quick, usually <5 seconds)

Phase 3: Starting
│
├── 2026-02-09T19:09:33.963 INFO ... TomcatWebServer
└── Tomcat started on port 8080 (http)

Phase 4: Ready ✓
│
└── 2026-02-09T19:09:33.970 INFO ... Started EdgeCloudDashboardApplication in 3.374 seconds
```

**If you see any "ERROR" messages → Something is wrong**

---

### Terminal 2 (iFogSim)

**You should see these steps:**

```
Step 1: Compilation
│
├── Note: org\fog\simulator\EdgeCloudHttpClient.java uses or overrides a deprecated API.
└── (This is OK - just a warning)

Step 2: Running
│
├── ========================================
├── iFogSim ↔ EdgeCloud Integration
├── Connecting to: http://localhost:8080
└── ========================================

Step 3: Connection Check
│
├── [iFogSim] EdgeCloud is available at http://localhost:8080
└── (If this doesn't appear, EdgeCloud isn't running)

Step 4: Task Generation
│
└── Generating 50 realistic IoT tasks...

Step 5: Sending
│
├── Sending task batch to EdgeCloud...
└── [iFogSim] Sending 50 tasks to EdgeCloud at http://localhost:8080/api/process-tasks

Step 6: Receiving Response
│
└── [iFogSim] Received response from EdgeCloud

Step 7: Results ✓
│
├── === Batch Processing Results ===
├── Total Tasks: 50
├── Type1 (Urgent): XX
├── Type2 (Normal): XX
├── Average Delay: XX.XX ms
├── Average Energy: X.XX J
└── Status: completed
```

**If you see "Connection refused" → EdgeCloud not running in Terminal 1**

---

### Browser (Dashboard)

**Page should show:**

```
At top:
└── Title: "Edge-Cloud DGEM Simulation"

Middle section:
├── Controls:
│   ├── Slider for task count
│   ├── Checkbox "Use iFogSim Metrics"
│   └── Buttons: "Run Simulation", "Compare", etc.
│
├── Summary: "50 tasks completed"
│
├── Animated Canvas: Shows network with moving dots

Bottom section:
├── Statistics Cards (8 total):
│   ├── Edge Server 1: X Requests [=====     ] 30%
│   ├── Edge Server 2: X Requests [========  ] 80%
│   ├── ... (servers 3-7)
│   └── Cloud Servers: X Requests [====      ] 40%
│
└── Results Table:
    Task ID  Type   Location   Delay    Energy
    ────────────────────────────────────────────
    1        Type1  edge-3     23.5ms   2.1J
    2        Type2  cloud      78.2ms   6.8J
    ... (all 50 tasks)
```

**If empty → Refresh page (F5 or Ctrl+R)**

---

## 🚨 Common States & Fixes

### State: "Connection refused" in Terminal 2

```
Diagnosis:
└── EdgeCloud not running in Terminal 1

Fix:
├── Check Terminal 1 output
├── Look for "Started..." message
└── If not there, restart Terminal 1:
    └── Ctrl+C (stop it)
    └── .\mvnw spring-boot:run (restart)
```

### State: Compilation errors in Terminal 2

```
Diagnosis:
└── javac can't find org/json library

Fix:
├── Files have been updated to not need org.json
├── Try this:
│   └── Get-ChildItem -Recurse -Include "*.class" | Remove-Item -Force
│   └── javac org/fog/simulator/*.java
│
└── If still fails, check files exist:
    └── dir org/fog/simulator/ | Select-String ".java"
```

### State: "Total Tasks: 0" in Terminal 2

```
Diagnosis:
└── EdgeCloud received request but didn't process

Fix:
├── Check Terminal 1 for errors
├── Verify EdgeCloud shows "Started" message
└── Try running iFogSim again
```

### State: Data not showing on dashboard

```
Diagnosis:
└── Browser cached old page or hasn't refreshed

Fix:
└── Press F5 or Ctrl+R (hard refresh)
└── Or Ctrl+Shift+R (clear cache and refresh)
```

---

**That's it! Follow the flow and everything will work!** 🎉
