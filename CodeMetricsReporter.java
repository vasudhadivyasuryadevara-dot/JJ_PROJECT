1package JJ;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class CodeMetricsReporter {

    static Map<File, Metrics> results = new LinkedHashMap<File, Metrics>();

    public static void main(String[] args) throws Exception {

        if (args == null || args.length < 2) {
            System.out.println("Usage: <ScanDir|Summarize|Export> <directory>");
            return;
        }

        String command = args[0];
        File dir = new File(args[1]);

        if (!dir.isDirectory()) {
            System.out.println("Invalid directory: " + dir.getPath());
            return;
        }

        scanDirectory(dir);

        if ("ScanDir".equals(command)) {
            printPerFile();
        } else if ("Summarize".equals(command)) {
            printSummary();
        } else if ("Export".equals(command)) {
            exportFiles();
        } else {
            System.out.println("Unknown command: " + command);
        }
    }

    static void scanDirectory(File dir) throws Exception {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File file : files) {
            if (file.isDirectory()) scanDirectory(file);
            else if (file.getName().endsWith(".java"))
                analyzeFile(file);
        }
    }

    static void analyzeFile(File file) throws Exception {
        int loc = 0, comments = 0, cc = 1;

        List<String> lines = Files.readAllLines(file.toPath());
        for (String rawLine : lines) {
            if (rawLine == null) continue;
            String line = rawLine.trim();
            if (line.isEmpty()) continue;

            if (line.startsWith("//")) comments++;
            else loc++;

            if (line.contains(" if ") || line.contains("if(") ||
                line.contains(" for ") || line.contains("for(") ||
                line.contains(" while ") || line.contains("while("))
                cc++;
        }

        results.put(file, new Metrics(loc, comments, cc));
    }

    /* -------- COMMANDS -------- */

    static void printPerFile() {
        for (File f : results.keySet()) {
            Metrics m = results.get(f);
            System.out.println(f.getName() + " | LOC=" + m.loc +
                    " | CC=" + m.cc + " | Comment%=" + m.commentPercent());
        }
    }

    static void printSummary() {
        int totalLOC = 0, totalCC = 0, totalComments = 0;

        for (Metrics m : results.values()) {
            totalLOC += m.loc;
            totalCC += m.cc;
            totalComments += m.comments;
        }

        System.out.println("---- SUMMARY ----");
        System.out.println("Total Files: " + results.size());
        System.out.println("Total LOC: " + totalLOC);
        System.out.println("Total CC: " + totalCC);
        System.out.println("Overall Comment%: " +
                (totalLOC == 0 ? 0 : (totalComments * 100.0 / totalLOC)));
    }

    static void exportFiles() throws Exception {

        // metrics.csv
        PrintWriter csv = new PrintWriter("metrics.csv");
        csv.println("File,LOC,CC,Comment%");
        for (File f : results.keySet()) {
            Metrics m = results.get(f);
            csv.println(f.getName() + "," + m.loc + "," + m.cc + "," + m.commentPercent());
        }
        csv.close();

        // hotspots.txt - top 3 by CC (no streams so works on older Java)
        List<Map.Entry<File, Metrics>> entries = new ArrayList<Map.Entry<File, Metrics>>(results.entrySet());
        Collections.sort(entries, new Comparator<Map.Entry<File, Metrics>>() {
            public int compare(Map.Entry<File, Metrics> a, Map.Entry<File, Metrics> b) {
                return b.getValue().cc - a.getValue().cc;
            }
        });

        PrintWriter hot = new PrintWriter("hotspots.txt");
        int limit = Math.min(3, entries.size());
        for (int i = 0; i < limit; i++) {
            Map.Entry<File, Metrics> e = entries.get(i);
            hot.println(e.getKey().getName() + " -> CC=" + e.getValue().cc);
        }
        hot.close();

        System.out.println("Exported metrics.csv and hotspots.txt");
    }
}