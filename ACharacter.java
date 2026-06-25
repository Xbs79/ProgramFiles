/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author 许毕圣
 * 
 * 
 * 完成第一步，创建吴国机制
 */import java.util.List;
 import java.util.ArrayList;
public class ACharacter {
    private String name;
    private String armyType;
    private int strength;
    private int leadership;
    private int intelligence;
    private int politic;
    private int hitPoint;

    public ACharacter(String name, String armyType, int strength, int leadership,
                     int intelligence, int politic, int hitPoint) {
        this.name = name;
        this.armyType = armyType;
        this.strength = strength;
        this.leadership = leadership;
        this.intelligence = intelligence;
        this.politic = politic;
        this.hitPoint = hitPoint;
    }

    // 判断该武将应属于哪个部门
    public String getDepartment() {
        if (intelligence > strength) {
            return "Management Department";
        } else if (strength > intelligence) {
            return "Military Department";
        } else {
            return "Neutral (can be assigned to either)";
        }
    }

    public void printInfo() {
        System.out.printf("Name: %-8s | Type: %-6s | Str: %2d | Ldr: %2d | Int: %2d | Pol: %2d | HP: %2d | Dept: %s%n",
                name, armyType, strength, leadership, intelligence, politic, hitPoint, getDepartment());
    }

    // Getters
    public String getName() { return name; }
    public String getArmyType() { return armyType; }
    public int getStrength() { return strength; }
    public int getLeadership() { return leadership; }
    public int getIntelligence() { return intelligence; }
    public int getPolitic() { return politic; }
    public int getHitPoint() { return hitPoint; }
}
class TreeNode {
    private ACharacter character;
    private List<TreeNode> children;

    public TreeNode(ACharacter character) {
        this.character = character;
        this.children = new ArrayList<>();
    }

    public void addChild(TreeNode child) {
        this.children.add(child);
    }

    public List<TreeNode> getChildren() {
        return children;
    }

    public ACharacter getCharacter() {
        return character;
    }

    // 递归打印层级结构（带缩进）
    public void printHierarchy(int level) {
        String indent = "  ".repeat(level);
        System.out.println(indent + "- " + character.getName() + " (" + character.getDepartment() + ")");
        for (TreeNode child : children) {
            child.printHierarchy(level + 1);
        }
    }
}
class WuKingdomHierarchy {
    public static void main(String[] args) {
        // ----------------------
        // Step 1: 创建所有角色
        // ----------------------
        ACharacter sunQuan = new ACharacter("Sun Quan", "Cavalry", 96, 98, 72, 77, 95);
        ACharacter zhangZhao = new ACharacter("Zhang Zhao", "Archer", 22, 80, 89, 99, 60);
        ACharacter zhouYu = new ACharacter("Zhou Yu", "Cavalry", 80, 86, 97, 80, 90);

        ACharacter xuSheng = new ACharacter("Xu Sheng", "Archer", 90, 78, 72, 40, 94);
        ACharacter zhuGeJin = new ACharacter("Zhu Ge Jin", "Archer", 63, 61, 88, 82, 71);
        ACharacter luSu = new ACharacter("Lu Su", "Infantry", 43, 87, 84, 88, 53);
        ACharacter taiShiCi = new ACharacter("Tai Shi Ci", "Cavalry", 96, 81, 43, 33, 97);
        ACharacter xiaoQiao = new ACharacter("Xiao Qiao", "Infantry", 42, 52, 89, 77, 34);
        ACharacter daQiao = new ACharacter("Da Qiao", "Cavalry", 39, 62, 90, 62, 41);
        ACharacter zhouTai = new ACharacter("Zhou Tai", "Infantry", 92, 89, 72, 43, 99);
        ACharacter ganNing = new ACharacter("Gan Ning", "Archer", 98, 92, 45, 23, 97);
        ACharacter luMeng = new ACharacter("Lu Meng", "Cavalry", 70, 77, 93, 83, 88);
        ACharacter huangGai = new ACharacter("Huang Gai", "Infantry", 83, 88, 72, 42, 89);

        // ----------------------
        // Step 2: 创建树节点
        // ----------------------
        TreeNode emperor = new TreeNode(sunQuan);
        TreeNode chiefManagement = new TreeNode(zhangZhao);
        TreeNode chiefMilitary = new TreeNode(zhouYu);

        // 按规则分配到部门
        List<ACharacter> generals = List.of(
                xuSheng, zhuGeJin, luSu, taiShiCi,
                xiaoQiao, daQiao, zhouTai, ganNing, luMeng, huangGai
        );

        for (ACharacter g : generals) {
            TreeNode generalNode = new TreeNode(g);
            if (g.getIntelligence() > g.getStrength()) {
                chiefManagement.addChild(generalNode);
            } else if (g.getStrength() > g.getIntelligence()) {
                chiefMilitary.addChild(generalNode);
            } else {
                // 平局时可自行选择，这里暂时放到军事部
                chiefMilitary.addChild(generalNode);
            }
        }

        // ----------------------
        // Step 3: 构建三层树结构
        // ----------------------
        emperor.addChild(chiefManagement);
        emperor.addChild(chiefMilitary);

        // ----------------------
        // Step 4: 打印层级结果
        // ----------------------
        System.out.println("===== Wu Kingdom Hierarchy =====");
        emperor.printHierarchy(0);

        // 可选：打印每个武将的详细信息
        System.out.println("\n===== All Generals Info =====");
        for (ACharacter g : generals) {
            g.printInfo();
        }
    }
}
