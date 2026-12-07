package gui;
import model.Direction;

import data.HeroFactory;
import data.SaveService;
import model.Dungeon;
import model.GameState;
import model.Hero;
import model.HeroType;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;

/**
 * Experimental Swing interface for Dungeon Adventure.
 * Kept separate from the existing console game.
 */
public final class DungeonGUI extends JFrame {

    private static final Color BACKGROUND =
            new Color(19, 24, 34);

    private static final Color PANEL =
            new Color(31, 39, 54);

    private static final Color TEXT =
            new Color(233, 237, 244);

    private static final Color ACCENT =
            new Color(97, 196, 161);

    private final SaveService mySaveService;
    private final JPanel myContent;
    private GameState myGameState;

    /**
     * Creates the main GUI window.
     */
    public DungeonGUI() {
        super("Dungeon Adventure - GUI Experiment");

        mySaveService = new SaveService();

        myContent = new JPanel(
                new BorderLayout(12, 12));

        myContent.setBackground(BACKGROUND);
        myContent.setBorder(
                BorderFactory.createEmptyBorder(
                        24, 28, 24, 28));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(620, 520));
        setSize(780, 600);
        setLocationRelativeTo(null);
        setContentPane(myContent);

        showMainMenu();
    }

    /**
     * Creates a formatted heading.
     */
    private JLabel heading(final String theText,
                           final int theSize) {

        final JLabel label = new JLabel(
                theText, SwingConstants.CENTER);

        label.setForeground(TEXT);
        label.setFont(new Font(
                Font.SANS_SERIF, Font.BOLD, theSize));

        label.setAlignmentX(CENTER_ALIGNMENT);

        return label;
    }

    /**
     * Creates a styled button.
     */
    private JButton button(final String theLabel,
                           final Runnable theAction) {

        final JButton button = new JButton(theLabel);

        button.setFont(new Font(
                Font.SANS_SERIF, Font.BOLD, 16));

        button.setBackground(PANEL);
        button.setForeground(TEXT);
        button.setFocusPainted(false);

        button.setMaximumSize(
                new Dimension(280, 48));

        button.setAlignmentX(CENTER_ALIGNMENT);

        button.addActionListener(
                theEvent -> theAction.run());

        return button;
    }

    /**
     * Displays the main menu.
     */
    private void showMainMenu() {
        myContent.removeAll();

        final JPanel menu = new JPanel();
        menu.setBackground(BACKGROUND);

        menu.setLayout(
                new BoxLayout(menu, BoxLayout.Y_AXIS));

        menu.add(Box.createVerticalGlue());

        menu.add(heading("DUNGEON ADVENTURE", 32));

        menu.add(Box.createVerticalStrut(12));

        final JLabel subtitle =
                heading("The Four Pillars of OO", 16);

        subtitle.setForeground(ACCENT);
        menu.add(subtitle);

        menu.add(Box.createVerticalStrut(42));

        menu.add(button(
                "New Game", this::showNewGameDialog));

        menu.add(Box.createVerticalStrut(14));

        menu.add(button(
                "Load Game", this::showLoadGameDialog));

        menu.add(Box.createVerticalStrut(14));

        menu.add(button("Exit", this::dispose));

        menu.add(Box.createVerticalGlue());

        myContent.add(menu, BorderLayout.CENTER);

        refresh();
    }

    /**
     * Lets the player choose a hero and start a game.
     */
    private void showNewGameDialog() {

        final JTextField nameField =
                new JTextField("Adventurer", 16);

        final JComboBox<HeroType> heroTypes =
                new JComboBox<>(HeroType.values());

        final JPanel choices =
                new JPanel(new GridLayout(2, 2, 8, 10));

        choices.add(new JLabel("Hero name:"));
        choices.add(nameField);

        choices.add(new JLabel("Hero class:"));
        choices.add(heroTypes);

        final int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        choices,
                        "Start a New Game",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE);

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        final String name = nameField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Enter a hero name.");
            return;
        }

        try {
            final Hero hero = HeroFactory.createHero(
                    (HeroType) heroTypes.getSelectedItem(),
                    name);

            final Dungeon dungeon = new Dungeon();

            final GameState state =
                    new GameState(hero, dungeon);

            state.startGame(hero, dungeon);

            showGamePreview(state);

        } catch (final RuntimeException exception) {
            showError(
                    "Could not create game", exception);
        }
    }

    /**
     * Displays the available save files.
     */
    private void showLoadGameDialog() {

        final List<String> slots =
                mySaveService.listSlots();

        final Object selection =
                JOptionPane.showInputDialog(
                        this,
                        "Select a save slot:",
                        "Load Game",
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        slots.toArray(),
                        slots.get(0));

        if (selection == null) {
            return;
        }

        final int slot =
                slots.indexOf(selection) + 1;

        try {
            showGamePreview(mySaveService.load(slot));

        } catch (final IOException |
                       ClassNotFoundException exception) {

            showError(
                    "Unable to load slot " + slot,
                    exception);
        }
    }

    /**
     * Displays a preview of the current dungeon.
     */
    private void showGamePreview(
            final GameState theState) {
        myGameState = theState;
        myContent.removeAll();

        final JPanel top =
                new JPanel(new BorderLayout(12, 12));

        top.setBackground(BACKGROUND);

        top.add(
                heading("DUNGEON MAP PREVIEW", 22),
                BorderLayout.CENTER);

        top.add(
                button("Back to Menu", this::showMainMenu),
                BorderLayout.EAST);

        final JTextArea map = new JTextArea(
                theState.getDungeon().toVisibleString());

        map.setEditable(false);

        map.setFont(new Font(
                Font.MONOSPACED, Font.PLAIN, 17));

        map.setForeground(TEXT);
        map.setBackground(PANEL);

        map.setMargin(new Insets(18, 18, 18, 18));

        final JLabel status = new JLabel(
                "Hero: " + theState.getHero().getName()
                        + "  |  HP: "
                        + theState.getHero().getHitPoints()
                        + "/"
                        + theState.getHero().getMaxHitPoints()
                        + "  |  Pillars: "
                        + theState.getCollectedPillars().size()
                        + "/4");

        status.setForeground(ACCENT);

        status.setFont(new Font(
                Font.SANS_SERIF, Font.BOLD, 15));

        final JLabel notice = new JLabel(
                "Test GUI  ");

        notice.setForeground(TEXT);

        final JPanel bottom =
                new JPanel(new GridLayout(2, 1, 4, 5));

        bottom.setBackground(BACKGROUND);
        bottom.add(status);
        bottom.add(notice);

        myContent.add(top, BorderLayout.NORTH);

        myContent.add(
                new JScrollPane(map),
                BorderLayout.CENTER);

        myContent.add(
                createMovementPanel(),
                BorderLayout.EAST);

        myContent.add(
                bottom,
                BorderLayout.SOUTH);

        refresh();
    }
    /**
     * Moves the hero in the selected direction.
     *
     * @param theDirection the direction to move
     */
    private void moveHero(final Direction theDirection) {

        if (theDirection == null) {
            throw new IllegalArgumentException(
                    "Direction cannot be null.");
        }

        if (myGameState == null) {
            return;
        }

        if (myGameState.moveHero(theDirection)) {
            showGamePreview(myGameState);
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "You cannot move in that direction.",
                    "Invalid Movement",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
    /**
     * Creates buttons for moving around the dungeon.
     *
     * @return a panel containing the movement buttons
     */
    private JPanel createMovementPanel() {

        final JPanel movementPanel =
                new JPanel(new GridLayout(3, 3, 5, 5));

        movementPanel.setBackground(BACKGROUND);

        movementPanel.add(new JLabel(""));
        movementPanel.add(button("↑",
                () -> moveHero(Direction.NORTH)));
        movementPanel.add(new JLabel(""));

        movementPanel.add(button("←",
                () -> moveHero(Direction.WEST)));
        movementPanel.add(new JLabel(""));
        movementPanel.add(button("→",
                () -> moveHero(Direction.EAST)));

        movementPanel.add(new JLabel(""));
        movementPanel.add(button("↓",
                () -> moveHero(Direction.SOUTH)));
        movementPanel.add(new JLabel(""));

        return movementPanel;
    }

    /**
     * Displays an error message.
     */
    private void showError(
            final String theTitle,
            final Exception theException) {

        JOptionPane.showMessageDialog(
                this,
                theException.getMessage(),
                theTitle,
                JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Refreshes the window.
     */
    private void refresh() {
        myContent.revalidate();
        myContent.repaint();
    }

    /**
     * Starts the GUI application.
     *
     * @param theArgs command-line arguments
     */
    public static void main(final String[] theArgs) {

        SwingUtilities.invokeLater(
                () -> new DungeonGUI().setVisible(true));
    }
}