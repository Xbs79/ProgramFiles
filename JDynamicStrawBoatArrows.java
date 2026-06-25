/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *附加第二步，动态草船借箭
 * @author 许毕圣
 */

import java.util.*;

public class JDynamicStrawBoatArrows {
    // 四个方向草人数量
    static class Side {
        String name;
        int totalStraw;    // 初始草人总数
        int useCount = 0;  // 已使用次数（改版限制最多2次）

        Side(String n, int s) {
            name = n;
            totalStraw = s;
        }

        // 根据使用次数计算当前剩余效率系数
        double getEfficiency() {
            if (useCount == 0) return 1.0;
            if (useCount == 1) return 0.8;
            // 使用2次后直接归零
            return 0.0;
        }

        // 计算本轮该侧能收取的箭矢
        int calcArrow(int waveArrow) {
            double eff = getEfficiency();
            return (int) (waveArrow * eff * totalStraw / 100.0);
        }
    }

    public static void main(String[] args) {
        // 1. 初始化四个方向草人（示例数据，可自行修改）
        List<Side> sides = new ArrayList<>();
        sides.add(new Side("front", 10));
        sides.add(new Side("left", 50));
        sides.add(new Side("right", 50));
        sides.add(new Side("back", 15));

        // 动态改版：随机无序箭矢输入（可替换任意乱序数组）
        int[] arrowWaves = {300, 2000, 1000, 2000, 600, 800, 300, 500, 400};

        List<String> directionPath = new ArrayList<>(); // 每轮船朝向
        List<Integer> waveGain = new ArrayList<>();     // 每轮收获箭矢
        int totalArrow = 0;

        // 逐波处理箭矢
        for (int arrowNum : arrowWaves) {
            Side bestSide = null;
            int maxGain = -1;

            // 遍历四个方向，选出本轮收益最高的一侧
            for (Side s : sides) {
                int gain = s.calcArrow(arrowNum);
                if (gain > maxGain) {
                    maxGain = gain;
                    bestSide = s;
                }
            }

            // 记录本轮结果
            directionPath.add(bestSide.name);
            waveGain.add(maxGain);
            totalArrow += maxGain;

            // 该侧使用次数+1（改版限制最多2次）
            bestSide.useCount++;
        }

        // ========== 输出结果 ==========
        System.out.println("===== Boat Direction Sequence =====");
        System.out.println(directionPath);

        System.out.println("\n===== Arrows Gained Each Wave =====");
        System.out.println(waveGain);

        System.out.println("\nTotal Arrows Captured: " + totalArrow);
    }
}