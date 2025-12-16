package jj.metrics;

/**
 * Simple metrics holder.
 */
public class Metrics {
    private final int loc;
    private final int comments;
    private final int cc;

    public Metrics(int loc, int comments, int cc) {
        this.loc = loc;
        this.comments = comments;
        this.cc = cc;
    }

    public int getLoc() {
        return loc;
    }

    public int getComments() {
        return comments;
    }

    public int getCc() {
        return cc;
    }

    public double getCommentPercent() {
        return loc == 0 ? 0 : (comments * 100.0 / loc);
    }
}