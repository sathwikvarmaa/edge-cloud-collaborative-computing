# 🔧 Troubleshooting Decision Tree

## Quick Diagnosis Flowchart

```
┌─ Is EdgeCloud running? (Terminal 1)
│
├─ NO? ─────────────────────────────────────┐
│                                            │
│                          ┌─────────────────┘
│                          │
│                          └─> Open Terminal 1
│                              │
│                              └─> cd "c:\Major Project\edgecloud"
│                              │
│                              └─> .\mvnw spring-boot:run
│                              │
│                              └─> 🕐 WAIT 20 SECONDS
│                              │
│                              └─> Do you see "Started EdgeCloudDashboardApplication"?
│                                  │
│                                  ├─ YES → ✓ Go to next question
│                                  │
│                                  └─ NO → See "EdgeCloud Won't Start" section below
│
│
├─ YES? ────────────────────────────────────┐
│                                            │
│                          ┌─────────────────┘
│                          │
│                          └─> Is iFogSim compiling? (Terminal 2)
│
│
└─ Is iFogSim compiling without errors?
   │
   ├─ NO (Compilation errors) ───────┐
   │                                   │
   │                   ┌───────────────┘
   │                   │
   │                   └─> See "Compilation Fails" section below
   │
   │
   └─ YES ────────────────────┐
       │                       │
       │      ┌────────────────┘
       │      │
       └─────> java org.fog.simulator.iFogSimEdgeCloudIntegration
              │
              └─> Are you seeing "[iFogSim] Sending 50 tasks..."?
                  │
                  ├─ YES ──────────┐
                  │                 │
                  │   ┌─────────────┘
                  │   │
                  │   └─> Are you seeing "Status: completed"?
                  │       │
                  │       ├─ YES ──> ✓ Go to dashboard (http://localhost:8080)
                  │       │          │
                  │       │          └─> Do you see results table?
                  │       │              │
                  │       │              ├─ YES → ✅ SUCCESS!
                  │       │              │
                  │       │              └─ NO → Browser issue (see below)
                  │       │
                  │       └─ NO ──> See "Tasks Not Processed" section below
                  │
                  └─ NO ─────────> See "Connection Refused" section below
```

---

## 🚨 Specific Issues & Solutions

### Issue 1: EdgeCloud Won't Start

**Symptoms:**
```
Error: Web server failed to start. Port 8080 was already in use.
OR
Command returns immediately with no output
OR
No "Started..." message after 30 seconds
```

**Quick Diagnosis:**
```powershell
# In Terminal 2, check if Java is running
Get-Process java

# If you see Java processes, they're using port 8080
```

**Solution A: Kill and Restart**
```powershell
# In Terminal 2
Get-Process java | Stop-Process -Force

# Wait 2 seconds
Start-Sleep -Seconds 2

# Write-Host "Java killed"

# Go back to Terminal 1 and retry
cd "c:\Major Project\edgecloud"
.\mvnw spring-boot:run
```

**Solution B: Use Different Port**
```powershell
# In Terminal 1, edit application.properties
code src/main/resources/application.properties

# Change: server.port=8080
# To:     server.port=8081

# Then restart:
.\mvnw spring-boot:run

# Update Terminal 2 command:
java org.fog.simulator.iFogSimEdgeCloudIntegration
# Change URL to: http://localhost:8081
```

**Solution C: Java not installed**
```powershell
# Check Java version
java -version

# If error: Java not installed
# Download from: https://www.oracle.com/java/technologies/downloads/
# Install Java 17 or higher
```

---

### Issue 2: Compilation Fails

**Symptoms:**
```
error: cannot find symbol
error: package org.json does not exist
Multiple compilation errors
```

**Quick Diagnosis:**
```powershell
# Check files exist
cd "c:\Major Project\iFogSim-main\src"
dir org/fog/simulator/ | Select-String ".java"

# Should show 3 files (if not, files are in wrong location)
```

**Solution A: File not found**
```powershell
# Navigate to correct location
cd "c:\Major Project\iFogSim-main\src"

# List files
dir org/fog/simulator/

# Should list:
# EdgeCloudTaskGenerator.java
# EdgeCloudHttpClient.java
# iFogSimEdgeCloudIntegration.java

# If not there, files need to be created
```

**Solution B: Clean and retry**
```powershell
# Remove old compiled classes
Get-ChildItem -Recurse -Include "*.class" | Remove-Item -Force -ErrorAction SilentlyContinue

# Try compiling again
javac org/fog/simulator/*.java

# If still fails, check which file has error:
javac org/fog/simulator/EdgeCloudTaskGenerator.java
javac org/fog/simulator/EdgeCloudHttpClient.java
javac org/fog/simulator/iFogSimEdgeCloudIntegration.java
```

