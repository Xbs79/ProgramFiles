/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**附加第一步，动态模拟攻破曹营的完整过程
 *
 * @author 许毕圣
 */


import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class IHuaRongGuiAStar extends JFrame {
    // 迷宫数据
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
    private static final int CELL_SIZE = 45; // 每个格子像素大小
    private int startX, startY, guanX, guanY;
    private List<Point> escapePath; // A*算出的完整逃生路径
    private int currentStep = 0;   // 动画当前走到第几步
    private JPanel canvas;

    // A*寻路节点
    static class AStarNode implements Comparable<AStarNode> {
        int x, y, g, h, f;
        AStarNode parent;
        AStarNode(int x, int y, AStarNode p) {
            this.x = x; this.y = y; this.parent = p;
        }
        // f = g + h 估价函数
        public void calcF(int targetX, int targetY) {
            this.g = (parent == null ? 0 : parent.g + 1);
            this.h = Math.abs(x - targetX) + Math.abs(y - targetY); //曼哈顿距离
            this.f = g + h;
        }
        @Override
        public int compareTo(AStarNode o) {
            return Integer.compare(this.f, o.f);
        }
    }

    public IHuaRongGuiAStar() {
        // 窗口基础设置
        setTitle("Hua Rong Road - Cao Cao Escape Simulation (A* Algorithm)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 定位起点2、关羽出口3
        findStartExit();
        // A*计算最优逃生路径
        escapePath = aStarSearch(startX, startY, guanX, guanY);

        // 画布绘图区
        canvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawMaze(g);
                drawMovingCaoCao(g);
            }
        };
        canvas.setPreferredSize(new Dimension(13 * CELL_SIZE, 11 * CELL_SIZE));
        add(canvas, BorderLayout.CENTER);

        // 底部按钮
        JPanel btnPanel = new JPanel();
        JButton startBtn = new JButton("Start Escape Simulation");
        startBtn.addActionListener(e -> startAnimation());
        btnPanel.add(startBtn);
        add(btnPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    // 扫描迷宫找起点、终点
    private void findStartExit() {
        for (int i = 0; i < maze.length; i++) {
            for (int j = 0; j < maze[i].length; j++) {
                if (maze[i][j] == 2) {
                    startX = i; startY = j;
                } else if (maze[i][j] == 3) {
                    guanX = i; guanY = j;
                }
            }
        }
    }

    // A* 最优路径搜索
    private List<Point> aStarSearch(int sx, int sy, int ex, int ey) {
        int row = maze.length, col = maze[0].length;
        boolean[][] closed = new boolean[row][col];
        PriorityQueue<AStarNode> open = new PriorityQueue<>();
        AStarNode start = new AStarNode(sx, sy, null);
        start.calcF(ex, ey);
        open.add(start);

        while (!open.isEmpty()) {
            AStarNode cur = open.poll();
            if (cur.x == ex && cur.y == ey) {
                // 回溯路径
                List<Point> path = new ArrayList<>();
                AStarNode temp = cur;
                while (temp != null) {
                    path.add(new Point(temp.x, temp.y));
                    temp = temp.parent;
                }
                Collections.reverse(path);
                return path;
            }
            closed[cur.x][cur.y] = true;
            // 上下左右四方向
            int[][] dir = {{-1,0},{1,0},{0,-1},{0,1}};
            for (int[] d : dir) {
                int nx = cur.x + d[0], ny = cur.y + d[1];
                if (nx >=0 && nx < row && ny >=0 && ny < col && !closed[nx][ny] && maze[nx][ny] != 1) {
                    AStarNode next = new AStarNode(nx, ny, cur);
                    next.calcF(ex, ey);
                    open.add(next);
                }
            }
        }
        return new ArrayList<>();
    }

    // 绘制静态迷宫
    private void drawMaze(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        for (int i = 0; i < maze.length; i++) {
            for (int j = 0; j < maze[0].length; j++) {
                int x = j * CELL_SIZE;
                int y = i * CELL_SIZE;
                // 墙体黑色
                if (maze[i][j] == 1) {
                    g2.setColor(Color.DARK_GRAY);
                }
                // 通路浅灰
                else {
                    g2.setColor(Color.LIGHT_GRAY);
                }
                g2.fillRect(x, y, CELL_SIZE - 2, CELL_SIZE - 2);
                g2.setColor(Color.BLACK);
                g2.drawRect(x, y, CELL_SIZE - 2, CELL_SIZE - 2);

                // 起点标记曹操
                if (i == startX && j == startY) {
                    g2.setColor(Color.RED);
                    g2.drawString("Cao", x + 8, y + 25);
                }
                // 终点标记关羽
                if (i == guanX && j == guanY) {
                    g2.setColor(Color.BLUE);
                    g2.drawString("GuanYu", x + 2, y + 25);
                }
            }
        }
        // 绘制已经走过的路径（绿色）
        g2.setColor(new Color(0,180,0,120));
        for (int s = 0; s < currentStep; s++) {
            Point p = escapePath.get(s);
            int px = p.y * CELL_SIZE;
            int py = p.x * CELL_SIZE;
            g2.fillRect(px + 5, py + 5, CELL_SIZE - 12, CELL_SIZE - 12);
        }
    }

    // 绘制当前移动的曹操（红色方块）
    private void drawMovingCaoCao(Graphics g) {
        if (escapePath.isEmpty() || currentStep >= escapePath.size()) return;
        Graphics2D g2 = (Graphics2D) g;
        Point now = escapePath.get(currentStep);
        int x = now.y * CELL_SIZE;
        int y = now.x * CELL_SIZE;
        g2.setColor(Color.RED);
        g2.fillOval(x + 10, y + 10, CELL_SIZE - 20, CELL_SIZE - 20);
        g2.setColor(Color.WHITE);
        g2.drawString("C", x + 16, y + 28);
    }

    // 动态动画：随时间一格一格移动
    private void startAnimation() {
        currentStep = 0;
        javax.swing.Timer timer = new javax.swing.Timer(400, e -> {
            if (currentStep < escapePath.size() - 1) {
                currentStep++;
                canvas.repaint();
            } else {
                ((javax.swing.Timer)e.getSource()).stop();
                JOptionPane.showMessageDialog(this, "Cao Cao escaped to Guan Yu's position!");
            }
        });
        timer.start();
    }

    public static void main(String[] args) {
        // Swing窗口需要在UI线程启动
        SwingUtilities.invokeLater(() -> new IHuaRongGuiAStar().setVisible(true));
    }
}