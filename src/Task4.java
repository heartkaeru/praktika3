import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Scanner;

public class Task4 {
    /** Модель направленного графа зависимостей между пакетами. */
    private static class DependencyGraph {
        private final List<List<Integer>> packages;
        private final int[] dependencyCount;

        DependencyGraph(int packageCount) {
            packages = new ArrayList<>();
            dependencyCount = new int[packageCount];
            for (int i = 0; i < packageCount; i++) packages.add(new ArrayList<>());
        }

        int packageCount() { return packages.size(); }

        void addDependency(int dependency, int packageId) {
            packages.get(dependency).add(packageId);
            dependencyCount[packageId]++;
        }

        List<Integer> packagesUnlockedBy(int dependency) {
            return packages.get(dependency);
        }

        int[] copyDependencyCounts() {
            return dependencyCount.clone();
        }
    }

    /** Алгоритм Кана строит порядок установки по модели DependencyGraph. */
    private static class TopologicalSorter {
        private final DependencyGraph graph;

        TopologicalSorter(DependencyGraph graph) {
            this.graph = graph;
        }

        SortResult sort() {
            int[] remainingDependencies = graph.copyDependencyCounts();
            Queue<Integer> ready = new ArrayDeque<>();
            for (int packageId = 0; packageId < graph.packageCount(); packageId++) {
                if (remainingDependencies[packageId] == 0) ready.add(packageId);
            }

            List<Integer> order = new ArrayList<>();
            while (!ready.isEmpty()) {
                int installed = ready.remove();
                order.add(installed);
                for (int unlocked : graph.packagesUnlockedBy(installed)) {
                    remainingDependencies[unlocked]--;
                    if (remainingDependencies[unlocked] == 0) ready.add(unlocked);
                }
            }
            return new SortResult(order, order.size() == graph.packageCount());
        }
    }

    /** Результат: найденный порядок и признак, что он включает все пакеты. */
    private static class SortResult {
        final List<Integer> order;
        final boolean possible;

        SortResult(List<Integer> order, boolean possible) {
            this.order = order;
            this.possible = possible;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) return;
        int n = scanner.nextInt();
        int m = scanner.nextInt();
        DependencyGraph graph = new DependencyGraph(n);
        for (int i = 0; i < m; i++) {
            int dependency = scanner.nextInt();
            int packageId = scanner.nextInt();
            graph.addDependency(dependency, packageId);
        }

        SortResult result = new TopologicalSorter(graph).sort();
        if (!result.possible) {
            System.out.println("CYCLE");
        } else {
            StringBuilder output = new StringBuilder();
            for (int i = 0; i < result.order.size(); i++) {
                if (i > 0) output.append(' ');
                output.append(result.order.get(i));
            }
            System.out.println(output);
        }
    }
}
