import javax.swing.*;

public class App {
    public static void main(String[] args) throws Exception {

        // Dimensions of the window
        int windowWidth = 560;
        int windowHeight = 560;

        JFrame window = new JFrame("Snake Game");
        window.setVisible(true);
        window.setSize(windowWidth, windowHeight);
        window.setLocationRelativeTo(null);
        window.setResizable(false);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Ensures clicking close button stops entire process (application + all its
        // threads)

        new LevelSelector(window);
        // Game gamePanel = new Game(windowWidth, windowHeight);
        // window.add(gamePanel);
        // window.pack();
        // gamePanel.requestFocus();
    }
}
