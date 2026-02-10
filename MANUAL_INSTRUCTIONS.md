# Manual Run Instructions - Complete Setup Guide

## 📋 Prerequisites Checklist

Before starting, verify you have:

- [ ] Java 17+ installed
- [ ] Git/Source code ready
- [ ] Port 8080 available (free)
- [ ] PowerShell or terminal open
- [ ] Text editor for viewing results

### Check Java Version

```powershell
java -version
```

**Expected Output:**
```
java version "17.0.1" or higher
```

If Java is not installed, download from: https://www.oracle.com/java/technologies/downloads/

---

## 🚀 Step-by-Step Manual Execution

### Step 1: Open Terminal 1 (EdgeCloud)

```powershell
# Open PowerShell as Administrator (if needed)
cd "c:\Major Project\edgecloud"
```

**Expected Output:**
```
PS C:\Major Project\edgecloud>
```

---

### Step 2: Clean Previous Builds (Optional but Recommended)

Still in Terminal 1:

```powershell
# Remove old build artifacts
Remove-Item -Path target -Recurse -Force -ErrorAction SilentlyContinue

# Verify deletion
ls -Name | Select-String "target"
# Should show nothing
```

**Expected Output:**
```
PS C:\Major Project\edgecloud>
# No "target" folder listed
```

---

### Step 3: Start EdgeCloud

Still in Terminal 1:

```powershell
.\mvnw spring-boot:run
```

**Watch for these messages in the output:**

```
[INFO] Building EdgeCloudDashboard 0.0.1-SNAPSHOT
...
[INFO] Attaching agents: []
...
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_|_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::                (v3.5.7)

...
com.example.edgecloud.EdgeCloudDashboardApplication : Started EdgeCloudDashboardApplication in X.XXX seconds
```

**⏱️ WAIT:** This takes 10-30 seconds. When you see **"Started EdgeCloudDashboardApplication"**, EdgeCloud is ready.

✅ **SUCCESS:** Terminal shows no errors and app is running.

**DO NOT CLOSE THIS TERMINAL** - Keep it running in background.

---

### Step 4: Open Terminal 2 (iFogSim Compilation)

