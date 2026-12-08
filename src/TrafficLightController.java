

import javax.swing.*;
import java.awt.*;

public class TrafficLightController extends JFrame {

    private enum LightPhase {
        RED(10, "RED STOP"),
        YELLOW(3, "YELLOW READY"),
        GREEN(7, "GREEN GO");

        private final int durationSeconds;
        private final String displayName;

        LightPhase(int durationSeconds, String displayName) {
            this.durationSeconds = durationSeconds;
            this.displayName = displayName;
        }

        public int getDurationSeconds() {
            return durationSeconds;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    private static class TrafficLightPanel extends JPanel {
        private LightPhase activePhase = LightPhase.RED;

        public void setActivePhase(LightPhase phase) {
            this.activePhase = phase;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int panelWidth = getWidth();
            int panelHeight = getHeight();

            int boxWidth = 110;
            int boxHeight = 270;
            int boxX = (panelWidth - boxWidth) / 2;
            int boxY = Math.max(15, (panelHeight - boxHeight) / 2);

            g2.setColor(new Color(45, 45, 48));
            g2.fillRoundRect(boxX, boxY, boxWidth, boxHeight, 24, 24);
            g2.setColor(Color.DARK_GRAY);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(boxX, boxY, boxWidth, boxHeight, 24, 24);

            int diameter = 68;
            int circleX = boxX + (boxWidth - diameter) / 2;
            int gap = 16;
            int startY = boxY + 18;

            Color redColor = (activePhase == LightPhase.RED)
                    ? new Color(235, 45, 45)
                    : new Color(85, 25, 25);

            Color yellowColor = (activePhase == LightPhase.YELLOW)
                    ? new Color(250, 204, 21)
                    : new Color(85, 72, 20);

            Color greenColor = (activePhase == LightPhase.GREEN)
                    ? new Color(34, 197, 94)
                    : new Color(20, 75, 40);

            g2.setColor(redColor);
            g2.fillOval(circleX, startY, diameter, diameter);

            g2.setColor(yellowColor);
            g2.fillOval(circleX, startY + diameter + gap, diameter, diameter);

            g2.setColor(greenColor);
            g2.fillOval(circleX, startY + 2 * (diameter + gap), diameter, diameter);

            g2.dispose();
        }
    }

    private final TrafficLightPanel lightPanel;
    private final JLabel timeLeftLabel;
    private final JLabel phaseNameLabel;
    private final Timer timer;

    private LightPhase currentPhase = LightPhase.RED;
    private int secondsInPhase = 0;

    public TrafficLightController() {
        super("Traffic Light Controller");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(300, 430);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        lightPanel = new TrafficLightPanel();
        add(lightPanel, BorderLayout.CENTER);

        timeLeftLabel = new JLabel("", SwingConstants.CENTER);
        timeLeftLabel.setFont(new Font("SansSerif", Font.BOLD, 15));

        phaseNameLabel = new JLabel("", SwingConstants.CENTER);
        phaseNameLabel.setFont(new Font("SansSerif", Font.BOLD, 16));

        JPanel infoPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        infoPanel.add(timeLeftLabel);
        infoPanel.add(phaseNameLabel);

        JButton restartButton = new JButton("Restart");
        restartButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        restartButton.addActionListener(e -> restartCycle());

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 8));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 15, 20));
        bottomPanel.add(infoPanel, BorderLayout.NORTH);
        bottomPanel.add(restartButton, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);

        timer = new Timer(1000, e -> tick());
        startFreshRedCycle();
    }

    private void tick() {
        secondsInPhase++;

        if (secondsInPhase >= currentPhase.getDurationSeconds()) {
            secondsInPhase = 0;
            switch (currentPhase) {
                case RED -> currentPhase = LightPhase.YELLOW;
                case YELLOW -> currentPhase = LightPhase.GREEN;
                case GREEN -> currentPhase = LightPhase.RED;
            }
            lightPanel.setActivePhase(currentPhase);
        }

        updateLabels();
    }

    private void startFreshRedCycle() {
        currentPhase = LightPhase.RED;
        secondsInPhase = 0;
        lightPanel.setActivePhase(currentPhase);
        updateLabels();
        timer.restart();
    }

    private void restartCycle() {
        startFreshRedCycle();
    }

    private void updateLabels() {
        int timeLeft = currentPhase.getDurationSeconds() - secondsInPhase;
        timeLeftLabel.setText("Time left: " + timeLeft + "s");
        phaseNameLabel.setText(currentPhase.getDisplayName());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TrafficLightController frame = new TrafficLightController();
            frame.setVisible(true);
        });
    }
}