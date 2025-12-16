package JJ;

public class Metrics {
    public int loc;
    public int comments;
    public int cc;

    public Metrics(int l, int c, int cc) {
        this.loc = l;
        this.comments = c;
        this.cc = cc;
    }

    public double commentPercent() {
        return loc == 0 ? 0 : (comments * 100.0 / loc);
    }
}