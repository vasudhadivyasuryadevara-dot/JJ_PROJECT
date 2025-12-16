# CodeMetricsReporter

Project layout
- src/jj/main/CodeMetricsReporter.java
- src/jj/scanner/CodeScanner.java
- src/jj/metrics/*.java
- src/jj/source/*.java
- output/ (created by Export command)

Build & run (command line)
1. From project root (the folder that contains `src`), compile:
   - Windows / PowerShell:
     javac -d out\classes src\jj\main\*.java src\jj\scanner\*.java src\jj\metrics\*.java src\jj\source\*.java
   - Unix / macOS:
     javac -d out/classes src/jj/main/*.java src/jj/scanner/*.java src/jj/metrics/*.java src/jj/source/*.java

2. Run (examples)
   - ScanDir (prints per-file metrics):
     java -cp out\classes jj.main.CodeMetricsReporter ScanDir src
   - Summarize:
     java -cp out\classes jj.main.CodeMetricsReporter Summarize src
   - Export (writes output/metrics.csv, output/hotspots.txt):
     java -cp out\classes jj.main.CodeMetricsReporter Export src

Notes
- The `src` argument above is the directory to scan; you can pass any directory path.
- Make sure the package names (jj.*) match the folder layout in `src/jj/...`.
- The Export command will create an `output` directory in the project root and place `metrics.csv` and `hotspots.txt` there.

VS Code
- Use the included `.vscode/launch.json` to run the three modes from Run & Debug.
- Or configure a tasks.json to run the compile step automatically before running.