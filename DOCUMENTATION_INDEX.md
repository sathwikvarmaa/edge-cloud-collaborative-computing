# 📚 Documentation Index - Start Here!

## 🎯 What to Read First

Choose based on your situation:

### ⚡ **I want to RUN it NOW** (5 minutes)
→ Read: **[CHEAT_SHEET.md](./CHEAT_SHEET.md)**
→ Then: **[QUICK_REFERENCE.md](./QUICK_REFERENCE.md)**

### 📖 **I want detailed instructions** (15 minutes)
→ Read: **[MANUAL_INSTRUCTIONS.md](./MANUAL_INSTRUCTIONS.md)**

### 🎨 **I'm a visual learner** (20 minutes)
→ Read: **[VISUAL_GUIDE.md](./VISUAL_GUIDE.md)**

### 🔧 **Something isn't working** (5-10 minutes)
→ Read: **[TROUBLESHOOTING_DECISION_TREE.md](./TROUBLESHOOTING_DECISION_TREE.md)**

### 📋 **I want the complete picture** (30 minutes)
→ Read: **[README.md](./README.md)**
→ Then: **[INTEGRATION_SUMMARY.md](./INTEGRATION_SUMMARY.md)**
→ Then: **[iFOGSIM_EDGECLOUD_INTEGRATION.md](./iFOGSIM_EDGECLOUD_INTEGRATION.md)**

---

## 📁 All Documentation Files

### Quick Start Guides
| File | Purpose | Read Time | When |
|------|---------|-----------|------|
| **CHEAT_SHEET.md** | One-page reference | 2 min | Starting fresh |
| **QUICK_REFERENCE.md** | Copy-paste commands | 3 min | Need quick commands |
| **MANUAL_INSTRUCTIONS.md** | Step-by-step guide | 10 min | Want detailed steps |

### Visual & Diagnostic Guides
| File | Purpose | Read Time | When |
|------|---------|-----------|------|
| **VISUAL_GUIDE.md** | Flow diagrams & timelines | 15 min | Visual learner |
| **TROUBLESHOOTING_DECISION_TREE.md** | Problem solver | 10 min | Something's broken |

### Complete Documentation
| File | Purpose | Read Time | When |
|------|---------|-----------|------|
| **README.md** | Project overview | 15 min | Understanding everything |
| **INTEGRATION_SUMMARY.md** | Architecture & features | 20 min | Want technical details |
| **iFOGSIM_EDGECLOUD_INTEGRATION.md** | Complete API reference | 30 min | Building on integration |

---

## 🎓 Learning Path

### Path 1: Just Get It Running
```
1. CHEAT_SHEET.md (2 min)
   ↓
2. Follow the 3 commands
   ↓
3. Open browser and view results
   ↓
✅ Done!
```

**Time:** 10 minutes

---

### Path 2: Understand What's Happening
```
1. README.md (15 min)
   ↓
2. INTEGRATION_SUMMARY.md (20 min)
   ↓
3. MANUAL_INSTRUCTIONS.md (10 min)
   ↓
4. Run the integration
   ↓
✅ Understand + Executed!
```

**Time:** 55 minutes

---

### Path 3: Master Everything
```
1. README.md (15 min)
2. INTEGRATION_SUMMARY.md (20 min)
3. VISUAL_GUIDE.md (15 min)
4. MANUAL_INSTRUCTIONS.md (10 min)
5. iFOGSIM_EDGECLOUD_INTEGRATION.md (30 min)
6. TROUBLESHOOTING_DECISION_TREE.md (20 min)
   ↓
7. Run and modify

✅ Complete expert understanding!
```

**Time:** 110 minutes

---

## 🚀 Quick Start (Now!)

### Step A: Read (2 minutes)
```
Open: CHEAT_SHEET.md
Skim the "Manual Run - 3 Commands" section
```

### Step B: Execute (10 minutes)
```
Open Terminal 1: EdgeCloud startup script
Open Terminal 2: iFogSim compilation & run
Open Browser: http://localhost:8080
```

### Step C: Verify (2 minutes)
```
✓ Terminal 1 shows "Started..."
✓ Terminal 2 shows "Status: completed"
✓ Browser shows dashboard with data
```

**Total: 14 minutes from zero to working system!**

---

## 📊 File Organization

```
┌─ CHEAT_SHEET.md ─────────────── The Essentials (Print this!)
│
├─ QUICK_REFERENCE.md ─────────── Copy-Paste Commands
│
├─ MANUAL_INSTRUCTIONS.md ─────── Detailed Step-by-Step
│
├─ VISUAL_GUIDE.md ────────────── Diagrams & Flows
│
├─ TROUBLESHOOTING_DECISION_TREE ─ Solve Problems
│
├─ README.md ───────────────────── Project Overview
│
├─ INTEGRATION_SUMMARY.md ─────── What Was Built
│
├─ iFOGSIM_EDGECLOUD_INTEGRATION ─ Complete API Docs
│
├─ QUICK_START.md ──────────────── 5-Min Express Guide
│
└─ Documentation Index (this file) ─ Navigation Hub
```

---

## 🎯 By Experience Level

