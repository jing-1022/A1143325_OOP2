import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class Exercise1 extends JFrame {
    // 單例模式：集中管理雙人籌碼、回合與骰子統計
    static class GameManager {
        private static GameManager instance;

        private final Random random = new Random();
        private int player1Chips = 100;
        private int player2Chips = 100;
        private int currentPlayer = 1; // 1 或 2
        private int player1Roll = 0;
        private int player2Roll = 0;
        private boolean waitingForPlayer2 = false;

        private int count = 0;
        private int sum = 0;

        private GameManager() {}

        public static GameManager getInstance() {
            if (instance == null) {
                instance = new GameManager();
            }
            return instance;
        }

        public int getPlayer1Chips() { return player1Chips; }
        public int getPlayer2Chips() { return player2Chips; }
        public int getCurrentPlayer() { return currentPlayer; }
        public boolean isWaitingForPlayer2() { return waitingForPlayer2; }
        public int getCount() { return count; }
        public int getSum() { return sum; }

        public double getAverage() {
            return count == 0 ? 0.0 : (double) sum / count;
        }

        public void resetGame() {
            player1Chips = 100;
            player2Chips = 100;
            currentPlayer = 1;
            player1Roll = 0;
            player2Roll = 0;
            waitingForPlayer2 = false;
            count = 0;
            sum = 0;
        }

        public String rollTurn(int bet) {
            int minChips = Math.min(player1Chips, player2Chips);
            if (minChips <= 0) {
                return "已有玩家籌碼歸零，請按「重設籌碼」重新開始！";
            }
            if (bet > minChips) {
                return "籌碼不足！目前雙方最多只能下注 " + minChips + "。";
            }

            int dice = random.nextInt(6) + 1;
            count++;
            sum += dice;

            if (!waitingForPlayer2) {
                player1Roll = dice;
                waitingForPlayer2 = true;
                currentPlayer = 2;
                return "玩家 1 擲出 " + dice + " 點！輪到玩家 2 擲骰（下注 " + bet + "）。";
            } else {
                player2Roll = dice;
                waitingForPlayer2 = false;
                currentPlayer = 1;

                String result;
                if (player1Roll > player2Roll) {
                    player1Chips += bet;
                    player2Chips -= bet;
                    result = String.format("玩家 1 (%d) > 玩家 2 (%d)，玩家 1 贏得 %d 籌碼！",
                            player1Roll, player2Roll, bet);
                } else if (player2Roll > player1Roll) {
                    player2Chips += bet;
                    player1Chips -= bet;
                    result = String.format("玩家 2 (%d) > 玩家 1 (%d)，玩家 2 贏得 %d 籌碼！",
                            player2Roll, player1Roll, bet);
                } else {
                    result = String.format("平手（皆為 %d 點），籌碼不變！", dice);
                }
                return result;
            }
        }
    }

    private final JLabel labelUp = new JLabel("已擲 0 次, 總和: 0, 平均: 0.00", JLabel.CENTER);
    private final JLabel labelCenter = new JLabel("玩家 1 請擲骰", JLabel.CENTER);
    private final JLabel labelStatus = new JLabel("準備開始雙人對決", JLabel.CENTER);

    private final JLabel p1ChipsLabel = new JLabel("玩家 1 籌碼: 100");
    private final JLabel p2ChipsLabel = new JLabel("玩家 2 籌碼: 100");

    private final JComboBox<Integer> betCombo = new JComboBox<>(new Integer[]{10, 20, 50});
    private final JButton rollButton = new JButton("擲骰子");
    private final JButton resetButton = new JButton("重設籌碼");

    public Exercise1() {
        setTitle("雙人骰子模擬器（Singleton + 下注）");
        setSize(500, 360);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        // 上方：統計資訊
        labelUp.setFont(new Font("微軟正黑體", Font.BOLD, 18));
        add(labelUp, BorderLayout.NORTH);

        // 中央：目前點數與對戰訊息（使用 JPanel 包裝兩列文字）
        JPanel centerPanel = new JPanel(new GridLayout(2, 1));
        labelCenter.setFont(new Font("微軟正黑體", Font.BOLD, 42));
        labelStatus.setFont(new Font("微軟正黑體", Font.PLAIN, 16));
        centerPanel.add(labelCenter);
        centerPanel.add(labelStatus);
        add(centerPanel, BorderLayout.CENTER);

        // 下方：籌碼顯示 + 下注選單 + 操作按鈕
        JPanel southPanel = new JPanel(new BorderLayout(6, 6));

        JPanel chipPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 4));
        p1ChipsLabel.setFont(new Font("微軟正黑體", Font.BOLD, 16));
        p2ChipsLabel.setFont(new Font("微軟正黑體", Font.BOLD, 16));
        chipPanel.add(p1ChipsLabel);
        chipPanel.add(p2ChipsLabel);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        JLabel betLabel = new JLabel("下注:");
        betLabel.setFont(new Font("微軟正黑體", Font.BOLD, 16));
        betCombo.setFont(new Font("微軟正黑體", Font.PLAIN, 16));
        rollButton.setFont(new Font("微軟正黑體", Font.BOLD, 18));
        resetButton.setFont(new Font("微軟正黑體", Font.PLAIN, 16));

        controlPanel.add(betLabel);
        controlPanel.add(betCombo);
        controlPanel.add(rollButton);
        controlPanel.add(resetButton);

        southPanel.add(chipPanel, BorderLayout.NORTH);
        southPanel.add(controlPanel, BorderLayout.CENTER);
        add(southPanel, BorderLayout.SOUTH);

        rollButton.addActionListener(e -> handleRoll());
        resetButton.addActionListener(e -> handleReset());
    }

    private void handleRoll() {
        GameManager gm = GameManager.getInstance();
        int bet = (Integer) betCombo.getSelectedItem();
        String message = gm.rollTurn(bet);

        labelUp.setText(String.format("已擲 %d 次, 總和: %d, 平均: %.2f",
                gm.getCount(), gm.getSum(), gm.getAverage()));

        p1ChipsLabel.setText("玩家 1 籌碼: " + gm.getPlayer1Chips());
        p2ChipsLabel.setText("玩家 2 籌碼: " + gm.getPlayer2Chips());

        labelCenter.setText("輪到玩家 " + gm.getCurrentPlayer());
        labelCenter.setForeground(gm.getCurrentPlayer() == 1 ? new Color(0, 120, 215) : new Color(180, 70, 0));
        labelStatus.setText(message);

        if (gm.getPlayer1Chips() <= 0 || gm.getPlayer2Chips() <= 0) {
            String winner = gm.getPlayer1Chips() > 0 ? "玩家 1" : "玩家 2";
            JOptionPane.showMessageDialog(this, winner + " 獲得最終勝利！");
        }
    }

    private void handleReset() {
        GameManager gm = GameManager.getInstance();
        gm.resetGame();

        labelUp.setText("已擲 0 次, 總和: 0, 平均: 0.00");
        labelCenter.setText("玩家 1 請擲骰");
        labelCenter.setForeground(Color.BLACK);
        labelStatus.setText("籌碼已重設，開始新對局");
        p1ChipsLabel.setText("玩家 1 籌碼: 100");
        p2ChipsLabel.setText("玩家 2 籌碼: 100");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Exercise1().setVisible(true));
    }
}