**Solution C: Java version issue**
```powershell
# Check Java version
java -version

# Should be 17 or higher
# If not, install newer Java
```

---

### Issue 3: Connection Refused

**Symptoms:**
```
[iFogSim] Error sending tasks to EdgeCloud: Connection refused
java.net.ConnectException: Connection refused
```

**Diagnosis Checklist:**
```powershell
# 1. Is EdgeCloud running?
# Check Terminal 1 for "Started..." message

# 2. Is it listening on port 8080?
netstat -an | Select-String ":8080"

# 3. Can you reach it?
Test-NetConnection localhost -Port 8080
# Should show "TcpTestSucceeded: True"
```

**Solutions:**

**If EdgeCloud isn't running:**
```powershell
# Go to Terminal 1
# Run: .\mvnw spring-boot:run
# Wait 20 seconds
```

**If EdgeCloud is hung:**
```powershell
# In Terminal 2
Get-Process java | Stop-Process -Force

# Go to Terminal 1
# Press Ctrl+C to stop
# Then restart: .\mvnw spring-boot:run
```

**If network issue:**
```powershell
# Try with IP address instead
# In Terminal 2, before running iFogSim:

# Edit the integration file to use IP:
# Change: http://localhost:8080
# To:     http://127.0.0.1:8080

# Or wait longer for connection:
# EdgeCloud might be slow on first start
```

---

### Issue 4: Tasks Not Processed

**Symptoms:**
```
iFogSim shows: Sending 50 tasks...
BUT Terminal output shows: Total Tasks: 0
OR: Status: error
```

**Diagnosis:**
```powershell
# Check Terminal 1 for errors
# Look for lines containing "[ERROR]" or "Exception"

# Check if response is coming back:
# In Terminal 2 output, look for "[iFogSim] Received response from EdgeCloud"
```

**Solutions:**

**If response not received:**
```powershell
# Network timeout - EdgeCloud too slow
# Edit iFogSimEdgeCloudIntegration.java
# Increase timeout values in:
# client.setReadTimeout(30000); // 30 seconds
```

**If response shows error:**
```powershell
# Check Terminal 1 logs for:
# [EdgeCloud] Received X tasks from iFogSim

# If not there, request didn't reach server
# If there, check for processing errors
```

**If tasks show count 0:**
```powershell
# Task format issue
# Check in EdgeCloud logs:
# Are all 50 tasks in the request?

# Try running again:
java org.fog.simulator.iFogSimEdgeCloudIntegration
```

---

### Issue 5: Dashboard Shows No Data

**Symptoms:**
```
Browser: http://localhost:8080 loads
But: Results table is empty
Or: Charts show no data
```

**Diagnosis:**
```powershell
# 1. Has iFogSim run successfully?
# Check Terminal 2: "Status: completed"?

# 2. Is dashboard cached?
# Browser might be showing old page

# 3. Is database working?
# Open H2 console
```

**Solutions:**

**Solution A: Refresh browser**
```
Press: F5 (regular refresh)
Or:    Ctrl+R (hard refresh)
Or:    Ctrl+Shift+R (clear cache and refresh)
```

**Solution B: Check database**
```
1. Open browser: http://localhost:8080/h2-console
2. Click "Connect" (use defaults)
3. Run SQL: SELECT COUNT(*) FROM result_entity;
4. Should show number > 0
```

**Solution C: Run iFogSim again**
```powershell
# In Terminal 2
java org.fog.simulator.iFogSimEdgeCloudIntegration

# Refresh browser immediately after
```

---

### Issue 6: Browser Says "localhost refused to connect"

**Symptoms:**
```
Can't reach http://localhost:8080
Error: ERR_CONNECTION_REFUSED
```

**Diagnosis:**
```powershell
# 1. Is EdgeCloud still running?
# Check Terminal 1 for recent log activity

# 2. Is port 8080 listening?
netstat -an | Select-String ":8080"

# 3. Try connecting from terminal
Test-NetConnection localhost -Port 8080
```

**Solutions:**

**If EdgeCloud crashed:**
```powershell
# Go to Terminal 1
# Press Ctrl+C
# Restart: .\mvnw spring-boot:run
# Wait 20 seconds
# Then refresh browser
```

**If port issue:**
```powershell
# Kill and restart EdgeCloud
Get-Process java | Stop-Process -Force
Start-Sleep 3

# In Terminal 1:
cd "c:\Major Project\edgecloud"
.\mvnw spring-boot:run
```

