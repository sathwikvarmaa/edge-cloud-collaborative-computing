# 📄 One-Page Cheat Sheet

## Manual Run - 3 Commands

```
TERMINAL 1 (Keep Open):
cd "c:\Major Project\edgecloud"
Remove-Item -Path target -Recurse -Force -ErrorAction SilentlyContinue
.\mvnw spring-boot:run
⏱️ WAIT: See "Started EdgeCloudDashboardApplication"

TERMINAL 2:
cd "c:\Major Project\iFogSim-main\src"
Get-ChildItem -Recurse -Include "*.class" | Remove-Item -Force -ErrorAction SilentlyContinue
javac org/fog/simulator/*.java
java org.fog.simulator.iFogSimEdgeCloudIntegration

BROWSER:
http://localhost:8080
```

---

## Expected Output

```
Terminal 2:
✓ [iFogSim] EdgeCloud is available
✓ Generating 50 realistic IoT tasks...
✓ Sending task batch to EdgeCloud...
✓ Total Tasks: 50
✓ Status: completed

Browser:
✓ Dashboard shows results table
✓ 50 rows with task data
✓ Charts and statistics visible
```

---

## Quick Fixes

| Problem | Fix |
|---------|-----|
| Port in use | `Get-Process java \| Stop-Process -Force` |
| Won't connect | Check Terminal 1 shows "Started" |
| No data on dashboard | Press F5 in browser |
| Compilation error | Check files in correct folder |

---

## Files & Folders

```
c:\Major Project\
├── edgecloud/              ← SpringBoot App (Terminal 1)
├── iFogSim-main/src/       ← Source code (Terminal 2)
├── MANUAL_INSTRUCTIONS.md  ← Full guide
├── QUICK_REFERENCE.md      ← Copy-paste commands
├── VISUAL_GUIDE.md         ← Step diagrams
└── TROUBLESHOOTING_DECISION_TREE.md ← Solve issues
```

---

## Success Checklist

- [ ] Terminal 1: "Started EdgeCloudDashboardApplication"
- [ ] Terminal 2: "Status: completed"
- [ ] Browser: Shows 50 tasks in table
- [ ] No errors in either terminal

---

## 🔄 Repeat Runs

Terminal 2 only:
```
java org.fog.simulator.iFogSimEdgeCloudIntegration
```

Keep Terminal 1 open.

---

## 🛑 Stop All

```powershell
Ctrl+C (in each terminal)
Get-Process java | Stop-Process -Force
```

---

## URLs

- **Dashboard:** http://localhost:8080
- **H2 Console:** http://localhost:8080/h2-console
- **API Endpoint:** http://localhost:8080/api/process-tasks

---

## Default Credentials

```
Database:
  URL: jdbc:h2:mem:edgecloud
  User: sa
  Pass: (blank)
```

---

## Support Files

Read in order:
1. **QUICK_REFERENCE.md** (2 minutes)
2. **MANUAL_INSTRUCTIONS.md** (5 minutes)
3. **VISUAL_GUIDE.md** (10 minutes)
4. **TROUBLESHOOTING_DECISION_TREE.md** (as needed)

---

**Print this page and keep it handy!** 
Keep Terminal 1 running between sessions.
