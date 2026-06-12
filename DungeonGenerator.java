
// package com.jrds.model;
import java.util.*;

public class DungeonGenerator {
    private static final int GRID_SIZE = 10; // 10x10网格
    private static final int ROOM_PIXEL_WIDTH = 1200; // 房间像素宽度
    private static final int ROOM_PIXEL_HEIGHT = 600; // 房间像素高度

    private List<Room> rooms;
    private int[][] dungeonMap; // 地牢地图矩阵（用于控制台打印）

    public DungeonGenerator() {
        this.rooms = new ArrayList<>();
        this.dungeonMap = new int[GRID_SIZE][GRID_SIZE];
    }

     public void generateDungeon(int roomCount) {
        // generateDungeonDFS(roomCount);
        generateDungeonBFS(roomCount);
    }

    /**
     * BFS地牢生成算法 - 进阶版
     * 使用队列实现广度优先遍历，确保房间ID按层次递增
     * 在dungeonMap中标记房间ID而非简单的1
     */
    public List<Room> generateDungeonBFS(int roomCount) {
        rooms.clear();
        // 清空地牢矩阵
        for (int i = 0; i < GRID_SIZE; i++) {
            Arrays.fill(dungeonMap[i], 0);
        }

        Random random = new Random();
        int startX = GRID_SIZE / 2;
        int startY = 0;// zhongyazuofang

        // ====== 手动创建第二个房间（ID=2），固定在初始房间右侧 ======
        int secondRoomX = startX;
        int secondRoomY = startY + 1; // 右侧邻居（假设Y轴正方向为右）

        // 创建起始房间（ID = 1）
        Room startRoom = new Room(1, startX, startY, ROOM_PIXEL_WIDTH, ROOM_PIXEL_HEIGHT);
        rooms.add(startRoom);
        dungeonMap[startX][startY] = startRoom.getRoomId(); // 起始房间标记为1

        // 使用队列进行BFS（核心改动：Stack → Queue）
        Queue<Room> queue = new LinkedList<>();
        queue.offer(startRoom);

        // 检查右侧是否在网格范围内且未被占用
        if (secondRoomY < GRID_SIZE && dungeonMap[secondRoomX][secondRoomY] == 0) {
            Room secondRoom = new Room(2, secondRoomX, secondRoomY,
                    ROOM_PIXEL_WIDTH, ROOM_PIXEL_HEIGHT);
            rooms.add(secondRoom);
            dungeonMap[secondRoomX][secondRoomY] = secondRoom.getRoomId(); // 标记为房间ID=2

            // 连接起始房间和第二个房间（右侧方向）
            connectRooms(startRoom, secondRoom, 1); // 假设direction=1代表右侧
            System.out.println("[固定生成] 第二个房间固定在初始房间右侧，位置: (" + secondRoomX + ", " + secondRoomY + ")");

            // 将第二个房间加入BFS队列
            queue.offer(secondRoom);
        } else {
            System.err.println("[警告] 初始房间右侧无法生成第二个房间，网格边界或已被占用！");
            // 如果右侧无法生成，可以选择其他方向或终止
        }

        int roomCounter = 3; // 初始两个，下一步语句自增 下一个房间从3开始

        while (!queue.isEmpty() && rooms.size() < roomCount) {
            Room currentRoom = queue.poll(); // BFS：从队列头部取出（FIFO）
            currentRoom.setVisited(true);

            // 获取当前房间的未访问邻居
            List<int[]> neighbors = getUnvisitedNeighbors(currentRoom.getX(), currentRoom.getY());

            // 保证安全性，其他三册不生成房间
            if (currentRoom.getRoomId() == 1) {
                // 过滤掉非右侧方向的邻居
                neighbors.removeIf(n -> n[2] != 1); // 只保留direction=1（右侧）
                System.out.println("[限制] 初始房间仅允许右侧方向生成房间");
            }

            // 随机打乱邻居列表，引入随机性
            Collections.shuffle(neighbors, random);

            // BFS特性：一次性处理当前房间的所有可达邻居
            // 而不是像DFS那样只选择一个邻居深入
            for (int[] neighbor : neighbors) {
                if (rooms.size() >= roomCount)
                    break; // 达到房间数量上限

                int nx = neighbor[0];
                int ny = neighbor[1];
                int direction = neighbor[2];

                // 创建新房间，ID按顺序递增
                Room newRoom = new Room(roomCounter++, nx, ny,
                        ROOM_PIXEL_WIDTH, ROOM_PIXEL_HEIGHT);
                rooms.add(newRoom);

                // 关键修改：dungeonMap标记为房间ID（第i个房间）
                dungeonMap[nx][ny] = roomCounter; // 标记为房间ID

                // 连接两个房间
                connectRooms(currentRoom, newRoom, direction);

                // 将新房间加入队列（BFS的核心：所有邻居都入队）
                queue.offer(newRoom);
            }
        }

        return rooms;
    }

