package jj.source;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

/**
 * Concrete Java source file wrapper.
 */
public class JavaSourceFile implements SourceFile {

    private final File file;
    private List<String> cachedLines = null;

    public JavaSourceFile(File file) {
        this.file = file;
    }

    public File getFile() {
        return file;
    }

    public String getName() {
        return file.getName();
    }

    public List<String> getLines() throws Exception {
        if (cachedLines == null) {
            cachedLines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
        }
        return cachedLines;
    }
}