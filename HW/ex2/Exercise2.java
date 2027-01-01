import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Exercise2 extends JFrame {

    // ==================== Observer 模式介面與事件 ====================
    enum EventType {
        DICE_ROLLED,
        GAME_RESET,
        CHAT_MESSAGE
    }

    static class GameEvent {
        private final EventType type;
        private final int player;
        private final int dice;
        private final int count;
        private final int sum;
        private final String message;

        GameEvent(EventType type, int player, int dice, int count, int sum, String message) {
            this.type = type;
            this.player = player;
            this.dice = dice;
            this.count = count;
            this.sum = sum;
            this.message = message;
        }

        public EventType getType() { return type; }
        public int getPlayer() { return player; }
        public int getDice() { return dice; }
        public int getCount() { return count; }
        public int getSum() { return sum; }
        public String getMessage() { return message; }
    }

    interface GameObserver {
        void onGameEvent(GameEvent event);
    }

    // 被觀察者（Subject）：管理雙人擲骰狀態、聊天廣播與觀察者清單
    static class GameRoomSubject {
        private final List<GameObserver> observers = new ArrayList<>();
        private final Random random = new Random();

        private int currentPlayer = 1;
        private boolean waitingForPlayer2 = false;
        private int player1Roll = 0;
        private int player2Roll = 0;
        private int count = 0;
        private int sum = 0;

        public void subscribe(GameObserver observer) {
            if (!observers.contains(observer)) {
                observers.add(observer);
            }
        }

        public void unsubscribe(GameObserver observer) {
            observers.remove(observer);
        }

        private void notifyObservers(GameEvent event) {
            for (GameObserver observer : new ArrayList<>(observers)) {
                observer.onGameEvent(event);
            }
        }

        public void rollDice() {
            int actor = currentPlayer;
            int dice = random.nextInt(6) + 1;
            count++;
            sum += dice;

            String msg;
            if (!waitingForPlayer2) {
                player1Roll = dice;
                waitingForPlayer2 = true;
                currentPlayer = 2;
                msg = String.format("玩家 1 擲出 %d 點，輪到玩家 2。", dice);
            } else {
                player2Roll = dice;
                waitingForPlayer2 = false;
                currentPlayer = 1;

                if (player1Roll > player2Roll) {
                    msg = String.format("玩家 1 (%d) > 玩家 2 (%d)，本局玩家 1 勝！", player1Roll, player2Roll);
                } else if (player2Roll > player1Roll) {
                    msg = String.format("玩家 2 (%d) > 玩家 1 (%d)，本局玩家 2 勝！", player2Roll, player1Roll);
                } else {
                    msg = String.format("雙方皆為 %d 點，本局平手！", dice);
                }
            }

            notifyObservers(new GameEvent(EventType.DICE_ROLLED, actor, dice, count, sum, msg));
        }

        public void resetGame() {
            currentPlayer = 1;
            waitingForPlayer2 = false;
            player1Roll = 0;
            player2Roll = 0;
            count = 0;
            sum = 0;
            notifyObservers(new GameEvent(EventType.GAME_RESET, 1, 0, 0, 0, "對局已重設，玩家 1 先攻。"));
        }

        public void sendChat(int sender, String text) {
            String trimmed = text == null ? "" : text.trim();
            if (trimmed.isEmpty()) {
                return;
            }
            String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            String formatted = String.format("[%s] 玩家 %d: %s", time, sender, trimmed);
            notifyObservers(new GameEvent(EventType.CHAT_MESSAGE, sender, 0, count, sum, formatted));
        }

        public int getCurrentPlayer() {
            return currentPlayer;
        }
    }

    // 觀察者 1：負責更新骰子主畫面與統計列
    static class DiceBoardObserver implements GameObserver {
        private final JLabel labelUp;
        private final JLabel labelCenter;
        private final JLabel labelStatus;
        private final GameRoomSubject subject;

        DiceBoardObserver(JLabel labelUp, JLabel labelCenter, JLabel labelStatus, GameRoomSubject subject) {
            this.labelUp = labelUp;
            this.labelCenter = labelCenter;
            this.labelStatus = labelStatus;
            this.subject = subject;
        }

        @Override
        public void onGameEvent(GameEvent event) {
            if (event.getType() == EventType.CHAT_MESSAGE) {
                return;
            }

            double avg = event.getCount() == 0 ? 0.0 : (double) event.getSum() / event.getCount();
            labelUp.setText(String.format("已擲 %d 次, 總和: %d, 平均: %.2f",
                    event.getCount(), event.getSum(), avg));

            if (event.getType() == EventType.GAME_RESET) {
                labelCenter.setText("玩家 1 請擲骰");
                labelCenter.setForeground(Color.BLACK);
            } else {
                labelCenter.setText("目前點數: " + event.getDice() + "（下一位：玩家 " + subject.getCurrentPlayer() + "）");
                if (event.getDice() == 6) {
                    labelCenter.setForeground(new Color(0, 140, 60));
                } else if (event.getDice() == 1) {
                    labelCenter.setForeground(Color.RED);
                } else {
                    labelCenter.setForeground(Color.BLACK);
                }
            }
            labelStatus.setText(event.getMessage());
        }
    }

    // 觀察者 2：負責同步聊天室與系統廣播紀錄
    static class ChatRoomObserver implements GameObserver {
        private final JTextArea chatArea;

        ChatRoomObserver(JTextArea chatArea) {
            this.chatArea = chatArea;
        }

        @Override
        public void onGameEvent(GameEvent event) {
            switch (event.getType()) {
                case CHAT_MESSAGE -> appendLine(event.getMessage());
                case DICE_ROLLED -> appendLine("[系統] " + event.getMessage());
                case GAME_RESET -> appendLine("[系統] " + event.getMessage());
            }
        }

        private void appendLine(String line) {
            chatArea.append(line + "\n");
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        }
    }

    private final GameRoomSubject roomSubject = new GameRoomSubject();

    private final JLabel labelUp = new JLabel("已擲 0 次, 總和: 0, 平均: 0.00", JLabel.CENTER);
    private final JLabel labelCenter = new JLabel("玩家 1 請擲骰", JLabel.CENTER);
    private final JLabel labelStatus = new JLabel("雙人對戰已準備就緒", JLabel.CENTER);

    private final JButton rollButton = new JButton("擲骰子");
    private final JButton resetButton = new JButton("重設對局");

    private final JTextArea chatArea = new JTextArea();
    private final JComboBox<String> senderCombo = new JComboBox<>(new String[]{"玩家 1", "玩家 2"});
    private final JTextField chatInput = new JTextField();
    private final JButton sendButton = new JButton("送出");

    public Exercise2() {
        setTitle("雙人骰子模擬器（Observer + 聊天室）");
        setSize(780, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        // 左側：原本的骰子對戰區
        JPanel gamePanel = new JPanel(new BorderLayout(6, 6));
        labelUp.setFont(new Font("微軟正黑體", Font.BOLD, 18));
        gamePanel.add(labelUp, BorderLayout.NORTH);

        JPanel centerBox = new JPanel(new GridLayout(2, 1));
        labelCenter.setFont(new Font("微軟正黑體", Font.BOLD, 30));
        labelStatus.setFont(new Font("微軟正黑體", Font.PLAIN, 15));
        centerBox.add(labelCenter);
        centerBox.add(labelStatus);
        gamePanel.add(centerBox, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        rollButton.setFont(new Font("微軟正黑體", Font.BOLD, 18));
        resetButton.setFont(new Font("微軟正黑體", Font.PLAIN, 16));
        buttonPanel.add(rollButton);
        buttonPanel.add(resetButton);
        gamePanel.add(buttonPanel, BorderLayout.SOUTH);

        // 右側：聊天室面板
        JPanel chatPanel = new JPanel(new BorderLayout(6, 6));
        chatPanel.setPreferredSize(new Dimension(300, 0));
        chatPanel.setBorder(BorderFactory.createTitledBorder("雙人聊天室"));

        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setFont(new Font("微軟正黑體", Font.PLAIN, 14));
        chatPanel.add(new JScrollPane(chatArea), BorderLayout.CENTER);

        JPanel inputPanel = new JPanel(new BorderLayout(4, 0));
        inputPanel.add(senderCombo, BorderLayout.WEST);
        inputPanel.add(chatInput, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        chatPanel.add(inputPanel, BorderLayout.SOUTH);

        add(gamePanel, BorderLayout.CENTER);
        add(chatPanel, BorderLayout.EAST);

        // 註冊觀察者
        roomSubject.subscribe(new DiceBoardObserver(labelUp, labelCenter, labelStatus, roomSubject));
        roomSubject.subscribe(new ChatRoomObserver(chatArea));

        // 綁定事件
        rollButton.addActionListener(e -> roomSubject.rollDice());
        resetButton.addActionListener(e -> roomSubject.resetGame());

        Runnable sendAction = () -> {
            int sender = senderCombo.getSelectedIndex() + 1;
            roomSubject.sendChat(sender, chatInput.getText());
            chatInput.setText("");
        };
        sendButton.addActionListener(e -> sendAction.run());
        chatInput.addActionListener(e -> sendAction.run());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Exercise2().setVisible(true));
    }
}