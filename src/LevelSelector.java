import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.border.Border;

public class LevelSelector extends JDialog implements ActionListener {
    // --- Level/Speed Data ---
    // Make sure these file paths exist relative to where your code runs!
    private final String[] LEVELS = { "./Boards/level1.txt", "./Boards/level2.txt", "./Boards/empty.txt" };
    private final String[] LEVEL_NAMES = { "Level 1: Simple Walls", "Level 2: Pillars", "Empty Field (Zen)" };
    private final String[] SPEED_NAMES = { "Slow (200 ms)", "Medium (125 ms)", "Fast (75 ms)" };
    private final int[] SPEED_DELAYS = { 200, 125, 75 };

    // --- UI Components ---
    private ButtonGroup levelButtonGroup = new ButtonGroup();
    private JComboBox<String> speedComboBox;
    private JButton startButton;
    private JFrame parentFrame;

    // --- State Variables ---
    private String selectedLevelPath = LEVELS[0]; // Default to first level
    private int selectedSpeedDelay = SPEED_DELAYS[1]; // Default to Medium

    public LevelSelector(JFrame parent) {
        // Set up the dialog window
        super(parent, "Select Game Options", true); // Modal dialog
        this.parentFrame = parent;

        setLayout(new BorderLayout(15, 15));

        // --- Level Card Panel (NORTH) ---
        JPanel levelPanel = new JPanel();
        levelPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10)); // Flow layout for cards
        levelPanel.setBorder(BorderFactory.createTitledBorder("Choose Your Map"));

        for (int i = 0; i < LEVELS.length; i++) {
            // Create and add custom level card
            JPanel card = createLevelCard(LEVEL_NAMES[i], LEVELS[i], i == 0);
            levelPanel.add(card);
        }
        add(levelPanel, BorderLayout.NORTH);

        // --- Bottom Panel (CENTER) ---
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));

        // Speed Selection Panel
        JPanel speedPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        speedPanel.add(new JLabel("Select Speed:"));
        speedComboBox = new JComboBox<>(SPEED_NAMES);
        speedComboBox.setSelectedIndex(1); // Default to Medium
        speedComboBox.addActionListener(this);
        speedPanel.add(speedComboBox);
        bottomPanel.add(speedPanel, BorderLayout.CENTER);

        // Start Button Panel (SOUTH of bottomPanel)
        startButton = new JButton("Start Game");
        startButton.addActionListener(this);
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(startButton);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.CENTER);

        // Final Setup
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
        setVisible(true); // Blocks execution until the dialog is closed
    }

    /**
     * Helper method to create a clickable level card UI component.
     */
    private JPanel createLevelCard(String name, String path, boolean isDefault) {
        // 1. Create the radio button selector
        JRadioButton radioButton = new JRadioButton(name);
        radioButton.setActionCommand(path); // Stores the file path
        radioButton.setFont(new Font("SansSerif", Font.BOLD, 12));

        if (isDefault) {
            radioButton.setSelected(true);
        }
        levelButtonGroup.add(radioButton);

        // 2. Create the visual Card panel
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        // Add visual border for the card effect
        Border innerBorder = BorderFactory.createEmptyBorder(10, 5, 10, 5);
        Border outerBorder = BorderFactory.createLineBorder(Color.blue, 1);
        card.setBorder(BorderFactory.createCompoundBorder(outerBorder, innerBorder));
        card.setBackground(Color.white);
        card.setPreferredSize(new Dimension(160, 80));

        // Add content (Centered)
        radioButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(radioButton);

        // 3. Add a Mouse Listener to select the radio button when clicking the panel
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                radioButton.setSelected(true);
            }
        });

        return card;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == startButton) {
            // 1. Get selected level path from the ButtonGroup
            ButtonModel model = levelButtonGroup.getSelection();
            if (model != null) {
                selectedLevelPath = model.getActionCommand();
            } else {
                // Should not happen if a default is set, but serves as a safeguard
                JOptionPane.showMessageDialog(this, "Please select a level.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 2. Get selected speed delay
            int speedIndex = speedComboBox.getSelectedIndex();
            selectedSpeedDelay = SPEED_DELAYS[speedIndex];

            // Close the selector window
            dispose();

            // 3. Launch the game
            launchGame();
        }
    }

    /**
     * Initializes and launches the main Game panel inside the parent frame.
     */
    private void launchGame() {
        // 1. Clean the parent frame content
        parentFrame.getContentPane().removeAll();

        // 2. Initialize the Game with the selected parameters
        Game gamePanel = new Game(parentFrame.getWidth(), parentFrame.getHeight(), selectedLevelPath,
                selectedSpeedDelay);

        // 3. Add and configure the game panel
        parentFrame.add(gamePanel);
        parentFrame.pack();
        parentFrame.revalidate();
        gamePanel.requestFocus();
    }
}