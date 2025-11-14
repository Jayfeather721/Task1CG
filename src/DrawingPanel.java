import javax.swing.*;
import java.awt.*;

public class DrawingPanel extends JPanel {
    private LandscapeData data;

    public DrawingPanel(LandscapeData data) {
        this.data = data;
        setPreferredSize(new Dimension(800, 600));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawSky(g2d);
        drawSunMoon(g2d);
        drawStars(g2d);
        drawMountains(g2d);
        drawGround(g2d);
        drawClouds(g2d);
        drawInteractiveElements(g2d);
        drawUI(g2d);
    }

    private void drawSky(Graphics2D g2d) {
        GradientPaint gradient;
        if (data.isDayTime()) {
            gradient = new GradientPaint(0, 0, new Color(135, 206, 235), 0, getHeight()/2, new Color(200, 230, 255));
        } else {
            gradient = new GradientPaint(0, 0, new Color(25, 25, 112), 0, getHeight()/2, new Color(70, 70, 140));
        }
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, getWidth(), getHeight());
    }

    private void drawSunMoon(Graphics2D g2d) {
        if (data.isDayTime()) {
            g2d.setColor(Color.YELLOW);
            g2d.fillOval(data.getSunX(), data.getSunY(), 60, 60);

            g2d.setColor(new Color(255, 255, 0, 80));
            for (int i = 1; i <= 3; i++) {
                g2d.fillOval(data.getSunX() - i*10, data.getSunY() - i*10, 60 + i*20, 60 + i*20);
            }
        } else {
            drawMoon(g2d, data.getSunX(), data.getSunY(), 50);
        }
    }

    private void drawMoon(Graphics2D g2d, int x, int y, int size) {
        g2d.setColor(Color.WHITE);
        g2d.fillOval(x, y, size, size);

        g2d.setColor(new Color(25, 25, 112));
        switch (data.getMoonPhase()) {
            case 0: break;
            case 1: g2d.fillOval(x - size/4, y, size, size); break;
            case 2: g2d.fillOval(x - size/2, y, size, size); break;
            case 3: g2d.fillOval(x + size/4, y, size, size); break;
        }

        g2d.setColor(new Color(255, 255, 255, 60));
        g2d.fillOval(x - 10, y - 10, size + 20, size + 20);
    }

    private void drawStars(Graphics2D g2d) {
        if (!data.isDayTime() && data.showStars() && data.getStarPositions() != null) {
            for (int i = 0; i < data.getStarPositions().length; i++) {
                int x = data.getStarPositions()[i][0];
                int y = data.getStarPositions()[i][1];
                int size = data.getStarPositions()[i][2];

                g2d.setColor(Color.WHITE);
                g2d.fillOval(x, y, size, size);

                if (size > 1) {
                    g2d.fillOval(x - 1, y, size, size);
                    g2d.fillOval(x + 1, y, size, size);
                }
            }
        }
    }

    private void drawMountains(Graphics2D g2d) {
        int[][] mountainPeaks = data.getMountainPeaks();
        if (mountainPeaks == null) return;

        for (int i = 0; i < mountainPeaks.length; i++) {
            drawSingleMountain(g2d, i);
        }
    }

    private void drawSingleMountain(Graphics2D g2d, int mountainIndex) {
        int[][] mountainPeaks = data.getMountainPeaks();
        int peakX = mountainPeaks[mountainIndex][0];
        int peakHeight = mountainPeaks[mountainIndex][1];
        int peakY = getHeight() - peakHeight;

        int leftBound, rightBound;

        if (mountainIndex == 0) {
            leftBound = 0;
        } else {
            int leftPeakX = mountainPeaks[mountainIndex - 1][0];
            leftBound = Math.max(0, (peakX + leftPeakX) / 2 - 30);
        }

        if (mountainIndex == mountainPeaks.length - 1) {
            rightBound = getWidth();
        } else {
            int rightPeakX = mountainPeaks[mountainIndex + 1][0];
            rightBound = Math.min(getWidth(), (peakX + rightPeakX) / 2 + 30);
        }

        Polygon mountain = new Polygon();
        mountain.addPoint(leftBound, getHeight());

        for (int x = leftBound; x <= peakX; x += 2) {
            int height = getMountainHeightAt(x, mountainIndex);
            mountain.addPoint(x, getHeight() - height);
        }

        for (int x = peakX; x <= rightBound; x += 2) {
            int height = getMountainHeightAt(x, mountainIndex);
            mountain.addPoint(x, getHeight() - height);
        }

        mountain.addPoint(rightBound, getHeight());

        GradientPaint mountainGradient = new GradientPaint(
                peakX, peakY, new Color(65, 70, 80),
                peakX, getHeight(), new Color(95, 100, 110)
        );

        g2d.setPaint(mountainGradient);
        g2d.fill(mountain);

        g2d.setColor(new Color(55, 60, 70));
        g2d.drawPolygon(mountain);
    }

    private int getMountainHeightAt(int x, int mountainIndex) {
        int[][] mountainPeaks = data.getMountainPeaks();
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

    private void drawGround(Graphics2D g2d) {
        GradientPaint groundGradient = new GradientPaint(
                0, getHeight() - 120, new Color(30, 100, 30),
                0, getHeight(), new Color(50, 130, 50)
        );
        g2d.setPaint(groundGradient);
        g2d.fillRect(0, getHeight() - 120, getWidth(), 120);

        drawStaticGrass(g2d);
        drawStaticFlowers(g2d);
        drawGroundDetails(g2d);
    }

    private void drawStaticGrass(Graphics2D g2d) {
        int[][] grassPositions = data.getGrassPositions();
        if (grassPositions == null) return;

        int grassBaseY = getHeight() - 120;

        for (int i = 0; i < grassPositions.length; i++) {
            int x = grassPositions[i][0];
            int height = grassPositions[i][1];
            int colorVariant = grassPositions[i][2];
            int curveType = grassPositions[i][3];

            switch (colorVariant) {
                case 0: g2d.setColor(new Color(20, 85, 20)); break;
                case 1: g2d.setColor(new Color(40, 115, 40)); break;
                case 2: g2d.setColor(new Color(30, 95, 30)); break;
            }

            for (int j = 0; j < height; j++) {
                int curve = 0;
                switch (curveType) {
                    case 0: curve = (int)(Math.sin(j * 0.15) * 1); break;
                    case 1: curve = (int)(Math.sin(j * 0.25 + 1) * 2); break;
                    case 2: curve = (int)(Math.sin(j * 0.35 + 2) * 1); break;
                    case 3: curve = (int)(Math.cos(j * 0.2) * 1); break;
                }
                g2d.drawLine(x, grassBaseY - j, x + curve, grassBaseY - j - 1);
            }
        }
    }

    private void drawStaticFlowers(Graphics2D g2d) {
        int[][] flowerPositions = data.getFlowerPositions();
        if (flowerPositions == null) return;

        for (int i = 0; i < flowerPositions.length; i++) {
            int x = flowerPositions[i][0];
            int y = flowerPositions[i][1] - 30;

            g2d.setColor(new Color(20, 85, 20));
            g2d.drawLine(x, y, x, y - 8);

            if (i % 3 == 0) {
                g2d.setColor(new Color(240, 80, 80));
            } else if (i % 3 == 1) {
                g2d.setColor(new Color(240, 160, 80));
            } else {
                g2d.setColor(new Color(220, 100, 220));
            }
            g2d.fillOval(x - 2, y - 11, 4, 4);
        }
    }

    private void drawGroundDetails(Graphics2D g2d) {
        g2d.setColor(new Color(110, 110, 110));
        for (int i = 0; i < 20; i++) {
            int stoneX = 15 + (i * 37) % (getWidth() - 30);
            int stoneY = getHeight() - 90 + (i * 11) % 50;
            int stoneSize = 2 + (i % 3);
            g2d.fillOval(stoneX, stoneY, stoneSize, stoneSize);
        }
    }

    private void drawClouds(Graphics2D g2d) {
        g2d.setColor(new Color(255, 255, 255, 200));
        drawCloud(g2d, data.getCloudX1(), 80);
        drawCloud(g2d, data.getCloudX2(), 120);
        drawCloud(g2d, data.getCloudX3(), 60);
    }

    private void drawCloud(Graphics2D g2d, int x, int y) {
        g2d.fillOval(x, y, 60, 40);
        g2d.fillOval(x + 20, y - 10, 70, 50);
        g2d.fillOval(x + 50, y, 60, 40);
        g2d.fillOval(x + 30, y + 10, 50, 30);
    }

    private void drawInteractiveElements(Graphics2D g2d) {
        if (data.isMousePressed()) {
            g2d.setColor(new Color(255, 255, 200, 150));
            for (int i = 3; i > 0; i--) {
                g2d.fillOval(data.getMouseX() - i*15, data.getMouseY() - i*15, i*30, i*30);
            }

            g2d.setColor(Color.YELLOW);
            g2d.setFont(new Font("Arial", Font.BOLD, 20));
            g2d.drawString("✨", data.getMouseX() - 10, data.getMouseY() + 8);
        }
    }

    private void drawUI(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRoundRect(10, 10, 200, 120, 15, 15);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        g2d.drawString("Управление:", 20, 25);
        g2d.setFont(new Font("Arial", Font.PLAIN, 10));
        g2d.drawString("Пробел: Смена дня/ночи", 20, 40);
        g2d.drawString("R: Новые горы", 20, 55);
        g2d.drawString("S: Вкл/выкл звезды", 20, 70);
        g2d.drawString("P: Пауза движения", 20, 85);
        g2d.drawString("M: Смена фазы луны", 20, 100);
        g2d.drawString("Клик: Создать свет", 20, 115);
    }
}
