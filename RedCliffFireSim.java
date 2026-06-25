/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *附加第七步，最佳投火球方式
 * @author 许毕圣
 */


import java.util.*;

/**
 * 火烧赤壁最优火球点位计算程序
 * 升级：自动识别多块独立战船集群，分别输出每一块最优点火坐标
 * 规则：1=战船 0=水域，火焰8邻域同步扩散
 */
public class RedCliffFireSim {
    // 8个扩散方向：上下左右+4对角线
    private static final int[][] DIR = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1},          {0, 1},
            {1, -1},  {1, 0}, {1, 1}
    };
    // 5组5*5战船集群
    private static final int[][][] ALL_CLUSTERS = {
            // Cluster1 原题不规则连通集群
            {
                    {1,1,0,0,0},
                    {1,1,1,0,0},
                    {0,1,1,0,0},
                    {0,1,1,0,0},
                    {1,0,0,0,0}
            },
            // Cluster2 横向长条连通
            {
                    {0,0,0,0,0},
                    {1,1,1,1,1},
                    {0,0,0,0,0},
                    {0,0,0,0,0},
                    {0,0,0,0,0}
            },
            // Cluster3 中间3*3方块连通
            {
                    {0,0,0,0,0},
                    {0,1,1,1,0},
                    {0,1,1,1,0},
                    {0,1,1,1,0},
                    {0,0,0,0,0}
            },
            // Cluster4 L型连通集群
            {
                    {1,0,0,0,0},
                    {1,0,0,0,0},
                    {1,1,1,0,0},
                    {0,0,1,0,0},
                    {0,0,1,1,1}
            },
            // Cluster5 左右两块分离孤岛（两组独立船群）
            {
                    {1,1,0,1,1},
                    {1,1,0,1,1},
                    {0,0,0,0,0},
                    {0,0,0,0,0},
                    {0,0,0,0,0}
            }
    };

    public static void main(String[] args) {
        System.out.println("==== Battle of Red Cliff Optimal Fireball Calculator ====\n");
        for (int idx = 0; idx < ALL_CLUSTERS.length; idx++) {
            int[][] grid = ALL_CLUSTERS[idx];
            System.out.println("---------- Cluster " + (idx + 1) + " (5x5 Grid) ----------");
            printGrid(grid);

            // 1. 拆分网格为多个独立连通船块
            List<int[][]> connectedBlocks = splitConnectedBlocks(grid);
            if (connectedBlocks.isEmpty()) {
                System.out.println("No warships in this cluster!\n");
                continue;
            }

            // 2. 遍历每一个独立船块，分别计算最优点火点
            for (int blockIdx = 0; blockIdx < connectedBlocks.size(); blockIdx++) {
                int[][] block = connectedBlocks.get(blockIdx);
                List<int[]> shipList = getAllShipPositions(block);
                int totalShip = shipList.size();

                int minCycle = Integer.MAX_VALUE;
                int[] bestPoint = null;

                // 遍历本块所有船，BFS计算燃烧轮次
                for (int[] ship : shipList) {
                    int[] res = bfsCalc(block, ship[0], ship[1]);
                    int cycle = res[0];
                    if (cycle < minCycle) {
                        minCycle = cycle;
                        bestPoint = ship;
                    }
                }

                // 分块输出结果
                System.out.println("--- Sub Warship Group " + (blockIdx + 1) + " ---");
                System.out.println("Optimal Fire Coordinate [row,col]: [" + bestPoint[0] + "," + bestPoint[1] + "]");
                System.out.println("Minimum full burn cycles: " + minCycle);
            }
            System.out.println();
        }
    }

    // 打印5*5网格
    private static void printGrid(int[][] g) {
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                System.out.print(g[i][j] + " ");
            }
            System.out.println();
        }
    }

    // 获取单块内所有战船坐标
    private static List<int[]> getAllShipPositions(int[][] g) {
        List<int[]> list = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                if (g[i][j] == 1) {
                    list.add(new int[]{i, j});
                }
            }
        }
        return list;
    }

    // BFS：返回从点火点烧完本块所有船需要的最大轮次
    private static int[] bfsCalc(int[][] grid, int sr, int sc) {
        int[][] dist = new int[5][5];
        for (int[] row : dist) Arrays.fill(row, -1);
        Queue<int[]> q = new LinkedList<>();
        dist[sr][sc] = 0;
        q.add(new int[]{sr, sc});

        int maxD = 0;
        while (!q.isEmpty()) {
            int[] curr = q.poll();
            int r = curr[0], c = curr[1];
            maxD = Math.max(maxD, dist[r][c]);

            for (int[] dir : DIR) {
                int nr = r + dir[0];
                int nc = c + dir[1];
                if (nr >= 0 && nr < 5 && nc >= 0 && nc < 5 && grid[nr][nc] == 1 && dist[nr][nc] == -1) {
                    dist[nr][nc] = dist[r][c] + 1;
                    q.add(new int[]{nr, nc});
                }
            }
        }
        return new int[]{maxD};
    }

    // 拆分整张网格，提取所有互不连通的战船块
    private static List<int[][]> splitConnectedBlocks(int[][] originGrid) {
        List<int[][]> blocks = new ArrayList<>();
        boolean[][] visited = new boolean[5][5];

        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                // 找到未访问的战船，BFS提取整块连通区域
                if (originGrid[i][j] == 1 && !visited[i][j]) {
                    int[][] newBlock = new int[5][5];
                    Queue<int[]> q = new LinkedList<>();
                    q.add(new int[]{i, j});
                    visited[i][j] = true;
                    newBlock[i][j] = 1;

                    while (!q.isEmpty()) {
                        int[] curr = q.poll();
                        int r = curr[0], c = curr[1];
                        for (int[] dir : DIR) {
                            int nr = r + dir[0];
                            int nc = c + dir[1];
                            if (nr >= 0 && nr < 5 && nc >= 0 && nc < 5
                                    && originGrid[nr][nc] == 1 && !visited[nr][nc]) {
                                visited[nr][nc] = true;
                                newBlock[nr][nc] = 1;
                                q.add(new int[]{nr, nc});
                            }
                        }
                    }
                    blocks.add(newBlock);
                }
            }
        }
        return blocks;
    }
}