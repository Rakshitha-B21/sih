# HOW TO RUN THE EXAM STRESS ANALYZER

## 🌐 New: Open the Web UI (HTML/CSS/JS Only)
- Go to `web/index.html` and open it in your browser (no build, no server required).
- Everything runs client-side; Java code stays unchanged.
- The UI mirrors the Java stress algorithm for quick visualization. History is stored in your browser only.

### Connect Web UI to Java (API Mode)
- Start the built-in Java server to connect the UI with the Java logic and CSV persistence.
- 1) Compile if needed: `javac *.java`
- 2) Run the server: `java WebServer`
- 3) Open: http://localhost:8081/ (default). If 8081 is busy, the server auto-tries the next free port; the console prints the actual URL.
- You can override the port with: `java -Dport=9090 WebServer`
- When opened via the server, the UI auto-detects the backend and calls `/analyze` to compute with `StressCalculator` and save to `stress_reports.csv`.
- Endpoint summary: `GET /health`, `POST /analyze`, `GET /history?roll=RN`.




## ✅ OPTION 1: Console Version (Simple - No Setup Required)

### Windows:
1. **Double-click** `run_console.bat`
   
   OR
   
2. Open Command Prompt/PowerShell in the project folder and run:
   ```bash
   java StressAnalyzer
   ```

### Linux/Mac:
```bash
java StressAnalyzer
```

---

## 🎨 OPTION 2: Beautiful GUI Version (Recommended)

### Prerequisites:
You need to install **JavaFX SDK** first.

### Step 1: Install JavaFX

