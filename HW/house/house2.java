import java.awt.*;
import javax.swing.*;

public class house2 extends JPanel {

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // 1. 天空與草地（依範例圖，草地從 y=320 開始）
        g.setColor(new Color(135, 206, 235));
        g.fillRect(0, 0, 500, 320);
        g.setColor(new Color(76, 175, 80));
        g.fillRect(0, 320, 500, 80);

        // 2. 太陽：圓心 (420, 70)，半徑 35
        int sunX = 420, sunY = 70, r = 35;
        g.setColor(Color.YELLOW);
        g.fillOval(sunX - r, sunY - r, r * 2, r * 2);

        // 8 條光芒，每 45 度一條
        g.setColor(Color.ORANGE);
        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(i * 45);
            int x1 = sunX + (int) Math.round(45 * Math.cos(angle));
            int y1 = sunY + (int) Math.round(45 * Math.sin(angle));
            int x2 = sunX + (int) Math.round(65 * Math.cos(angle));
            int y2 = sunY + (int) Math.round(65 * Math.sin(angle));
            g.drawLine(x1, y1, x2, y2);
        }

        // 3. 雲朵：3 個重疊的白色橢圓
        g.setColor(Color.WHITE);
        g.fillOval(60, 55, 80, 45);
        g.fillOval(100, 35, 80, 60);
        g.fillOval(140, 55, 80, 45);

        // 4. 房屋主體
        g.setColor(new Color(255, 228, 181));
        g.fillRect(150, 210, 200, 130);
        g.setColor(Color.BLACK);
        g.drawRect(150, 210, 200, 130);

        // 5. 屋頂：只用三條線
        g.setColor(Color.RED);
        g.drawLine(130, 210, 250, 120);  // 左斜邊
        g.drawLine(250, 120, 370, 210);  // 右斜邊
        g.drawLine(130, 210, 370, 210);  // 底邊

        // 6. 門與門把
        g.setColor(new Color(139, 69, 19));
        g.fillRoundRect(225, 265, 50, 75, 15, 15);
        g.setColor(Color.YELLOW);
        g.fillOval(262, 302, 8, 8);

        // 7. 兩扇窗戶
        drawHouseWindow(g, 170, 230);
        drawHouseWindow(g, 285, 230);

        // 8. 簽名
        g.setColor(Color.BLACK);
        g.drawString("A1143325 賴宥靜", 380, 385);
    }

    // 畫一扇 45x45 的窗戶，(x, y) 是左上角
    private void drawHouseWindow(Graphics g, int x, int y) {
        g.setColor(Color.WHITE);
        g.fillRect(x, y, 45, 45);
        g.setColor(Color.BLACK);
        g.drawRect(x, y, 45, 45);
        g.drawLine(x + 22, y, x + 22, y + 45);  // 直線
        g.drawLine(x, y + 22, x + 45, y + 22);  // 橫線
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("我的小房子");
            house2 panel = new house2();
            panel.setPreferredSize(new Dimension(500, 400));
            frame.add(panel);
            frame.pack();  // 讓畫布剛好是 500x400
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}