package test;


import view.GameView;
import model.Dungeon;
import model.Item;
import model.Priestess;
import model.Warrior;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the display methods in GameView
 */

public class GameViewTest {
    private GameView myView;

    /**
     * Creates a new GameView before each test
     */
    @BeforeEach
    void setUp() {
        myView = new GameView();
    }

    /**
     * Captures what the view prints to the console
     *
     * @param theAction the display method to run
     * @return the printed output
     */
    private String captureOutput(final Runnable theAction) {
        final PrintStream original = System.out;
        final ByteArrayOutputStream output =
                new ByteArrayOutputStream();

        try (PrintStream stream = new PrintStream(
                output, true, StandardCharsets.UTF_8)) {

            System.setOut(stream);
            theAction.run();

        } finally {
            System.setOut(original);
        }

        return output.toString(StandardCharsets.UTF_8);
    }

    /**
     * Checks that the main menu displays its options
     */
    @Test
    void testDisplayMainMenu() {
        final String output =
                captureOutput(() -> myView.displayMainMenu());

        assertTrue(output.contains("DUNGEON ADVENTURE"));
        assertTrue(output.contains("1. New Game"));
        assertTrue(output.contains("2. Load Game"));
        assertTrue(output.contains("3. Exit"));
    }

    /**
     * Checks that all three hero choices appear
     */
    @Test
    void testDisplayHeroSelection() {
        final String output =
                captureOutput(() -> myView.displayHeroSelection());

        assertTrue(output.contains("Warrior"));
        assertTrue(output.contains("Priestess"));
        assertTrue(output.contains("Thief"));
    }

    /**
     * Checks that the dungeon map is displayed
     */
    @Test
    void testDisplayDungeon() {
        final Dungeon dungeon = new Dungeon();

        final String output = captureOutput(
                () -> myView.displayDungeon(dungeon));

        assertEquals(dungeon.toVisibleString().strip(),
                output.strip());
    }

    /**
     * makes sure that the hero's information is displayed.
     */
    @Test
    void testDisplayHeroStats() {
        final Warrior hero = new Warrior("Test Hero");

        final String output = captureOutput(
                () -> myView.displayHeroStats(hero));

        assertTrue(output.contains("Test Hero"));
    }

    /**
     * Checks the message for an empty inventory
     */
    @Test
    void testDisplayEmptyInventory() {
        final Priestess hero = new Priestess("Test Hero");

        final String output = captureOutput(
                () -> myView.displayInventory(hero));

        assertTrue(output.contains("INVENTORY"));
        assertTrue(output.contains("No items collected."));
    }

    /**
     * Checks that collected items are displayed
     */
    @Test
    void testDisplayInventoryWithItems() {
        final Warrior hero = new Warrior("Test Hero");

        hero.getInventory().addItem(
                new Item("Healing Potion", "Restores health"));

        final String output = captureOutput(
                () -> myView.displayInventory(hero));

        assertTrue(output.contains("Healing Potion"));
    }

    /**
     * Checks that the combat menu displays
     * the available actions
     */
    @Test
    void testDisplayCombatMenu() {
        final String output = captureOutput(
                () -> myView.displayCombatMenu());

        assertTrue(output.contains("1. Attack"));
        assertTrue(output.contains("2. Special Skill"));
        assertTrue(output.contains("3. Healing Potion"));
        assertTrue(output.contains("Choose an action"));
    }

    /**
     * Checks that save slot information is displayed
     */
    @Test
    void testDisplaySaveSlots() {
        final List<String> slots = List.of(
                "Slot 1: Saved Game",
                "Slot 2: Empty",
                "Slot 3: Empty"
        );

        final String output = captureOutput(
                () -> myView.displaySaveSlots(slots));

        assertTrue(output.contains("SAVE SLOTS"));
        assertTrue(output.contains("Slot 1: Saved Game"));
        assertTrue(output.contains("Slot 2: Empty"));
        assertTrue(output.contains("Slot 3: Empty"));
    }

    /**
     * Checks that the victory message appears
     */
    @Test
    void testDisplayVictory() {
        final String output = captureOutput(
                () -> myView.displayVictory());

        assertTrue(output.contains("VICTORIOUS"));
        assertTrue(output.contains("Pillars of OO"));
    }

    /**
     * Checks that the defeat message appears
     */
    @Test
    void testDisplayDefeat() {
        final String output = captureOutput(
                () -> myView.displayDefeat());

        assertTrue(output.contains("LOSER"));
        assertTrue(output.contains("Your hero has failed"));
    }

    /**
     * Checks that a custom message is printed
     */
    @Test
    void testDisplayMessage() {
        final String output = captureOutput(
                () -> myView.displayMessage("Hello Player"));

        assertTrue(output.contains("Hello Player"));
    }

    /**
     * Checks that invalid arguments are rejected
     */
    @Test
    void testNullArguments() {
        assertThrows(IllegalArgumentException.class,
                () -> myView.displayDungeon(null));

        assertThrows(IllegalArgumentException.class,
                () -> myView.displayHeroStats(null));

        assertThrows(IllegalArgumentException.class,
                () -> myView.displayInventory(null));

        assertThrows(IllegalArgumentException.class,
                () -> myView.displaySaveSlots(null));

        assertThrows(IllegalArgumentException.class,
                () -> myView.displayMessage(null));
    }
}