    // /**
    // * 使用随机DFS算法生成房间连通图，深度优先
    // * @param roomCount 要生成的房间数量
    // * @return 生成的房间列表
    // */
    public List<Room> generateDungeonDFS(int roomCount) {
        rooms.clear();
        // 清空地牢矩阵
        for (int i = 0; i < GRID_SIZE; i++) {
            Arrays.fill(dungeonMap[i], 0);
        }

        Random random = new Random();
        // 从左上角开始
        int startX = 0;
        int startY = 0;

        // 创建起始房间
        Room startRoom = new Room(0, startX, startY, ROOM_PIXEL_WIDTH, ROOM_PIXEL_HEIGHT);
        rooms.add(startRoom);
        dungeonMap[startX][startY] = 1; // 标记为房间

        // 使用栈进行随机DFS
        Stack<Room> stack = new Stack<>();
        stack.push(startRoom);

        int roomCounter = 1;

        while (!stack.isEmpty() && rooms.size() < roomCount) {
            Room currentRoom = stack.peek();
            currentRoom.setVisited(true);

            // 获取当前房间的未访问邻居
            List<int[]> neighbors = getUnvisitedNeighbors(currentRoom.getX(), currentRoom.getY());

            if (!neighbors.isEmpty() && rooms.size() < roomCount) {
                // 随机选择一个邻居
                int[] selectedNeighbor = neighbors.get(random.nextInt(neighbors.size()));
                int nx = selectedNeighbor[0];
                int ny = selectedNeighbor[1];
                int direction = selectedNeighbor[2];

                // 创建新房间
                Room newRoom = new Room(roomCounter++, nx, ny,
                        ROOM_PIXEL_WIDTH, ROOM_PIXEL_HEIGHT);
                rooms.add(newRoom);
                dungeonMap[nx][ny] = roomCounter; // 标记为房间

                // 连接两个房间
                connectRooms(currentRoom, newRoom, direction);

                // 将新房间入栈
                stack.push(newRoom);
            } else {
                // 当前房间没有未访问的邻居，回溯
                stack.pop();
            }
        }

        return rooms;
    }

    /**
     * 获取未访问的邻居坐标和方向
     */
    private List<int[]> getUnvisitedNeighbors(int x, int y) {
        List<int[]> neighbors = new ArrayList<>();

        // 四个方向：上(0)、右(1)、下(2)、左(3)
        int[][] directions = { { -1, 0, 0 }, { 0, 1, 1 }, { 1, 0, 2 }, { 0, -1, 3 } };

        for (int[] dir : directions) {
            int nx = x + dir[0];
            int ny = y + dir[1];

            // 检查边界
            if (nx >= 0 && nx < GRID_SIZE && ny >= 0 && ny < GRID_SIZE) {
                if (dungeonMap[nx][ny] == 0) { // 未访问
                    neighbors.add(new int[] { nx, ny, dir[2] });
                }
            }
        }

        return neighbors;
    }

    /**
     * 连接两个相邻的房间
     */
    private void connectRooms(Room room1, Room room2, int direction) {
        switch (direction) {
            case 0: // 上
                room1.setNorthRoom(room2);
                room2.setSouthRoom(room1);
                break;
            case 1: // 右
                room1.setEastRoom(room2);
                room2.setWestRoom(room1);
                break;
            case 2: // 下
                room1.setSouthRoom(room2);
                room2.setNorthRoom(room1);
                break;
            case 3: // 左
                room1.setWestRoom(room2);
                room2.setEastRoom(room1);
                break;
        }
    }

    /**
     * 打印地牢地图矩阵到控制台
     * 1表示房间，0表示空位
     */
    public void printDungeonMap() {
        System.out.println("\n=== 地牢地图矩阵 ===");
        System.out.println("图例: 1=房间, 0=空位");
        System.out.println("网格大小: " + GRID_SIZE + "x" + GRID_SIZE);
        System.out.println("房间数量: " + rooms.size());
        System.out.println();

        // 打印列号
        System.out.print("    ");
        for (int j = 0; j < GRID_SIZE; j++) {
            System.out.printf("%2d ", j);
        }
        System.out.println();

        // 打印分隔线
        System.out.print("    ");
        for (int j = 0; j < GRID_SIZE; j++) {
            System.out.print("---");
        }
        System.out.println();

        // 打印矩阵内容
        for (int i = 0; i < GRID_SIZE; i++) {
            System.out.printf("%2d |", i); // 行号
            for (int j = 0; j < GRID_SIZE; j++) {
                if (dungeonMap[i][j] != 0) {
                    System.out.print(" ■ "); // 房间用黑色方块表示
                } else {
                    System.out.print(" □ "); // 空位用白色方块表示
                }
            }
            System.out.println();
        }
        System.out.println("\n=== 地图生成完成 ===");
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public int[][] getDungeonMap() {
        return dungeonMap;
    }

    public int getGridSize() {
        return GRID_SIZE;
    }
}