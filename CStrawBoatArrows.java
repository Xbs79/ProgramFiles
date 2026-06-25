/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *第三步，草船借箭
 *
 * @author 许毕圣
 */

    import java.util.*;

public class CStrawBoatArrows {

    // 定义船的一个方向
    static class Side {
        String name;
        int initialStrawMen; // 初始草人数量
        int remainingUses;   // 还能使用的次数（最多3次）

        public Side(String name, int strawMen) {
            this.name = name;
            this.initialStrawMen = strawMen;
            this.remainingUses = 3; // 最多用3次
        }

        // 获取当前效率
        public double getEfficiency() {
            switch (remainingUses) {
                case 3: return 1.0; // 第1次用
                case 2: return 0.8; // 第2次用
                case 1: return 0.4; // 第3次用
                default: return 0.0;
            }
        }

        // 使用一次这个方向
        public void use() {
            if (remainingUses > 0) {
                remainingUses--;
            }
        }

        // 计算如果在某波使用，能得到多少箭
        public int calculateArrows(int arrowWave) {
            return (int) (arrowWave * (initialStrawMen * getEfficiency() / 100.0));
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // 1. 输入四个方向的草人数量
        System.out.print("Enter front straw men: ");
        int front = sc.nextInt();
        System.out.print("Enter right straw men: ");
        int right = sc.nextInt();
        System.out.print("Enter back straw men: ");
        int back = sc.nextInt();
        System.out.print("Enter left straw men: ");
        int left = sc.nextInt();

        // 2. 输入箭的波次（递减顺序）
        System.out.print("Enter number of arrow waves: ");
        int n = sc.nextInt();
        int[] arrowWaves = new int[n];
        System.out.println("Enter arrows per wave (descending order):");
        for (int i = 0; i < n; i++) {
            arrowWaves[i] = sc.nextInt();
        }

        // 3. 初始化四个方向
        List<Side> sides = new ArrayList<>();
        sides.add(new Side("front", front));
        sides.add(new Side("right", right));
        sides.add(new Side("back", back));
        sides.add(new Side("left", left));

        List<String> directionChoices = new ArrayList<>();
        List<Integer> arrowsCapturedPerWave = new ArrayList<>();
        int totalArrows = 0;

        // 4. 为每一波选择最优方向
        for (int arrows : arrowWaves) {
            Side bestSide = null;
            int maxArrows = -1;

            // 遍历所有方向，选收益最高的
            for (Side s : sides) {
                if (s.getEfficiency() == 0) continue; // 效率为0的直接跳过
                int current = s.calculateArrows(arrows);
                if (current > maxArrows) {
                    maxArrows = current;
                    bestSide = s;
                }
            }

            if (bestSide != null) {
                directionChoices.add(bestSide.name);
                arrowsCapturedPerWave.add(maxArrows);
                totalArrows += maxArrows;
                bestSide.use(); // 使用一次，效率衰减
            } else {
                // 所有方向都无法捕获箭
                directionChoices.add("none");
                arrowsCapturedPerWave.add(0);
            }
        }

        // 5. 输出结果
        System.out.println("\nBoat direction: " + directionChoices);
        System.out.println("Arrows received per wave: " + arrowsCapturedPerWave);
        System.out.println("Total arrows captured: " + totalArrows);

        sc.close();
    }
}

