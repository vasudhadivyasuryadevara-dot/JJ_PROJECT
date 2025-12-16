package jj.main; 
import jj.scanner.CodeScanner;
import jj.source.JavaSourceFile;
import jj.metrics.MetricCalculator;
import jj.metrics.Metrics;
import java.io.File;
import java.io.PrintWriter;
import java.nio.file.Files;
import jj.exceptions.InvalidSourceException;
import jj.exceptions.PermissionDeniedException;
import java.util.*;
public class CodeMetricsReporter {

    private final Map<File, Metrics> results = new LinkedHashMap<File, Metrics>();

    public static void main(String[] args) throws Exception {
        if (args == null || args.length < 2) {
            System.out.println("Usage: <ScanDir|Summarize|Export> <directory>");//controller complexity
            return;
        }
        String command = args[0];

        File dir = new File(args[1]);

        if (!dir.isDirectory()) {
            System.out.println("Invalid directory: " + dir.getPath());
            return;
        }

        CodeMetricsReporter app = new CodeMetricsReporter();
        app.scanDirectory(dir);


        if ("ScanDir".equals(command)) {
            app.printPerFile();
        } else if ("Summarize".equals(command)) {
            app.printSummary();
        } else if ("Export".equals(command)) {
            app.exportFiles();
        } else {
            System.out.println("Unknown command: " + command);
        }
    }



    private void scanDirectory(File dir) throws Exception {
        CodeScanner scanner = new CodeScanner();
        List<JavaSourceFile> sources = scanner.scan(dir);
        MetricCalculator calculator = new MetricCalculator();

        for (JavaSourceFile src : sources) {
            Metrics m = calculator.calculate(src);
            results.put(src.getFile(), m);
        }
    }



    private void printPerFile() {
        for (File f : results.keySet()) {
            Metrics m = results.get(f);
            System.out.printf("%s | LOC=%d | CC=%d | Comment%%=%.2f%n",
                    f.getName(), m.getLoc(), m.getCc(), m.getCommentPercent());
        }
    }


    private void printSummary() {
        int totalLOC = 0, totalCC = 0, totalComments = 0;
        for (Metrics m : results.values()) {
            totalLOC += m.getLoc();
            totalCC += m.getCc();
            totalComments += m.getComments();
        }

        System.out.println("---- SUMMARY ----");
        System.out.println("Total Files: " + results.size());
        System.out.println("Total LOC: " + totalLOC);
        System.out.println("Total CC: " + totalCC);
        System.out.printf("Overall Comment%%: %.2f%n",
                (totalLOC == 0 ? 0 : (totalComments * 100.0 / totalLOC)));
    }


    private void exportFiles() throws Exception {
        // ensure output directory exists
        File outDir = new File("output");
        if (!outDir.exists()) outDir.mkdirs();

        // metrics.csv
        File csvFile = new File(outDir, "metrics.csv");
        try (PrintWriter csv = new PrintWriter(csvFile, "UTF-8")) {
            csv.println("File,LOC,CC,Comment%");
            for (File f : results.keySet()) {
                Metrics m = results.get(f);
                csv.printf("%s,%d,%d,%.2f%n",
                        f.getName(), m.getLoc(), m.getCc(), m.getCommentPercent());
            }
        }

        // hotspots.txt - top 3 by CC
        List<Map.Entry<File, Metrics>> entries = new ArrayList<Map.Entry<File, Metrics>>(results.entrySet());
        Collections.sort(entries, new Comparator<Map.Entry<File, Metrics>>() {
            public int compare(Map.Entry<File, Metrics> a, Map.Entry<File, Metrics> b) {
                return b.getValue().getCc() - a.getValue().getCc();
            }
        });

        File hotFile = new File(outDir, "hotspots.txt");
        try (PrintWriter hot = new PrintWriter(hotFile, "UTF-8")) {
            int limit = Math.min(3, entries.size());
            for (int i = 0; i < limit; i++) {
                Map.Entry<File, Metrics> e = entries.get(i);
                hot.println(e.getKey().getName() + " -> CC=" + e.getValue().getCc());
            }
        }

        System.out.println("Exported " + csvFile.getPath() + " and " + hotFile.getPath());
    }
}