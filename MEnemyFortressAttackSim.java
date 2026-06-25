/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**附加第五步，根据实际地势计算每位将领抵达敌方据点的最短时间
 *
 * @author 许毕圣
 */




import java.util.*;

/**
 * 地形类型枚举
 */
enum Terrain {
    FLAT_ROAD,    // 平坦大道
    FOREST,       // 林地
    SWAMP,        // 沼泽
    PLANK_ROAD    // 栈道
}

/**
 * 兵种类型枚举
 */
enum ArmyType {
    CAVALRY,  // 骑兵
    ARCHER,   // 弓兵
    INFANTRY  // 步兵
}

/**
 * 图的边实体类，存储目标节点、距离、地形
 */
class Edge {
    int to;         // 目标节点编号
    int km;         // 两点距离(千米)
    Terrain terrain;// 道路地形

    /**
     * 边构造方法
     * @param to 目标节点
     * @param km 距离
     * @param terrain 地形类型
     */
    public Edge(int to, int km, Terrain terrain) {
        this.to = to;
        this.km = km;
        this.terrain = terrain;
    }
}

/**
 * 将领实体类，存储将领全部属性
 */
class General {
    String name;         // 将领姓名
    ArmyType armyType;   // 带领兵种
    int strength;        // 武力
    int leadership;      // 统率
    int intelligence;    // 智力
    int politic;         // 政治
    int hitPoint;        // 血量

    /**
     * 将领完整7参数构造方法，与new创建参数严格对应
     * @param name 姓名
     * @param armyType 兵种
     * @param str 武力
     * @param lead 统率
     * @param intel 智力
     * @param pol 政治
     * @param hp 血量
     */
    public General(String name, ArmyType armyType, int str, int lead, int intel, int pol, int hp) {
        this.name = name;
        this.armyType = armyType;
        this.strength = str;
        this.leadership = lead;
        this.intelligence = intel;
        this.politic = pol;
        this.hitPoint = hp;
    }
}

/**
 * Dijkstra算法返回结果封装类
 * minTime：起点到各节点最短行军时间
 * prevNode：前驱节点数组，用于回溯路径
 */
class DijkstraResult {
    double[] minTime;
    int[] prevNode;

    public DijkstraResult(double[] minTime, int[] prevNode) {
        this.minTime = minTime;
        this.prevNode = prevNode;
    }
}

/**
 * 敌方要塞进攻模拟主类
 * 需求：计算每位将领从节点1出发，到2~10号敌方据点的最短单程行军时间
 */
public class MEnemyFortressAttackSim {
    // 地图邻接表，下标对应1~10节点
    private static List<List<Edge>> graph = new ArrayList<>();
    // 全部将领集合
    private static List<General> generalList = new ArrayList<>();
    // 节点总数
    private static final int NODE_COUNT = 10;
    // 起点：孙武大本营节点1
    private static final int START_NODE = 1;

    public static void main(String[] args) {
        // 初始化地图路网
        initGraph();
        // 初始化所有将领数据
        initGenerals();

        // 遍历每一位将领计算最短路径
        for (General general : generalList) {
            System.out.println("=====================================");
            System.out.println("General: " + general.name + " | Army Type: " + general.armyType);
            DijkstraResult result = dijkstra(general.armyType);

            // 遍历所有敌方据点2~10
            for (int targetNode = 2; targetNode <= NODE_COUNT; targetNode++) {
                System.out.print("Fortress " + targetNode + " | Min Travel Time: " + String.format("%.2f", result.minTime[targetNode]) + "h | Route: ");
                printRoute(result.prevNode, targetNode);
                System.out.println();
            }
        }
    }

