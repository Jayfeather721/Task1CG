import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MountainLandscape extends JPanel implements ActionListener, MouseListener, KeyListener {
    private Timer timer;
    private DrawingPanel drawingPanel;
    private LandscapeData landscapeData;
    private boolean mousePressed = false;
    private int mouseX = 0;
    private int mouseY = 0;

    public MountainLandscape() {
        setPreferredSize(new Dimension(800, 600));
        setLayout(new BorderLayout());

        landscapeData = new LandscapeData();
        drawingPanel = new DrawingPanel(landscapeData);

        add(drawingPanel, BorderLayout.CENTER);

        timer = new Timer(50, this);
        timer.start();

        addMouseListener(this);
        addKeyListener(this);
        setFocusable(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        landscapeData.update();
        drawingPanel.repaint();
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();
        mousePressed = true;

        Timer clickTimer = new Timer(300, evt -> {
            mousePressed = false;
        });
        clickTimer.setRepeats(false);
        clickTimer.start();

        landscapeData.setMousePosition(mouseX, mouseY, mousePressed);
        drawingPanel.repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        landscapeData.handleKeyPress(e);
        drawingPanel.repaint();
    }

    // Остальные методы интерфейсов (пустые реализации)
    @Override public void mousePressed(MouseEvent e) {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}
    @Override public void keyReleased(KeyEvent e) {}
}