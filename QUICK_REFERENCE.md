# 🚀 Quick Reference Card - Manual Execution

## Copy & Paste Commands

### TERMINAL 1 - EdgeCloud (RUN FIRST, KEEP OPEN)

```powershell
cd "c:\Major Project\edgecloud"
Remove-Item -Path target -Recurse -Force -ErrorAction SilentlyContinue
.\mvnw spring-boot:run
```

**⏱️ WAIT 15-30 seconds for:**
```
Started EdgeCloudDashboardApplication in X.XXX seconds
```

---

### TERMINAL 2 - iFogSim (RUN AFTER Terminal 1 is ready)

```powershell
cd "c:\Major Project\iFogSim-main\src"
Get-ChildItem -Recurse -Include "*.class" | Remove-Item -Force -ErrorAction SilentlyContinue
javac org/fog/simulator/*.java
java org.fog.simulator.iFogSimEdgeCloudIntegration
```

**⏱️ WAIT 2-5 seconds for results:**
```
Total Tasks: 50
Type1 (Urgent): XX
Type2 (Normal): XX
Average Delay: XX.XX ms
Average Energy: X.XX J
Status: completed
```

---

### BROWSER - View Results

```
http://localhost:8080
```

**Press F5 to refresh if data doesn't show**

---

## 🎯 What You'll See

| Stage | Terminal 1 (EdgeCloud) | Terminal 2 (iFogSim) | Browser |
|-------|----------------------|----------------------|---------|
| Starting | Compiling Spring Boot | Waiting | - |
| Ready | "Started Application" | Ready to run | - |
| Running | Receiving tasks... | "Sending 50 tasks..." | - |
| Complete | App running | Results shown | Dashboard updated |

---

## 🔄 Repeat Runs

After initial setup, just run in Terminal 2:

```powershell
java org.fog.simulator.iFogSimEdgeCloudIntegration
```

Keep Terminal 1 open between runs.

---

## 🛑 Stop Everything

```powershell
# In either terminal
Ctrl+C
```

Then:
```powershell
Get-Process java | Stop-Process -Force
```

---

## ✅ Quick Checklist

- [ ] Terminal 1: EdgeCloud "Started" message
- [ ] Terminal 2: Compilation no errors
- [ ] Terminal 2: Task results displayed
- [ ] Browser: Dashboard shows data

**If all checked ✓ - You're successful!**

---

## 🆘 Quick Fixes

**Port 8080 in use:**
```powershell
Get-Process java | Stop-Process -Force
Start-Sleep 2
# Retry Terminal 1
```

**Connection refused:**
```powershell
# Check Terminal 1 shows "Started"
# If not, restart it
```

**No data on dashboard:**
```powershell
# Press F5 in browser to refresh
```

**Compilation failed:**
```powershell
# Check you're in correct folder:
cd "c:\Major Project\iFogSim-main\src"
# Retry javac command
```

---

**Ready? Open PowerShell and go!** 🚀
