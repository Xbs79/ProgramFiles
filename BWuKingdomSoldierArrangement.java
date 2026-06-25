/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author 许毕圣
 第二步，对吴国将领进行各个属性的排序*/

import java.util.List;
import java.util.ArrayList;

public class BWuKingdomSoldierArrangement {

    // 根据属性名获取对应数值
    private static int getAttr(ACharacter c, String attr) {
        switch (attr.toLowerCase()) {
            case "strength": return c.getStrength();
            case "leadership": return c.getLeadership();
            case "intelligence": return c.getIntelligence();
            case "politic": return c.getPolitic();
            case "hitpoint": return c.getHitPoint();
            default: return 0;
        }
    }

    // ========== 排序算法1：冒泡排序（升序） ==========
    public static void bubbleSort(List<ACharacter> list, String attr) {
        int len = list.size();
        for (int i = 0; i < len - 1; i++) {
            for (int j = 0; j < len - 1 - i; j++) {
                if (getAttr(list.get(j), attr) > getAttr(list.get(j + 1), attr)) {
                    ACharacter temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                }
            }
        }
    }

    // ========== 排序算法2：选择排序（升序） ==========
    public static void selectionSort(List<ACharacter> list, String attr) {
        int len = list.size();
        for (int i = 0; i < len - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < len; j++) {
                if (getAttr(list.get(j), attr) < getAttr(list.get(minIndex), attr)) {
                    minIndex = j;
                }
            }
            ACharacter temp = list.get(i);
            list.set(i, list.get(minIndex));
            list.set(minIndex, temp);
        }
    }

    // ========== 排序算法3：插入排序（升序） ==========
    public static void insertionSort(List<ACharacter> list, String attr) {
        int len = list.size();
        for (int i = 1; i < len; i++) {
            ACharacter current = list.get(i);
            int j = i - 1;
            while (j >= 0 && getAttr(list.get(j), attr) > getAttr(current, attr)) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, current);
        }
    }

    // ========== 二分查找（升序列表，查找第一个 >= target 的元素下标） ==========
    public static int binarySearch(List<ACharacter> list, String attr, int target) {
        int left = 0, right = list.size() - 1;
        int res = -1;
        while (left <= right) {
            int mid = (left + right) / 2;
            int val = getAttr(list.get(mid), attr);
            if (val >= target) {
                res = mid;
                right = mid - 1;
            } else {
                left = mid + 1;
            }
        }
        return res;
    }

    // 打印武将列表
    public static void printList(List<ACharacter> list, String title) {
        System.out.println("\n===== " + title + " =====");
        for (ACharacter c : list) {
            c.printInfo();
        }
    }

    // 内部工具：计算3人属性总和
    private static int getSum(ACharacter a, ACharacter b, ACharacter c, String attr) {
        return getAttr(a, attr) + getAttr(b, attr) + getAttr(c, attr);
    }

    // 核心修正版buildTeam：遍历组合+二分筛选，严格匹配区间
    public static void buildTeam(List<ACharacter> origin, String attr, String attrName) {
        List<ACharacter> all = new ArrayList<>(origin);
        // 降序排序，方便二分筛选高分武将
        all.sort((x, y) -> Integer.compare(getAttr(y, attr), getAttr(x, attr)));
        int size = all.size();

        System.out.println("\n----- Team Recommendation for " + attrName + " -----");
        if (size < 3) {
            System.out.println("Insufficient generals to form teams");
            return;
        }

        // 存储最终四支队伍
        List<ACharacter> sTeam = null;
        List<ACharacter> aTeam = null;
        List<ACharacter> bTeam = null;
        List<ACharacter> cTeam = null;

        // 二分定位高分起始位置，缩小遍历范围
        int highStart = binarySearch(all, attr, 60);
        int searchStart = highStart == -1 ? 0 : highStart;

        // 三重循环遍历不重复三人组合，寻找符合区间的队伍
        outer:
        for (int i = searchStart; i < size; i++) {
            for (int j = i + 1; j < size; j++) {
                for (int k = j + 1; k < size; k++) {
                    ACharacter g1 = all.get(i);
                    ACharacter g2 = all.get(j);
                    ACharacter g3 = all.get(k);
                    int total = getSum(g1, g2, g3, attr);
                    List<ACharacter> team = List.of(g1, g2, g3);

                    // S级：≥250，优先取第一组
                    if (sTeam == null && total >= 250) {
                        sTeam = team;
                    }
                    // A级：220 ≤ total < 250
                    else if (aTeam == null && total >= 220 && total < 250) {
                        aTeam = team;
                    }
                    // B级：190 ≤ total < 220
                    else if (bTeam == null && total >= 190 && total < 220) {
                        bTeam = team;
                    }
                    // C级：≤190，取末尾最低三人
                    if (sTeam != null && aTeam != null && bTeam != null) {
                        break outer;
                    }
                }
            }
        }

        // C队伍固定取末尾三个最低分
        cTeam = List.of(all.get(size - 3), all.get(size - 2), all.get(size - 1));
        int sumC = getSum(cTeam.get(0), cTeam.get(1), cTeam.get(2), attr);

        // 输出S队
        if (sTeam != null) {
            int sumS = getSum(sTeam.get(0), sTeam.get(1), sTeam.get(2), attr);
            String sStr = sTeam.get(0).getName() + ", " + sTeam.get(1).getName() + ", " + sTeam.get(2).getName();
            System.out.printf("S Level (sum ≥ 250): %s | Total = %d%n", sStr, sumS);
        } else {
            System.out.println("S Level: No qualified team");
        }

        // 输出A队
        if (aTeam != null) {
            int sumA = getSum(aTeam.get(0), aTeam.get(1), aTeam.get(2), attr);
            String aStr = aTeam.get(0).getName() + ", " + aTeam.get(1).getName() + ", " + aTeam.get(2).getName();
            System.out.printf("A Level (220 ≤ sum < 250): %s | Total = %d%n", aStr, sumA);
        } else {
            System.out.println("A Level: No qualified team");
        }

        // 输出B队
        if (bTeam != null) {
            int sumB = getSum(bTeam.get(0), bTeam.get(1), bTeam.get(2), attr);
            String bStr = bTeam.get(0).getName() + ", " + bTeam.get(1).getName() + ", " + bTeam.get(2).getName();
            System.out.printf("B Level (190 ≤ sum < 220): %s | Total = %d%n", bStr, sumB);
        } else {
            System.out.println("B Level: No qualified team");
        }

        // 输出C队
        String cStr = cTeam.get(0).getName() + ", " + cTeam.get(1).getName() + ", " + cTeam.get(2).getName();
        System.out.printf("C Level (sum ≤ 190): %s | Total = %d%n", cStr, sumC);
    }

    public static void main(String[] args) {
        // 1. 初始化所有武将
        ACharacter sunQuan = new ACharacter("Sun Quan", "Cavalry", 96, 98, 72, 77, 95);
        ACharacter zhangZhao = new ACharacter("Zhang Zhao", "Archer", 22, 80, 89, 99, 60);
        ACharacter zhouYu = new ACharacter("Zhou Yu", "Cavalry", 80, 86, 97, 80, 90);
        ACharacter xuSheng = new ACharacter("Xu Sheng", "Archer", 90, 78, 72, 40, 94);
        ACharacter zhuGeJin = new ACharacter("ZhuGeJin", "Archer", 63, 61, 88, 82, 71);
        ACharacter luSu = new ACharacter("Lu Su", "Infantry", 43, 87, 84, 88, 53);
        ACharacter taiShiCi = new ACharacter("TaiShiCi", "Cavalry", 96, 81, 43, 33, 97);
        ACharacter xiaoQiao = new ACharacter("Xiao Qiao", "Infantry", 42, 52, 89, 77, 34);
        ACharacter daQiao = new ACharacter("Da Qiao", "Cavalry", 39, 62, 90, 62, 41);
        ACharacter zhouTai = new ACharacter("Zhou Tai", "Infantry", 92, 89, 45, 43, 99);
        ACharacter ganNing = new ACharacter("Gan Ning", "Archer", 98, 92, 45, 23, 97);
        ACharacter luMeng = new ACharacter("Lu Meng", "Cavalry", 70, 77, 93, 83, 88);
        ACharacter huangGai = new ACharacter("Huang Gai", "Infantry", 83, 88, 72, 42, 89);

        List<ACharacter> allGenerals = new ArrayList<>();
        allGenerals.add(sunQuan);
        allGenerals.add(zhangZhao);
        allGenerals.add(zhouYu);
        allGenerals.add(xuSheng);
        allGenerals.add(zhuGeJin);
        allGenerals.add(luSu);
        allGenerals.add(taiShiCi);
        allGenerals.add(xiaoQiao);
        allGenerals.add(daQiao);
        allGenerals.add(zhouTai);
        allGenerals.add(ganNing);
        allGenerals.add(luMeng);
        allGenerals.add(huangGai);

        // 2. 构建吴国树形组织架构
        System.out.println("======== Wu Kingdom Hierarchy ========");
        TreeNode king = new TreeNode(sunQuan);
        TreeNode manageChief = new TreeNode(zhangZhao);
        TreeNode militaryChief = new TreeNode(zhouYu);
        king.addChild(manageChief);
        king.addChild(militaryChief);

        for (int i = 3; i < allGenerals.size(); i++) {
            TreeNode node = new TreeNode(allGenerals.get(i));
            if (allGenerals.get(i).getIntelligence() > allGenerals.get(i).getStrength()) {
                manageChief.addChild(node);
            } else {
                militaryChief.addChild(node);
            }
        }
        king.printHierarchy(0);

        // 定义所有需要排序的属性：[属性key, 中文名称]
        String[][] attrList = {
                {"strength", "Strength(武力)"},
                {"leadership", "Leadership(统率)"},
                {"intelligence", "Intelligence(智力)"},
                {"politic", "Politic(政治)"},
                {"hitpoint", "HitPoint(生命值)"}
        };

        // 3. 遍历所有属性，分别使用3种排序算法 + 二分查找
        for (String[] attrItem : attrList) {
            String attrKey = attrItem[0];
            String attrName = attrItem[1];

            // 冒泡排序
            List<ACharacter> list1 = new ArrayList<>(allGenerals);
            bubbleSort(list1, attrKey);
            printList(list1, "Bubble Sort - " + attrName);
            int idx1 = binarySearch(list1, attrKey, 80);
            if (idx1 != -1) {
                System.out.printf("Binary Search for %s (attr ≥ 80): %s (Value: %d)%n",
                        attrName, list1.get(idx1).getName(), getAttr(list1.get(idx1), attrKey));
            } else {
                System.out.printf("Binary Search for %s: No general meets requirement%n", attrName);
            }

            // 选择排序
            List<ACharacter> list2 = new ArrayList<>(allGenerals);
            selectionSort(list2, attrKey);
            printList(list2, "Selection Sort - " + attrName);

            // 插入排序
            List<ACharacter> list3 = new ArrayList<>(allGenerals);
            insertionSort(list3, attrKey);
            printList(list3, "Insertion Sort - " + attrName);
        }

        // 4. 按每个属性推荐 S/A/B/C 队伍
        for (String[] attrItem : attrList) {
            buildTeam(allGenerals, attrItem[0], attrItem[1]);
        }
    }
}