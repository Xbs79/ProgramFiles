/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *第五步，粮草搜寻
 * @author 许毕圣
 */
    
import java.util.*;

public class EFoodHarvesting {
    private static boolean[][] graph = new boolean[11][11];
    private static List<Integer> resultPath = new ArrayList<>();
    private static boolean found = false;
    // 永久必经节点8
    private static final int MUST_NODE = 8;

    public static void main(String[] args) {
        initGraph();
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter node without food: ");
        int noFoodNode = scanner.nextInt();
        scanner.close();

        // 1. 收集所有有粮食的节点（排除输入的无粮节点）
        Set<Integer> foodNodes = new HashSet<>();
        for (int i = 1; i <= 10; i++) {
            if (i != noFoodNode) {
                foodNodes.add(i);
            }
        }
        // 2. 强制加入必经节点8，无视是否无粮
        Set<Integer> needVisit = new HashSet<>(foodNodes);
        needVisit.add(MUST_NODE);
        int targetNodeCount = needVisit.size();

        // 调试打印
        System.out.println("=== Debug Info ===");
        System.out.println("Nodes with food: " + foodNodes);
        System.out.println("Nodes must pass (food + mandatory 8): " + needVisit);
        System.out.println("Total nodes to travel: " + targetNodeCount);
        System.out.println("==================\n");

        boolean[] visited = new boolean[11];
        List<Integer> currentPath = new ArrayList<>();
        currentPath.add(1);
        visited[1] = true;

        dfsSearch(1, targetNodeCount, visited, currentPath, noFoodNode);

        // 按题目格式输出
        System.out.println("Path:");
        if (!resultPath.isEmpty()) {
            StringBuilder pathStr = new StringBuilder("<");
            for (int i = 0; i < resultPath.size(); i++) {
                pathStr.append(resultPath.get(i));
                if (i != resultPath.size() - 1) {
                    pathStr.append(" → ");
                }
            }
            pathStr.append(">");
            System.out.println(pathStr);
        } else {
            System.out.println("No valid path exists!");
        }
    }

    /**
     * DFS回溯搜索闭环路径
     */
    private static void dfsSearch(int curr, int targetSize, boolean[] visited, List<Integer> path, int banNode) {
        if (found) return;
        // 走完所有目标节点，且当前节点能连通起点1，形成闭环
        if (path.size() == targetSize) {
            if (graph[curr][1]) {
                resultPath = new ArrayList<>(path);
                resultPath.add(1);
                found = true;
            }
            return;
        }

        for (int next = 1; next <= 10; next++) {
            // 禁止规则：只有无粮节点且不是8才不能走
            boolean isForbidden = (next == banNode) && (next != MUST_NODE);
            // graph[curr][next]保证只能走原图相连节点，不会跳跃
            if (graph[curr][next] && !visited[next] && !isForbidden) {
                visited[next] = true;
                path.add(next);

                dfsSearch(next, targetSize, visited, path, banNode);

                // 回溯撤销
                path.remove(path.size() - 1);
                visited[next] = false;
            }
        }
    }

    /**
     * 严格按照你提供的图初始化所有双向连线
     */
    private static void initGraph() {
        // 1连接：2、3、6、10、7（原图左上角长线1-7）
        addEdge(1, 2);
        addEdge(1, 3);
        addEdge(1, 6);
        addEdge(1, 10);
        addEdge(1, 7);

        // 2连接：1、4
        addEdge(2, 4);

        // 3连接：1、4、7（顶部长线3-7）
        addEdge(3, 4);
        addEdge(3, 7);

        // 4连接：2、3、5
        addEdge(4, 5);

        // 5连接：4、6、7
        addEdge(5, 6);
        addEdge(5, 7);

        // 6连接：1、5、7、8
        addEdge(6, 7);
        addEdge(6, 8);

        // 7连接：1、3、5、6、8、9
        addEdge(7, 8);
        addEdge(7, 9);

        // 8连接：6、7、9、10
        addEdge(8, 9);
        addEdge(8, 10);

        // 9连接：7、8、10
        addEdge(9, 10);

        // 10连接：1、8、9
    }

    private static void addEdge(int u, int v) {
        graph[u][v] = true;
        graph[v][u] = true;
    }
}