package view;

import data.HeroFactory;
import model.Dungeon;
import model.Hero;
import model.HeroType;
import model.Item;
import java.util.ArrayList;
import java.util.List;

public class GameView {
    public void displayMainMenu() {

        System.out.println(" DUNGEON ADVENTURE");

        System.out.println("1. New Game");
        System.out.println("2. Load Game");
        System.out.println("3. Exit");
        System.out.print("Enter your choice: ");
    }

    /** Width of the row label column in the hero comparison. */
    private static final int LABEL_WIDTH = 16;

    /** Width of each hero column in the hero comparison. */
    private static final int HERO_COLUMN_WIDTH = 18;

    /**
     * Displays the hero choices with each class's stats side by side.
     */
    public void displayHeroSelection() {
        System.out.println("\nSelect your hero:");
        displayHeroComparison();
        System.out.println("1. Warrior");
        System.out.println("2. Priestess");
        System.out.println("3. Thief");
        System.out.print("Enter your choice: ");
    }

    /**
     * Prints one column per hero class with its starting stats.
     */
    private void displayHeroComparison() {
        final HeroType[] types = HeroType.values();
        final List<String> names = new ArrayList<>();
        final List<String> hitPoints = new ArrayList<>();
        final List<String> speeds = new ArrayList<>();
        final List<String> hitChances = new ArrayList<>();
        final List<String> damages = new ArrayList<>();
        final List<String> blockChances = new ArrayList<>();
        final List<String> critChances = new ArrayList<>();
        final List<String> skills = new ArrayList<>();
        final List<String> startingItems = new ArrayList<>();
        for (int i = 0; i < types.length; i++) {
            final Hero hero = HeroFactory.createHero(types[i], types[i].name());
            names.add(i + 1 + ". " + capitalize(types[i]));
            hitPoints.add(String.valueOf(hero.getMaxHitPoints()));
            speeds.add(String.valueOf(hero.getAttackSpeed()));
            hitChances.add(percent(hero.getChanceToHit()));
            damages.add(hero.getMinDamage() + "-" + hero.getMaxDamage());
            blockChances.add(percent(hero.getChanceToBlock()));
            critChances.add(percent(hero.getChanceToCrit()));
            skills.add(skillName(types[i]));
            startingItems.add(startingItemsOf(hero));
        }
        System.out.println();
        printComparisonRow("", names);
        printComparisonRow("Hit Points", hitPoints);
        printComparisonRow("Attack Speed", speeds);
        printComparisonRow("Chance to Hit", hitChances);
        printComparisonRow("Damage", damages);
        printComparisonRow("Chance to Block", blockChances);
        printComparisonRow("Chance to Crit", critChances);
        printComparisonRow("Special Skill", skills);
        printComparisonRow("Starts With", startingItems);
        System.out.println();
    }

    /**
     * Prints a label followed by one value per hero column.
     *
     * @param theLabel the row label
     * @param theValues one value for each hero, in column order
     */
    private void printComparisonRow(final String theLabel, final List<String> theValues) {
        final StringBuilder row = new StringBuilder(
                String.format("%-" + LABEL_WIDTH + "s", theLabel));
        for (final String value : theValues) {
            row.append(String.format("%-" + HERO_COLUMN_WIDTH + "s", value));
        }
        System.out.println(row.toString().stripTrailing());
    }

    /**
     * Formats a probability as a whole-number percentage.
     *
     * @param theProbability a value from 0 to 1
     * @return the percentage, such as "80%"
     */
    private String percent(final double theProbability) {
        return Math.round(theProbability * 100) + "%";
    }

    /**
     * Returns a hero type's name with only the first letter capitalized.
     *
     * @param theType the hero type
     * @return the display name, such as "Warrior"
     */
    private String capitalize(final HeroType theType) {
        final String name = theType.name();
        return name.charAt(0) + name.substring(1).toLowerCase();
    }

    /**
     * Returns the name of a hero type's special skill.
     *
     * @param theType the hero type
     * @return the skill name
     */
    private String skillName(final HeroType theType) {
        return switch (theType) {
            case WARRIOR -> "Crushing Blow";
            case PRIESTESS -> "Heal";
            case THIEF -> "Surprise Attack";
        };
    }

    /**
     * Lists the items a new hero begins the game carrying.
     *
     * @param theHero a newly created hero
     * @return the item names separated by commas, or "Nothing"
     */
    private String startingItemsOf(final Hero theHero) {
        final List<String> names = new ArrayList<>();
        for (final Item item : theHero.getInventory().getItems()) {
            names.add(item.getName());
        }
        return names.isEmpty() ? "Nothing" : String.join(", ", names);
    }

    public void displayDungeon(final Dungeon theDungeon) {
        if (theDungeon == null) {
            throw new IllegalArgumentException(
                    "Dungeon cant be null.");
        }

        System.out.println(theDungeon.toVisibleString());
    }

    public void displayHeroStats(final Hero theHero) {
        if (theHero == null) {
            throw new IllegalArgumentException(
                    "Hero cant be null.");
        }

        System.out.println(theHero);
    }

    /**
     * Displays the items stored in the hero's inventory.
     *
     * @param theHero the hero whose inventory is displayed
     */
    public void displayInventory(final Hero theHero) {
        if (theHero == null) {
            throw new IllegalArgumentException(
                    "Hero cannot be null.");
        }

        System.out.println("\n INVENTORY ");

        if (theHero.getInventory().isEmpty()) {
            System.out.println("No items collected.");
        } else {
            System.out.println(theHero.getInventory());
        }
    }

    /**
     * Displays the available actions during combat
     */
    public void displayCombatMenu() {
        System.out.println("\n MORTAL KOMBAT ");
        System.out.println("1. Attack");
        System.out.println("2. Special Skill");
        System.out.println("3. Healing Potion");
        System.out.print("Choose an action: ");
    }


    /**
     * Displays the available save slots
     *
     * @param theSlots the list of save slot information
     */
    public void displaySaveSlots(final List<String> theSlots) {
        if (theSlots == null) {
            throw new IllegalArgumentException(
                    "Save slots cannot be null.");
        }

        System.out.println("\nSAVE SLOTS");

        for (final String slot : theSlots) {
            System.out.println(slot);
        }
    }


    /**
     * Displays a message when the player wins the game
     */
    public void displayVictory() {

        System.out.println(" VICTORIOUS");

        System.out.println("All da four Pillars of OO were collected");
        System.out.println("You barely escaped the dungeon!");
    }

    /**
     * Displays a message when the player loses the game.
     */
    public void displayDefeat() {

        System.out.println(" LOSER");

        System.out.println("Your hero has failed");
        System.out.println("Hold on to this L real quick");
    }




    public void displayMessage(final String theMessage) {
        if (theMessage == null) {
            throw new IllegalArgumentException(
                    "Message cant be null.");
        }

        System.out.println(theMessage);
    }
}
