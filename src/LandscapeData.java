import java.awt.event.KeyEvent;
import java.util.Random;

public class LandscapeData {
    private int sunX = 100;
    private int sunY = 100;
    private boolean sunMoving = true;
    private int cloudX1 = 50;
    private int cloudX2 = 300;
    private int cloudX3 = 550;
    private int[][] mountainPeaks;
    private boolean dayTime = true;
    private boolean showStars = false;
    private int mouseX = 0;
    private int mouseY = 0;
    private boolean mousePressed = false;
    private Random random = new Random();
    private int moonPhase = 0;
    private int[][] starPositions;
    private int[][] grassPositions;
    private int[][] flowerPositions;
    private boolean initialized = false;

    public LandscapeData() {
        initializeStaticElements();
    }

    private void initializeStaticElements() {
        if (!initialized) {
            generateMountains();
            generateStaticStars();
            generateStaticGrass();
            generateStaticFlowers();
            initialized = true;
        }
    }

    public void update() {
        if (sunMoving) {
            sunX += 1;
            if (sunX > 800 + 50) {
                sunX = -50;
                dayTime = !dayTime;
            }
            sunY = 100 + (int)(Math.pow((sunX - 400), 2) * 0.001);
        }

        cloudX1 += 1;
        cloudX2 += 2;
        cloudX3 += 1;

        if (cloudX1 > 800 + 100) cloudX1 = -100;
        if (cloudX2 > 800 + 100) cloudX2 = -100;
        if (cloudX3 > 800 + 100) cloudX3 = -100;
    }

    // Геттеры для доступа к данным
    public int getSunX() { return sunX; }
    public int getSunY() { return sunY; }
    public boolean isDayTime() { return dayTime; }
    public boolean isSunMoving() { return sunMoving; }
    public int getCloudX1() { return cloudX1; }
    public int getCloudX2() { return cloudX2; }
    public int getCloudX3() { return cloudX3; }
    public int[][] getMountainPeaks() { return mountainPeaks; }
    public boolean showStars() { return showStars; }
    public int getMoonPhase() { return moonPhase; }
    public int[][] getStarPositions() { return starPositions; }
    public int[][] getGrassPositions() { return grassPositions; }
    public int[][] getFlowerPositions() { return flowerPositions; }
    public int getMouseX() { return mouseX; }
    public int getMouseY() { return mouseY; }
    public boolean isMousePressed() { return mousePressed; }

    public void setMousePosition(int x, int y, boolean pressed) {
        this.mouseX = x;
        this.mouseY = y;
        this.mousePressed = pressed;
    }

    public void handleKeyPress(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_SPACE:
                dayTime = !dayTime;
                if (!dayTime && showStars) {
                    generateStaticStars();
                }
                break;
            case KeyEvent.VK_R:
                generateMountains();
                generateStaticStars();
                break;
            case KeyEvent.VK_S:
                showStars = !showStars;
                if (showStars && !dayTime) {
                    generateStaticStars();
                }
                break;
            case KeyEvent.VK_P:
                sunMoving = !sunMoving;
                break;
            case KeyEvent.VK_M:
                moonPhase = (moonPhase + 1) % 4;
                break;
        }
    }

    // Методы генерации (остаются практически без изменений)
    private void generateMountains() {
        int mountainCount = 6 + random.nextInt(3);
        mountainPeaks = new int[mountainCount][2];
        int width = 800;
        int segmentWidth = width / mountainCount;

        for (int i = 0; i < mountainCount; i++) {
            int minX = i * segmentWidth + 50;
            int maxX = (i + 1) * segmentWidth - 50;
            int peakX = minX + random.nextInt(Math.max(1, maxX - minX));
            int peakHeight = 250 + random.nextInt(150);

            mountainPeaks[i][0] = peakX;
            mountainPeaks[i][1] = peakHeight;
        }
    }

    private void generateStaticStars() {
        int stars = 180;
        starPositions = new int[stars][3];

        for (int i = 0; i < stars; i++) {
            int x = random.nextInt(800);
            int y = random.nextInt(150);

            boolean onMountain = false;
            if (mountainPeaks != null) {
                for (int j = 0; j < mountainPeaks.length; j++) {
                    int mountainTop = 600 - getMountainHeightAt(x, j);
                    if (y > mountainTop - 50) {
                        onMountain = true;
                        break;
                    }
                }
            }

            if (!onMountain) {
                starPositions[i][0] = x;
                starPositions[i][1] = y;
                starPositions[i][2] = 1 + random.nextInt(2);
            } else {
                i--;
            }
        }
    }

    private int getMountainHeightAt(int x, int mountainIndex) {
        if (mountainPeaks == null || mountainIndex < 0 || mountainIndex >= mountainPeaks.length) return 0;

        int peakX = mountainPeaks[mountainIndex][0];
        int peakHeight = mountainPeaks[mountainIndex][1];

        int leftBound, rightBound;

        if (mountainIndex == 0) {
            leftBound = 0;
        } else {
            int leftPeakX = mountainPeaks[mountainIndex - 1][0];
            leftBound = Math.max(0, (peakX + leftPeakX) / 2 - 20);
        }

        if (mountainIndex == mountainPeaks.length - 1) {
            rightBound = 800;
        } else {
            int rightPeakX = mountainPeaks[mountainIndex + 1][0];
            rightBound = Math.min(800, (peakX + rightPeakX) / 2 + 20);
        }

        if (x < leftBound || x > rightBound) return 0;

        if (x <= peakX) {
            double progress = (double)(x - leftBound) / (peakX - leftBound);
            double curve = Math.sin(progress * Math.PI / 2);
            return (int)(peakHeight * curve);
        } else {
            double progress = (double)(rightBound - x) / (rightBound - peakX);
            double curve = Math.sin(progress * Math.PI / 2);
            return (int)(peakHeight * curve);
        }
    }

    private void generateStaticGrass() {
        int grassCount = 600;
        grassPositions = new int[grassCount][4];

        for (int i = 0; i < grassCount; i++) {
            grassPositions[i][0] = random.nextInt(800);
            grassPositions[i][1] = 6 + random.nextInt(18);
            grassPositions[i][2] = random.nextInt(3);
            grassPositions[i][3] = random.nextInt(4);
        }
    }

    private void generateStaticFlowers() {
        flowerPositions = new int[35][2];

        for (int i = 0; i < flowerPositions.length; i++) {
            flowerPositions[i][0] = 20 + random.nextInt(760);
            flowerPositions[i][1] = 470 + random.nextInt(100);
        }
    }
}