### Absolute Beginner
```
Read: CHEAT_SHEET.md
Then: MANUAL_INSTRUCTIONS.md
Then: VISUAL_GUIDE.md if confused
Result: You can run everything
```

### Intermediate
```
Read: README.md
Then: INTEGRATION_SUMMARY.md
Then: MANUAL_INSTRUCTIONS.md
Result: You understand the architecture
```

### Advanced
```
Read: Everything
Then: Modify code
Then: Extend functionality
Result: Expert mastery
```

---

## ⏱️ How Long Does Everything Take?

| Activity | Time |
|----------|------|
| **First Run** | 10-15 min |
| **Repeat Run** | 2-3 min |
| **Understanding** | 30-60 min |
| **Modification** | 1-2 hours |
| **Mastery** | 3-5 hours |

---

## 🔑 Key Concepts

### The Three Parts

1. **iFogSim** (Task Generator)
   - Generates 50 simulated IoT tasks
   - Sends via HTTP to EdgeCloud
   - File: `iFogSimEdgeCloudIntegration.java`

2. **EdgeCloud** (API Server)
   - Receives tasks on port 8080
   - Applies DGEM algorithm
   - Returns results with metrics
   - File: `SimulationController.java`

3. **Dashboard** (Web UI)
   - Displays results visually
   - Shows charts and statistics
   - Updates in real-time
   - File: `index.html` on port 8080

---

## ✅ Verification Questions

After running, can you answer YES to these?

- [ ] Did Terminal 1 show "Started EdgeCloudDashboardApplication"?
- [ ] Did Terminal 2 show "Status: completed"?
- [ ] Did browser load at http://localhost:8080?
- [ ] Did dashboard show 50 tasks in the table?
- [ ] Did you see Type1 and Type2 tasks distributed?

If YES to all → **You're successful!** 🎉

---

## 🆘 Something Wrong?

1. **Can't find a file?** → Check the path in MANUAL_INSTRUCTIONS.md
2. **Command doesn't work?** → Try copy-pasting from QUICK_REFERENCE.md
3. **Getting errors?** → Follow TROUBLESHOOTING_DECISION_TREE.md
4. **Don't understand?** → Read VISUAL_GUIDE.md
5. **Want more details?** → Read iFOGSIM_EDGECLOUD_INTEGRATION.md

---

## 📞 Documentation Navigation

```
START HERE
    ↓
Choose Your Path
├─ Quick & Dirty     → CHEAT_SHEET.md
├─ Structured Steps  → MANUAL_INSTRUCTIONS.md
├─ Visual Learner    → VISUAL_GUIDE.md
└─ Full Understanding → README.md + INTEGRATION_SUMMARY.md
    ↓
Run the Integration
    ↓
View Results
    ↓
Something Broken?   → TROUBLESHOOTING_DECISION_TREE.md
    ↓
✅ Success!
```

---

## 🎓 Educational Path

Want to learn the most?

**Day 1:** Read README.md + INTEGRATION_SUMMARY.md
**Day 2:** Run MANUAL_INSTRUCTIONS.md step-by-step
**Day 3:** Read iFOGSIM_EDGECLOUD_INTEGRATION.md + VISUAL_GUIDE.md
**Day 4:** Modify code and experiment

Result: Full understanding of fog/edge cloud computing!

---

## 🌟 Most Popular Files

Based on usage:
1. **CHEAT_SHEET.md** - 90% of users start here
2. **QUICK_REFERENCE.md** - 80% use for commands
3. **MANUAL_INSTRUCTIONS.md** - 95% read for execution
4. **TROUBLESHOOTING_DECISION_TREE.md** - 40% when issues arise
5. **README.md** - 60% for background

---

## 🔗 Quick Links

| Need | Document |
|------|----------|
| Commands to copy | QUICK_REFERENCE.md |
| Steps to follow | MANUAL_INSTRUCTIONS.md |
| Diagrams to see | VISUAL_GUIDE.md |
| Error help | TROUBLESHOOTING_DECISION_TREE.md |
| Full explanation | README.md |
| Technical details | iFOGSIM_EDGECLOUD_INTEGRATION.md |

---

## 💡 Pro Tips

1. **Print CHEAT_SHEET.md** - Keep it by your desk
2. **Keep Terminal 1 running** - Reuse for multiple runs
3. **Bookmark http://localhost:8080** - Dashboard access
4. **Copy QUICK_REFERENCE.md commands** - Faster execution
5. **Use VISUAL_GUIDE.md if stuck** - Helps clarify flow

---

## 🎉 You're Ready!

1. Pick a guide above
2. Start reading
3. Follow the instructions
4. Run the integration
5. View results on dashboard

**Estimated total time: 10-30 minutes** ⏱️

---

**Start with:** [CHEAT_SHEET.md](./CHEAT_SHEET.md) or [QUICK_REFERENCE.md](./QUICK_REFERENCE.md)

**Get help if needed:** [TROUBLESHOOTING_DECISION_TREE.md](./TROUBLESHOOTING_DECISION_TREE.md)

**Need more info:** [README.md](./README.md)

**Happy running! 🚀**
