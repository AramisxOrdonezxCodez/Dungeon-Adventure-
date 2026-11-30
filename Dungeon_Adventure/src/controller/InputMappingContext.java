/*
 * TCSS 360 - Dungeon Adventure
 * Zachary Adams
 */
package controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Maps what the player types to game actions for one situation, such as
 * exploring or fighting. Every control in the game is defined in the
 * factory methods of this class, so changing a key only happens here.
 * Input is matched without regard to case or surrounding spaces.
 *
 * @author Zachary Adams
 * @version 2026-11-30
 */
public final class InputMappingContext {

    /**
     * Everything the player can ask the game to do.
     */
    public enum Action {

        /** Start a new game from the main menu. */
        NEW_GAME("new game"),

        /** Load a saved game from the main menu. */
        LOAD_GAME("load game"),

        /** Exit the program from the main menu. */
        EXIT("exit"),

        /** Move the hero up (north). */
        MOVE_UP("move up"),

        /** Move the hero down (south). */
        MOVE_DOWN("move down"),

        /** Move the hero left (west). */
        MOVE_LEFT("move left"),

        /** Move the hero right (east). */
        MOVE_RIGHT("move right"),

        /** Drink a healing potion while exploring. */
        HEAL("drink a healing potion"),

        /** Drink a vision potion. */
        VISION("drink a vision potion"),

        /** Show the map. */
        MAP("show the map"),

        /** Show the hero and inventory. */
        INVENTORY("show your hero and inventory"),

        /** Save the game. */
        SAVE("save the game"),

        /** Load a saved game during play. */
        LOAD("load a saved game"),

        /** Show the list of commands. */
        HELP("show these commands"),

        /** Quit to the main menu. */
        QUIT("quit to the main menu"),

        /** Attack the monster. */
        ATTACK("attack"),

        /** Use the hero's special skill. */
        SPECIAL("special skill"),

        /** Drink a healing potion during combat. */
        POTION("healing potion"),

        /** Answer yes to a question. */
        YES("yes"),

        /** Answer no to a question. */
        NO("no");

        /** Short description shown in help text and menus. */
        private final String myDescription;

        /**
         * Creates an action with its description.
         *
         * @param theDescription short description shown to the player
         */
        Action(final String theDescription) {
            myDescription = theDescription;
        }

        /**
         * Returns the short description shown to the player.
         *
         * @return the description
         */
        public String getDescription() {
            return myDescription;
        }
    }

    /** Width of the key column in help text. */
    private static final int KEY_COLUMN_WIDTH = 14;

    /** Each typed key, in lowercase, and the action it triggers. */
    private final Map<String, Action> myBindings;

    /** Each action and its keys, in the order they were bound. */
    private final Map<Action, List<String>> myKeys;

    /**
     * Creates an empty context; use the factory methods instead.
     */
    private InputMappingContext() {
        myBindings = new LinkedHashMap<>();
        myKeys = new LinkedHashMap<>();
    }

    // ---------------------------------------------------------------
    // Controls. Every key the player can type is defined below.
    // ---------------------------------------------------------------

    /**
     * Returns the main menu controls. These must match the numbers
     * GameView.displayMainMenu() prints.
     *
     * @return the main menu context
     */
    public static InputMappingContext mainMenu() {
        return new InputMappingContext()
                .bind(Action.NEW_GAME, "1")
                .bind(Action.LOAD_GAME, "2")
                .bind(Action.EXIT, "3");
    }

    /**
     * Returns the controls used while exploring the dungeon.
     *
     * @return the exploration context
     */
    public static InputMappingContext exploration() {
        return new InputMappingContext()
                .bind(Action.MOVE_UP, "w", "up")
                .bind(Action.MOVE_LEFT, "a", "left")
                .bind(Action.MOVE_DOWN, "s", "down")
                .bind(Action.MOVE_RIGHT, "d", "right")
                .bind(Action.HEAL, "h")
                .bind(Action.VISION, "v")
                .bind(Action.MAP, "m")
                .bind(Action.INVENTORY, "i")
                .bind(Action.SAVE, "save")
                .bind(Action.LOAD, "load")
                .bind(Action.HELP, "help", "?")
                .bind(Action.QUIT, "q", "quit");
    }

    /**
     * Returns the controls used on each of the hero's combat turns.
     * These must match the numbers GameView.displayCombatMenu() prints.
     *
     * @return the combat context
     */
    public static InputMappingContext combat() {
        return new InputMappingContext()
                .bind(Action.ATTACK, "1")
                .bind(Action.SPECIAL, "2")
                .bind(Action.POTION, "3");
    }

    /**
     * Returns the controls for answering yes-or-no questions.
     *
     * @return the confirmation context
     */
    public static InputMappingContext confirmation() {
        return new InputMappingContext()
                .bind(Action.YES, "y", "yes")
                .bind(Action.NO, "n", "no");
    }

    // ---------------------------------------------------------------

    /**
     * Binds one or more keys to an action in this context.
     *
     * @param theAction the action the keys trigger
     * @param theKeys the keys, in the order they should be shown
     * @return this context, so bindings can be chained
     * @throws IllegalStateException if a key is already bound in this context
     */
    private InputMappingContext bind(final Action theAction, final String... theKeys) {
        for (final String key : theKeys) {
            final String normalized = normalize(key);
            if (myBindings.containsKey(normalized)) {
                throw new IllegalStateException("Key \"" + key + "\" is bound twice.");
            }
            myBindings.put(normalized, theAction);
            myKeys.computeIfAbsent(theAction, action -> new ArrayList<>()).add(key);
        }
        return this;
    }

    /**
     * Finds the action for what the player typed.
     *
     * @param theInput the player's input
     * @return the matching action, or null if the input is null or not bound
     */
    public Action resolve(final String theInput) {
        Action action = null;
        if (theInput != null) {
            action = myBindings.get(normalize(theInput));
        }
        return action;
    }

    /**
     * Returns the keys bound to an action in this context.
     *
     * @param theAction the action to look up
     * @return the keys in the order they were bound; empty if the action is not bound
     */
    public List<String> getKeys(final Action theAction) {
        return List.copyOf(myKeys.getOrDefault(theAction, List.of()));
    }

    /**
     * Describes every control, one per line, for help text.
     * For example: {@code   w, up         move up}.
     *
     * @return the control list
     */
    public String describe() {
        final StringBuilder result = new StringBuilder();
        for (final Map.Entry<Action, List<String>> entry : myKeys.entrySet()) {
            if (!result.isEmpty()) {
                result.append('\n');
            }
            result.append(String.format("  %-" + KEY_COLUMN_WIDTH + "s %s",
                    String.join(", ", entry.getValue()), entry.getKey().getDescription()));
        }
        return result.toString();
    }

    /**
     * Puts input into the form used for matching.
     *
     * @param theInput the raw input
     * @return the input trimmed and in lowercase
     */
    private static String normalize(final String theInput) {
        return theInput.trim().toLowerCase();
    }
}
