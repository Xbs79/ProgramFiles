/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *第八步，曹操出逃华容道
 * @author 许毕圣
 */


import java.util.*;

public class HHuaRrongMaze {
    // 题目原版11行13列华容道迷宫
    private static final int[][] maze = {
            {1,1,1,1,1,1,1,1,1,1,1,1,1},
            {2,0,0,0,1,0,0,0,1,0,0,0,1},
            {1,0,1,1,1,0,1,0,1,0,1,1,1},
            {1,0,0,0,0,0,1,0,0,0,0,0,1},
            {1,0,1,1,1,1,1,1,1,1,0,1,1},
            {1,0,0,0,1,0,0,0,0,0,0,0,1},
            {1,1,1,1,1,1,1,0,1,1,1,1,0},
            {1,0,1,0,0,0,0,0,1,0,0,0,1},
            {1,0,1,0,1,0,1,1,1,1,1,1,1},
            {1,0,0,0,1,0,0,0,0,0,0,0,3},
            {1,1,1,1,1,1,1,1,1,1,1,1,1}
    };

    // 上下左右四个移动方向
    private static final int[][] dirs = {{-1,0}, {1,0}, {0,-1}, {0,1}};
    private static int startX, startY;   // 曹操起点2
    private static int guanYuX, guanYuY; // 关羽出口3
    private static Set<String> caoRoute = new HashSet<>();

    // 寻路节点，记录前驱用于回溯完整路径
    static class Point {
        int x, y;
        Point parent;
        Point(int x, int y, Point parent) {
            this.x = x;
            this.y = y;
            this.parent = parent;
        }
    }

    public static void main(String[] args) {
        // 1. 自动定位曹操起点、关羽出口
        findStartAndExit();

        // 2. BFS搜索逃生路径
        Point endNode = bfs(startX, startY, guanYuX, guanYuY);
        List<Point> pathList = getFullPath(endNode);

        // 打印文字坐标路线
        System.out.println("===== Cao Cao Escape Path Coordinates =====");
        for (int i = 0; i < pathList.size(); i++) {
            Point p = pathList.get(i);
            System.out.print("(" + p.x + "," + p.y + ")");
            if (i != pathList.size() - 1) System.out.print(" -> ");
        }

        // 打印可视化迷宫（核心需求）
        System.out.println("\n\n===== Hua Rong Road Maze Visualization =====");
        System.out.println("Legend: * = Cao Cao Escape Route | G = Guan Yu (Exit) | 1 = Wall | 0 = Empty Road");
        printVisualMaze();
    }

    // 扫描迷宫找到起点2、终点3
    private static void findStartAndExit() {
        for (int i = 0; i < maze.length; i++) {
            for (int j = 0; j < maze[i].length; j++) {
                if (maze[i][j] == 2) {
                    startX = i;
                    startY = j;
                } else if (maze[i][j] == 3) {
                    guanYuX = i;
                    guanYuY = j;
                }
            }
        }
    }

    // BFS广度优先寻路（最短路径）
    private static Point bfs(int sx, int sy, int ex, int ey) {
        int row = maze.length;
        int col = maze[0].length;
        boolean[][] visited = new boolean[row][col];
        Queue<Point> queue = new LinkedList<>();
        queue.add(new Point(sx, sy, null));
        visited[sx][sy] = true;

        while (!queue.isEmpty()) {
            Point cur = queue.poll();
            if (cur.x == ex && cur.y == ey) return cur;

            for (int[] d : dirs) {
                int nx = cur.x + d[0];
                int ny = cur.y + d[1];
                // 边界合法、未访问、不是墙体1
                if (nx >= 0 && nx < row && ny >= 0 && ny < col && !visited[nx][ny] && maze[nx][ny] != 1) {
                    visited[nx][ny] = true;
                    queue.add(new Point(nx, ny, cur));
                }
            }
        }
        return null;
    }

    // 回溯路径，存入集合用于迷宫标记
    private static List<Point> getFullPath(Point end) {
        List<Point> list = new ArrayList<>();
        Point cur = end;
        while (cur != null) {
            list.add(cur);
            caoRoute.add(cur.x + "," + cur.y);
            cur = cur.parent;
        }
        Collections.reverse(list);
        return list;
    }

    // 可视化打印迷宫
    private static void printVisualMaze() {
        for (int i = 0; i < maze.length; i++) {
            for (int j = 0; j < maze[i].length; j++) {
                String posKey = i + "," + j;
                // 出口关羽单独标记G
                if (i == guanYuX && j == guanYuY) {
                    System.out.print("G ");
                }
                // 曹操走过的路径标记*
                else if (caoRoute.contains(posKey)) {
                    System.out.print("* ");
                }
                // 原始墙体/空地数字
                else {
                    System.out.print(maze[i][j] + " ");
                }
            }
            System.out.println();
        }
    }
}