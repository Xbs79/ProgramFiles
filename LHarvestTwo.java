/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *附加第四步，派遣将领夺回据点
 * @author 许毕圣
 */

import java.util.*;
import java.io.*;

public class LHarvestTwo {
    // 节点总数 1~10
    private static final int N_NODE = 10;
    // 邻接表
    private static List<List<Integer>> adj;
    // dist[i][j]：i到j最短路步数
    private static int[][] dist;
    // 据点守军数量 node1~node10
    private static final int[] soldier = {0, 0,9,8,5,3,6,8,3,5,6};
    // 三名将领战力
    static class General {
        String name;
        int strength;
        General(String n, int s) {
            name = n;
            strength = s;
        }
    }
    private static final General[] generals = {
            new General("Xu Sheng", 90),
            new General("Lu Meng", 70),
            new General("Xiao Qiao", 42)
    };

    // 最优解全局存储
    static class BestResult {
        int totalCost = Integer.MAX_VALUE;
        List<Integer> g1Nodes = new ArrayList<>();
        List<Integer> g2Nodes = new ArrayList<>();
        List<Integer> g3Nodes = new ArrayList<>();
        int cost1, cost2, cost3;
        List<Integer> path1, path2, path3;
    }
    private static BestResult best = new BestResult();

    public static void main(String[] args) {
        initGraph();
        preCalcAllShortest();
        // 枚举1~10节点分到3组，mask分组
        int[] nodes = {2,3,4,5,6,7,8,9,10}; // 1是公共起点，不分配
        dfsSplit(0, new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), nodes);
        printBestSimulation();
    }

    // 初始化图邻接
    private static void initGraph() {
        adj = new ArrayList<>();
        for(int i=0; i<=N_NODE; i++) adj.add(new ArrayList<>());
        // 邻接关系
        addEdge(1,2); addEdge(1,3); addEdge(1,6); addEdge(1,10);
        addEdge(2,4);
        addEdge(3,4); addEdge(3,7);
        addEdge(4,5);
        addEdge(5,6); addEdge(5,7);
        addEdge(6,7); addEdge(6,8);
        addEdge(7,9);
        addEdge(8,9); addEdge(8,10);
        addEdge(9,10);
    }
    private static void addEdge(int u, int v) {
        adj.get(u).add(v);
        adj.get(v).add(u);
    }

    // Dijkstra求单源最短路
    private static int dijkstra(int start, int end) {
        int[] d = new int[N_NODE+1];
        Arrays.fill(d, Integer.MAX_VALUE);
        d[start] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a->a[1]));
        pq.add(new int[]{start,0});
        while(!pq.isEmpty()) {
            int[] cur = pq.poll();
            int u = cur[0], dis = cur[1];
            if(u == end) return dis;
            if(dis > d[u]) continue;
            for(int v : adj.get(u)) {
                if(d[v] > d[u]+1) {
                    d[v] = d[u]+1;
                    pq.add(new int[]{v, d[v]});
                }
            }
        }
        return -1;
    }

    // 预计算所有点对最短距离
    private static void preCalcAllShortest() {
        dist = new int[N_NODE+1][N_NODE+1];
        for(int i=1; i<=N_NODE; i++) {
            for(int j=1; j<=N_NODE; j++) {
                dist[i][j] = dijkstra(i,j);
            }
        }
    }

    // DFS枚举节点三分组
    private static void dfsSplit(int idx, List<Integer> g1, List<Integer> g2, List<Integer> g3, int[] allNodes) {
        if(idx == allNodes.length) {
            if(g1.isEmpty() || g2.isEmpty() || g3.isEmpty()) return;
            // TSP求每组遍历回路代价
            TSPResult t1 = calcTSP(g1);
            TSPResult t2 = calcTSP(g2);
            TSPResult t3 = calcTSP(g3);
            int total = t1.cost + t2.cost + t3.cost;
            if(total < best.totalCost) {
                best.totalCost = total;
                best.g1Nodes = new ArrayList<>(g1);
                best.g2Nodes = new ArrayList<>(g2);
                best.g3Nodes = new ArrayList<>(g3);
                best.cost1 = t1.cost;
                best.cost2 = t2.cost;
                best.cost3 = t3.cost;
                best.path1 = t1.path;
                best.path2 = t2.path;
                best.path3 = t3.path;
            }
            return;
        }
        int cur = allNodes[idx];
        // 分配给组1
        g1.add(cur);
        dfsSplit(idx+1, g1, g2, g3, allNodes);
        g1.remove(g1.size()-1);
        // 分配给组2
        g2.add(cur);
        dfsSplit(idx+1, g1, g2, g3, allNodes);
        g2.remove(g2.size()-1);
        // 分配给组3
        g3.add(cur);
        dfsSplit(idx+1, g1, g2, g3, allNodes);
        g3.remove(g3.size()-1);
    }

    // TSP动态规划：从1出发遍历list所有节点，返回1，最小代价+路径
    static class TSPResult {
        int cost;
        List<Integer> path;
        TSPResult(int c, List<Integer> p) {
            cost = c;
            path = p;
        }
    }
    private static TSPResult calcTSP(List<Integer> targets) {
        int m = targets.size();
        if(m == 0) return new TSPResult(0, List.of(1));
        Map<Integer, Integer> idxMap = new HashMap<>();
        for(int i=0; i<m; i++) idxMap.put(targets.get(i), i);
        int INF = Integer.MAX_VALUE / 2;
        int[][] dp = new int[1<<m][m];
        int[][] prev = new int[1<<m][m];
        for(int[] row : dp) Arrays.fill(row, INF);
        for(int i=0; i<m; i++) {
            dp[1<<i][i] = dist[1][targets.get(i)];
            prev[1<<i][i] = -1;
        }
        // 状态转移
        for(int mask=1; mask < (1<<m); mask++) {
            for(int u=0; u<m; u++) {
                if((mask & (1<<u)) == 0) continue;
                int curCost = dp[mask][u];
                if(curCost == INF) continue;
                for(int v=0; v<m; v++) {
                    if((mask & (1<<v)) != 0) continue;
                    int newMask = mask | (1<<v);
                    int newCost = curCost + dist[targets.get(u)][targets.get(v)];
                    if(newCost < dp[newMask][v]) {
                        dp[newMask][v] = newCost;
                        prev[newMask][v] = u;
                    }
                }
            }
        }
        // 完整遍历后返回1
        int fullMask = (1<<m) - 1;
        int minCost = INF;
        int last = -1;
        for(int i=0; i<m; i++) {
            int total = dp[fullMask][i] + dist[targets.get(i)][1];
            if(total < minCost) {
                minCost = total;
                last = i;
            }
        }
        // 回溯路径
        List<Integer> rev = new ArrayList<>();
        int mask = fullMask;
        int cur = last;
        while(cur != -1) {
            rev.add(targets.get(cur));
            int p = prev[mask][cur];
            mask ^= (1<<cur);
            cur = p;
        }
        Collections.reverse(rev);
        List<Integer> fullPath = new ArrayList<>();
        fullPath.add(1);
        fullPath.addAll(rev);
        fullPath.add(1);
        return new TSPResult(minCost, fullPath);
    }

    // 按题目示例格式输出最优方案
    private static void printBestSimulation() {
        System.out.println("Best Simulation:");
        System.out.println("Total cost = " + best.totalCost);
        printGeneralPath(generals[0].name, best.path1, best.cost1);
        printGeneralPath(generals[1].name, best.path2, best.cost2);
        printGeneralPath(generals[2].name, best.path3, best.cost3);
    }
    private static void printGeneralPath(String name, List<Integer> path, int cost) {
        System.out.println(name + ":");
        StringBuilder sb = new StringBuilder();
        for(int i=0; i<path.size(); i++) {
            sb.append(path.get(i));
            if(i != path.size()-1) sb.append("->");
        }
        System.out.println(sb);
        System.out.println("Cost = " + cost);
        System.out.println();
    }
}