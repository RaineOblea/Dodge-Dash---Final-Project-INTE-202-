import java.util.Random;
import java.util.Scanner;

/**
 * DODGE DASH - terminal-based, turn-based arcade game
 * Author: Oblea, Raine M.   Subject: INTE 202
 *
 * Controls: A = left, D = right, ENTER = stay in place.
 * Every action moves the game forward one turn. Survive all 30 turns to win.
 */
public class DodgeDash {

    static final int ROWS = 5;
    static final int COLS = 5;
    static final int TOTAL_TURNS = 30;
    static final int POINTS_PER_TURN = 10;

    static final char EMPTY = '.';
    static final char PLAYER = 'R';
    static final char OBSTACLE = 'X';

    static final Random random = new Random();
    static final Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=================================");
        System.out.println("        D O D G E   D A S H      ");
        System.out.println("=================================");
        System.out.println("You are R. Dodge the falling X's!");
        System.out.println("A = left | D = right | ENTER = stay");
        System.out.println("Survive " + TOTAL_TURNS + " turns to win.\n");

        int difficulty = chooseDifficulty();

        char[][] board = new char[ROWS][COLS];
        clearBoard(board);

        int playerCol = COLS / 2;   // bottom row, middle column
        int score = 0;

        // Obstacles for turn 1 spawn before the first board is shown
        spawnObstacles(board, difficulty, 1);

        for (int turn = 1; turn <= TOTAL_TURNS; turn++) {
            printBoard(board, playerCol, turn, score);

            // 1) Player moves (or stays)
            playerCol = readMove(playerCol);

            // 2) All obstacles move down 1 row
            moveObstaclesDown(board);

            // 3) New obstacles spawn on the top row (for the next turn)
            spawnObstacles(board, difficulty, turn + 1);

            // 4) Check if the player got hit
            if (board[ROWS - 1][playerCol] == OBSTACLE) {
                printBoard(board, playerCol, turn, score);
                System.out.println("Game Over :(");
                System.out.println("Final Score: " + score);
                return;
            }

            // 5) Survived this turn
            score += POINTS_PER_TURN;
        }

        System.out.println("\nTurn: " + TOTAL_TURNS + "/" + TOTAL_TURNS + " | Score: " + score);
        System.out.println("Win!!");
    }

    // ---------- Difficulty ----------

    static int chooseDifficulty() {
        while (true) {
            System.out.println("Choose difficulty:");
            System.out.println("  1 - Easy   (1 obstacle every 2 turns)");
            System.out.println("  2 - Medium (1 obstacle every turn)");
            System.out.println("  3 - Hard   (1 to 2 obstacles every turn)");
            System.out.print("Enter 1, 2, or 3: ");
            String choice = input.nextLine().trim();
            if (choice.equals("1") || choice.equals("2") || choice.equals("3")) {
                System.out.println();
                return Integer.parseInt(choice);
            }
            System.out.println("Invalid choice. Try again.\n");
        }
    }

    // ---------- Board ----------

    static void clearBoard(char[][] board) {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                board[r][c] = EMPTY;
            }
        }
    }

    static void moveObstaclesDown(char[][] board) {
        // Go from the bottom up so each obstacle o2nly moves once;
        // the bottom row's obstacles fall off the board.
        for (int r = ROWS - 1; r >= 0; r--) {
            for (int c = 0; c < COLS; c++) {
                if (r == 0) {
                    board[r][c] = EMPTY;
                } else {
                    board[r][c] = board[r - 1][c];
                }
            }
        }
    }

    static void spawnObstacles(char[][] board, int difficulty, int turn) {
        int count;
        if (difficulty == 1) {
            // Easy: 1 obstacle every 2 turns
            count = (turn % 2 == 1) ? 1 : 0;
        } else if (difficulty == 2) {
            // Medium: 1 obstacle every turn
            count = 1;
        } else {
            // Hard: 1 to 2 obstacles every turn
            count = 1 + random.nextInt(2);
        }

        int placed = 0;
        while (placed < count) {
            int col = random.nextInt(COLS);
            if (board[0][col] != OBSTACLE) {
                board[0][col] = OBSTACLE;
                placed++;
            }
        }
    }

    static void printBoard(char[][] board, int playerCol, int turn, int score) {
        // Clear old print so the obstacles look like they are falling
        System.out.print("\033[H\033[2J");
        System.out.flush();

        System.out.println("Turn: " + turn + "/" + TOTAL_TURNS + " | Score: " + score);
        System.out.println();

        for (int r = 0; r < ROWS; r++) {
            StringBuilder line = new StringBuilder();
            for (int c = 0; c < COLS; c++) {
                char cell = board[r][c];
                if (r == ROWS - 1 && c == playerCol && cell != OBSTACLE) {
                    cell = PLAYER;
                }
                line.append(cell);
                if (c < COLS - 1) {
                    line.append(' ');
                }
            }
            System.out.println(line);
        }
        System.out.println();
    }

    // ---------- Player input ----------

    static int readMove(int playerCol) {
        while (true) {
            System.out.print("Move (A = left, D = right, ENTER = stay): ");
            String move = input.nextLine().trim().toUpperCase();

            if (move.isEmpty()) {
                return playerCol;
            } else if (move.equals("A")) {
                if (playerCol > 0) {
                    return playerCol - 1;
                }
                return playerCol; // wall: stay in place
            } else if (move.equals("D")) {
                if (playerCol < COLS - 1) {
                    return playerCol + 1;
                }
                return playerCol; // wall: stay in place
            }
            System.out.println("Invalid key. Use A, D, or just ENTER.");
        }
    }
}
