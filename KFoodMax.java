/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *附加第三步，找出最大化粮食收集量
 * @author 许毕圣
 */

import java.util.*;

// 武将实体类 General
class General {
    String name;
    int str;
    int ldr;
    int intl;
    int pol;

    public General(String name, int str, int ldr, int intl, int pol) {
        this.name = name;
        this.str = str;
        this.ldr = ldr;
        this.intl = intl;
        this.pol = pol;
    }
}

// 三人队伍实体 Team
class Team {
    List<General> members = new ArrayList<>();
    int totalPol;
    int totalInt;
    String levelPol;
    String levelInt;
    double mulPol;
    double mulInt;

    // 计算总属性、判定等级、赋值粮草倍率（严格按题目两张图规则）
    public void calc() {
        totalPol = members.get(0).pol + members.get(1).pol + members.get(2).pol;
        totalInt = members.get(0).intl + members.get(1).intl + members.get(2).intl;

        // 政治 Politic 分级与倍率
        if (totalPol >= 250) {
            levelPol = "S";
            mulPol = 2.0;
        } else if (totalPol >= 220&&totalPol<250) {
            levelPol = "A";
            mulPol = 1.5;
        } else if (totalPol >= 190&&totalPol<220) {
            levelPol = "B";
            mulPol = 1.2;
        } else {
            levelPol = "C";
            mulPol = 1.0;
        }

        // 谋略 Intelligence 分级与倍率
        if (totalInt >= 250) {
            levelInt = "S";
            mulInt = 1.8;
        } else if (totalInt >= 220&&totalInt<250) {
            levelInt = "A";
            mulInt = 1.3;
        } else if (totalInt >= 190&&totalInt<220) {
            levelInt = "B";
            mulInt = 1.0;
        } else {
            levelInt = "C";
            mulInt = 0.8;
        }
    }

    // 政治队伍总粮草：10节点 × 每节点100基础粮草 × 倍率
    public double getPolTotalFood() {
        return 10 * 100 * mulPol;
    }

    // 谋略队伍总粮草
    public double getIntTotalFood() {
        return 10 * 100 * mulInt;
    }
}

public class KFoodMax {
    static List<General> generalList = new ArrayList<>();
    static List<Team> allTeams = new ArrayList<>();

    public static void main(String[] args) {
        // 1. 初始化全部东吴武将
        initGenerals();
        // 2. 生成所有不重复三人武将组合
        generateAllThreeTeam();

        // 3. 二分查找筛选粮草收益最高队伍
        Team bestPolTeam = getBestPolTeam(new ArrayList<>(allTeams));
        Team bestIntTeam = getBestIntTeam(new ArrayList<>(allTeams));

        // 输出最优内政收割队
        System.out.println("===== Best Politic Harvest Team (Max Food Output) =====");
        printTeam(bestPolTeam, "Politic");

        // 输出最优智谋收割队
        System.out.println("\n===== Best Intelligence Harvest Team (Max Food Output) =====");
        printTeam(bestIntTeam, "Intelligence");
    }

    // 初始化武将数据（与你作业武将完全一致）
    static void initGenerals() {
        generalList.add(new General("Xu Sheng", 90, 78, 72, 40));
        generalList.add(new General("ZhuGeJin", 63, 61, 88, 82));
        generalList.add(new General("Lu Su", 43, 87, 84, 88));
        generalList.add(new General("TaiShiCi", 96, 81, 43, 33));
        generalList.add(new General("Da Qiao", 39, 62, 90, 62));
        generalList.add(new General("Xiao Qiao", 42, 52, 89, 77));
        generalList.add(new General("Zhou Yu", 80, 86, 97, 80));
        generalList.add(new General("Zhou Tai", 92, 89, 45, 43));
        generalList.add(new General("Gan Ning", 98, 92, 45, 23));
        generalList.add(new General("Lu Meng", 70, 77, 93, 83));
        generalList.add(new General("Sun Quan", 96, 98, 72, 77));
        generalList.add(new General("Zhang Zhao", 22, 80, 89, 99));
        generalList.add(new General("Huang Gai", 83, 88, 72, 42));
    }

