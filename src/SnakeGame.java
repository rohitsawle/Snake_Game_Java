import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class SnakeGame extends JPanel implements ActionListener, KeyListener {

    private static class Tile {
        int x, y;
        Tile(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    int boardWidth;
    int boardHeight;
    int tileSize = 25;

    // Snake
    Tile snakeHead;
    ArrayList<Tile> snakeBody;

    // Food
    Tile food;
    Random random;

    // Game logic
    Timer gameLoop;
    int velocityX, velocityY;
    boolean gameOver = false;

    // Score
    int currentScore = 0;
    int highScore = 0;
    File scoreFile;

    SnakeGame(int boardWidth, int boardHeight) {
        this.boardWidth = boardWidth;
        this.boardHeight = boardHeight;
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setBackground(Color.black);
        addKeyListener(this);
        setFocusable(true);

        // Setup persistent file in user home directory
        String homeDir = System.getProperty("user.home");
        File gameDir = new File(homeDir, "SnakeGame");
        if (!gameDir.exists()) gameDir.mkdirs();
        scoreFile = new File(gameDir, "highscore.txt");

        loadHighScore();
        startGame();
    }

    private void startGame() {
        snakeHead = new Tile(5, 5);
        snakeBody = new ArrayList<>();
        food = new Tile(10, 10);
        random = new Random();
        placeFood();
        velocityX = 0;
        velocityY = 0;
        currentScore = 0;
        gameOver = false;

        gameLoop = new Timer(150, this);
        gameLoop.start();
    }

    private void loadHighScore() {
        try {
            if (scoreFile.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(scoreFile));
                String line = reader.readLine();
                if (line != null) {
                    highScore = Integer.parseInt(line.trim());
                }
                reader.close();
            }
        } catch (IOException | NumberFormatException e) {
            highScore = 0;
        }
    }

    private void saveHighScore() {
        try {
            FileWriter writer = new FileWriter(scoreFile);
            writer.write(String.valueOf(highScore));
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    private void draw(Graphics g) {
        // Food
        g.setColor(Color.red);
        g.fill3DRect(food.x * tileSize, food.y * tileSize, tileSize, tileSize, true);

        // Snake
        g.setColor(Color.green);
        g.fill3DRect(snakeHead.x * tileSize, snakeHead.y * tileSize, tileSize, tileSize, true);
        for (Tile snakePart : snakeBody) {
            g.fill3DRect(snakePart.x * tileSize, snakePart.y * tileSize, tileSize, tileSize, true);
        }

        // Scoreboard
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.setColor(Color.white);
        g.drawString("Score: " + currentScore, 10, 25);
        g.drawString("High Score: " + highScore, 10, 50);

        if (gameOver) {
            g.setColor(Color.red);
            g.setFont(new Font("Arial", Font.BOLD, 36));
            g.drawString("GAME OVER", boardWidth / 2 - 120, boardHeight / 2 - 20);
            g.setFont(new Font("Arial", Font.PLAIN, 20));
            g.drawString("Press ENTER to Restart", boardWidth / 2 - 120, boardHeight / 2 + 20);
        }
    }

    private void placeFood() {
        boolean onSnake;
        do {
            onSnake = false;
            food.x = random.nextInt(boardWidth / tileSize);
            food.y = random.nextInt(boardHeight / tileSize);

            if (collision(food, snakeHead)) onSnake = true;
            for (Tile part : snakeBody) {
                if (collision(food, part)) {
                    onSnake = true;
                    break;
                }
            }
        } while (onSnake);
    }

    private boolean collision(Tile t1, Tile t2) {
        return t1.x == t2.x && t1.y == t2.y;
    }

    private void move() {
        // Eat food
        if (collision(snakeHead, food)) {
            snakeBody.add(new Tile(food.x, food.y));
            currentScore++;
            placeFood();

            // Increase speed every 5 points
            if (currentScore % 5 == 0 && gameLoop.getDelay() > 50) {
                gameLoop.setDelay(gameLoop.getDelay() - 10);
            }
        }

        // Move body
        for (int i = snakeBody.size() - 1; i >= 0; i--) {
            Tile snakePart = snakeBody.get(i);
            if (i == 0) {
                snakePart.x = snakeHead.x;
                snakePart.y = snakeHead.y;
            } else {
                Tile prevPart = snakeBody.get(i - 1);
                snakePart.x = prevPart.x;
                snakePart.y = prevPart.y;
            }
        }

        // Move head
        snakeHead.x += velocityX;
        snakeHead.y += velocityY;

        // Collisions
        for (Tile part : snakeBody) {
            if (collision(snakeHead, part)) {
                gameOver = true;
                break;
            }
        }

        if (snakeHead.x < 0 || snakeHead.x >= boardWidth / tileSize ||
                snakeHead.y < 0 || snakeHead.y >= boardHeight / tileSize) {
            gameOver = true;
        }

        if (gameOver) {
            if (currentScore > highScore) {
                highScore = currentScore;
                saveHighScore();
            }
            gameLoop.stop();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver) {
            move();
            repaint();
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == KeyEvent.VK_UP && velocityY != 1) {
            velocityX = 0; velocityY = -1;
        } else if (code == KeyEvent.VK_DOWN && velocityY != -1) {
            velocityX = 0; velocityY = 1;
        } else if (code == KeyEvent.VK_LEFT && velocityX != 1) {
            velocityX = -1; velocityY = 0;
        } else if (code == KeyEvent.VK_RIGHT && velocityX != -1) {
            velocityX = 1; velocityY = 0;
        } else if (code == KeyEvent.VK_ENTER && gameOver) {
            startGame();
        }
    }

    @Override public void keyTyped(KeyEvent e) {}
    @Override public void keyReleased(KeyEvent e) {}
}
