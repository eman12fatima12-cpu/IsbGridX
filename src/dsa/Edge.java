package dsa;
public class Edge implements Comparable<Edge> {
    int u;
    int v;
    double weight;
    boolean closed;

    public Edge(int u, int v, double weight) {
        this.u = u;
        this.v = v;
        this.weight = weight;
        this.closed = false;
    }

    @Override
    public int compareTo(Edge other) {
        return Double.compare(this.weight, other.weight);
    }
}