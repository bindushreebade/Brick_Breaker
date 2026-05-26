import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import javax.swing.*;

public class Gameplay extends JPanel implements MouseMotionListener, ActionListener {

    private boolean play = true;

    private int score = 0;
    private int level = 1;
    
    private int totalBricks = 21;

    private Timer timer;
    private int delay = 3;

    private int playerX = 310;
    private final int paddleWidth = 100;

    private int ballPosX = 120;
    private int ballPosY = 350;

    private int ballXdir = -1;
    private int ballYdir = -2;

    private MapGenerator map;
    private Random random = new Random();

    public Gameplay() {

        loadLevel(level);
        launchBallFromRandomPosition();

        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        addMouseMotionListener(this);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                updatePaddlePosition(e.getX());
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                updatePaddlePosition(e.getX());

                if(!play) {
                    restartGame();
                }
            }
        });

        timer = new Timer(delay, this);
        timer.start();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        requestFocus();
    }
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);
        // background
        g.setColor(Color.black);
        g.fillRect(1, 1, 692, 592);

        // drawing map
        map.draw((Graphics2D) g);

        // borders
        g.setColor(Color.yellow);
        g.fillRect(0, 0, 3, 592);
        g.fillRect(0, 0, 692, 3);
        g.fillRect(691, 0, 3, 592);

        // score
        g.setColor(Color.white);
        g.setFont(new Font("serif", Font.BOLD, 25));
        g.drawString("" + score, 590, 30);
        g.drawString("Level: " + level, 20, 30);

        // paddle
        g.setColor(Color.green);
        g.fillRect(playerX, 550, paddleWidth, 8);

        // ball
        g.setColor(Color.yellow);
        g.fillOval(ballPosX, ballPosY, 20, 20);

        // win
        if(totalBricks <= 0) {

            if(level < 3) {

                level++;

                launchBallFromRandomPosition();
                playerX = 310;

                loadLevel(level);

                repaint();

                return;
            }

            play = false;
            ballXdir = 0;
            ballYdir = 0;

            g.setColor(Color.green);
            g.setFont(new Font("serif", Font.BOLD, 30));
            g.drawString("You Won!", 250, 300);

            g.setFont(new Font("serif", Font.BOLD, 20));
            g.drawString("Completed All Levels", 220, 350);
        }

        // lose
        if(ballPosY > 570) {

            play = false;
            ballXdir = 0;
            ballYdir = 0;

            g.setColor(Color.red);
            g.setFont(new Font("serif", Font.BOLD, 30));
            g.drawString("Game Over", 250, 300);

            g.setFont(new Font("serif", Font.BOLD, 20));
            g.drawString("Click to Restart", 260, 350);
        }

        g.dispose();
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        timer.start();

        if(play) {

            if(new Rectangle(ballPosX, ballPosY, 20, 20)
                    .intersects(new Rectangle(playerX, 550, paddleWidth, 8))) {

                ballYdir = -ballYdir;
            }

            A:
            for(int i = 0; i < map.map.length; i++) {

                for(int j = 0; j < map.map[0].length; j++) {

                    if(map.map[i][j] > 0) {

                        int brickX = j * map.brickWidth + 80;
                        int brickY = i * map.brickHeight + 50;

                        int brickWidth = map.brickWidth;
                        int brickHeight = map.brickHeight;

                        Rectangle rect = new Rectangle(
                                brickX,
                                brickY,
                                brickWidth,
                                brickHeight
                        );

                        Rectangle ballRect = new Rectangle(
                                ballPosX,
                                ballPosY,
                                20,
                                20
                        );

                        if(ballRect.intersects(rect)) {

                            map.setBrickValue(0, i, j);

                            totalBricks--;
                            score += 5;

                            if(ballPosX + 19 <= rect.x ||
                                    ballPosX + 1 >= rect.x + rect.width) {

                                ballXdir = -ballXdir;
                            }
                            else {

                                ballYdir = -ballYdir;
                            }

                            break A;
                        }
                    }
                }
            }

            ballPosX += ballXdir;
            ballPosY += ballYdir;

            if(ballPosX < 0) {

                ballXdir = -ballXdir;
            }

            if(ballPosY < 0) {

                ballYdir = -ballYdir;
            }

            if(ballPosX > 670) {

                ballXdir = -ballXdir;
            }
        }

        repaint();
    }
    @Override
    public void mouseMoved(MouseEvent e) {

        updatePaddlePosition(e.getX());
    }

    @Override
    public void mouseDragged(MouseEvent e) {}

        private void restartGame() {

            play = true;

            launchBallFromRandomPosition();

            playerX = 310;

            score = 0;
            level = 1;
            loadLevel(level);

            repaint();
        }

        private void updatePaddlePosition(int mouseX) {

            playerX = mouseX - paddleWidth / 2;

            if(playerX < 0) {
                playerX = 0;
            }

            if(playerX > 600) {
                playerX = 600;
            }

            repaint();
        }

        private void launchBallFromRandomPosition() {

            ballPosX = random.nextInt(651) + 10;
            ballPosY = random.nextInt(151) + 300;

            ballXdir = random.nextBoolean() ? 1 : -1;
            ballYdir = -2;
        }
        private void loadLevel(int level) {

        if(level == 1) {

            map = new MapGenerator(3, 7);
            totalBricks = 21;
        }

        else if(level == 2) {

            map = new MapGenerator(5, 7);
            totalBricks = 35;

            ballXdir = (ballXdir > 0) ? 1 : -1;
            ballYdir = (ballYdir > 0) ? 2 : -2;
        }

        else if(level == 3) {

            map = new MapGenerator(6, 8);
            totalBricks = 48;

            ballXdir = (ballXdir > 0) ? 3 : -3;
            ballYdir = (ballYdir > 0) ? 4 : -4;
        }
    }
}