    // 三重循环生成全部不重复三人组合 i<j<k，避免重复武将队伍
    static void generateAllThreeTeam() {
        int size = generalList.size();
        for (int i = 0; i < size; i++) {
            for (int j = i + 1; j < size; j++) {
                for (int k = j + 1; k < size; k++) {
                    Team t = new Team();
                    t.members.add(generalList.get(i));
                    t.members.add(generalList.get(j));
                    t.members.add(generalList.get(k));
                    t.calc();
                    allTeams.add(t);
                }
            }
        }
    }

    // 二分查找：收益最高政治队伍
    static Team getBestPolTeam(List<Team> copy) {
        double maxFood = 0;
        // 遍历获取全局最大粮草数值
        for (Team t : copy) {
            if (t.getPolTotalFood() > maxFood)
                maxFood = t.getPolTotalFood();
        }
        // 按政治总粮草升序排序
        copy.sort(Comparator.comparingDouble(Team::getPolTotalFood));
        int left = 0;
        int right = copy.size() - 1;
        int startIdx = -1;
        // 二分找到第一个等于maxFood的下标
        while (left <= right) {
            int mid = (left + right) / 2;
            double val = copy.get(mid).getPolTotalFood();
            if (val == maxFood) {
                startIdx = mid;
                right = mid - 1;
            } else if (val < maxFood) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }
        // 同粮草收益下，取总政治属性最高队伍
        Team best = copy.get(startIdx);
        for (int i = startIdx; i < copy.size(); i++) {
            Team cur = copy.get(i);
            if (cur.getPolTotalFood() != maxFood) break;
            if (cur.totalPol > best.totalPol)
                best = cur;
        }
        return best;
    }

    // 二分查找：收益最高智谋队伍
    static Team getBestIntTeam(List<Team> copy) {
        double maxFood = 0;
        for (Team t : copy) {
            if (t.getIntTotalFood() > maxFood)
                maxFood = t.getIntTotalFood();
        }
        copy.sort(Comparator.comparingDouble(Team::getIntTotalFood));
        int left = 0;
        int right = copy.size() - 1;
        int startIdx = -1;
        while (left <= right) {
            int mid = (left + right) / 2;
            double val = copy.get(mid).getIntTotalFood();
            if (val == maxFood) {
                startIdx = mid;
                right = mid - 1;
            } else if (val < maxFood) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }
        Team best = copy.get(startIdx);
        for (int i = startIdx; i < copy.size(); i++) {
            Team cur = copy.get(i);
            if (cur.getIntTotalFood() != maxFood) break;
            if (cur.totalInt > best.totalInt)
                best = cur;
        }
        return best;
    }

    // 打印队伍完整信息，输出格式匹配作业要求
    static void printTeam(Team t, String type) {
        StringBuilder names = new StringBuilder();
        for (General g : t.members) {
            names.append(g.name).append(", ");
        }
        String nameStr = names.substring(0, names.length() - 2);

        if (type.equals("Politic")) {
            System.out.println("Team Members: " + nameStr);
            System.out.println("Team Total Politic Stat: " + t.totalPol);
            System.out.printf("Team Rank: %s | Multiplier × %.1f%n", t.levelPol, t.mulPol);
            System.out.printf("Total Food from 10 Nodes: %.0f%n", t.getPolTotalFood());
        } else {
            System.out.println("Team Members: " + nameStr);
            System.out.println("Team Total Intelligence Stat: " + t.totalInt);
            System.out.printf("Team Rank: %s | Multiplier × %.1f%n", t.levelInt, t.mulInt);
            System.out.printf("Total Food from 10 Nodes: %.0f%n", t.getIntTotalFood());
        }
    }
}