#### Method A - Download JavaFX:
1. Go to https://gluonhq.com/products/javafx/
2. Download JavaFX SDK for your OS (Windows/Mac/Linux)
3. Extract to: `C:\Program Files\Java\javafx-sdk-21\` (Windows)
   or `/usr/lib/javafx-sdk-21/` (Linux)

#### Method B - Using Package Manager (Linux):
```bash
sudo apt-get install openjfx
```

### Step 2: Run the GUI

#### Windows:
**Double-click** `run_gui.bat`

OR manually:
```cmd
java --module-path "C:\Program Files\Java\javafx-sdk-21\lib" --add-modules javafx.controls,javafx.fxml StressAnalyzerGUI
```

#### Linux/Mac:
```bash
java --module-path /path/to/javafx-sdk-21/lib --add-modules javafx.controls,javafx.fxml StressAnalyzerGUI
```

---

## 📋 COMPILATION INSTRUCTIONS

### Console Version:
```bash
javac Student.java
javac StressReport.java
javac StressCalculator.java
javac StressAnalyzer.java
```

Or compile all at once:
```bash
javac *.java
```

### GUI Version:
```bash
javac --module-path "C:\Program Files\Java\javafx-sdk-21\lib" --add-modules javafx.controls,javafx.fxml StressAnalyzerGUI.java
```

---

## 🎯 QUICK START (If JavaFX is not installed)

**Use the Console Version:**
1. Open terminal in project folder
2. Run: `java StressAnalyzer`
3. Follow the interactive menu

The console version has ALL the same features:
- ✓ Stress analysis with sophisticated algorithm
- ✓ Personalized recommendations
- ✓ History tracking
- ✓ Trend analysis
- ✓ Beautiful formatted output

---

## 🎨 GUI VERSION FEATURES

If you install JavaFX, you'll get these additional visual features:

### 1. **Modern Dashboard**
   - Colorful gradient background (Purple/Blue)
   - Statistics cards with animations
   - Quick action buttons

### 2. **Beautiful Input Form**
   - Interactive sliders with real-time values
   - Styled text fields with focus effects
   - Color-coded sections

### 3. **Visual Results Display**
   - Large stress score with emoji indicators
   - Color-coded stress levels:
     - 🟢 GREEN = LOW stress
     - 🟠 ORANGE = MODERATE stress  
     - 🔴 RED = HIGH stress
     - 🔴 DARK RED = CRITICAL stress
   - Animated progress bars for each factor
   - Trigger and suggestion cards

### 4. **Interactive Charts**
   - Line charts showing stress trends over time
   - Statistical summaries (avg, min, max)
   - Color-coded data points

### 5. **Smooth Animations**
   - Fade transitions between screens
   - Hover effects on buttons
   - Scale animations on interactions

---

## 🖥️ GUI SCREENSHOTS (What You'll See)

### Home Screen:
```
┌─────────────────────────────────────────────┐
│  🎓 Stress Analyzer    │                    │
│  Student Wellness      │                    │
│  ─────────────────     │  Welcome Message   │
│  🏠 Home               │                    │
│  📊 New Analysis       │  Statistics Cards  │
│  📜 History            │                    │
│  📈 Trends             │  Quick Actions     │
│  ℹ️  About             │                    │
└─────────────────────────────────────────────┘
```

### Analysis Form:
- Name and Roll Number input fields
- Sliders for all parameters with emoji icons:
  - 💤 Sleep Hours
  - 📚 Number of Exams  
  - 📅 Days Left
  - 📖 Syllabus Completion
  - ⏰ Study Hours
  - 😰 Anxiety Level
  - ☕ Break Frequency

### Results Display:
- Large circular stress score display
- Color-coded stress level badge
- Factor breakdown with progress bars
- Trigger warnings (if any)
- Personalized suggestions list

---

## 🚀 RECOMMENDED WORKFLOW

### For Demonstration/Viva:
1. **Start with GUI** (if JavaFX installed) - More impressive visually
2. **Show Console Version** as backup - Proves core logic works

### For Development/Testing:
1. **Use Console Version** - Faster, no dependencies
2. **Test with GUI** - For visual validation

### For Submission:
- Include BOTH versions
- GUI shows advanced skills
- Console shows it works everywhere

---

## ❗ TROUBLESHOOTING

### Issue: "Module javafx.controls not found"
**Solution:** JavaFX is not installed. Use console version OR install JavaFX SDK.

### Issue: Console version works but GUI doesn't compile
**Solution:** This is normal. GUI requires JavaFX. Console version is fully functional.

### Issue: "Error: JavaFX runtime components are missing"
**Solution:** 
1. Check JavaFX path in command
2. Make sure you use `--module-path` and `--add-modules` flags
3. Verify JavaFX SDK is extracted correctly

### Issue: Batch file doesn't work
**Solution:**
1. Edit `run_gui.bat`
2. Change `JAVAFX_PATH` to your actual JavaFX location
3. Save and run again

---

## 📊 FEATURE COMPARISON

| Feature | Console | GUI |
|---------|---------|-----|
| Stress Analysis | ✓ | ✓ |
| Personalized Suggestions | ✓ | ✓ |
| History Tracking | ✓ | ✓ |
| Trend Analysis | ✓ | ✓ |
| File Storage | ✓ | ✓ |
| Visual Charts | ✗ | ✓ |
| Color Coding | ✗ | ✓ |
| Animations | ✗ | ✓ |
| Interactive Sliders | ✗ | ✓ |
| Modern UI | ✗ | ✓ |
| Easy Setup | ✓ | Needs JavaFX |

---

## 📝 SAMPLE USAGE

### Console Version Flow:
```
1. Run: java StressAnalyzer
2. Select option 1 (New Analysis)
3. Enter student details
4. View detailed report
5. Check history (option 2)
6. View trends (option 3)
```

### GUI Version Flow:
```
1. Run: run_gui.bat
2. Click "Start New Analysis" button
3. Fill form with sliders
4. Click "Analyze Stress Level"
5. View beautiful visual report
6. Navigate using sidebar menu
```

---

## 🎯 FOR ABL PROJECT EVALUATION

### What to Show Evaluators:

1. **Start with GUI (if available)**
   - More impressive visually
   - Shows advanced Java skills (JavaFX)
   - Modern interface design

2. **Explain Both Versions**
   - Console: Core functionality, universal compatibility
   - GUI: Enhanced user experience, visual analytics

3. **Demonstrate Features**
   - Run multiple analyses
   - Show trend charts
   - Explain color coding
   - Show trigger detection

4. **Explain Technical Skills**
   - JavaFX for GUI (advanced)
   - Core Java for logic (required)
   - File handling (both versions)
   - OOP principles (both versions)

---

## 💡 TIPS

1. **If JavaFX installation is complex**, just use console version
   - It's fully functional
   - All algorithms work the same
   - Easier to demonstrate logic

2. **GUI is a bonus**, not required
   - Core project is complete without it
   - GUI shows extra effort
   - Both versions use same core classes

3. **For viva questions**
   - Focus on algorithm explanation
   - GUI is just presentation layer
   - Core logic is in StressCalculator.java

---

## 📧 NEED HELP?

Check the files:
- `README.md` - Complete project documentation
- `SAMPLE_OUTPUT.md` - Expected outputs
- `StressCalculator.java` - Algorithm explanation in comments

---

**PROJECT STATUS: ✅ READY TO RUN**

Choose your preferred version and start analyzing stress levels!
