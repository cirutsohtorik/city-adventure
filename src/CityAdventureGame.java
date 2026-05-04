import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.Timer;

public class CityAdventureGame extends JFrame {

    static final int GRID_COLS = 20;
    static final int GRID_ROWS = 15;
    static final int CELL_SIZE = 40;
    static final int TICK_MS = 50;
    static final int WIDTH = GRID_COLS * CELL_SIZE;
    static final int HEIGHT = GRID_ROWS * CELL_SIZE;

    static final String[] CITIES = {"Yenifoça", "Karşıyaka", "Kadıköy", "Tunalı"};
    static final String[] EPISODE_DESCRIPTIONS = {
            "Yenifoça'nın sahilinde rüzgar şiddetli esiyor!\n" +
                    "Sahildeki 4 bira şişesini toplamalısın.\n" +
                    "Rüzgar seni rastgele yönlere itecek, dikkatli ol!\n\n" +
                    "Kontrol: WASD tuşları ile hareket et\n" +
                    "Başlamak için ENTER'a bas!",

            "Karşıyaka'nın dar sokaklarında kaybolma!\n" +
                    "Labirent gibi sokak aralarından geçip çıkışa ulaşmalısın.\n" +
                    "Yolda gördüğün tüm gülleri (*) toplamayı unutma!\n" +
                    "Gülleri toplamadan çıkışa ulaşırsan başa dönersin!\n\n" +
                    "Kontrol: WASD tuşları ile hareket et\n" +
                    "Başlamak için ENTER'a bas!",

            "Kadıköy'ün kalabalık sokaklarında 4 kişiyle tanışmalısın!\n" +
                    "Hüma, Ozan, İsmet ve Emre sokakta dolaşıyor.\n" +
                    "Onlara dokunarak tanış, hepsiyle tanışınca episode biter!\n\n" +
                    "Kontrol: WASD tuşları ile hareket et\n" +
                    "Başlamak için ENTER'a bas!",

            "Tunalı'da bir restoranda yemek zamanı!\n" +
                    "5 farklı mutfaktan birini seç, sonra içecek,\n" +
                    "ana yemek ve yan yemek siparişi ver.\n" +
                    "Dikkat: Her seçimde %25 zehirlenme riski var!\n" +
                    "Zehirlenirsen baştan başlarsın.\n\n" +
                    "Kontrol: 1-5 tuşları ile seçim yap\n" +
                    "Başlamak için ENTER'a bas!"
    };

    int currentCityIndex = 0;
    boolean[] cityCompleted = new boolean[4];

    enum GameState {PATH_MAP, EPISODE_INTRO, PLAYING_EPISODE, CONGRATULATIONS}

    GameState gameState = GameState.PATH_MAP;

    int playerX, playerY;
    boolean keyW, keyA, keyS, keyD;

    // --- Yenifoça ---
    List<int[]> beerPositions = new ArrayList<>();
    int beersCollected = 0;
    int windDirX = 0, windDirY = 0;
    int windTimer = 0;
    String beerMessage = "";
    int beerMessageTimer = 0;
    // Umbrella & chair positions for beach theme
    List<int[]> umbrellaPositions = new ArrayList<>();
    List<int[]> chairPositions = new ArrayList<>();

    // --- Karşıyaka ---
    int[][] mazeGrid;
    List<int[]> rosePositions = new ArrayList<>();
    int rosesCollected = 0;
    int totalRoses = 0;
    int[] mazeEnd = new int[2];
    String karsiMessage = "";
    int karsiMessageTimer = 0;

    // --- Kadıköy ---
    static final String[] NPC_NAMES = {"Hüma", "Ozan", "İsmet", "Emre"};
    int[][] npcPositions;
    int[][] npcDirections;
    boolean[] npcMet;
    int npcMoveTimer = 0;
    String kadikoyMessage = "";
    int kadikoyMessageTimer = 0;

    // --- Tunalı ---
    enum TunaliState {SELECT_CUISINE, SELECT_DRINK, SELECT_MAIN, SELECT_SIDE, RESULT}

    TunaliState tunaliState = TunaliState.SELECT_CUISINE;
    static final String[] CUISINE_NAMES = {"Kore Mutfağı", "Türk Mutfağı", "Amerikan Mutfağı", "İtalyan Mutfağı", "Japon Mutfağı"};
    static final String[][] DRINKS = {
            {"Soju", "Makgeolli", "Yuja-cha", "Sikhye", "Banana Milk"},
            {"Ayran", "Türk Çayı", "Şalgam", "Salep", "Türk Kahvesi"},
            {"Cola", "Milkshake", "Lemonade", "Iced Tea", "Root Beer"},
            {"Espresso", "Limoncello", "Aperol Spritz", "Chinotto", "Bellini"},
            {"Matcha", "Sake", "Ramune", "Calpis", "Mugicha"}
    };
    static final String[][] MAINS = {
            {"Bibimbap", "Bulgogi", "Kimchi Jjigae", "Japchae", "Tteokbokki"},
            {"Kebap", "İskender", "Mantı", "Pide", "Köfte"},
            {"Burger", "BBQ Ribs", "Mac & Cheese", "Fried Chicken", "Steak"},
            {"Pizza", "Lasagna", "Risotto", "Ossobuco", "Ravioli"},
            {"Ramen", "Sushi", "Tempura", "Tonkatsu", "Udon"}
    };
    static final String[][] SIDES = {
            {"Kimchi", "Japchae", "Tteok", "Gyeran-jjim", "Kongnamul"},
            {"Mercimek Çorbası", "Cacık", "Patlıcan Salatası", "Humus", "Sarma"},
            {"Fries", "Coleslaw", "Onion Rings", "Corn Bread", "Mashed Potato"},
            {"Bruschetta", "Caprese", "Arancini", "Focaccia", "Minestrone"},
            {"Miso Soup", "Edamame", "Gyoza", "Takoyaki", "Tamagoyaki"}
    };
    int selectedCuisine = -1;
    int selectedDrink = -1;
    int selectedMain = -1;
    int selectedSide = -1;
    boolean tunaliPoisoned = false;
    String tunaliResultMessage = "";
    int tunaliResultTimer = 0;
    boolean tunaliDone = false;

    // --- Congratulations ---
    List<Firework> fireworks = new ArrayList<>();
    Random rand = new Random();
    int congratsTimer = 0;

    GamePanel gamePanel;
    Timer gameTimer;
    int moveCooldown = 0;