    /**
     * 初始化整张无向地图所有道路
     */
    private static void initGraph() {
        // 初始化10个节点的空邻接链表
        for (int i = 0; i <= NODE_COUNT; i++) {
            graph.add(new ArrayList<>());
        }

        // ---------------------- 平坦大道道路 ----------------------
        addEdge(1, 6, 20, Terrain.FLAT_ROAD);
        addEdge(1, 3, 18, Terrain.FLAT_ROAD);
        addEdge(5, 6, 17, Terrain.FLAT_ROAD);
        addEdge(7, 8, 19, Terrain.FLAT_ROAD);
        addEdge(7, 9, 17, Terrain.FLAT_ROAD);
        addEdge(1, 10, 16, Terrain.FLAT_ROAD);
        addEdge(9, 10, 18, Terrain.FLAT_ROAD);

        // ---------------------- 林地道路 ----------------------
        addEdge(1, 2, 10, Terrain.FOREST);
        addEdge(5, 7, 10, Terrain.FOREST);
        addEdge(6, 7, 23, Terrain.FOREST);
        addEdge(8, 10, 12, Terrain.FOREST);

        // ---------------------- 沼泽道路 ----------------------
        addEdge(2, 4, 10, Terrain.SWAMP);
        addEdge(3, 4, 12, Terrain.SWAMP);
        addEdge(4, 5, 12, Terrain.SWAMP);
        addEdge(8, 9, 7, Terrain.SWAMP);

        // ---------------------- 栈道道路 ----------------------
        addEdge(3, 7, 28, Terrain.PLANK_ROAD);
        addEdge(6, 8, 35, Terrain.PLANK_ROAD);

        // 无向图双向补全，保证道路双向通行
        addEdge(3, 1, 18, Terrain.FLAT_ROAD);
        addEdge(6, 1, 20, Terrain.FLAT_ROAD);
        addEdge(10, 1, 16, Terrain.FLAT_ROAD);
        addEdge(2, 1, 10, Terrain.FOREST);
        addEdge(4, 2, 10, Terrain.SWAMP);
        addEdge(4, 3, 12, Terrain.SWAMP);
        addEdge(5, 4, 12, Terrain.SWAMP);
        addEdge(6, 5, 17, Terrain.FLAT_ROAD);
        addEdge(7, 5, 10, Terrain.FOREST);
        addEdge(7, 3, 28, Terrain.PLANK_ROAD);
        addEdge(7, 6, 23, Terrain.FOREST);
        addEdge(8, 7, 19, Terrain.FLAT_ROAD);
        addEdge(9, 7, 17, Terrain.FLAT_ROAD);
        addEdge(8, 6, 35, Terrain.PLANK_ROAD);
        addEdge(9, 8, 7, Terrain.SWAMP);
        addEdge(10, 8, 12, Terrain.FOREST);
        addEdge(10, 9, 18, Terrain.FLAT_ROAD);
    }

    /**
     * 添加单向边到邻接表
     * @param from 起点
     * @param to 终点
     * @param km 距离
     * @param terrain 地形
     */
    private static void addEdge(int from, int to, int km, Terrain terrain) {
        graph.get(from).add(new Edge(to, km, terrain));
    }

    /**
     * 初始化全部10名将领数据，参数与构造方法一一对应
     */
    private static void initGenerals() {
        generalList.add(new General("Xu Sheng", ArmyType.ARCHER, 90, 78, 72, 40, 94));
        generalList.add(new General("Zhu Ge Jin", ArmyType.ARCHER, 63, 61, 88, 82, 71));
        generalList.add(new General("Lu Su", ArmyType.INFANTRY, 43, 87, 84, 88, 53));
        generalList.add(new General("Tai Shi Ci", ArmyType.CAVALRY, 96, 81, 43, 33, 97));
        generalList.add(new General("Xiao Qiao", ArmyType.INFANTRY, 42, 52, 89, 77, 34));
        generalList.add(new General("Da Qiao", ArmyType.CAVALRY, 39, 62, 90, 62, 41));
        generalList.add(new General("Zhou Tai", ArmyType.INFANTRY, 92, 89, 72, 43, 99));
        generalList.add(new General("Gan Ning", ArmyType.ARCHER, 98, 92, 45, 23, 97));
        generalList.add(new General("Lu Meng", ArmyType.CAVALRY, 70, 77, 93, 83, 88));
        generalList.add(new General("Huang Gai", ArmyType.INFANTRY, 83, 98, 72, 42, 89));
    }