**If firewall issue:**
```
Windows Menu → Windows Defender Firewall
Click "Allow an app through firewall"
Check Java/javaw is in the list
Click "Change settings" → "Allow" → OK
```

---

### Issue 7: Everything working but very slow

**Symptoms:**
```
Takes >60 seconds to complete
iFogSim shows slow send/receive times
Browser is slow to load
```

**Possible Causes & Solutions:**

**Cause 1: First-time downloads**
```
Normal! First run downloads all Maven dependencies (~200MB)
Takes 5-10 minutes on slow internet
Solution: Just wait, it's only first run
```

**Cause 2: System resources low**
```powershell
# Check system resources
Get-Process java | Format-Table -Property Name, WorkingSet, CPU

# If WorkingSet > 2GB:
# Close other applications
# Or increase Java heap:

# PowerShell: Set environment variable
$env:JAVA_OPTS = "-Xmx2G"
# Then restart EdgeCloud
```

**Cause 3: Too many tasks**
```powershell
# Edit iFogSimEdgeCloudIntegration.java
# Change: int numTasks = 50;
# To:     int numTasks = 20;  (smaller batch)

# Recompile and run
```

---

## 📋 Complete Diagnostic Matrix

| Symptom | Check First | Likely Cause | Solution |
|---------|------------|--------------|----------|
| Port 8080 in use | `Get-Process java` | Java already running | Stop Java, restart |
| Won't compile | `.java` files exist | Missing files or wrong path | Check directory |
| Connection refused | Terminal 1  | EdgeCloud not running | Start EdgeCloud |
| 0 tasks processed | Terminal 1 logs | EdgeCloud crashed | Restart EdgeCloud |
| Data not on dashboard | Browser console | Cache | F5 refresh |
| Compilation error | Error message | Bad imports | Check file content |
| Slow performance | `tasklist` | Low memory | Close other apps |

---

## 🆘 When All Else Fails

### Nuclear Option: Complete Reset

```powershell
# 1. Kill everything
Get-Process java | Stop-Process -Force

# 2. Clean everything
cd "c:\Major Project\edgecloud"
Remove-Item -Path target -Recurse -Force -ErrorAction SilentlyContinue

cd "c:\Major Project\iFogSim-main\src"
Get-ChildItem -Recurse -Include "*.class" | Remove-Item -Force -ErrorAction SilentlyContinue

# 3. Start fresh (Step 1 of manual guide)
cd "c:\Major Project\edgecloud"
.\mvnw spring-boot:run

# Wait 20 seconds, then:

# 4. Terminal 2 fresh start
cd "c:\Major Project\iFogSim-main\src"
javac org/fog/simulator/*.java
java org.fog.simulator.iFogSimEdgeCloudIntegration
```

### Still Not Working?

1. **Check Java installation** → `java -version`
2. **Check ports** → `netstat -ano | findstr :8080`
3. **Check files exist** → `dir` on directories
4. **Check error messages** → Paste full error text above
5. **Try on different port** → 8081, 8082, etc.

---

## ✅ Verification Script

Run this in PowerShell to verify everything is ready:

```powershell
Write-Host "=== System Check ===" -ForegroundColor Green
Write-Host ""

# Check 1: Java
Write-Host "1. Java Installation:" -ForegroundColor Cyan
java -version 2>&1 | Select-Object -First 1
Write-Host ""

# Check 2: Project folders
Write-Host "2. Project Folders:" -ForegroundColor Cyan
Test-Path "c:\Major Project\edgecloud" | ForEach-Object { "EdgeCloud: $(if ($_) {'✓'} else {'✗'})" }
Test-Path "c:\Major Project\iFogSim-main\src\org\fog\simulator" | ForEach-Object { "iFogSim: $(if ($_) {'✓'} else {'✗'})" }
Write-Host ""

# Check 3: Java files
Write-Host "3. Java Source Files:" -ForegroundColor Cyan
(Get-ChildItem "c:\Major Project\iFogSim-main\src\org\fog\simulator\*.java" -ErrorAction SilentlyContinue | Measure-Object).Count | ForEach-Object { "Files: $_" }
Write-Host ""

# Check 4: Port availability
Write-Host "4. Port 8080 Available:" -ForegroundColor Cyan
$port = Test-NetConnection localhost -Port 8080 -ErrorAction SilentlyContinue
if ($port.TcpTestSucceeded) { "BUSY (stop Java)" } else { "✓ Available" }
Write-Host ""

Write-Host "=== Ready to Run ===" -ForegroundColor Green
```

Run it and it will tell you what's wrong!

---

**Found the issue? Go back and apply the solution above!** 🚀
