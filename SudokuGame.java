package Labs;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class SudokuGame extends JFrame {

    private static final int GRID_SIZE = 9;
    private static final int SUBGRID_SIZE = 3;
    private static final int EMPTY_CELL = 0;
    private static final int MAX_HINTS = 3;

    private int[][] board;
    private int[][] solution;
    private JTextField[][] textFields;
    private boolean[][] isClue;
    private boolean[][] isHint;

    private int hintsRemaining = MAX_HINTS;

    public SudokuGame() {
        setTitle("Sudoku Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(650, 720);
        setLayout(new BorderLayout());

        board = new int[GRID_SIZE][GRID_SIZE];
        solution = new int[GRID_SIZE][GRID_SIZE];
        textFields = new JTextField[GRID_SIZE][GRID_SIZE];
        isClue = new boolean[GRID_SIZE][GRID_SIZE];
        isHint = new boolean[GRID_SIZE][GRID_SIZE];

        JPanel gamePanel = new JPanel(new GridLayout(GRID_SIZE, GRID_SIZE));
        Font font = new Font("Arial", Font.BOLD, 24);

        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                JTextField field = new JTextField();
                field.setHorizontalAlignment(JTextField.CENTER);
                field.setFont(font);
                textFields[row][col] = field;

                int top = (row % SUBGRID_SIZE == 0) ? 3 : 1;
                int left = (col % SUBGRID_SIZE == 0) ? 3 : 1;
                field.setBorder(BorderFactory.createMatteBorder(top, left, 1, 1, Color.BLACK));

                gamePanel.add(field);
            }
        }

        add(gamePanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        String[] buttonLabels = {"New Game", "Solve", "Check", "Hint"};
        for (String label : buttonLabels) {
            JButton btn = new JButton(label);
            btn.setBackground(new Color(255, 192, 203));
            btn.setFocusPainted(false);
            buttonPanel.add(btn);

            switch (label) {
                case "New Game" -> btn.addActionListener(e -> {
                    generateNewGame(40);
                    hintsRemaining = MAX_HINTS;
                });
                case "Solve" -> btn.addActionListener(e -> {
                    board = deepCopy(solution);
                    updateTextFields();
                });
                case "Check" -> btn.addActionListener(e -> checkSolution());
                case "Hint" -> btn.addActionListener(e -> showHint());
            }
        }

        add(buttonPanel, BorderLayout.SOUTH);
        getContentPane().setBackground(Color.GRAY);

        generateNewGame(40);
        setVisible(true);
    }

    private void generateNewGame(int clues) {
        generateSolvedBoard();
        copyBoard(solution, board);
        removeNumbers(clues);
        updateTextFields();
    }

    private void generateSolvedBoard() {
        for (int row = 0; row < GRID_SIZE; row++)
            Arrays.fill(board[row], EMPTY_CELL);

        solveSudoku();
        copyBoard(board, solution);
    }

    private void removeNumbers(int clues) {
        int cellsToRemove = GRID_SIZE * GRID_SIZE - clues;
        Random rand = new Random();

        while (cellsToRemove > 0) {
            int row = rand.nextInt(GRID_SIZE);
            int col = rand.nextInt(GRID_SIZE);
            if (board[row][col] != EMPTY_CELL) {
                board[row][col] = EMPTY_CELL;
                isClue[row][col] = false;
                isHint[row][col] = false;
                cellsToRemove--;
            }
        }

        for (int row = 0; row < GRID_SIZE; row++)
            for (int col = 0; col < GRID_SIZE; col++)
                if (board[row][col] != EMPTY_CELL)
                    isClue[row][col] = true;
    }

    private void updateTextFields() {
        Color clueBlue = new Color(211, 211, 211);  // Light gray for clues
        Color inputWhite = Color.WHITE;             // White for editable input
        Color hintRed = new Color(255, 102, 102);   // Red background for hints
        Color white = Color.WHITE;                  // White text for hints

        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                JTextField field = textFields[row][col];
                field.setFont(new Font("Arial", Font.BOLD, 24));

                field.setText(board[row][col] == EMPTY_CELL ? "" : String.valueOf(board[row][col]));
                field.setEditable(!isClue[row][col]);

                if (isHint[row][col]) {
                    field.setBackground(hintRed);
                    field.setForeground(white);
                } else if (isClue[row][col]) {
                    field.setBackground(clueBlue);
                    field.setForeground(Color.BLUE);
                } else {
                    field.setBackground(inputWhite);
                    field.setForeground(new Color(0, 255, 0)); // Green text for user input
                }

                int r = row, c = col;

                for (ActionListener al : field.getActionListeners()) field.removeActionListener(al);

                if (!isClue[r][c]) {
                    field.addActionListener(e -> {
                        String input = field.getText().trim();
                        if (!input.matches("[1-9]")) {
                            JOptionPane.showMessageDialog(this, "Enter number 1-9");
                            field.setText("");
                        } else {
                            int num = Integer.parseInt(input);
                            board[r][c] = 0;
                            if (isValid(num, r, c)) {
                                board[r][c] = num;
                            } else {
                                board[r][c] = 0;
                                JOptionPane.showMessageDialog(this, "Invalid placement.");
                                field.setText("");
                            }
                        }
                    });
                }
            }
        }
    }

    private boolean solveSudoku() {
        return solveHelper(0, 0);
    }

    private boolean solveHelper(int row, int col) {
        if (row == GRID_SIZE) return true;

        int nextRow = (col == GRID_SIZE - 1) ? row + 1 : row;
        int nextCol = (col + 1) % GRID_SIZE;

        if (board[row][col] != EMPTY_CELL) return solveHelper(nextRow, nextCol);

        for (int number = 1; number <= GRID_SIZE; number++) {
            if (isValid(number, row, col)) {
                board[row][col] = number;
                if (solveHelper(nextRow, nextCol)) return true;
                board[row][col] = EMPTY_CELL;
            }
        }

        return false;
    }

    private boolean isValid(int number, int row, int col) {
        for (int i = 0; i < GRID_SIZE; i++)
            if (board[row][i] == number || board[i][col] == number)
                return false;

        int boxRow = row - row % SUBGRID_SIZE;
        int boxCol = col - col % SUBGRID_SIZE;

        for (int i = boxRow; i < boxRow + SUBGRID_SIZE; i++)
            for (int j = boxCol; j < boxCol + SUBGRID_SIZE; j++)
                if (board[i][j] == number) return false;

        return true;
    }

    private void showHint() {
        if (hintsRemaining <= 0) {
            JOptionPane.showMessageDialog(this, "No more hints left.");
            return;
        }

        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                if (board[row][col] == EMPTY_CELL) {
                    board[row][col] = solution[row][col];
                    isClue[row][col] = true;
                    isHint[row][col] = true;
                    hintsRemaining--;
                    updateTextFields();
                    return;
                }
            }
        }
    }

    private void checkSolution() {
        for (int row = 0; row < GRID_SIZE; row++)
            for (int col = 0; col < GRID_SIZE; col++)
                if (textFields[row][col].getText().isEmpty() ||
                        Integer.parseInt(textFields[row][col].getText()) != solution[row][col]) {
                    JOptionPane.showMessageDialog(this, "Incorrect solution.");
                    return;
                }

        JOptionPane.showMessageDialog(this, "Congratulations! Sudoku solved.");
    }

    private int[][] deepCopy(int[][] source) {
        int[][] copy = new int[GRID_SIZE][GRID_SIZE];
        for (int i = 0; i < GRID_SIZE; i++)
            copy[i] = Arrays.copyOf(source[i], GRID_SIZE);
        return copy;
    }

    private void copyBoard(int[][] from, int[][] to) {
        for (int i = 0; i < GRID_SIZE; i++)
            to[i] = Arrays.copyOf(from[i], GRID_SIZE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SudokuGame::new);
    }
}