Open a **NEW PowerShell window** (Don't close Terminal 1):

```powershell
cd "c:\Major Project\iFogSim-main\src"
```

**Expected Output:**
```
PS C:\Major Project\iFogSim-main\src>
```

---

### Step 5: Clean iFogSim Compiled Files (Optional)

Still in Terminal 2:

```powershell
# Remove old compiled class files
Get-ChildItem -Recurse -Include "*.class" | Remove-Item -Force -ErrorAction SilentlyContinue

Write-Host "Cleaned compiled classes"
```

**Expected Output:**
```
Cleaned compiled classes
PS C:\Major Project\iFogSim-main\src>
```

---

### Step 6: Compile iFogSim Integration Code

Still in Terminal 2:

```powershell
javac org/fog/simulator/*.java
```

**Watch for:**
- No output = Successful compilation ✅
- Errors listed = Check if all files exist

**Expected Output (successful):**
```
PS C:\Major Project\iFogSim-main\src>
# Returns to prompt with no errors
```

**If you see errors:**
```powershell
# Check files exist
dir org/fog/simulator/
# Should show 3 .java files:
# - EdgeCloudTaskGenerator.java
# - EdgeCloudHttpClient.java
# - iFogSimEdgeCloudIntegration.java
```

---

### Step 7: Verify Compilation

Still in Terminal 2:

```powershell
# Check if .class files were created
dir org/fog/simulator/ | Select-String ".class"
```

**Expected Output:**
```
EdgeCloudTaskGenerator.class
EdgeCloudHttpClient.class
iFogSimEdgeCloudIntegration.class
```

---

### Step 8: Run iFogSim Integration

Still in Terminal 2:

```powershell
java org.fog.simulator.iFogSimEdgeCloudIntegration
```

**Watch for these messages:**

```
========================================
iFogSim ↔ EdgeCloud Integration
Connecting to: http://localhost:8080
========================================

=== Scenario 1: Send Task Batch from iFogSim to EdgeCloud ===
[iFogSim] EdgeCloud is available at http://localhost:8080

Generating 50 realistic IoT tasks...
Sending task batch to EdgeCloud...
[iFogSim] Sending 50 tasks to EdgeCloud at http://localhost:8080/api/process-tasks
[iFogSim] Received response from EdgeCloud

=== Batch Processing Results ===
Total Tasks: 50
Type1 (Urgent): 15-25
Type2 (Normal): 25-35
Average Delay: 40-60 ms
Average Energy: 5-10 J
Status: completed
```

**⏱️ WAIT:** Processing takes 2-5 seconds.

✅ **SUCCESS:** All metrics displayed and Status shows "completed"

---

### Step 9: View Results on Web Dashboard

Open your **browser** (Chrome, Firefox, Edge, Safari):

```
http://localhost:8080
```

**You should see:**

- **Title:** "Edge-Cloud DGEM Simulation"
- **Controls:** Task count slider, buttons (Run Simulation, Compare, etc.)
- **Canvas Visualization:** Animated network with nodes
- **Statistics Cards:** 8 cards showing edge server loads
- **Results Table:** Showing all 50 processed tasks with columns:
  - Task ID
  - Type (Type1 or Type2)
  - Location (edge-1 through edge-7, or cloud)
  - Delay (in ms)
  - Energy (in Joules)
- **Charts:** Showing delay patterns

---

## 📊 Expected Results

After running the integration, you should see:

```
Task Summary:
- Total Tasks: 50
- Type1 Tasks: ~15-25 (Sent to Edge Servers)
- Type2 Tasks: ~25-35 (Sent to Cloud)

Performance Metrics:
- Average Delay: 40-60 ms
- Average Energy: 5-10 J
- Success Rate: 100%

Distribution:
- Edge Servers (1-7): Show varying loads
- Cloud: Higher load than any single edge
```

---

## 🔄 Complete Terminal Flow

### Terminal 1 (Running in Background)
```
PS C:\Major Project\edgecloud> .\mvnw spring-boot:run
[INFO] Compiling...
[INFO] Starting...
Started EdgeCloudDashboardApplication in X.XXX seconds
# STAYS RUNNING - Don't close
```

### Terminal 2 (Run These Commands in Order)
```
PS C:\Major Project\iFogSim-main\src> javac org/fog/simulator/*.java
# Wait 5-10 seconds...

PS C:\Major Project\iFogSim-main\src> java org.fog.simulator.iFogSimEdgeCloudIntegration
# Wait 2-5 seconds...
# Results display
```

### Browser
```
http://localhost:8080
# Dashboard shows updated data
```

---

## ✅ Verification Checklist

After each step, verify:

**After Step 3 (EdgeCloud Started):**
- [ ] Terminal 1 shows "Started EdgeCloudDashboardApplication"
- [ ] No errors or exceptions

**After Step 6 (Compilation):**
- [ ] Terminal 2 returns to prompt
- [ ] No compilation errors
- [ ] .class files created

**After Step 8 (iFogSim Ran):**
- [ ] All 50 tasks processed
- [ ] Status shows "completed"
- [ ] Metrics displayed (Delay, Energy)

**After Step 9 (Dashboard):**
- [ ] Browser shows dashboard UI
- [ ] Data is displayed (not empty)
- [ ] Charts and tables visible

---

## 🐛 Troubleshooting During Manual Run

### Issue 1: "Port 8080 already in use"

**In Terminal 2:**
```powershell
# Kill the process using port 8080
Get-Process java | Stop-Process -Force

# Wait 2 seconds
Start-Sleep -Seconds 2

# Retry EdgeCloud in Terminal 1
cd "c:\Major Project\edgecloud"
.\mvnw spring-boot:run
```

### Issue 2: "Connection refused" from iFogSim

**Check:**
```powershell
# In Terminal 2, verify EdgeCloud is running
# Look at Terminal 1 - should show "Started..." message

# If not started, in Terminal 1:
# Kill and restart
Get-Process java | Stop-Process -Force
.\mvnw spring-boot:run
```

### Issue 3: Compilation errors

**In Terminal 2:**
```powershell
# Verify files exist
dir org/fog/simulator/ -Include "*.java"

# Should show 3 files:
# EdgeCloudTaskGenerator.java
# EdgeCloudHttpClient.java  
# iFogSimEdgeCloudIntegration.java

# If files missing, navigate to correct location:
cd "c:\Major Project\iFogSim-main\src"
```

### Issue 4: "localhost refused to connect" on browser

**Check:**
```powershell
# In Terminal 1, verify server is still running
# Should see recent log messages

# If no logs, server crashed. Restart it:
# Press Ctrl+C in Terminal 1
# Then run: .\mvnw spring-boot:run
```

---

## 🔁 Running Integration Multiple Times

To run the integration again (generate new data):

**Terminal 2 only:**
```powershell
# Just type this command again
java org.fog.simulator.iFogSimEdgeCloudIntegration

# Results will be new, different type1/type2 split
# Dashboard auto-updates
```

**Keep Terminal 1 running** - EdgeCloud stays up.

---

## 📝 Manual Run Summary Command List

### Quick Reference (Copy & Paste)

**Terminal 1 - START:**
```powershell
cd "c:\Major Project\edgecloud"
Remove-Item -Path target -Recurse -Force -ErrorAction SilentlyContinue
.\mvnw spring-boot:run
```

**Wait for "Started EdgeCloudDashboardApplication" message**

**Terminal 2 - START (after Terminal 1 is ready):**
```powershell
cd "c:\Major Project\iFogSim-main\src"
Get-ChildItem -Recurse -Include "*.class" | Remove-Item -Force -ErrorAction SilentlyContinue
javac org/fog/simulator/*.java
java org.fog.simulator.iFogSimEdgeCloudIntegration
```

**Browser:**
```
http://localhost:8080
```

---

## ⏱️ Expected Timing

| Step | Time | What Happens |
|------|------|--------------|
| EdgeCloud Start | 15-30 sec | Compiling, starting Spring Boot |
| iFogSim Compile | 5-10 sec | Javac creating .class files |
| Task Generation | 1 sec | Generating 50 tasks |
| Network Send | 1-2 sec | HTTP POST to EdgeCloud |
| Processing | 1 sec | DGEM algorithm on EdgeCloud |
| **Total** | **~30-45 sec** | **From start to results** |

---

## 🎯 Success Indicators

### Terminal 1
```
✓ No errors displayed
✓ Shows "Started EdgeCloudDashboardApplication"
✓ Shows log messages when tasks arrive
```

### Terminal 2
```
✓ Compilation with no errors
✓ "[iFogSim] EdgeCloud is available"
✓ "[iFogSim] Sending 50 tasks"
✓ "=== Batch Processing Results ===" displayed
✓ "Status: completed" shown
```

### Browser (localhost:8080)
```
✓ Dashboard loads without errors
✓ Page title shows "Edge Cloud DGEM Simulation"
✓ Shows results table with 50 rows
✓ Charts display data
✓ Statistics cards show values
```

---

## 🔧 Important Notes

1. **Keep Terminal 1 open** - EdgeCloud must stay running
2. **Terminal 2 can close** after script finishes - iFogSim just sends data
3. **Browser can stay open** - Refresh to see updated data
4. **Run iFogSim multiple times** - Generate different datasets
5. **No database reset needed** - H2 in-memory allows fresh runs

---

## 🎓 Understanding the Flow

```
Terminal 1:                           Browser:
┌─────────────────┐                ┌──────────────────┐
│  EdgeCloud      │                │  Web Dashboard   │
│  Port 8080      │                │  localhost:8080  │
│  Waiting...     │────────────────│  Shows Results   │
└────────▲────────┘                └──────────────────┘
         │
         │ HTTP POST
         │ (50 tasks in JSON)
         │
┌────────┴────────┐
│  Terminal 2     │
│  iFogSim        │
│  Sends Tasks    │
└─────────────────┘
```

---

## 📞 Quick Help

**"Server won't start?"**
→ Kill Java processes: `Get-Process java | Stop-Process -Force`

**"Connection refused?"**
→ Check Terminal 1 has "Started" message

**"No tasks showing?"**
→ Refresh browser (Ctrl+R or F5)

**"Want to run again?"**
→ Just type in Terminal 2: `java org.fog.simulator.iFogSimEdgeCloudIntegration`

**"Compilation errors?"**
→ Verify files in: `c:\Major Project\iFogSim-main\src\org\fog\simulator\`

---

## 🚀 You're Ready!

Follow Steps 1-9 in order, and the integration will work perfectly!

**Next Step:** Open PowerShell and start with **Step 1**
