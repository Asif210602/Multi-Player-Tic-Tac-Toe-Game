import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import java.net.ServerSocket;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import javax.swing.JFrame;
import java.awt.BorderLayout;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;
import java.util.Formatter;

public class TicTacToeServer extends JFrame {
    private JTextArea textarea;
    private int currentPlayer;
    private int playerX = 0;
    private int playerY = 1;
    private final String[] MARK = { "X", "O" };
    private ServerSocket server;
    private Lock gameLock;
    private Condition waitForOtherPlayer;
    private Condition otherPlayerTurn;
    private ExecutorService ex;
    private Player[] player = new Player[2];
    private String[] board = new String[9];
    public TicTacToeServer() {
        setLayout(new BorderLayout());
        textarea = new JTextArea();
        add(textarea, BorderLayout.CENTER);
        setSize(300, 300);
        setVisible(true);
        currentPlayer = 0;
        gameLock = new ReentrantLock();
        waitForOtherPlayer = gameLock.newCondition();
        otherPlayerTurn = gameLock.newCondition();
        try {
            server = new ServerSocket(12345, 2);
        } catch (IOException e) {
            e.printStackTrace();
            System.exit(1);
        }
        ex = Executors.newFixedThreadPool(2);
    }
    public void executeGame() {
        for (int i = 0; i < 9; i++) {
            board[i] = new String(".");
        }
        displayMessage("Waiting for player.");
        for (int i = 0; i < 2; i++) {
            try {
                player[i] = new Player(server.accept(), i);
                ex.execute(player[i]);
            } catch (IOException e) {
                e.printStackTrace();
                System.exit(1);
            }
        }
        gameLock.lock();
        try {
            player[currentPlayer].setSuspened(false);
            waitForOtherPlayer.signal();
        }

        finally {
            gameLock.unlock();
        }
    }
    private class Player implements Runnable {
        private int playerNo;
        private Socket con;
        private boolean suspended;
        private Scanner input;
        private Formatter output;
        public Player(Socket sc, int no) {
            con = sc;
            playerNo = no;
            try {
                output = new Formatter(con.getOutputStream());
                output.flush();
                input = new Scanner(con.getInputStream());
            } catch (IOException e) {
                e.printStackTrace();
                System.exit(1);
            }
            suspended = true;
        }
        private Boolean occupied(int loc) {
            if (board[loc].equals(""))
                return false;
            else
                return true;
        }
        private Boolean gameOver() {

            String mark = "";
            if ((board[0] == (board[1])) && (board[0] == (board[2]))) {
                mark = board[0];
            }
            if ((board[0] == (board[3])) && (board[3] == (board[6]))) {
                mark = board[0];
            }
            if ((board[6] == (board[7])) && (board[7] == (board[8]))) {
                mark = board[6];
            }
            if ((board[2] == (board[5])) && (board[5] == (board[8]))) {
                mark = board[2];
            }
            if ((board[2] == (board[4])) && (board[4] == (board[6]))) {
                mark = board[2];
            }
            if ((board[1] == (board[4])) && (board[4] == (board[7]))) {
                mark = board[1];
            }
            if ((board[0] == (board[4])) && (board[4] == (board[8]))) {
                mark = board[0];
            }
            if ((board[3] == (board[4])) && (board[4] == (board[5]))) {
                mark = board[3];
            }
            if (mark == "") {
                return false;
            }
            return true;
        }
        private String Result() {

            String mark = "";
            if ((board[0] == (board[1])) && (board[0] == (board[2]))) {
                mark = board[0];
            }
            if ((board[0] == (board[3])) && (board[3] == (board[6]))) {
                mark = board[0];
            }
            if ((board[6] == (board[7])) && (board[7] == (board[8]))) {
                mark = board[6];
            }
            if ((board[2] == (board[5])) && (board[5] == (board[8]))) {
                mark = board[2];
            }
            if ((board[2] == (board[4])) && (board[4] == (board[6]))) {
                mark = board[2];
            }
            if ((board[1] == (board[4])) && (board[4] == (board[7]))) {
                mark = board[1];
            }
            if ((board[0] == (board[4])) && (board[4] == (board[8]))) {
                mark = board[0];
            }
            if ((board[3] == (board[4])) && (board[4] == (board[5]))) {
                mark = board[3];
            }
            return mark;

        }
        public void run() {

            if (playerNo == playerX) {
                while (true) {
                    if (input.hasNext()) {
                        if (!input.nextLine().equals(""))
                            break;
                    } else
                        break;
                }
                sendMessage(MARK[playerX]);
                sendMessage("Player X.");
                displayMessage("Player X connected waiting.For another player.");
                gameLock.lock();
                try {
                    while (suspended) {

                        waitForOtherPlayer.await();
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace();
                    System.exit(1);
                }
                finally {
                    gameLock.unlock();
                }
            } else {
                while (true) {
                    if (input.hasNext()) {
                        if (!input.nextLine().equals(""))
                            break;
                    } else
                        break;
                }
                for (int i = 0; i < 9; i++) {
                    board[i] = new String("");
                }
                sendMessage(MARK[playerY]);
                sendMessage("Player O.");
                displayMessage("Player O connected.");
            }
            while (!gameOver()) {

                int loc = 0;
                while (playerNo != currentPlayer) {
                    gameLock.lock();
                    try {
                        otherPlayerTurn.await();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                        System.exit(1);
                    } finally {
                        gameLock.unlock();
                    }
                }
                if (input.hasNext()) {
                    loc = Integer.parseInt(input.nextLine().trim());
                }
                if (!occupied(loc)) {
                    if (gameOver() && Result().equals(MARK[playerNo])) {
                        sendMessage("You have won.");

                    } else if (gameOver()) {
                        sendMessage("You have lost.");
                    } else {
                        sendMessage("Valid move");
                        sendMessage("" + loc);
                        displayMessage("Player " + MARK[playerNo] + " moved.");
                        board[loc] = MARK[playerNo];
                    }
                    currentPlayer = 1 - playerNo;
                    player[currentPlayer].sendOtherPlayerMove(loc);
                    gameLock.lock();
                    try {
                        otherPlayerTurn.signal();
                    } finally {
                        gameLock.unlock();
                    }

                } else {
                    sendMessage("Invalid move.Try again.");
                }
            }
            if (Result().equals(MARK[playerNo])) {
                sendMessage("You have won.");
                gameLock.lock();
                try {
                    otherPlayerTurn.signal();
                } finally {
                    gameLock.unlock();
                }
            } else {
                sendMessage("You have lost.");
                gameLock.lock();
                try {
                    otherPlayerTurn.signal();
                } finally {
                    gameLock.unlock();
                }
            }

        }
        private void sendOtherPlayerMove(int x) {
            sendMessage("Opponent moved");
            output.format("%d\n", x);
            output.flush();
        }
        private void sendMessage(String message) {

            output.format(message + "\n");
            output.flush();
        }

        private void setSuspened(Boolean state) {
            suspended = state;
        }
    }
    private void displayMessage(String message) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                textarea.append(message + "\n");
            }
        });
    }
    public static void main(String[] args) {
        TicTacToeServer obj = new TicTacToeServer();
        obj.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        obj.executeGame();
    }
}