    /**
     * 计算单段道路行军耗时
     * 公式：耗时 = 距离 ÷ (基础速度 × 地形速度倍率)
     * @param km 道路距离
     * @param terrain 地形
     * @param army 将领兵种
     * @return 该路段花费小时数
     */
    private static double calcTravelTime(int km, Terrain terrain, ArmyType army) {
        double baseSpeed;
        double terrainMultiplier;

        switch (army) {
            case CAVALRY:
                baseSpeed = 2.0;
                switch (terrain) {
                    case FLAT_ROAD: terrainMultiplier = 3.0; break;
                    case FOREST: terrainMultiplier = 0.8; break;
                    case SWAMP: terrainMultiplier = 0.3; break;
                    case PLANK_ROAD: terrainMultiplier = 0.5; break;
                    default: terrainMultiplier = 1.0;
                }
                break;
            case ARCHER:
                baseSpeed = 1.0;
                switch (terrain) {
                    case FLAT_ROAD: terrainMultiplier = 2.0; break;
                    case FOREST: terrainMultiplier = 1.0; break;
                    case SWAMP: terrainMultiplier = 2.5; break;
                    case PLANK_ROAD: terrainMultiplier = 0.5; break;
                    default: terrainMultiplier = 1.0;
                }
                break;
            case INFANTRY:
                baseSpeed = 1.0;
                switch (terrain) {
                    case FLAT_ROAD: terrainMultiplier = 2.0; break;
                    case FOREST: terrainMultiplier = 2.5; break;
                    case SWAMP: terrainMultiplier = 1.0; break;
                    case PLANK_ROAD: terrainMultiplier = 0.5; break;
                    default: terrainMultiplier = 1.0;
                }
                break;
            default:
                baseSpeed = 1.0;
                terrainMultiplier = 1.0;
        }
        double realSpeed = baseSpeed * terrainMultiplier;
        return km / realSpeed;
    }

    /**
     * Dijkstra最短路径算法
     * 权重为行军时间，针对当前兵种单独计算
     * @param army 当前将领兵种
     * @return 最短时间数组 + 前驱路径数组
     */
    private static DijkstraResult dijkstra(ArmyType army) {
        double[] minTime = new double[NODE_COUNT + 1];
        int[] prevNode = new int[NODE_COUNT + 1];
        // 初始化为无穷大
        Arrays.fill(minTime, Double.MAX_VALUE);
        Arrays.fill(prevNode, -1);
        // 起点耗时为0
        minTime[START_NODE] = 0.0;

        // 优先队列：[当前总耗时, 节点编号]，按耗时升序排列
        PriorityQueue<double[]> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> a[0]));
        pq.add(new double[]{0, START_NODE});

        while (!pq.isEmpty()) {
            double[] current = pq.poll();
            double currentTime = current[0];
            int u = (int) current[1];

            // 队列中存在过期记录，直接跳过
            if (currentTime > minTime[u]) {
                continue;
            }

            // 遍历当前节点所有连通边
            for (Edge edge : graph.get(u)) {
                int v = edge.to;
                double segmentTime = calcTravelTime(edge.km, edge.terrain, army);
                double totalTime = currentTime + segmentTime;

                // 找到更短路径，更新
                if (totalTime < minTime[v]) {
                    minTime[v] = totalTime;
                    prevNode[v] = u;
                    pq.add(new double[]{totalTime, v});
                }
            }
        }
        return new DijkstraResult(minTime, prevNode);
    }

    /**
     * 根据前驱数组回溯打印完整路径
     * @param prev 前驱节点数组
     * @param target 目标据点
     */
    private static void printRoute(int[] prev, int target) {
        Deque<Integer> stack = new ArrayDeque<>();
        int cur = target;
        // 从终点倒推回起点
        while (cur != -1) {
            stack.push(cur);
            cur = prev[cur];
        }
        // 正序输出路径
        while (!stack.isEmpty()) {
            System.out.print(stack.pop());
            if (stack.size() > 0) {
                System.out.print(" -> ");
            }
        }
    }
}