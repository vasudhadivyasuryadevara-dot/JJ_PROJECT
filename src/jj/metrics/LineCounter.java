package jj.metrics;

import java.util.List;

/**
 * Counts lines of code and single-line comments.
 * Returns int[] {loc, comments}
 */
public class LineCounter {

    public static int[] count(List<String> lines) {
        int loc = 0;
        int comments = 0;
        if (lines == null) return new int[]{0, 0};

        boolean inBlockComment = false;
        for (String raw : lines) {
            if (raw == null) continue;
            String line = raw.trim();
            if (line.isEmpty()) continue;

            // handle block comments /* ... */
            if (inBlockComment) {
                comments++;
                if (line.contains("*/")) {
                    inBlockComment = false;
                }
                continue;
            }

            if (line.startsWith("//")) {
                comments++;
                continue;
            }

            if (line.startsWith("/*")) {
                comments++;
                if (!line.contains("*/")) {
                    inBlockComment = true;
                }
                continue;
            }

            // not a comment-only line => considered code
            loc++;
        }
        return new int[]{loc, comments};
    }
}