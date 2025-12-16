package jj.metrics;

import jj.source.JavaSourceFile;

import java.util.List;

/**
 * Combines different metric calculators into one place.
 */
public class MetricCalculator {

    public Metrics calculate(JavaSourceFile src) throws Exception {
        List<String> lines = src.getLines();
        int[] counts = LineCounter.count(lines); // [loc, comments]
        int cc = CyclomaticCalculator.calculate(lines);
        return new Metrics(counts[0], counts[1], cc);
    }
}