    public CityAdventureGame() {
        setTitle("City Adventure");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        gamePanel = new GamePanel();
        gamePanel.setPreferredSize(new Dimension(WIDTH, HEIGHT + 60));
        add(gamePanel);
        pack();
        setLocationRelativeTo(null);
        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e);
            }

            public void keyReleased(KeyEvent e) {
                handleKeyRelease(e);
            }
        });
        setFocusable(true);
        requestFocusInWindow();
        gameState = GameState.PATH_MAP;
        gameTimer = new Timer();
        gameTimer.scheduleAtFixedRate(new TimerTask() {
            public void run() {
                gameTick();
                gamePanel.repaint();
            }
        }, 0, TICK_MS);
        setVisible(true);
    }

    void handleKeyPress(KeyEvent e) {
        int code = e.getKeyCode();
        if (gameState == GameState.CONGRATULATIONS) {
            if (congratsTimer > 20) System.exit(0);
            return;
        }
        if (gameState == GameState.PATH_MAP) {
            if (code == KeyEvent.VK_ENTER) {
                gameState = GameState.EPISODE_INTRO;
            }
            return;
        }
        if (gameState == GameState.EPISODE_INTRO) {
            if (code == KeyEvent.VK_ENTER) {
                startCurrentEpisode();
            }
            return;
        }
        if (gameState == GameState.PLAYING_EPISODE && currentCityIndex == 3) {
            if (code >= KeyEvent.VK_1 && code <= KeyEvent.VK_5) handleTunaliInput(code - KeyEvent.VK_1);
            if (code >= KeyEvent.VK_NUMPAD1 && code <= KeyEvent.VK_NUMPAD5)
                handleTunaliInput(code - KeyEvent.VK_NUMPAD1);
            return;
        }
        switch (code) {
            case KeyEvent.VK_W: keyW = true; break;
            case KeyEvent.VK_A: keyA = true; break;
            case KeyEvent.VK_S: keyS = true; break;
            case KeyEvent.VK_D: keyD = true; break;
        }
    }

    void handleKeyRelease(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_W: keyW = false; break;
            case KeyEvent.VK_A: keyA = false; break;
            case KeyEvent.VK_S: keyS = false; break;
            case KeyEvent.VK_D: keyD = false; break;
        }
    }

    void gameTick() {
        if (gameState == GameState.PLAYING_EPISODE) {
            switch (currentCityIndex) {
                case 0: tickYenifoca(); break;
                case 1: tickKarsiyaka(); break;
                case 2: tickKadikoy(); break;
                case 3: tickTunali(); break;
            }
        } else if (gameState == GameState.CONGRATULATIONS) {
            tickCongratulations();
        }
    }

    void startCurrentEpisode() {
        gameState = GameState.PLAYING_EPISODE;
        playerX = 1;
        playerY = 1;
        keyW = keyA = keyS = keyD = false;
        moveCooldown = 0;
        switch (currentCityIndex) {
            case 0: initYenifoca(); break;
            case 1: initKarsiyaka(); break;
            case 2: initKadikoy(); break;
            case 3: initTunali(); break;
        }
    }

    void completeEpisode() {
        cityCompleted[currentCityIndex] = true;
        currentCityIndex++;
        if (currentCityIndex >= 4) {
            gameState = GameState.CONGRATULATIONS;
            congratsTimer = 0;
        } else {
            gameState = GameState.PATH_MAP;
        }
    }

    // ======================= YENİFOÇA =======================
    void initYenifoca() {
        beerPositions.clear();
        beersCollected = 0;
        beerMessage = "";
        beerMessageTimer = 0;
        windTimer = 0;
        Set<String> used = new HashSet<>();
        used.add("1,1");
        // Reserve umbrella/chair spots
        umbrellaPositions.clear();
        chairPositions.clear();
        // Place umbrellas on sand area (rows 5-12, cols 2-17)
        for (int i = 0; i < 6; i++) {
            int ux = 2 + rand.nextInt(14);
            int uy = 5 + rand.nextInt(7);
            String key = ux + "," + uy;
            if (!used.contains(key)) {
                used.add(key);
                umbrellaPositions.add(new int[]{ux, uy});
                // Chair next to umbrella
                if (uy + 1 < GRID_ROWS) {
                    String ck = ux + "," + (uy + 1);
                    if (!used.contains(ck)) {
                        used.add(ck);
                        chairPositions.add(new int[]{ux, uy + 1});
                    }
                }
            }
        }
        while (beerPositions.size() < 4) {
            int bx = rand.nextInt(GRID_COLS);
            int by = rand.nextInt(GRID_ROWS);
            String key = bx + "," + by;
            if (!used.contains(key)) {
                used.add(key);
                beerPositions.add(new int[]{bx, by});
            }
        }
        randomizeWind();
    }

    void randomizeWind() {
        int dir = rand.nextInt(4);
        switch (dir) {
            case 0: windDirX = 0; windDirY = -1; break;
            case 1: windDirX = 0; windDirY = 1; break;
            case 2: windDirX = -1; windDirY = 0; break;
            case 3: windDirX = 1; windDirY = 0; break;
        }
    }

    void tickYenifoca() {
        if (moveCooldown <= 0) {
            int dx = 0, dy = 0;
            if (keyW) dy = -1;
            if (keyS) dy = 1;
            if (keyA) dx = -1;
            if (keyD) dx = 1;
            if (dx != 0 || dy != 0) {
                int nx = playerX + dx, ny = playerY + dy;
                if (nx >= 0 && nx < GRID_COLS && ny >= 0 && ny < GRID_ROWS) {
                    playerX = nx;
                    playerY = ny;
                }
                moveCooldown = 1;
            }
        } else moveCooldown--;

        windTimer++;
        if (windTimer >= 4) {
            windTimer = 0;
            int nx = playerX + windDirX, ny = playerY + windDirY;
            if (nx >= 0 && nx < GRID_COLS && ny >= 0 && ny < GRID_ROWS) {
                playerX = nx;
                playerY = ny;
            }
            if (rand.nextInt(3) == 0) randomizeWind();
        }

        Iterator<int[]> it = beerPositions.iterator();
        while (it.hasNext()) {
            int[] beer = it.next();
            if (beer[0] == playerX && beer[1] == playerY) {
                it.remove();
                beersCollected++;
                beerMessage = "Bira şişesi toplandı!";
                beerMessageTimer = 20;
            }
        }
        if (beerMessageTimer > 0) beerMessageTimer--;
        if (beerPositions.isEmpty()) completeEpisode();
    }

    // ======================= KARŞIYAKA =======================
    void initKarsiyaka() {
        rosesCollected = 0;
        karsiMessage = "";
        karsiMessageTimer = 0;
        generateMaze();
    }

    void generateMaze() {
        int mw = (GRID_COLS - 1) / 2;
        int mh = (GRID_ROWS - 1) / 2;
        mazeGrid = new int[GRID_ROWS][GRID_COLS];
        for (int[] row : mazeGrid) Arrays.fill(row, 0);
        boolean[][] visited = new boolean[mh][mw];
        Stack<int[]> stack = new Stack<>();
        visited[0][0] = true;
        stack.push(new int[]{0, 0});
        mazeGrid[1][1] = 1;
        while (!stack.isEmpty()) {
            int[] cur = stack.peek();
            int cx = cur[0], cy = cur[1];
            List<int[]> neighbors = new ArrayList<>();
            int[][] dirs = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
            for (int[] d : dirs) {
                int nx = cx + d[0], ny = cy + d[1];
                if (nx >= 0 && nx < mw && ny >= 0 && ny < mh && !visited[ny][nx])
                    neighbors.add(new int[]{nx, ny, d[0], d[1]});
            }
            if (neighbors.isEmpty()) {
                stack.pop();
            } else {
                int[] next = neighbors.get(rand.nextInt(neighbors.size()));
                visited[next[1]][next[0]] = true;
                mazeGrid[1 + cur[1] * 2 + next[3]][1 + cur[0] * 2 + next[2]] = 1;
                mazeGrid[1 + next[1] * 2][1 + next[0] * 2] = 1;
                stack.push(new int[]{next[0], next[1]});
            }
        }
        playerX = 1;
        playerY = 1;
        mazeEnd[0] = 1 + (mw - 1) * 2;
        mazeEnd[1] = 1 + (mh - 1) * 2;
        rosePositions.clear();
        List<int[]> pathCells = new ArrayList<>();
        for (int r = 0; r < GRID_ROWS; r++)
            for (int c = 0; c < GRID_COLS; c++)
                if (mazeGrid[r][c] == 1 && !(c == 1 && r == 1) && !(c == mazeEnd[0] && r == mazeEnd[1]))
                    pathCells.add(new int[]{c, r});
        Collections.shuffle(pathCells, rand);
        totalRoses = Math.min(5, pathCells.size());
        for (int i = 0; i < totalRoses; i++) rosePositions.add(pathCells.get(i));
    }

    void tickKarsiyaka() {
        if (moveCooldown <= 0) {
            int dx = 0, dy = 0;
            if (keyW) dy = -1;
            if (keyS) dy = 1;
            if (keyA) dx = -1;
            if (keyD) dx = 1;
            if (dx != 0 || dy != 0) {
                int nx = playerX + dx, ny = playerY + dy;
                if (nx >= 0 && nx < GRID_COLS && ny >= 0 && ny < GRID_ROWS && mazeGrid[ny][nx] == 1) {
                    playerX = nx;
                    playerY = ny;
                }
                moveCooldown = 1;
            }
        } else moveCooldown--;

        Iterator<int[]> it = rosePositions.iterator();
        while (it.hasNext()) {
            int[] rose = it.next();
            if (rose[0] == playerX && rose[1] == playerY) {
                it.remove();
                rosesCollected++;
                karsiMessage = "Gül toplandı! (" + rosesCollected + "/" + totalRoses + ")";
                karsiMessageTimer = 20;
            }
        }
        if (karsiMessageTimer > 0) karsiMessageTimer--;

        if (playerX == mazeEnd[0] && playerY == mazeEnd[1]) {
            if (rosesCollected >= totalRoses) completeEpisode();
            else {
                karsiMessage = "Tüm gülleri toplamalısın! Baştan başla!";
                karsiMessageTimer = 30;
                initKarsiyaka();
            }
        }
    }

    // ======================= KADIKÖY =======================
    void initKadikoy() {
        npcPositions = new int[NPC_NAMES.length][2];
        npcDirections = new int[NPC_NAMES.length][2];
        npcMet = new boolean[NPC_NAMES.length];
        npcMoveTimer = 0;
        kadikoyMessage = "";
        kadikoyMessageTimer = 0;
        playerX = GRID_COLS / 2;
        playerY = GRID_ROWS / 2;
        for (int i = 0; i < NPC_NAMES.length; i++) {
            do {
                npcPositions[i][0] = rand.nextInt(GRID_COLS);
                npcPositions[i][1] = rand.nextInt(GRID_ROWS);
            } while (npcPositions[i][0] == playerX && npcPositions[i][1] == playerY);
            randomizeNpcDir(i);
            npcMet[i] = false;
        }
    }

    void randomizeNpcDir(int i) {
        int[][] dirs = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}, {0, 0}};
        int[] d = dirs[rand.nextInt(dirs.length)];
        npcDirections[i] = new int[]{d[0], d[1]};
    }

    void tickKadikoy() {
        if (moveCooldown <= 0) {
            int dx = 0, dy = 0;
            if (keyW) dy = -1;
            if (keyS) dy = 1;
            if (keyA) dx = -1;
            if (keyD) dx = 1;
            if (dx != 0 || dy != 0) {
                int nx = playerX + dx, ny = playerY + dy;
                if (nx >= 0 && nx < GRID_COLS && ny >= 0 && ny < GRID_ROWS) {
                    playerX = nx;
                    playerY = ny;
                }
                moveCooldown = 1;
            }
        } else moveCooldown--;

        npcMoveTimer++;
        if (npcMoveTimer >= 3) {
            npcMoveTimer = 0;
            for (int i = 0; i < NPC_NAMES.length; i++) {
                if (rand.nextInt(3) == 0) randomizeNpcDir(i);
                int nx = npcPositions[i][0] + npcDirections[i][0];
                int ny = npcPositions[i][1] + npcDirections[i][1];
                if (nx >= 0 && nx < GRID_COLS && ny >= 0 && ny < GRID_ROWS) {
                    npcPositions[i][0] = nx;
                    npcPositions[i][1] = ny;
                } else randomizeNpcDir(i);
            }
        }

        for (int i = 0; i < NPC_NAMES.length; i++) {
            if (!npcMet[i] && npcPositions[i][0] == playerX && npcPositions[i][1] == playerY) {
                npcMet[i] = true;
                kadikoyMessage = NPC_NAMES[i] + " ile tanıştın!";
                kadikoyMessageTimer = 20;
            }
        }
        if (kadikoyMessageTimer > 0) kadikoyMessageTimer--;

        boolean allMet = true;
        for (boolean m : npcMet) if (!m) { allMet = false; break; }
        if (allMet) completeEpisode();
    }

    // ======================= TUNALI =======================
    void initTunali() {
        tunaliState = TunaliState.SELECT_CUISINE;
        selectedCuisine = selectedDrink = selectedMain = selectedSide = -1;
        tunaliPoisoned = false;
        tunaliResultMessage = "";
        tunaliResultTimer = 0;
        tunaliDone = false;
    }

    void handleTunaliInput(int index) {
        if (tunaliDone || tunaliResultTimer > 0) return;
        switch (tunaliState) {
            case SELECT_CUISINE:
                selectedCuisine = index;
                tunaliState = TunaliState.SELECT_DRINK;
                break;
            case SELECT_DRINK:
                selectedDrink = index;
                if (checkPoison()) return;
                tunaliState = TunaliState.SELECT_MAIN;
                break;
            case SELECT_MAIN:
                selectedMain = index;
                if (checkPoison()) return;
                tunaliState = TunaliState.SELECT_SIDE;
                break;
            case SELECT_SIDE:
                selectedSide = index;
                if (checkPoison()) return;
                tunaliResultMessage = "Tebrikler! Zehirlenmediniz!";
                tunaliResultTimer = 40;
                tunaliDone = true;
                break;
        }
    }

    boolean checkPoison() {
        if (rand.nextInt(4) == 0) {
            tunaliPoisoned = true;
            tunaliResultMessage = "Zehirlendiniz! Baştan başlıyorsunuz...";
            tunaliResultTimer = 40;
            return true;
        }
        return false;
    }

    void tickTunali() {
        if (tunaliResultTimer > 0) {
            tunaliResultTimer--;
            if (tunaliResultTimer == 0) {
                if (tunaliPoisoned) initTunali();
                else if (tunaliDone) completeEpisode();
            }
        }
    }

    // ======================= CONGRATULATIONS =======================
    void tickCongratulations() {
        congratsTimer++;
        if (congratsTimer % 5 == 0) fireworks.add(new Firework(rand.nextInt(WIDTH), rand.nextInt(HEIGHT), rand));
        Iterator<Firework> it = fireworks.iterator();
        while (it.hasNext()) {
            Firework fw = it.next();
            fw.tick();
            if (fw.dead()) it.remove();
        }
    }

    // ======================= CHARACTER DRAWING =======================

    // Ana karakter: uzun düz mavi saç, koyu kahverengi göz, siyah kıyafet
    void drawMainCharacter(Graphics2D g, int gx, int gy) {
        int cx = gx * CELL_SIZE + CELL_SIZE / 2;
        int cy = gy * CELL_SIZE + CELL_SIZE / 2;
        g.setStroke(new BasicStroke(2));

        // Head (skin)
        g.setColor(new Color(255, 220, 185));
        g.fillOval(cx - 7, cy - 18, 14, 14);

        // Eyes (dark brown)
        g.setColor(new Color(60, 30, 10));
        g.fillOval(cx - 4, cy - 14, 3, 3);
        g.fillOval(cx + 1, cy - 14, 3, 3);

        // Long straight blue hair
        g.setColor(new Color(30, 80, 180));
        g.setStroke(new BasicStroke(2));
        // Hair top
        g.fillArc(cx - 9, cy - 20, 18, 14, 0, 180);
        // Long strands left
        g.fillRect(cx - 9, cy - 14, 3, 20);
        // Long strands right
        g.fillRect(cx + 6, cy - 14, 3, 20);
        // Middle hair over forehead
        g.fillRect(cx - 6, cy - 20, 12, 5);

        // Body (black shirt)
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(3));
        g.drawLine(cx, cy - 4, cx, cy + 8);
        // Shirt fill
        g.fillRect(cx - 5, cy - 4, 10, 12);

        // Arms (black sleeves)
        g.setStroke(new BasicStroke(2));
        g.drawLine(cx - 5, cy, cx - 10, cy + 6);
        g.drawLine(cx + 5, cy, cx + 10, cy + 6);
        // Hands
        g.setColor(new Color(255, 220, 185));
        g.fillOval(cx - 12, cy + 4, 4, 4);
        g.fillOval(cx + 8, cy + 4, 4, 4);

        // Legs (black pants)
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(2));
        g.drawLine(cx - 2, cy + 8, cx - 6, cy + 18);
        g.drawLine(cx + 2, cy + 8, cx + 6, cy + 18);

        // Shoes
        g.setColor(new Color(40, 40, 40));
        g.fillRect(cx - 8, cy + 16, 5, 3);
        g.fillRect(cx + 3, cy + 16, 5, 3);
    }

    // Ozan: kısa düz saç, siyah göz, baggy kıyafet
    void drawOzan(Graphics2D g, int gx, int gy, boolean met) {
        int cx = gx * CELL_SIZE + CELL_SIZE / 2;
        int cy = gy * CELL_SIZE + CELL_SIZE / 2;
        g.setStroke(new BasicStroke(2));

        // Head
        g.setColor(new Color(240, 210, 175));
        g.fillOval(cx - 7, cy - 18, 14, 14);

        // Eyes (black)
        g.setColor(Color.BLACK);
        g.fillOval(cx - 4, cy - 14, 3, 3);
        g.fillOval(cx + 1, cy - 14, 3, 3);

        // Short straight dark hair
        g.setColor(new Color(30, 25, 20));
        g.fillArc(cx - 8, cy - 20, 16, 10, 0, 180);
        g.fillRect(cx - 7, cy - 18, 14, 4);

        // Body - baggy hoodie
        Color bodyColor = met ? new Color(0, 180, 0) : new Color(100, 100, 120);
        g.setColor(bodyColor);
        g.fillRoundRect(cx - 8, cy - 4, 16, 14, 5, 5);
        // Hood outline
        g.setColor(bodyColor.darker());
        g.drawRoundRect(cx - 8, cy - 4, 16, 14, 5, 5);

        // Arms (baggy sleeves)
        g.setColor(bodyColor);
        g.fillRoundRect(cx - 14, cy - 2, 7, 10, 3, 3);
        g.fillRoundRect(cx + 7, cy - 2, 7, 10, 3, 3);
        // Hands
        g.setColor(new Color(240, 210, 175));
        g.fillOval(cx - 13, cy + 6, 4, 4);
        g.fillOval(cx + 9, cy + 6, 4, 4);

        // Baggy pants
        g.setColor(new Color(50, 50, 60));
        g.fillRoundRect(cx - 7, cy + 10, 6, 10, 3, 3);
        g.fillRoundRect(cx + 1, cy + 10, 6, 10, 3, 3);

        // Shoes
        g.setColor(Color.WHITE);
        g.fillRect(cx - 8, cy + 18, 6, 3);
        g.fillRect(cx + 2, cy + 18, 6, 3);
    }

    // Hüma: kumral uzun düz saç, yeşil göz, kısa boy, açık renk kıyafet
    void drawHuma(Graphics2D g, int gx, int gy, boolean met) {
        int cx = gx * CELL_SIZE + CELL_SIZE / 2;
        int cy = gy * CELL_SIZE + CELL_SIZE / 2 + 3; // shorter, shift down
        g.setStroke(new BasicStroke(2));

        // Head (slightly smaller / higher to look shorter)
        g.setColor(new Color(255, 220, 190));
        g.fillOval(cx - 6, cy - 15, 12, 12);

        // Eyes (green)
        g.setColor(new Color(34, 139, 34));
        g.fillOval(cx - 3, cy - 12, 3, 3);
        g.fillOval(cx + 1, cy - 12, 3, 3);

        // Long straight auburn/kumral hair
        g.setColor(new Color(139, 90, 43));
        g.fillArc(cx - 8, cy - 17, 16, 12, 0, 180);
        // Long strands
        g.fillRect(cx - 8, cy - 12, 3, 18);
        g.fillRect(cx + 5, cy - 12, 3, 18);
        g.fillRect(cx - 5, cy - 17, 10, 4);

        // Body - light colored top
        Color bodyColor = met ? new Color(0, 200, 0) : new Color(255, 200, 220);
        g.setColor(bodyColor);
        g.fillRoundRect(cx - 5, cy - 3, 10, 10, 4, 4);

        // Arms
        g.setStroke(new BasicStroke(2));
        g.setColor(bodyColor);
        g.drawLine(cx - 5, cy, cx - 9, cy + 5);
        g.drawLine(cx + 5, cy, cx + 9, cy + 5);
        g.setColor(new Color(255, 220, 190));
        g.fillOval(cx - 11, cy + 3, 4, 4);
        g.fillOval(cx + 7, cy + 3, 4, 4);

        // Skirt (light)
        g.setColor(met ? new Color(0, 180, 0) : new Color(220, 220, 240));
        g.fillRect(cx - 5, cy + 7, 10, 6);

        // Legs (shorter)
        g.setColor(new Color(255, 220, 190));
        g.setStroke(new BasicStroke(2));
        g.drawLine(cx - 2, cy + 13, cx - 4, cy + 18);
        g.drawLine(cx + 2, cy + 13, cx + 4, cy + 18);

        // Shoes
        g.setColor(new Color(200, 180, 200));
        g.fillRect(cx - 6, cy + 16, 4, 3);
        g.fillRect(cx + 2, cy + 16, 4, 3);
    }

    // İsmet: dalgalı orta saç, siyah göz, baggy gri kıyafet
    void drawIsmet(Graphics2D g, int gx, int gy, boolean met) {
        int cx = gx * CELL_SIZE + CELL_SIZE / 2;
        int cy = gy * CELL_SIZE + CELL_SIZE / 2;
        g.setStroke(new BasicStroke(2));

        // Head
        g.setColor(new Color(245, 215, 180));
        g.fillOval(cx - 7, cy - 18, 14, 14);

        // Eyes (black)
        g.setColor(Color.BLACK);
        g.fillOval(cx - 4, cy - 14, 3, 3);
        g.fillOval(cx + 1, cy - 14, 3, 3);

        // Wavy medium-length dark hair
        g.setColor(new Color(40, 30, 20));
        g.fillArc(cx - 9, cy - 21, 18, 12, 0, 180);
        // Wavy sides
        for (int i = 0; i < 3; i++) {
            int wy = cy - 14 + i * 4;
            g.fillOval(cx - 10, wy, 5, 5);
            g.fillOval(cx + 5, wy, 5, 5);
        }
        g.fillRect(cx - 6, cy - 21, 12, 5);

        // Body - baggy gray hoodie
        Color bodyColor = met ? new Color(0, 180, 0) : new Color(140, 140, 145);
        g.setColor(bodyColor);
        g.fillRoundRect(cx - 9, cy - 4, 18, 14, 6, 6);
        g.setColor(bodyColor.darker());
        g.drawRoundRect(cx - 9, cy - 4, 18, 14, 6, 6);
        // Hoodie pocket
        g.setColor(bodyColor.darker());
        g.drawRect(cx - 5, cy + 4, 10, 4);

        // Arms (baggy)
        g.setColor(bodyColor);
        g.fillRoundRect(cx - 15, cy - 2, 7, 11, 3, 3);
        g.fillRoundRect(cx + 8, cy - 2, 7, 11, 3, 3);
        g.setColor(new Color(245, 215, 180));
        g.fillOval(cx - 14, cy + 7, 4, 4);
        g.fillOval(cx + 10, cy + 7, 4, 4);

        // Baggy pants (gray)
        g.setColor(new Color(100, 100, 105));
        g.fillRoundRect(cx - 8, cy + 10, 7, 10, 3, 3);
        g.fillRoundRect(cx + 1, cy + 10, 7, 10, 3, 3);

        // Shoes
        g.setColor(new Color(60, 60, 60));
        g.fillRect(cx - 9, cy + 18, 6, 3);
        g.fillRect(cx + 3, cy + 18, 6, 3);
    }

    // Emre: kısa sarı saç, yeşil göz, şort ve tişört
    void drawEmre(Graphics2D g, int gx, int gy, boolean met) {
        int cx = gx * CELL_SIZE + CELL_SIZE / 2;
        int cy = gy * CELL_SIZE + CELL_SIZE / 2;
        g.setStroke(new BasicStroke(2));

        // Head
        g.setColor(new Color(250, 218, 185));
        g.fillOval(cx - 7, cy - 18, 14, 14);

        // Eyes (green)
        g.setColor(new Color(34, 139, 34));
        g.fillOval(cx - 4, cy - 14, 3, 3);
        g.fillOval(cx + 1, cy - 14, 3, 3);

        // Short blonde hair
        g.setColor(new Color(240, 210, 80));
        g.fillArc(cx - 8, cy - 20, 16, 10, 0, 180);
        g.fillRect(cx - 7, cy - 18, 14, 3);

        // T-shirt
        Color shirtColor = met ? new Color(0, 200, 0) : new Color(60, 130, 200);
        g.setColor(shirtColor);
        g.fillRoundRect(cx - 7, cy - 4, 14, 11, 4, 4);

        // Short sleeves
        g.setColor(shirtColor);
        g.fillRoundRect(cx - 11, cy - 3, 5, 6, 2, 2);
        g.fillRoundRect(cx + 6, cy - 3, 5, 6, 2, 2);

        // Arms (bare)
        g.setColor(new Color(250, 218, 185));
        g.setStroke(new BasicStroke(2));
        g.drawLine(cx - 10, cy + 2, cx - 10, cy + 8);
        g.drawLine(cx + 10, cy + 2, cx + 10, cy + 8);
        g.fillOval(cx - 12, cy + 6, 4, 4);
        g.fillOval(cx + 8, cy + 6, 4, 4);

        // Shorts
        Color shortColor = met ? new Color(0, 150, 0) : new Color(50, 50, 50);
        g.setColor(shortColor);
        g.fillRect(cx - 6, cy + 7, 5, 6);
        g.fillRect(cx + 1, cy + 7, 5, 6);

        // Bare legs
        g.setColor(new Color(250, 218, 185));
        g.setStroke(new BasicStroke(2));
        g.drawLine(cx - 3, cy + 13, cx - 5, cy + 18);
        g.drawLine(cx + 3, cy + 13, cx + 5, cy + 18);

        // Sneakers
        g.setColor(Color.WHITE);
        g.fillRect(cx - 7, cy + 16, 5, 3);
        g.fillRect(cx + 3, cy + 16, 5, 3);
    }

    void drawNPC(Graphics2D g, int index, int gx, int gy, boolean met) {
        switch (index) {
            case 0: drawHuma(g, gx, gy, met); break;
            case 1: drawOzan(g, gx, gy, met); break;
            case 2: drawIsmet(g, gx, gy, met); break;
            case 3: drawEmre(g, gx, gy, met); break;
        }
    }

    // ======================= DRAWING =======================
    class GamePanel extends JPanel {
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            switch (gameState) {
                case PATH_MAP: drawPathMap(g2); break;
                case EPISODE_INTRO: drawEpisodeIntro(g2); break;
                case PLAYING_EPISODE: drawEpisode(g2); break;
                case CONGRATULATIONS: drawCongratulations(g2); break;
            }
        }
    }

    void drawPathMap(Graphics2D g) {
        // Background gradient green
        g.setColor(new Color(34, 139, 34));
        g.fillRect(0, 0, WIDTH, HEIGHT + 60);
        // Some decorative bushes/trees
        g.setColor(new Color(20, 110, 20));
        for (int i = 0; i < 12; i++) {
            int bx = (i * 97 + 23) % WIDTH;
            int by = (i * 73 + 41) % (HEIGHT + 60);
            g.fillOval(bx, by, 40 + (i % 3) * 15, 30 + (i % 2) * 10);
        }

        int[] pathXs = {WIDTH / 2 - 30, WIDTH / 2 + 60, WIDTH / 2 - 50, WIDTH / 2 + 40};
        int pathStartY = HEIGHT + 20;
        int pathStepY = (HEIGHT - 30) / 4;

        // Draw path
        g.setStroke(new BasicStroke(52, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 4; i++) {
            int y1 = pathStartY - i * pathStepY;
            int y2 = pathStartY - (i + 1) * pathStepY;
            int x1 = pathXs[i];
            int x2 = (i < 3) ? pathXs[i + 1] : pathXs[i] - 20;
            g.setColor(new Color(255, 255, 255, 60));
            g.drawLine(x1, y1, x2, y2);
            g.setStroke(new BasicStroke(46, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(210, 180, 140));
            g.drawLine(x1, y1, x2, y2);
            g.setStroke(new BasicStroke(52, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        }
        // Dotted center line on path
        g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{8, 12}, 0));
        g.setColor(new Color(255, 255, 255, 120));
        for (int i = 0; i < 4; i++) {
            int y1 = pathStartY - i * pathStepY;
            int y2 = pathStartY - (i + 1) * pathStepY;
            int x1 = pathXs[i];
            int x2 = (i < 3) ? pathXs[i + 1] : pathXs[i] - 20;
            g.drawLine(x1, y1, x2, y2);
        }

        g.setStroke(new BasicStroke(2));
        for (int i = 0; i < 4; i++) {
            int cx = pathXs[i];
            int cy = pathStartY - i * pathStepY;

            if (cityCompleted[i]) g.setColor(new Color(0, 200, 0));
            else if (i == currentCityIndex) g.setColor(new Color(255, 215, 0));
            else g.setColor(new Color(150, 150, 150));
            g.fillOval(cx - 25, cy - 25, 50, 50);
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(3));
            g.drawOval(cx - 25, cy - 25, 50, 50);
            g.setStroke(new BasicStroke(2));

            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 20));
            FontMetrics fm = g.getFontMetrics();
            String num = String.valueOf(i + 1);
            g.drawString(num, cx - fm.stringWidth(num) / 2, cy + 7);

            if (cityCompleted[i]) g.setColor(new Color(0, 220, 0));
            else if (i == currentCityIndex) g.setColor(Color.YELLOW);
            else g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 14));
            fm = g.getFontMetrics();
            g.drawString(CITIES[i], cx - fm.stringWidth(CITIES[i]) / 2, cy + 42);
        }

        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.PLAIN, 16));
        String msg = "ENTER → " + CITIES[currentCityIndex] + " episode'una başla!";
        FontMetrics fm = g.getFontMetrics();
        g.drawString(msg, WIDTH / 2 - fm.stringWidth(msg) / 2, 25);
    }

    void drawEpisodeIntro(Graphics2D g) {
        // Dark overlay background
        g.setColor(new Color(20, 20, 40));
        g.fillRect(0, 0, WIDTH, HEIGHT + 60);

        // Decorative border
        g.setColor(new Color(255, 215, 0));
        g.setStroke(new BasicStroke(3));
        g.drawRoundRect(30, 30, WIDTH - 60, HEIGHT, 20, 20);

        // Episode title
        g.setColor(Color.YELLOW);
        g.setFont(new Font("SansSerif", Font.BOLD, 28));
        FontMetrics fm = g.getFontMetrics();
        String title = "Episode " + (currentCityIndex + 1) + ": " + CITIES[currentCityIndex];
        g.drawString(title, WIDTH / 2 - fm.stringWidth(title) / 2, 80);

        // Divider line
        g.setColor(new Color(255, 215, 0, 100));
        g.setStroke(new BasicStroke(2));
        g.drawLine(80, 95, WIDTH - 80, 95);

        // Description text
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.PLAIN, 16));
        fm = g.getFontMetrics();
        String[] lines = EPISODE_DESCRIPTIONS[currentCityIndex].split("\n");
        int textY = 130;
        for (String line : lines) {
            if (line.contains("ENTER")) {
                g.setColor(new Color(100, 255, 100));
                g.setFont(new Font("SansSerif", Font.BOLD, 18));
                fm = g.getFontMetrics();
            }
            g.drawString(line, WIDTH / 2 - fm.stringWidth(line) / 2, textY);
            textY += 28;
            if (line.contains("ENTER")) {
                g.setColor(Color.WHITE);
                g.setFont(new Font("SansSerif", Font.PLAIN, 16));
                fm = g.getFontMetrics();
            }
        }

        // Small character preview
        drawMainCharacter(g, GRID_COLS / 2, GRID_ROWS - 2);
    }

    void drawEpisode(Graphics2D g) {
        switch (currentCityIndex) {
            case 0: drawYenifoca(g); break;
            case 1: drawKarsiyaka(g); break;
            case 2: drawKadikoy(g); break;
            case 3: drawTunali(g); break;
        }
    }

    // --- YENIFOÇA DRAW (Beach Theme) ---
    void drawYenifoca(Graphics2D g) {
        // Sky
        g.setColor(new Color(135, 200, 250));
        g.fillRect(0, 0, WIDTH, HEIGHT / 3);
        // Sky gradient
        for (int y = 0; y < HEIGHT / 3; y++) {
            float ratio = (float) y / (HEIGHT / 3);
            int r = (int) (100 + 55 * ratio);
            int gr = (int) (180 + 40 * ratio);
            int b = (int) (255 - 20 * ratio);
            g.setColor(new Color(r, gr, b));
            g.drawLine(0, y, WIDTH, y);
        }

        // Sun
        g.setColor(new Color(255, 230, 80, 200));
        g.fillOval(WIDTH - 90, 10, 60, 60);
        g.setColor(new Color(255, 240, 100, 80));
        g.fillOval(WIDTH - 100, 0, 80, 80);

        // Clouds
        g.setColor(new Color(255, 255, 255, 180));
        g.fillOval(60, 20, 70, 30);
        g.fillOval(80, 10, 60, 30);
        g.fillOval(100, 22, 50, 25);
        g.fillOval(250, 30, 60, 25);
        g.fillOval(270, 22, 50, 28);
        g.fillOval(450, 15, 65, 28);

        // Sea (top portion)
        int seaEnd = HEIGHT / 3 + 40;
        for (int y = HEIGHT / 3; y < seaEnd; y++) {
            float ratio = (float) (y - HEIGHT / 3) / 40f;
            int r = (int) (30 + 20 * ratio);
            int gr2 = (int) (100 + 60 * ratio);
            int b = (int) (200 - 30 * ratio);
            g.setColor(new Color(r, gr2, b));
            g.drawLine(0, y, WIDTH, y);
        }
        // Waves
        g.setColor(new Color(255, 255, 255, 100));
        g.setStroke(new BasicStroke(2));
        for (int i = 0; i < 5; i++) {
            int wy = HEIGHT / 3 + 8 + i * 8;
            for (int x = 0; x < WIDTH; x += 40) {
                g.drawArc(x + (i % 2) * 20, wy, 30, 8, 0, 180);
            }
        }

        // Shore line / foam
        g.setColor(new Color(255, 255, 255, 150));
        g.setStroke(new BasicStroke(3));
        int shoreY = seaEnd;
        for (int x = 0; x < WIDTH; x += 30) {
            g.drawArc(x, shoreY - 5, 25, 10, 0, 180);
        }

        // Sand
        g.setColor(new Color(240, 220, 170));
        g.fillRect(0, seaEnd, WIDTH, HEIGHT - seaEnd + 60);
        // Sand texture dots
        g.setColor(new Color(220, 200, 150, 100));
        for (int i = 0; i < 80; i++) {
            int sx = (i * 137 + 29) % WIDTH;
            int sy = seaEnd + (i * 89 + 13) % (HEIGHT - seaEnd);
            g.fillOval(sx, sy, 3, 3);
        }

        // Umbrellas
        for (int[] umb : umbrellaPositions) {
            int ux = umb[0] * CELL_SIZE + CELL_SIZE / 2;
            int uy = umb[1] * CELL_SIZE + CELL_SIZE / 2;
            // Pole
            g.setColor(new Color(139, 90, 43));
            g.setStroke(new BasicStroke(2));
            g.drawLine(ux, uy - 15, ux, uy + 12);
            // Umbrella top (colorful)
            Color[] umbColors = {new Color(255, 80, 80), new Color(255, 200, 50), new Color(80, 180, 255), new Color(255, 120, 200)};
            Color uc = umbColors[(umb[0] + umb[1]) % umbColors.length];
            g.setColor(uc);
            g.fillArc(ux - 16, uy - 24, 32, 20, 0, 180);
            g.setColor(uc.darker());
            g.drawArc(ux - 16, uy - 24, 32, 20, 0, 180);
            // Stripes
            g.setColor(new Color(255, 255, 255, 80));
            g.fillArc(ux - 8, uy - 24, 8, 20, 0, 180);
        }

        // Beach chairs
        for (int[] ch : chairPositions) {
            int chx = ch[0] * CELL_SIZE + 5;
            int chy = ch[1] * CELL_SIZE + 10;
            // Chair frame
            g.setColor(new Color(139, 90, 43));
            g.setStroke(new BasicStroke(2));
            g.drawLine(chx, chy, chx + 8, chy + 18);
            g.drawLine(chx + 28, chy, chx + 20, chy + 18);
            // Seat fabric
            g.setColor(new Color(0, 100, 200));
            g.fillRect(chx + 2, chy + 2, 26, 8);
            // Back
            g.fillRect(chx, chy - 4, 8, 10);
        }

        // Beer bottles
        for (int[] beer : beerPositions) {
            int bx = beer[0] * CELL_SIZE;
            int by = beer[1] * CELL_SIZE;
            // Bottle body
            g.setColor(new Color(100, 60, 20));
            g.fillRoundRect(bx + 14, by + 8, 12, 24, 4, 4);
            // Bottle neck
            g.setColor(new Color(100, 60, 20));
            g.fillRect(bx + 17, by + 2, 6, 8);
            // Cap
            g.setColor(new Color(200, 170, 50));
            g.fillRect(bx + 16, by + 1, 8, 4);
            // Label
            g.setColor(new Color(255, 230, 150));
            g.fillRect(bx + 15, by + 14, 10, 8);
            // Shine
            g.setColor(new Color(255, 255, 255, 80));
            g.fillRect(bx + 22, by + 8, 2, 20);
        }

        // Wind indicator
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRoundRect(5, HEIGHT + 2, 130, 25, 10, 10);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        String windStr = "Rüzgar: ";
        if (windDirX == 1) windStr += "→ Sağa";
        else if (windDirX == -1) windStr += "← Sola";
        else if (windDirY == -1) windStr += "↑ Yukarı";
        else windStr += "↓ Aşağı";
        g.drawString(windStr, 12, HEIGHT + 19);

        // Player
        drawMainCharacter(g, playerX, playerY);

        // Beer counter
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRoundRect(WIDTH - 165, 5, 160, 35, 10, 10);
        g.setColor(new Color(255, 215, 0));
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.drawString("Bira: " + (4 - beersCollected) + " / 4", WIDTH - 150, 28);

        if (beerMessageTimer > 0) {
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRoundRect(WIDTH / 2 - 110, HEIGHT + 30, 220, 28, 10, 10);
            g.setColor(Color.YELLOW);
            g.setFont(new Font("SansSerif", Font.BOLD, 16));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(beerMessage, WIDTH / 2 - fm.stringWidth(beerMessage) / 2, HEIGHT + 50);
        }

        g.setColor(new Color(255, 255, 255, 200));
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.drawString("Episode 1: Yenifoça - Biraları Topla!", 140, HEIGHT + 19);
    }

    // --- KARŞIYAKA DRAW ---
    void drawKarsiyaka(Graphics2D g) {
        // Karşıyaka Kordon atmosphere - warm evening tones
        g.setColor(new Color(60, 45, 40));
        g.fillRect(0, 0, WIDTH, HEIGHT + 60);

        for (int r = 0; r < GRID_ROWS; r++) {
            for (int c = 0; c < GRID_COLS; c++) {
                int px = c * CELL_SIZE, py = r * CELL_SIZE;
                if (mazeGrid[r][c] == 0) {
                    // Walls - old stone buildings
                    g.setColor(new Color(110, 85, 70));
                    g.fillRect(px, py, CELL_SIZE, CELL_SIZE);
                    g.setColor(new Color(90, 70, 55));
                    for (int by2 = 0; by2 < CELL_SIZE; by2 += 10) {
                        int offset = (by2 / 10 % 2 == 0) ? 0 : CELL_SIZE / 2;
                        g.drawLine(px + offset, py + by2, px + offset, py + by2 + 10);
                        g.drawLine(px, py + by2, px + CELL_SIZE, py + by2);
                    }
                    if ((r + c) % 5 == 0 && r > 0 && c > 0) {
                        g.setColor(new Color(255, 220, 100, 120));
                        g.fillRect(px + 12, py + 8, 16, 14);
                        g.setColor(new Color(80, 60, 50));
                        g.drawRect(px + 12, py + 8, 16, 14);
                        g.drawLine(px + 20, py + 8, px + 20, py + 22);
                    }
                } else {
                    // Path - cobblestone street
                    g.setColor(new Color(180, 170, 155));
                    g.fillRect(px, py, CELL_SIZE, CELL_SIZE);
                    g.setColor(new Color(160, 150, 135));
                    for (int sy = 0; sy < CELL_SIZE; sy += 8) {
                        int off = (sy / 8 % 2 == 0) ? 0 : 6;
                        for (int sx = off; sx < CELL_SIZE; sx += 12) {
                            g.drawRoundRect(px + sx, py + sy, 10, 6, 2, 2);
                        }
                    }
                }
            }
        }

        // Finish marker - fully visible
        int fx = mazeEnd[0] * CELL_SIZE, fy = mazeEnd[1] * CELL_SIZE;
        g.setColor(new Color(0, 200, 0, 180));
        g.fillRect(fx, fy, CELL_SIZE, CELL_SIZE);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 10));
        FontMetrics fmFin = g.getFontMetrics();
        String finTxt = "FİNİŞ";
        g.drawString(finTxt, fx + CELL_SIZE / 2 - fmFin.stringWidth(finTxt) / 2, fy + CELL_SIZE / 2 + 4);
        // Flag
        g.setColor(new Color(200, 50, 50));
        g.fillRect(fx + 4, fy + 2, 2, 18);
        g.fillRect(fx + 6, fy + 2, 10, 7);

        // Roses
        g.setColor(Color.RED);
        g.setFont(new Font("SansSerif", Font.BOLD, 28));
        for (int[] rose : rosePositions)
            g.drawString("*", rose[0] * CELL_SIZE + 10, rose[1] * CELL_SIZE + 30);

        // Player
        drawMainCharacter(g, playerX, playerY);

        // Rose counter
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRoundRect(WIDTH - 175, 5, 170, 35, 10, 10);
        g.setColor(Color.RED);
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.drawString("Güller: " + rosesCollected + " / " + totalRoses, WIDTH - 165, 28);

        if (karsiMessageTimer > 0) {
            g.setColor(Color.YELLOW);
            g.setFont(new Font("SansSerif", Font.BOLD, 16));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(karsiMessage, WIDTH / 2 - fm.stringWidth(karsiMessage) / 2, HEIGHT + 25);
        }
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.drawString("Episode 2: Karşıyaka - Labirenti Çöz & Gülleri Topla!", 10, HEIGHT + 50);
    }

    // ========== KADIKÖY - Urban street theme ==========
    void drawKadikoy(Graphics2D g) {
        g.setColor(new Color(140, 135, 130));
        g.fillRect(0, 0, WIDTH, HEIGHT + 60);
        for (int r = 0; r < GRID_ROWS; r++) {
            for (int c = 0; c < GRID_COLS; c++) {
                int px = c * CELL_SIZE, py = r * CELL_SIZE;
                g.setColor(new Color(130 + ((r + c) % 2) * 15, 125 + ((r + c) % 2) * 15, 120 + ((r + c) % 2) * 15));
                g.fillRect(px, py, CELL_SIZE, CELL_SIZE);
            }
        }
        g.setColor(new Color(200, 200, 180, 80));
        g.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{10, 10}, 0));
        for (int c = 0; c < GRID_COLS; c += 5)
            g.drawLine(c * CELL_SIZE, 0, c * CELL_SIZE, HEIGHT);
        g.setStroke(new BasicStroke(2));
        // Trees
        int[] treeXs = {0, 5, 12, 19};
        for (int tx : treeXs) {
            g.setColor(new Color(100, 70, 40));
            g.fillRect(tx * CELL_SIZE + 17, 2, 6, 20);
            g.setColor(new Color(34, 130, 34));
            g.fillOval(tx * CELL_SIZE + 5, -8, 30, 25);
        }
        // NPCs
        for (int i = 0; i < NPC_NAMES.length; i++) {
            drawNPC(g, i, npcPositions[i][0], npcPositions[i][1], npcMet[i]);
            g.setFont(new Font("SansSerif", Font.BOLD, 11));
            FontMetrics fm = g.getFontMetrics();
            int nx = npcPositions[i][0] * CELL_SIZE + CELL_SIZE / 2 - fm.stringWidth(NPC_NAMES[i]) / 2;
            int ny = npcPositions[i][1] * CELL_SIZE - 5;
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRoundRect(nx - 3, ny - 12, fm.stringWidth(NPC_NAMES[i]) + 6, 16, 5, 5);
            g.setColor(npcMet[i] ? new Color(0, 220, 0) : Color.WHITE);
            g.drawString(NPC_NAMES[i], nx, ny);
        }
        // Player
        drawMainCharacter(g, playerX, playerY);
        // Counter
        int metCount = 0;
        for (boolean m : npcMet) if (m) metCount++;
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRoundRect(WIDTH - 195, 5, 190, 35, 10, 10);
        g.setColor(Color.YELLOW);
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.drawString("Tanışılan: " + metCount + " / " + NPC_NAMES.length, WIDTH - 185, 28);
        if (kadikoyMessageTimer > 0) {
            g.setColor(new Color(0, 255, 0));
            g.setFont(new Font("SansSerif", Font.BOLD, 18));
            FontMetrics fm = g.getFontMetrics();
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRoundRect(WIDTH / 2 - fm.stringWidth(kadikoyMessage) / 2 - 10, HEIGHT + 8,
                    fm.stringWidth(kadikoyMessage) + 20, 28, 10, 10);
            g.setColor(new Color(0, 255, 0));
            g.drawString(kadikoyMessage, WIDTH / 2 - fm.stringWidth(kadikoyMessage) / 2, HEIGHT + 28);
        }
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.drawString("Episode 3: Kadıköy - Herkesle Tanış!", 10, HEIGHT + 50);
    }

    // ========== TUNALI - Restaurant theme ==========
    void drawTunali(Graphics2D g) {
        for (int y = 0; y < HEIGHT + 60; y++) {
            float ratio = (float) y / (HEIGHT + 60);
            g.setColor(new Color((int) (55 - 15 * ratio), (int) (30 - 10 * ratio), (int) (65 - 15 * ratio)));
            g.drawLine(0, y, WIDTH, y);
        }
        // Warm lights
        for (int i = 0; i < 8; i++) {
            int lx = 50 + i * 100;
            g.setColor(new Color(255, 200, 80, 40));
            g.fillOval(lx - 20, 5, 40, 40);
            g.setColor(new Color(255, 220, 100, 100));
            g.fillOval(lx - 8, 12, 16, 16);
        }

        if (tunaliResultTimer > 0) {
            g.setColor(tunaliPoisoned ? Color.RED : Color.GREEN);
            g.setFont(new Font("SansSerif", Font.BOLD, 28));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(tunaliResultMessage, WIDTH / 2 - fm.stringWidth(tunaliResultMessage) / 2, HEIGHT / 2);
            return;
        }

        String title = "";
        String[] options = null;
        switch (tunaliState) {
            case SELECT_CUISINE: title = "Mutfak Seçin (1-5):"; options = CUISINE_NAMES; break;
            case SELECT_DRINK: title = CUISINE_NAMES[selectedCuisine] + " - İçecek Seçin (1-5):"; options = DRINKS[selectedCuisine]; break;
            case SELECT_MAIN: title = CUISINE_NAMES[selectedCuisine] + " - Ana Yemek Seçin (1-5):"; options = MAINS[selectedCuisine]; break;
            case SELECT_SIDE: title = CUISINE_NAMES[selectedCuisine] + " - Yan Yemek Seçin (1-5):"; options = SIDES[selectedCuisine]; break;
        }

        g.setColor(Color.YELLOW);
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(title, WIDTH / 2 - fm.stringWidth(title) / 2, 50);

        if (options != null) {
            int cardW = 140, cardH = 160, gap = 15;
            int totalW = 5 * cardW + 4 * gap;
            int startX = (WIDTH - totalW) / 2;
            int cardY = 80;
            Color[] cardColors = {
                    new Color(200, 60, 60), new Color(60, 140, 200), new Color(200, 160, 40),
                    new Color(60, 180, 100), new Color(180, 80, 180)
            };
            for (int i = 0; i < 5; i++) {
                int cx = startX + i * (cardW + gap);
                g.setColor(new Color(0, 0, 0, 80));
                g.fillRoundRect(cx + 3, cardY + 3, cardW, cardH, 15, 15);
                g.setColor(cardColors[i]);
                g.fillRoundRect(cx, cardY, cardW, cardH, 15, 15);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(2));
                g.drawRoundRect(cx, cardY, cardW, cardH, 15, 15);
                g.setFont(new Font("SansSerif", Font.BOLD, 32));
                fm = g.getFontMetrics();
                String numStr = String.valueOf(i + 1);
                g.drawString(numStr, cx + cardW / 2 - fm.stringWidth(numStr) / 2, cardY + 50);
                g.setFont(new Font("SansSerif", Font.BOLD, 13));
                fm = g.getFontMetrics();
                String opt = options[i];
                if (fm.stringWidth(opt) > cardW - 10) {
                    int mid = opt.length() / 2;
                    int space = opt.indexOf(' ', mid);
                    if (space == -1) space = mid;
                    String l1 = opt.substring(0, space), l2 = opt.substring(space).trim();
                    g.drawString(l1, cx + cardW / 2 - fm.stringWidth(l1) / 2, cardY + 90);
                    g.drawString(l2, cx + cardW / 2 - fm.stringWidth(l2) / 2, cardY + 108);
                } else {
                    g.drawString(opt, cx + cardW / 2 - fm.stringWidth(opt) / 2, cardY + 95);
                }
                g.setFont(new Font("SansSerif", Font.ITALIC, 10));
                g.setColor(new Color(255, 255, 255, 150));
                String warn = "%25 zehir riski!";
                fm = g.getFontMetrics();
                g.drawString(warn, cx + cardW / 2 - fm.stringWidth(warn) / 2, cardY + cardH - 15);
                g.setColor(Color.WHITE);
            }
        }
        // Selections
        int infoY = 290;
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g.setColor(new Color(200, 200, 200));
        if (selectedCuisine >= 0) { g.drawString("Mutfak: " + CUISINE_NAMES[selectedCuisine], 20, infoY); infoY += 20; }
        if (selectedDrink >= 0) { g.drawString("İçecek: " + DRINKS[selectedCuisine][selectedDrink], 20, infoY); infoY += 20; }
        if (selectedMain >= 0) { g.drawString("Ana Yemek: " + MAINS[selectedCuisine][selectedMain], 20, infoY); infoY += 20; }
        if (selectedSide >= 0) { g.drawString("Yan Yemek: " + SIDES[selectedCuisine][selectedSide], 20, infoY); }
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.drawString("Episode 4: Tunalı - Zehirlenmeden Ye!", 10, HEIGHT + 50);
    }

    // ========== CONGRATULATIONS ==========
    void drawCongratulations(Graphics2D g) {
        g.setColor(new Color(10, 10, 30));
        g.fillRect(0, 0, WIDTH, HEIGHT + 60);
        for (Firework fw : fireworks) fw.draw(g);
        g.setFont(new Font("SansSerif", Font.BOLD, 48));
        FontMetrics fm = g.getFontMetrics();
        String text = "TEBRİKLER!";
        int tx = WIDTH / 2 - fm.stringWidth(text) / 2, ty = HEIGHT / 2;
        g.setColor(new Color(255, 200, 0, 100));
        g.drawString(text, tx - 2, ty - 2);
        g.drawString(text, tx + 2, ty + 2);
        g.setColor(Color.YELLOW);
        g.drawString(text, tx, ty);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));
        String sub = "Tüm şehirleri başarıyla tamamladın!";
        fm = g.getFontMetrics();
        g.drawString(sub, WIDTH / 2 - fm.stringWidth(sub) / 2, ty + 50);
        g.setFont(new Font("SansSerif", Font.ITALIC, 14));
        String exit = "Çıkmak için herhangi bir tuşa bas...";
        fm = g.getFontMetrics();
        g.setColor(new Color(255, 255, 255, (int) (128 + 127 * Math.sin(congratsTimer * 0.1))));
        g.drawString(exit, WIDTH / 2 - fm.stringWidth(exit) / 2, ty + 90);
    }

    // ======================= FIREWORK =======================
    static class Firework {
        List<float[]> particles = new ArrayList<>();
        Color color;
        int age = 0;

        Firework(int x, int y, Random rand) {
            Color[] colors = {Color.RED, Color.YELLOW, Color.CYAN, Color.MAGENTA, Color.GREEN, Color.ORANGE, Color.PINK};
            color = colors[rand.nextInt(colors.length)];
            for (int i = 0; i < 30; i++) {
                double angle = rand.nextDouble() * Math.PI * 2;
                double speed = 1 + rand.nextDouble() * 4;
                particles.add(new float[]{x, y, (float) (Math.cos(angle) * speed), (float) (Math.sin(angle) * speed), 30 + rand.nextInt(20)});
            }
        }

        void tick() {
            age++;
            for (float[] p : particles) { p[0] += p[2]; p[1] += p[3]; p[3] += 0.1f; p[4] -= 1; }
        }

        boolean dead() { return age > 60; }

        void draw(Graphics2D g) {
            for (float[] p : particles) {
                if (p[4] > 0) {
                    int alpha = Math.min(255, (int) (p[4] * 8));
                    g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
                    int size = Math.max(2, (int) (p[4] / 10));
                    g.fillOval((int) p[0], (int) p[1], size, size);
                }
            }
        }
    }

    // ======================= MAIN =======================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(CityAdventureGame::new);
    }
}
