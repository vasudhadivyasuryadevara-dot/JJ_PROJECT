package jj.scanner;

import jj.source.JavaSourceFile;
import jj.source.SourceFile;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Scans a directory tree for .java files and returns JavaSourceFile objects.
 */
public class CodeScanner {

    public List<JavaSourceFile> scan(File root) throws Exception {
        List<JavaSourceFile> results = new ArrayList<JavaSourceFile>();
        scanRecursive(root, results);
        return results;
    }

    private void scanRecursive(File dir, List<JavaSourceFile> results) throws Exception {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) {
                scanRecursive(f, results);
            } else if (f.getName().endsWith(".java")) {
                results.add(new JavaSourceFile(f));
            }
        }
    }
}