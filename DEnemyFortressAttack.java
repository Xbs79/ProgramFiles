/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *第四步，找出到达曹操营地的路径
 * @author 许毕圣
 */
import java.util.List;
import java.util.Scanner;
import java.util.Map;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.HashMap;
import java.util.Queue;
import java.util.Collections;
public class DEnemyFortressAttack {
    // 邻接表存储图
    private static Map<Integer, List<Integer>> adj = new HashMap<>();
    private static List<List<Integer>> allPaths = new ArrayList<>();

    public static void main(String[] args) {
        // 1. 初始化图的邻接关系
        initGraph();

        Scanner sc = new Scanner(System.in);
        System.out.print("Enter the base camp for the enemy base camp: ");
        int target = sc.nextInt();

        // 2. BFS找所有路径
        bfsFindAllPaths(1, target);

        // 3. 输出结果
        System.out.println("Best path:");
        if (allPaths.isEmpty()) {
            System.out.println("No path found.");
        } else {
            for (List<Integer> path : allPaths) {
                printPath(path);
            }
        }
    }

    // 初始化邻接表
    private static void initGraph() {
        // 节点1的邻居
        adj.put(1, Arrays.asList(2, 3, 6, 10));
        // 节点2的邻居
        adj.put(2, Arrays.asList(1, 4));
        // 节点3的邻居（包含单向边3→7）
        adj.put(3, Arrays.asList(1, 4, 7));
        // 节点4的邻居
        adj.put(4, Arrays.asList(2, 3, 5));
        // 节点5的邻居
        adj.put(5, Arrays.asList(4, 6, 7));
        // 节点6的邻居
        adj.put(6, Arrays.asList(1, 5, 7, 8));
        // 节点7的邻居（注意：3→7是单向，所以7不能直接回3）
        adj.put(7, Arrays.asList(5, 6, 8, 9));
        // 节点8的邻居
        adj.put(8, Arrays.asList(6, 7, 9, 10));
        // 节点9的邻居
        adj.put(9, Arrays.asList(7, 8));
        // 节点10的邻居
        adj.put(10, Arrays.asList(1, 8));
    }

    // BFS找所有从start到target的路径
    private static void bfsFindAllPaths(int start, int target) {
        // 队列：存储路径（List<Integer>）
        Queue<List<Integer>> queue = new LinkedList<>();
        // 初始路径：只包含起点
        queue.add(new ArrayList<>(Collections.singletonList(start)));

        while (!queue.isEmpty()) {
            List<Integer> currentPath = queue.poll();
            int lastNode = currentPath.get(currentPath.size() - 1);

            // 遍历lastNode的所有邻居
            for (int neighbor : adj.get(lastNode)) {
                // 避免路径中重复节点（防止循环）
                if (!currentPath.contains(neighbor)) {
                    List<Integer> newPath = new ArrayList<>(currentPath);
                    newPath.add(neighbor);

                    if (neighbor == target) {
                        // 到达目标，加入结果集
                        allPaths.add(newPath);
                    } else {
                        // 未到达目标，加入队列继续搜索
                        queue.add(newPath);
                    }
                }
            }
        }
    }

    // 按题目格式输出路径（如1->3->7）
    private static void printPath(List<Integer> path) {
        for (int i = 0; i < path.size(); i++) {
            if (i > 0) System.out.print("->");
            System.out.print(path.get(i));
        }
        System.out.println();
    }
}