import javax.swing.*;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.FileNotFoundException;

public class Game extends JPanel implements ActionListener, KeyListener {
    private int windowHeight;
    private int windowWidth;
    private int gridSize = 20;

    private int[][] gameMatrix;
    private final int EMPTY = 0;
    private final int WALL = 1;

    private class Grid {
        private int x;
        private int y;

        // Constructor
        Grid(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    Grid snakeHead;
    ArrayList<Grid> snakeBody;

    Grid ball;
    Random ballPosition;

    Timer gameLoop;
    int velocityX;
    int velocityY;

    boolean gameOver = false;

    // Reading from File
    public void boardMatrix(String filename) {
        int gridCols = windowWidth / gridSize; // 28
        int gridRows = windowHeight / gridSize; // 28

        // Initialize the matrix before loading
        gameMatrix = new int[gridRows][gridCols];

        try {
            File file = new File(filename);
            Scanner fileScanner = new Scanner(file);

            for (int r = 0; r < gridRows; r++) {
                if (!fileScanner.hasNextLine()) {
                    System.err.println("Error: Level file is too short (less than " + gridRows + " rows)\n");
                    break;
                }

                String line = fileScanner.nextLine().trim();

                if (line.length() != gridCols) {
                    System.err.println("Error: Row " + r + " has " + line.length() + " columns, expected " + gridCols);
                    // Continue with an error state, or fill the rest of the row with EMPTY
                    break;
                }

                for (int c = 0; c < gridCols; c++) {
                    char mapChar = line.charAt(c);

                    if (mapChar == '#') {
                        gameMatrix[r][c] = WALL;
                    } else {
                        // Treat any other character (like '.') as EMPTY
                        gameMatrix[r][c] = EMPTY;
                    }
                }
            }

            fileScanner.close();

            // Final Safety Check: Ensure the snake head doesn't start on a wall
            // This relies on snakeHead being initialized *before* this method is called.
            if (gameMatrix[snakeHead.y][snakeHead.x] == WALL) {
                // Force the snake's starting position to be EMPTY
                gameMatrix[snakeHead.y][snakeHead.x] = EMPTY;
            }

        } catch (FileNotFoundException e) {
            System.err.println("Level file not found: " + filename + ". Game will start with an empty map.");
            // If file not found, the matrix remains initialized to EMPTY (0s).
        }
    }

    // Constructor
    Game(int windowHeight, int windowWidth, String levelFile, int speedDelay) {
        this.windowHeight = windowHeight;
        this.windowWidth = windowWidth;
        setBackground(new Color(135, 206, 235)); // Lighter dark gray (was Color.darkGray)
        setPreferredSize(new Dimension(this.windowHeight, this.windowWidth));

        // snakeHead = new Grid(windowWidth / (2 * gridSize), windowHeight / (2 *
        // gridSize));
        // snakeBody = new ArrayList<Grid>();
        // ball = new Grid(13, 13);
        // ballPosition = new Random();
        // placeBall();

        addKeyListener(this);
        setFocusable(true);

        velocityX = 1;
        velocityY = 0;

        gameLoop = new Timer(speedDelay, this); // Timelapse for each frame
        gameLoop.start();

        // Calculate dimensions based on parameters
        int gridCols = windowWidth / gridSize;
        int gridRows = windowHeight / gridSize;

        // 1. Initialize Snake Head (using grid coordinates)
        snakeHead = new Grid(gridCols / 2, gridRows / 2); // Center position example
        snakeBody = new ArrayList<Grid>();

        // 2. Load the matrix from the file
        boardMatrix(levelFile); // Load your 28x28 map

        // 3. Initialize Ball and ensure it doesn't spawn on a wall
        ball = new Grid(13, 13);
        ballPosition = new Random();
        placeBall();
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // --- Color and Dimension Constants ---
        // Walls
        final Color WALL_BODY = new Color(85, 45, 10); // Darker Brown
        final Color WALL_HIGHLIGHT = new Color(130, 80, 50); // Lighter Brown/Tan for highlight
        final Color WALL_SHADOW = Color.BLACK;

        // Snake
        final Color HEAD_COLOR = new Color(0, 100, 0); // Darker Green for the Head
        final Color BODY_FILL_COLOR = new Color(50, 200, 50); // Lighter Green for the Body center
        final Color BODY_BORDER_COLOR = new Color(0, 120, 0); // Darker Green for the body border
        final Color EYE_COLOR = Color.black;

        // Body Shape parameters
        final int BODY_INSET = 3; // For a thicker border (2 pixels on each side)
        final int ARC_SIZE = gridSize / 2; // Makes the rounded rectangle nearly circular

        int gridCols = windowWidth / gridSize;
        int gridRows = windowHeight / gridSize;

        // --- 1. Grid Lines (Changed to Gray) ---
        /*
         * g2d.setColor(Color.GRAY); // Changed to Gray
         * for (int i = 0; i < gridCols; i++) {
         * g2d.drawLine(i * gridSize, 0, i * gridSize, windowHeight);
         * g2d.drawLine(0, i * gridSize, windowWidth, i * gridSize);
         * }
         */

        // --- 2. Walls (Darker Brown 3D Effect) ---
        for (int r = 0; r < gridRows; r++) {
            for (int c = 0; c < gridCols; c++) {
                if (gameMatrix[r][c] == WALL) {
                    int x = c * gridSize;
                    int y = r * gridSize;

                    // 1. Draw the Shadow/Outline
                    g2d.setColor(WALL_SHADOW);
                    g2d.fillRect(x, y, gridSize, gridSize);

                    // 2. Draw the Main Body (Insetting it leaves the shadow on bottom/right)
                    g2d.setColor(WALL_BODY);
                    g2d.fillRect(x + 1, y + 1, gridSize - 2, gridSize - 2);

                    // 3. Draw the Highlight Edges (Top and Left)
                    g2d.setColor(WALL_HIGHLIGHT);
                    g2d.drawLine(x, y, x + gridSize, y);
                    g2d.drawLine(x, y, x, y + gridSize);
                }
            }
        }

        // --- 3. Ball ---
        final Color BALL_BORDER_COLOR = new Color(240, 30, 0);
        g2d.setColor(Color.YELLOW);
        g2d.fillOval(ball.x * gridSize, ball.y * gridSize, gridSize, gridSize);

        // 2. Draw the reddish border (2-pixel thickness)
        g2d.setColor(BALL_BORDER_COLOR);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval(ball.x * gridSize, ball.y * gridSize, gridSize, gridSize);

        // Reset stroke thickness to default (1) for other elements
        g2d.setStroke(new BasicStroke(1));

        // --- 4. Snake Body (Rounded Rectangle with Thicker Border) ---
        for (int i = 0; i < snakeBody.size(); i++) {
            Grid snakeBodyPart = snakeBody.get(i);
            int x = snakeBodyPart.x * gridSize;
            int y = snakeBodyPart.y * gridSize;

            // 1. Draw the Outer Border (Darker Green)
            g2d.setColor(BODY_BORDER_COLOR);
            // Uses maximum roundness (ARC_SIZE)
            g2d.fillRoundRect(x, y, gridSize, gridSize, ARC_SIZE, ARC_SIZE);

            // 2. Draw the Inner Fill (Lighter Green Shade) - Thicker border achieved by
            // larger inset
            g2d.setColor(BODY_FILL_COLOR);
            g2d.fillRoundRect(x + BODY_INSET, y + BODY_INSET,
                    gridSize - (2 * BODY_INSET), gridSize - (2 * BODY_INSET),
                    ARC_SIZE, ARC_SIZE);
        }

        // --- 5. Snake Head (Darker Green with Eyes) ---
        int headX = snakeHead.x * gridSize;
        int headY = snakeHead.y * gridSize;

        // 1. Draw the Head Base (Darker Green)
        g2d.setColor(HEAD_COLOR);
        g2d.fillOval(headX, headY, gridSize, gridSize);

        // 2. Draw the Eyes (White dots)
        g2d.setColor(EYE_COLOR);
        int eyeSize = gridSize / 6;

        // Variables for eye placement relative to direction
        int eyeSpacing = gridSize / 3;
        int eyeOffset = gridSize / 4;

        if (velocityX != 0) { // Moving horizontally (LEFT or RIGHT)
            int primaryX = (velocityX > 0) ? headX + eyeOffset * 2 : headX + eyeOffset;
            int primaryY = headY + eyeOffset;

            g2d.fillOval(primaryX, primaryY, eyeSize, eyeSize);
            g2d.fillOval(primaryX, primaryY + eyeSpacing, eyeSize, eyeSize);

        } else if (velocityY != 0) { // Moving vertically (UP or DOWN)
            int primaryY = (velocityY > 0) ? headY + eyeOffset * 2 : headY + eyeOffset;
            int primaryX = headX + eyeOffset;

            g2d.fillOval(primaryX, primaryY, eyeSize, eyeSize);
            g2d.fillOval(primaryX + eyeSpacing, primaryY, eyeSize, eyeSize);
        }
    }

    public void placeBall() {
        // Randomly generating the position of the ball inside the window
        int placeX = windowWidth / gridSize;
        int placeY = windowHeight / gridSize;

        boolean isSafe;

        // Checking for position of ball not coliding with snake body
        do {
            ball.x = ballPosition.nextInt(placeX); // Parameter is Final Limit
            ball.y = ballPosition.nextInt(placeY);

            isSafe = true;

            // Wall
            if (gameMatrix[ball.y][ball.x] == WALL) {
                isSafe = false;
                continue;
            }

            // Snake head
            if (collision(snakeHead, ball)) {
                isSafe = false;
                continue; // Skip body check
            }

            // Snake Body
            for (Grid snakeBodyPart : snakeBody) {
                if (collision(snakeBodyPart, ball)) {
                    isSafe = false;
                    break; // Break from for loop
                }
            }
        } while (!isSafe);
    }

    public boolean collision(Grid g1, Grid g2) {
        return g1.x == g2.x && g1.y == g2.y;
    }

    public void move() {

        // --- 0. Pre-Movement Setup ---
        boolean isEating = false;

        // Check for eating the ball BEFORE moving the body
        if (collision(snakeHead, ball)) {
            isEating = true;
            placeBall();
        }

        // 1. Move Body Segments (MUST run if the game is still active)
        if (!snakeBody.isEmpty()) {
            // Shift all existing body parts forward (tail takes the position of the part
            // before it)
            for (int i = snakeBody.size() - 1; i >= 0; i--) {
                Grid snakeBodyPart = snakeBody.get(i);
                if (i != 0) {
                    // Shift segment i to the position of segment i-1
                    Grid prevPart = snakeBody.get(i - 1);
                    snakeBodyPart.x = prevPart.x;
                    snakeBodyPart.y = prevPart.y;
                } else {
                    // The first body part takes the current head's position
                    snakeBodyPart.x = snakeHead.x;
                    snakeBodyPart.y = snakeHead.y;
                }
            }
        }

        // 2. Grow Snake (Add new segment ONLY if eating)
        // The new segment is added to the tail, based on the tail's current (moved)
        // position.
        if (isEating) {
            if (snakeBody.isEmpty()) {
                // If snake was length 1, add the new segment at the old head position
                snakeBody.add(new Grid(snakeHead.x, snakeHead.y));
            } else {
                // Duplicate the current tail segment. Since the body shifted, this new
                // duplicate
                // will effectively fill the gap left behind, increasing the length.
                Grid tail = snakeBody.get(snakeBody.size() - 1);
                snakeBody.add(new Grid(tail.x, tail.y));
            }
        }

        // 3. Calculate Head's Next Position (Wrap-around is handled here)
        int nextX = snakeHead.x + velocityX;
        int nextY = snakeHead.y + velocityY;

        int gridCols = windowWidth / gridSize;
        int gridRows = windowHeight / gridSize;

        // Wrap the coordinates
        if (nextX < 0) {
            nextX = gridCols - 1;
        } else if (nextX >= gridCols) {
            nextX = 0;
        }

        if (nextY < 0) {
            nextY = gridRows - 1;
        } else if (nextY >= gridRows) {
            nextY = 0;
        }

        // 4. PRE-MOVEMENT COLLISION CHECKS

        // A. Wall Check
        if (gameMatrix[nextY][nextX] == WALL) {
            gameOver = true;
        }

        // B. Self-Collision Check: Check if the new position collides with the body
        for (Grid snakeBodyPart : snakeBody) {
            // Use the new, wrapped coordinates for the check
            if (nextX == snakeBodyPart.x && nextY == snakeBodyPart.y) {
                gameOver = true;
                break;
            }
        }

        // 5. Finalize movement and state update

        // The head ALWAYS moves to the next position (colliding or not) for the final
        // draw
        snakeHead.x = nextX;
        snakeHead.y = nextY;

        if (gameOver) {
            return; // Stop processing if a fatal collision occurred
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        move();
        repaint();
        if (gameOver) {
            gameLoop.stop();
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_UP && velocityY != 1) {
            velocityX = 0;
            velocityY = -1;
        } else if (e.getKeyCode() == KeyEvent.VK_DOWN && velocityY != -1) {
            velocityX = 0;
            velocityY = 1;
        } else if (e.getKeyCode() == KeyEvent.VK_LEFT && velocityX != 1) {
            velocityX = -1;
            velocityY = 0;
        } else if (e.getKeyCode() == KeyEvent.VK_RIGHT && velocityX != -1) {
            velocityX = 1;
            velocityY = 0;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

}
