package jj.source;

import java.io.File;
import java.util.List;

/**
 * Abstraction for a source file.
 */
public interface SourceFile {
    File getFile();
    String getName();
    List<String> getLines() throws Exception;
}