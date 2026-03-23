package Lab3_202410101200059;

import java.util.*;

public class Graph {

    private final int vertices;
    private final Map<Integer, List<Integer>> adj;

    // Constructor
    public Graph(int vertices) {
        if (vertices <= 0) {
            throw new IllegalArgumentException("Vertices must be positive");
        }

        this.vertices = vertices;
        this.adj = new HashMap<>();

        // Initialize adjacency list
        for (int i = 1; i <= vertices; i++) {
            adj.put(i, new ArrayList<>());
        }
    }

    // Add edge (directed)
    public void addEdge(int src, int dest) {
        validate(src);
        validate(dest);
        adj.get(src).add(dest);
    }

    // Add undirected edge (optional)
    public void addUndirectedEdge(int u, int v) {
        addEdge(u, v);
        addEdge(v, u);
    }

    // Get neighbours
    public List<Integer> getNeighbours(int v) {
        validate(v);
        return adj.get(v);
    }

    // Validate vertex
    private void validate(int v) {
        if (v < 1 || v > vertices) {
            throw new IllegalArgumentException("Invalid vertex: " + v);
        }
    }

    // Getter
    public int getVertices() {
        return vertices;
    }

    // Print graph (debug)
    public void printGraph() {
        for (int v = 1; v <= vertices; v++) {
            System.out.println(v + " -> " + adj.get(v));
        }
    }
}