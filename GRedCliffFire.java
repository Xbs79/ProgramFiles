/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *第七步，火球烧船
 * @author 许毕圣
 */

import java.util.Scanner;

public class GRedCliffFire {
    // 8个方向：上下左右 + 4条对角线
    private static final int[] dx = {-1, -1, -1, 0, 0, 1, 1, 1};
    private static final int[] dy = {-1, 0, 1, -1, 1, -1, 0, 1};

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter number of rows: ");
        int rows = Integer.parseInt(sc.nextLine());
        System.out.print("Enter number of columns: ");
        int cols = Integer.parseInt(sc.nextLine());

        int[][] grid = new int[rows][cols];
        boolean[][] visited = new boolean[rows][cols];

        System.out.println("Enter the matrix line by line (only 0 and 1):");
        for (int i = 0; i < rows; i++) {
            // 这里用 nextLine() 读取，完美支持换行输入
            String line = sc.nextLine().trim();
            for (int j = 0; j < cols; j++) {
                grid[i][j] = line.charAt(j) - '0';
            }
        }

        int clusterCount = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (grid[i][j] == 1 && !visited[i][j]) {
                    clusterCount++;
                    dfs(grid, visited, i, j, rows, cols);
                }
            }
        }

        System.out.println("\nNumber of battleship clusters: " + clusterCount);
        System.out.println(clusterCount + " cluster" + (clusterCount > 1 ? "s" : ""));

        sc.close();
    }

    private static void dfs(int[][] grid, boolean[][] visited, int x, int y, int rows, int cols) {
        visited[x][y] = true;
        for (int k = 0; k < 8; k++) {
            int nx = x + dx[k];
            int ny = y + dy[k];
            if (nx >= 0 && nx < rows && ny >= 0 && ny < cols) {
                if (grid[nx][ny] == 1 && !visited[nx][ny]) {
                    dfs(grid, visited, nx, ny, rows, cols);
                }
            }
        }
    }
}