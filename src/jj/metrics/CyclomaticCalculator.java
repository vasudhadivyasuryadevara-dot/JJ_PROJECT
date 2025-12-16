package jj.metrics;

import java.util.List;

/**
 * Very simple cyclomatic complexity estimation:
 * starts at 1 and increments for occurrences of if/for/while/case/&&/||/catch
 */
public class CyclomaticCalculator {

    public static int calculate(List<String> lines) {
        if (lines == null) return 1;
        int cc = 1;
        for (String raw : lines) {
            if (raw == null) continue;
            String line = raw;
            // don't strip strings or comments precisely — this is a heuristic
            String norm = line.replaceAll("\"[^\"]*\"", "\"\""); // remove string contents for crude accuracy
            if (norm.contains(" if ") || norm.contains("if(")) cc++;
            if (norm.contains(" for ") || norm.contains("for(")) cc++;
            if (norm.contains(" while ") || norm.contains("while(")) cc++;
            if (norm.contains(" case ") || norm.contains("case ")) cc++;
            if (norm.contains(" catch ") || norm.contains("catch(")) cc++;
            if (norm.contains("&&")) cc++;
            if (norm.contains("||")) cc++;
        }
        return cc;
    }
}