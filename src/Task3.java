import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class Task3 {
    /** Модель ребра сети и его вес. */
    private static class Cable implements Comparable<Cable> {
        final int a;
        final int b;
        final long weight;

        Cable(int a, int b, long weight) {
            this.a = a;
            this.b = b;
            this.weight = weight;
        }

        @Override
        public int compareTo(Cable other) {
            return Long.compare(weight, other.weight);
        }
    }

    /** Модель сети: число узлов и кабели между ними. */
    private static class CableGraph {
        private final int vertexCount;
        private final List<Cable> cables = new ArrayList<>();

        CableGraph(int vertexCount) {
            this.vertexCount = vertexCount;
        }

        void addCable(int a, int b, long weight) {
            cables.add(new Cable(a, b, weight));
        }

        int vertexCount() { return vertexCount; }
        List<Cable> cables() { return Collections.unmodifiableList(cables); }
    }

    /** Находит компоненты связности и объединяет их. Это помощник Краскала. */
    private static class DisjointSet {
        private final int[] parent;
        private final int[] size;

        DisjointSet(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int vertex) {
            if (parent[vertex] != vertex) parent[vertex] = find(parent[vertex]);
            return parent[vertex];
        }

        boolean connect(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA == rootB) return false;
            if (size[rootA] < size[rootB]) {
                int temp = rootA;
                rootA = rootB;
                rootB = temp;
            }
            parent[rootB] = rootA;
            size[rootA] += size[rootB];
            return true;
        }
    }

    /** Алгоритм Краскала: выбирает лёгкие кабели, не создавая цикл. */
    private static class Kruskal {
        private final CableGraph graph;

        Kruskal(CableGraph graph) {
            this.graph = graph;
        }

        MstResult findMinimumSpanningTree() {
            List<Cable> sortedCables = new ArrayList<>(graph.cables());
            Collections.sort(sortedCables);
            DisjointSet components = new DisjointSet(graph.vertexCount());
            int selectedCount = 0;
            long maximumSelectedWeight = Long.MIN_VALUE;

            for (Cable cable : sortedCables) {
                if (components.connect(cable.a, cable.b)) {
                    selectedCount++;
                    maximumSelectedWeight = Math.max(maximumSelectedWeight, cable.weight);
                    if (selectedCount == graph.vertexCount() - 1) break;
                }
            }
            boolean connected = selectedCount == graph.vertexCount() - 1;
            long resultWeight = graph.vertexCount() <= 1 ? 0 : maximumSelectedWeight;
            return new MstResult(connected, resultWeight, selectedCount);
        }
    }

    /** Результат алгоритма отдельно от самого графа. */
    private static class MstResult {
        final boolean connected;
        final long maximumSelectedWeight;
        final int selectedCount;

        MstResult(boolean connected, long maximumSelectedWeight, int selectedCount) {
            this.connected = connected;
            this.maximumSelectedWeight = maximumSelectedWeight;
            this.selectedCount = selectedCount;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) return;
        int n = scanner.nextInt();
        int m = scanner.nextInt();
        CableGraph graph = new CableGraph(n);
        for (int i = 0; i < m; i++) {
            graph.addCable(scanner.nextInt(), scanner.nextInt(), scanner.nextLong());
        }

        MstResult result = new Kruskal(graph).findMinimumSpanningTree();
        if (result.connected) System.out.println("maxSelected=" + result.maximumSelectedWeight);
        else System.out.println("NO MST");
    }
}
